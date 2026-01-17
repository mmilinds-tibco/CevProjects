package com.ceva.eai.bwce.generic.cfw.locking;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.context.GlobalInstanceLocatorUtility;
import com.ceva.eai.bwce.generic.cfw.context.ModulePropertiesUtils;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph;
import com.ceva.eai.bwce.generic.cfw.locking.provider.S3LockProvider;
//import com.hazelcast.config.Config;
//import com.hazelcast.config.JoinConfig;
//import com.hazelcast.config.NetworkConfig;
//import com.hazelcast.core.Hazelcast;
//import com.hazelcast.core.HazelcastInstance;
import com.tibco.bw.palette.shared.java.ModuleProperties;

import net.javacrumbs.shedlock.core.ClockProvider;
import net.javacrumbs.shedlock.core.LockConfiguration;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.core.SimpleLock;
//import net.javacrumbs.shedlock.provider.hazelcast4.HazelcastLockProvider;
import net.javacrumbs.shedlock.provider.inmemory.InMemoryLockProvider;
import net.javacrumbs.shedlock.provider.jdbc.JdbcLockProvider;

public class DistributedLockManagerGlobalInstance {
	private static final Logger logger = LoggerFactory.getLogger(DistributedLockManagerGlobalInstance.class);
	private static final String NAME = "[" + DistributedLockManagerGlobalInstance.class.getSimpleName() + "]";
	private static final long CLEANUP_INTERVAL_SECONDS = 60; // in seconds
	private static final long EXPIRY_BUFFER_SECONDS = 5; 
	private String lockConfigReference;
	private String lockProviderType;
	private boolean autoClear = false;
	private LockProvider lockProvider;
	private ScheduledExecutorService scheduler;
	private final ConcurrentMap<String, JobLock> lockCollection = new ConcurrentHashMap<>();
	private Map<?, ?> moduleProperties;

	@ModuleProperties
	public <K, V> void loadProperties(Map<K, V> moduleProperties) {
		logger.debug(NAME + " setting module properties " + moduleProperties);
		this.moduleProperties = moduleProperties;
	}

	public DistributedLockManagerGlobalInstance(String lockProviderType, String lockConfigReference, boolean autoClear) {
		this.lockProviderType = lockProviderType;
		this.lockConfigReference = lockConfigReference;
		this.autoClear = autoClear;
		if (this.autoClear) {
			createCleanupScheduler();
		}
	}
	
	private void createCleanupScheduler() {
		if (scheduler == null) {
			scheduler = Executors.newSingleThreadScheduledExecutor();
			scheduler.scheduleAtFixedRate(this::cleanupExpiredLocks, CLEANUP_INTERVAL_SECONDS, CLEANUP_INTERVAL_SECONDS, TimeUnit.SECONDS);
		}
	}
	
	private void cleanupExpiredLocks() {
		Instant now = Instant.now();
		lockCollection.forEach((lockName, jobLock) -> {
			LockConfiguration config = jobLock.getConfig();
			Instant lockAtMostUntil = config.getLockAtMostUntil().plusSeconds(EXPIRY_BUFFER_SECONDS);
			if (lockAtMostUntil.isBefore(now)) {
				try {
					// Unlock and remove the expired lock
					jobLock.getLock().unlock();
					lockCollection.remove(lockName);
					logger.debug("Removed expired lock: {} ", lockName);
				} catch (Throwable e) {
					logger.warn("Error unlocking expired lock '{}': {}", lockName, e.getMessage());
				}
			}
		});
	}

	private LockProvider createInMemoryLockProvider() throws Exception {
		return new InMemoryLockProvider();
	}
	
	// primary s3 
	private static final String S3_ENDPOINT_URL = "FT_S3_Master_EndpointURL";
	private static final String S3_REGION = "FT_S3_Master_Region";
	private static final String S3_ACCESS_KEY_ID = "FT_S3_Master_AccessKeyID";
	private static final String S3_SECRET_ACCESS_KEY = "FT_S3_Master_SecretAccessKey";
	private static final String S3_BUCKET_NAME = "FT_S3_Master_BucketName";
	
	
	private LockProvider createS3CephLockProvider() throws Exception {
		Map<String, String> props = ModulePropertiesUtils.getContextPathFlatAsMap(getModuleProperties(), lockConfigReference);
		String endpoint = props.getOrDefault(S3_ENDPOINT_URL, "");
		MinimalS3ClientCeph s3Client = new MinimalS3ClientCeph(endpoint)
				.withAccessKey(props.getOrDefault(S3_ACCESS_KEY_ID, ""))
				.withBackoff(0, 0, 0)
				.withBucket(props.getOrDefault(S3_BUCKET_NAME, ""))
				.withRegion(props.getOrDefault(S3_REGION, "default"))
				.withSecretKey(props.getOrDefault(S3_SECRET_ACCESS_KEY, ""));
				//.withSessionToken("")
				//.withTimeouts(0, 0);
				//.withUserAgent("");
		return new S3LockProvider(s3Client);
	}

	private LockProvider createJDBCLockProvider() throws Exception {
		Map<String, String> props = ModulePropertiesUtils.getContextPathFlatAsMap(getModuleProperties(), lockConfigReference);

		String JNDIDatasource = props.getOrDefault("JNDIDatasource", "");
		DataSource ds = null;
		if (!JNDIDatasource.isEmpty()) {
			// Create the InitialContext
			InitialContext ctx = new InitialContext();
			try {
				ds = (DataSource) ctx.lookup(props.getOrDefault("JNDIDatasource", ""));
			} catch (NamingException e) {
				logger.error("Failed to lookup DataSource: {}", e.getMessage());
				throw e;
			}
		} else {
			String datasourceSharedResource = props.getOrDefault("DatasourceSharedResource", "");
			String[] datasourceParts = datasourceSharedResource.split(":");
			if (datasourceParts != null && datasourceParts.length == 3) {
				GlobalInstanceLocatorUtility gilu = new GlobalInstanceLocatorUtility();
				ds = gilu.getDataSourceSharedResource(datasourceParts[0], datasourceParts[1], datasourceParts[2]);
			}
		}
		if (ds==null) {
			throw new Exception("Unable to get DataSource for LockManager");
		}
		return new JdbcLockProvider(ds, props.getOrDefault("Tablename", "LockTable"));

	}

	protected LockProvider getLockProvider() throws Exception {
		if (lockProvider == null) {
			synchronized (this) {
				switch (lockProviderType.toLowerCase()) {
				case "s3ceph":
					lockProvider = createS3CephLockProvider();
					break;
				case "jdbc":
				case "jndi":
					lockProvider = createJDBCLockProvider();
					break;
				case "inmemory":
				default:
					lockProvider = createInMemoryLockProvider();
					break;
				}
			}
		}
		return lockProvider;
	}

	public Map<?, ?> getModuleProperties() {
		return this.moduleProperties;
	}

	public class JobLock {
		private String jobID;
		private SimpleLock lock;
		private LockConfiguration config;

		public JobLock(String jobID, LockConfiguration config, SimpleLock lock) {
			this.jobID = jobID;
			this.lock = lock;
			this.config = config;
		}

		public String getJobID() {
			return jobID;
		}

		public SimpleLock getLock() {
			return lock;
		}

		public LockConfiguration getConfig() {
			return config;
		}
	}

	private boolean _startLock(String jobID, String lockName, Duration lockAtMostFor, Duration lockAtLeastFor) throws Exception {
		boolean lockResult = false;
		LockConfiguration config = new LockConfiguration(Instant.now(), lockName, lockAtMostFor, lockAtLeastFor);
		Optional<SimpleLock> lock =  getLockProvider().lock(config);
		if (!lock.isPresent()) {
			logger.debug("Not executing '{}' for jobID '{}'. It's externally locked.", lockName, jobID);
			lockResult = false;
		} else {
			lockCollection.putIfAbsent(lockName, new JobLock(jobID, config, lock.get()));
			logger.debug("Locked '{}' for jobID '{}'. Lock will be held at most until {}", lockName, jobID, config.getLockAtMostUntil());
			lockResult = true;
		}
		return lockResult;
	}

	protected boolean startLock(String jobID, String lockName, Duration lockAtMostFor, Duration lockAtLeastFor) throws Exception {
		JobLock jlock = lockCollection.get(lockName);
		if (jlock == null) {
			return _startLock(jobID, lockName, lockAtMostFor, lockAtLeastFor);
		}
		if (jlock.getJobID().equals(jobID)) {
			logger.debug("Lock '{}' already taken by current job with ID '{}'", lockName, jobID);
			return true;
		} else {
			if (!_startLock(jobID, lockName, lockAtMostFor, lockAtLeastFor)) {
				logger.debug("Lock '{}' cannot be taken by job with ID '{}' already locked by another job with ID '{}'", lockName, jobID, jlock.getJobID());
				return false;
			} else {
				return true;
			}
		}
	}
	
	public boolean startLock(String jobID, String lockName, String lockAtMostFor, String lockAtLeastFor) throws Exception {
		Duration lockAtMostDuration = Duration.parse(lockAtMostFor);
		Duration lockAtLeastDuration = Duration.ZERO;
		if (lockAtLeastFor!=null && !lockAtLeastFor.isEmpty()) {
		   lockAtLeastDuration = Duration.parse(lockAtLeastFor);
		}
		return startLock(jobID, lockName, lockAtMostDuration, lockAtLeastDuration);
	}
	

	protected boolean extendLock(String jobID, String lockName, Duration lockAtMostFor, Duration lockAtLeastFor) {
		JobLock jlock = lockCollection.get(lockName);
		if (jlock == null) {
			logger.warn("There is no active lock for lock with name '{}'", lockName);
			return false;
		}
		if (!jlock.getJobID().equals(jobID)) {
			logger.warn("Lock with name '{}' is locked by another job '{}' and cannot be ended by current job '{}'", lockName, jlock.getJobID(), jobID);
			return false;
		}

		Optional<SimpleLock> lock = jlock.getLock().extend(lockAtMostFor, lockAtLeastFor);
		if (lock.isPresent()) {
			jlock.lock = lock.get();
			lockCollection.put(lockName, jlock);
			return true;
		} else {
			return false;
		}
	}
	
	public boolean extendLock(String jobID, String lockName, String lockAtMostFor, String lockAtLeastFor) {
		Duration lockAtMostDuration = Duration.parse(lockAtMostFor);
		Duration lockAtLeastDuration = Duration.ZERO;
		if (lockAtLeastFor!=null && !lockAtLeastFor.isEmpty()) {
		   lockAtLeastDuration = Duration.parse(lockAtLeastFor);
		}
		return extendLock(jobID, lockName, lockAtMostDuration, lockAtLeastDuration);
	}	

	public boolean endLock(String jobID, String lockName) throws Exception {
		JobLock jlock = lockCollection.get(lockName);
		if (jlock == null) {
			logger.warn("There is no active lock for lock with name '{}'", lockName);
			return false;
		}
		if (!jlock.getJobID().equals(jobID)) {
			logger.warn("Lock with name '{}' is locked by another job '{}' and cannot be ended by current job '{}'", lockName, jlock.getJobID(), jobID);
			return false;
		}
		lockCollection.remove(lockName);
		jlock.getLock().unlock();
		if (logger.isDebugEnabled()) {
			Instant lockAtLeastUntil = jlock.getConfig().getLockAtLeastUntil();
			Instant now = ClockProvider.now();
			if (lockAtLeastUntil.isAfter(now)) {
				logger.debug("Task finished, lock '{}' will be released at {}", lockName, lockAtLeastUntil);
			} else {
				logger.debug("Task finished, lock '{}' released", lockName);
			}
		}
		return true;
	}

	public void cleanup() {
		lockCollection.forEach((key, jlock) -> {
		    try {
		        jlock.getLock().unlock();
		    } catch (Exception iae) {
		        logger.warn("Error in unlock for '{}' : {} ", jlock.getConfig().getName(), iae.getMessage());
		    }
		});
		lockCollection.clear();
	}
	
	public boolean clearProcess(final String jobID) {
		boolean result = false;
		lockCollection.forEach((key, jlock) -> {
			try {
				if (jlock.getJobID().equals(jobID)) {
					endLock(jobID, key);
				}
			} catch (Exception iae) {
				logger.warn("Error in clearProcess, unlock for '{}' in job with ID {} : {} ", jlock.getConfig().getName(), jobID, iae.getMessage());
			}
		});
		return result;
	}

}
