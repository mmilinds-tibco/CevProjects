package com.ceva.eai.bwce.generic.cfw.faulttolerance;

import java.io.IOException;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceReference;
import org.osgi.service.component.ComponentContext;
import org.osgi.util.tracker.ServiceTracker;
import org.osgi.util.tracker.ServiceTrackerCustomizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.HealthCheckServer;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.LeaderState;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.LockData;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph.GetResult;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph.PutRequest;
import com.ceva.eai.bwce.generic.cfw.faulttolerance.utils.MinimalS3ClientCeph.S3HttpException;
import com.tibco.bw.thor.frwk.api.ApplicationProperties;
import com.tibco.bw.thor.frwk.api.Property;
import com.tibco.bw.thor.management.model.node.Component;
import com.tibco.bw.thor.runtime.api.BWApplication;

public class LeaderElectorImpl implements LeaderElector {

	private static final Logger logger = LoggerFactory.getLogger(LeaderElectorImpl.class);
	private static final String FT_ENABLED = "FT_Enabled";
	private static final String FT_USE_ACTIVATION = "FT_UseActivation";
	private static final String POLL_INTERVAL_SEC = "FT_PollIntervalSec";
	private static final String LOCK_EXPIRY_SEC = "FT_LockExpirySec";
	private static final String HEALTHCHECKPORT = "FT_HealthCheckPort";
	// primary s3 
	private static final String S3_ENDPOINT_URL = "FT_S3_Master_EndpointURL";
	private static final String S3_REGION = "FT_S3_Master_Region";
	private static final String S3_ACCESS_KEY_ID = "FT_S3_Master_AccessKeyID";
	private static final String S3_SECRET_ACCESS_KEY = "FT_S3_Master_SecretAccessKey";
	private static final String S3_BUCKET_NAME = "FT_S3_Master_BucketName";
	// failover s3
	private static final String S3_FAILOVER_ENDPOINT_URL = "FT_S3_Failover_EndpointURL";
	private static final String S3_FAILOVER_REGION = "FT_S3_Failover_Region";
	private static final String S3_FAILOVER_ACCESS_KEY_ID = "FT_S3_Failover_AccessKeyID";
	private static final String S3_FAILOVER_SECRET_ACCESS_KEY = "FT_S3_Failover_SecretAccessKey";
	private static final String S3_FAILOVER_BUCKET_NAME = "FT_S3_Failover_BucketName";


	private static final String STARTERNAMES = "FT_StarterNames";

	private static final String MODULE_NAME = "CommonFramework";
	private static final String MODULE_PROP_PREFIX ="/CommonCore/FaultTolerance/";

	private enum EndpointType {MASTER, FAILOVER}
	private volatile EndpointType currentEndpoint = EndpointType.MASTER;

	private BundleContext bundleContext;
	private volatile BWApplication bwApplication;
	private volatile ApplicationProperties appProperties;
	private final Set<String> managed = new HashSet<>();

	// State
	private final AtomicBoolean running = new AtomicBoolean(false);
	private final LeaderState leaderState = new LeaderState();

	// Scheduling & trackers
	private ScheduledExecutorService scheduler;
	private ServiceTracker<BWApplication, BWApplication> bwAppTracker;
	private ServiceTracker<ApplicationProperties, ApplicationProperties> appPropTracker;

	// Configuration
	private static Duration pollIntervalDuration;
	private static Duration lockExpiryDuration;
	private HealthCheckServer healthCheckServer;
	private int healthCheckPort = 9096;
	private boolean enabled = false;
	private boolean useActivation = false;

	// Reused S3 client (single instance)
	private MinimalS3ClientCeph s3Client;

	// --- Activation & Deactivation ---
	void activate(ComponentContext context) {
		this.bundleContext = context.getBundleContext();
		logger.info("Starting LeaderElector component activation.");
		try {
			// Initialize and open trackers for both essential services
			appPropTracker = createApplicationPropertiesTracker();
			appPropTracker.open();
			bwAppTracker = createBWApplicationTracker();
			bwAppTracker.open();
		} catch (Throwable e) {
			logger.error("Failed to activate LeaderElector component: {}", e.toString(), e);
		}
	}

	void deactivate(ComponentContext context) {
		// Close all trackers
		if (bwAppTracker != null) {
			bwAppTracker.close();
			logger.info("Deactivated BWApplication service tracker.");
		}
		if (appPropTracker != null) {
			appPropTracker.close();
			logger.info("Deactivated ApplicationProperties service tracker.");
		}		
		logger.info("LeaderElector deactivated.");
	}

	private void initManagedStarters() {
		healthCheckPort = Integer.parseInt(getProperty(HEALTHCHECKPORT, "9096"));
		pollIntervalDuration = Duration.ofSeconds(Integer.parseInt(getProperty(POLL_INTERVAL_SEC, "10")));
		lockExpiryDuration = Duration.ofSeconds(Integer.parseInt(getProperty(LOCK_EXPIRY_SEC, "45")));
		enabled = Boolean.parseBoolean(getProperty(FT_ENABLED, "false"));
		useActivation = Boolean.parseBoolean(getProperty(FT_USE_ACTIVATION, "false"));
		String rawList = getProperty(STARTERNAMES, "").trim();
		if (!rawList.isEmpty()) {
			for (String name : rawList.split(",")) {
				managed.add(name.trim());
				logger.info("Starter with name:{} marked as faultTolerant", name);
			}
		}		
	}

	private void stopManagedStarters() {
		Collection<Component> starters = bwApplication.getComponents();
		if (starters == null || starters.isEmpty() ) {
			return;
		}
		for (Component starter : starters) {
			if (running.get()) {
				logger.warn("Leader election process was already started.");
				break;
			}
			if (starter == null || starter.getProcess() == null) {
				logger.warn("stopManagedStarters component is not assigned");
				continue;
			}
			String starterName = starter.getName();
			String processName = starter.getProcess().getName();
			logger.debug("Checking starter {} {}", starterName, processName);			
			if (isFaultTolerant(starter)) {
				try {
					bwApplication.stopComponent(starterName);
					logger.info("Stopped starter pending leader election {} {}", starterName, processName);
				} catch (Exception e) {
					logger.warn("Failed to stop starter pending leader election {} {}: {}", starterName, processName, e.getMessage(), e);
				}				
			}
		}		
	}

	private ServiceTracker<BWApplication, BWApplication> createBWApplicationTracker() {
		return new ServiceTracker<>(bundleContext, BWApplication.class, new ServiceTrackerCustomizer<BWApplication, BWApplication>() {
			@Override
			public BWApplication addingService(ServiceReference<BWApplication> reference) {
				BWApplication service = bundleContext.getService(reference);
				bwApplication = service;
				logger.info("BWApplication service registered.");
				checkDependencies();
				return service;
			}

			@Override
			public void removedService(ServiceReference<BWApplication> reference, BWApplication service) {
				bundleContext.ungetService(reference);
				bwApplication = null;
				logger.warn("BWApplication service unregistered. Stopping main logic.");
				stopExecution();
			}

			@Override
			public void modifiedService(ServiceReference<BWApplication> reference, BWApplication service) {
				logger.warn("BWApplication service updated.");
			}
		});
	}

	private ServiceTracker<ApplicationProperties, ApplicationProperties> createApplicationPropertiesTracker() {
		return new ServiceTracker<>(bundleContext, ApplicationProperties.class, new ServiceTrackerCustomizer<ApplicationProperties, ApplicationProperties>() {
			@Override
			public ApplicationProperties addingService(ServiceReference<ApplicationProperties> reference) {
				ApplicationProperties service = bundleContext.getService(reference);
				appProperties = service;
				logger.info("ApplicationProperties service registered.");
				/* if (logger.isDebugEnabled()) {
					logger.debug("Common");
					appProperties.getCommonProperties().entrySet().forEach(p -> {
						logger.info("  {} = {}", p.getKey(), p.getValue().getValue());
					});
					appProperties.getModuleNames().forEach(module -> {
						logger.debug("Module:{}", module);
						appProperties.getProperties(module).entrySet().forEach(p -> {
							logger.debug("  {} = {}", p.getKey(), p.getValue().getValue());
						});					
					});
				}*/
				checkDependencies();
				return service;
			}

			@Override
			public void removedService(ServiceReference<ApplicationProperties> reference, ApplicationProperties service) {
				bundleContext.ungetService(reference);
				appProperties = null;
				logger.warn("ApplicationProperties service unregistered.");
			}

			@Override
			public void modifiedService(ServiceReference<ApplicationProperties> reference, ApplicationProperties service) {
				logger.warn("ApplicationProperties service updated.");
			}
		});
	}

	private synchronized void checkDependencies() {
		if (bwApplication != null && appProperties!=null) {
			logger.info("All essential services are available. Executing main logic.");
			try {
				startExecution(bwApplication);
			} catch (Exception e) {
				logger.warn("Issue happened on component starter evaluation: {}", e.getMessage(), e);
			}
		}
	}

	// --- Async Execution ---
	public synchronized void startExecution(BWApplication bwApplication) throws InterruptedException {
		if (running.get()) {
			return;
		}
		initManagedStarters();
		if (!enabled) {
			logger.warn("LeaderElector stopping since service is not enabled.");
			return;			
		}
		
		if (!this.useActivation && this.managed.isEmpty()) {
			logger.warn("LeaderElector stopping since no services are marked to be managed and use activition is disabled.");
			return;
		}
		
		this.s3Client = buildS3ClientForCurrentEndpoint();
		if (this.s3Client == null) {
			logger.warn("LeaderElector stopping since no S3 client could be initialized.");
			return;
		}
		stopManagedStarters();

		scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
			Thread t = new Thread(r, "LeaderElectorScheduler");
			t.setDaemon(true);
			return t;
		});

		running.set(true);


		healthCheckServer = new HealthCheckServer(leaderState).withPortNumber(healthCheckPort);
		try {
			healthCheckServer.start();
		} catch (IOException ioe) {
			running.set(false);
			scheduler.shutdownNow();
			throw new InterruptedException("Unable to start healthCheckServer: " + ioe.getMessage());
		}

		scheduler.scheduleWithFixedDelay(() -> {
			try {
				manageStarters();
			} catch (Throwable t) {
				logger.error("Unexpected error in manageStarters loop: {}", t.toString(), t);
			}
		}, 0, pollIntervalDuration.toMillis(), TimeUnit.MILLISECONDS);

		logger.info("LeaderElector scheduled with poll interval {}s", pollIntervalDuration.getSeconds());

		scheduler.scheduleWithFixedDelay(() -> {
			if (currentEndpoint == EndpointType.FAILOVER) {
				try {
					MinimalS3ClientCeph masterClient = buildS3Client(S3_ENDPOINT_URL, S3_REGION, S3_ACCESS_KEY_ID, S3_SECRET_ACCESS_KEY, S3_BUCKET_NAME);
					if (masterClient != null && masterClient.checkBucketExists()) { // Example of a simple check
						logger.info("Master S3 endpoint is available again. Switching back.");
						switchEndpoint();
					}
				} catch (Exception e) {
					logger.debug("Master S3 endpoint check failed: {}", e.getMessage());
				}
			} else if (s3Client!=null) {
				try {
				   if (s3Client.checkBucketExists()) {
						logger.info("S3 endpoint check succeeded");										   
				   } else {
						logger.warn("S3 endpoint check failed on bucket check");										   					   
				   }
				} catch (Exception e) {
					logger.debug("S3 endpoint check failed: {}", e.getMessage());					
				}
			}
		}, 60, 60, TimeUnit.SECONDS);		
	}

	private synchronized void switchEndpoint() {
		if (currentEndpoint == EndpointType.MASTER) {
			currentEndpoint = EndpointType.FAILOVER;
		} else {
			currentEndpoint = EndpointType.MASTER;
		}
		this.s3Client = buildS3ClientForCurrentEndpoint();
		logger.info("Switched to {} S3 endpoint.", currentEndpoint);
	}	

	public synchronized void stopExecution() {
		running.set(false);

		if (scheduler != null) {
			scheduler.shutdownNow();
			try {
				scheduler.awaitTermination(5, TimeUnit.SECONDS);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
			scheduler = null;
		}

		if (healthCheckServer != null) {
			healthCheckServer.stop();
			healthCheckServer = null;
		}

		logger.info("LeaderElector shutdown complete.");
	}

	// --- Starter Handling ---
	private boolean isFaultTolerant(Component starter) {
		String starterName = starter.getName();
		String processName = "";
						
		boolean singleNode = "SingleNode".equalsIgnoreCase(starter.getComponentStatus().getActivation().toString());

		boolean isFT = managed.contains(starterName) || starter.hasTag("FaultTolerant") || singleNode;
		if (!isFT && starter.getProcess() != null) {
			processName = starter.getProcess().getName();
			isFT = managed.contains(processName) || starter.getProcess().hasTag("FaultTolerant");
		}

		logger.debug("Starter {}, Process {}, isFaultTolerant={}", starterName, processName, isFT);
		return isFT;
	}

	private void manageStarters() {
		if (!running.get() || Thread.currentThread().isInterrupted()) {
			logger.warn("manageStarters interrupted or stopped");
			return;
		}
		try {

			String podName = InetAddress.getLocalHost().getHostName();
			Collection<Component> starters = bwApplication.getComponents();
			boolean noneRunning = true;
			for (Component starter : starters) {
				if (!running.get()) {
					logger.warn("manageStarters component loop interrupted or stopped");
					break;
				}

				if (starter == null || starter.getProcess() == null) {
					logger.warn("manageStarters component is not assigned");
					continue;
				}

				String starterName = starter.getName();
				String processName = starter.getProcess().getName();
				logger.debug("Checking starter {} {}", starterName, processName);

				if (!isFaultTolerant(starter)) {
					logger.debug("Starter {} {} is not marked faultTolerant", starterName, processName);
					continue;
				}

				String appName = bwApplication.getName();
				String appVersion = "1.0";// bwApplication.
				String objectKey = appName + "-" + appVersion + "-" + starterName + "-lock.json";

				boolean leaderNow = tryToAcquireLock(podName, objectKey);
				boolean isRunning = starter.getComponentStatus() != null && starter.getComponentStatus().getStarterState() != null && "Started".equalsIgnoreCase(starter.getComponentStatus().getStarterState().name());
				if (isRunning) {
					noneRunning = false;
				}

				if (leaderNow && !isRunning) {
					try {
						bwApplication.startComponent(starterName);
						leaderState.setLeaderFor(starterName, true);
						logger.info("{}: Acquired leadership for starter {} {}", podName, starterName, processName);
					} catch (Exception e) {
						logger.warn("{}: Failed to start starterComponent {} {} : {}", podName, starterName, processName, e.getMessage(), e);
					}
				} else if (!leaderNow && isRunning) {
					try {
						bwApplication.stopComponent(starterName);
						leaderState.setLeaderFor(starterName, false);
						logger.info("{}: Lost leadership for starter {} {} ", podName, starterName, processName);
					} catch (Exception e) {
						logger.warn("{} : Failed to stop starterComponent {} {} : {}", podName, starterName, processName, e.getMessage(), e);
					}
				}
			}
			if (noneRunning) {
				leaderState.updateState("Stopped");
			} else {
				leaderState.updateState("Running");
			}

		} catch (Throwable e) {
			logger.error("Error in leader elector loop: {}", e.getMessage(), e);
		}
	}

	// --- Utilities ---
	private String getProperty(String name, String defaultValue) {
		String result = null;
		if (appProperties != null) {
			try {
				Property prop = appProperties.getProperty(MODULE_NAME, MODULE_PROP_PREFIX + name);
				if (prop != null && prop.getValue() != null) {
					result = prop.getValue().toString();
				}
			} catch (Exception e) {
				logger.warn("Unable to get app property {}: {}", name, e.getMessage());
			}
		}
		if (isEmpty(result)) {
			result = System.getProperty(name);
		}
		if (isEmpty(result)) {
			result = System.getenv(name);
		}
		if (isEmpty(result)) {
			result = defaultValue;
		}
		return result;
	}

	private String getProperty(String name) {
		return getProperty(name, null);
	}

	static private boolean isEmpty(final String s) {
		return s == null || s.length() == 0;
	}

	private MinimalS3ClientCeph buildS3Client(String endpointProp, String regionProp, String accessProp, String secretProp, String bucketProp) {
		String endpoint = getProperty(endpointProp);
		String region = getProperty(regionProp);
		String access = getProperty(accessProp);
		String secret = getProperty(secretProp);
		String bucket = getProperty(bucketProp);

		if (isEmpty(endpoint) || isEmpty(access) || isEmpty(secret) || isEmpty(bucket)) {
			logger.warn("S3 environment variables not fully configured for {}. Leader election via S3 will be disabled.", endpointProp);
			return null;
		}

		try {
			MinimalS3ClientCeph client = new MinimalS3ClientCeph(endpoint)
					.withRegion(region == null ? "default" : region)
					.withAccessKey(access)
					.withSecretKey(secret)
					.withBucket(bucket);
			client.withTimeouts(5000, 20000);
			client.withBackoff(5, 200L, 5000L);
			return client;
		} catch (Exception e) {
			logger.error("Failed to create S3 client for {}: {}", endpointProp, e.toString(), e);
			return null;
		}
	}	

	private MinimalS3ClientCeph buildS3ClientForCurrentEndpoint() {
		if (currentEndpoint == EndpointType.MASTER) {
			return buildS3Client(S3_ENDPOINT_URL, S3_REGION, S3_ACCESS_KEY_ID, S3_SECRET_ACCESS_KEY, S3_BUCKET_NAME);
		} else {
			return buildS3Client(S3_FAILOVER_ENDPOINT_URL, S3_FAILOVER_REGION, S3_FAILOVER_ACCESS_KEY_ID, S3_FAILOVER_SECRET_ACCESS_KEY, S3_FAILOVER_BUCKET_NAME);
		}
	}	

	private boolean tryToAcquireLock(String instanceId, String objectKey) {
		if (s3Client == null) {
			logger.warn("S3 client not configured. Cannot acquire locks for {} on {}.", instanceId, objectKey);
			return false;
		}
		Instant now = Instant.now();
		try {
			try {			
				return executeLockAcquisitionLogic(now, instanceId, objectKey);
			} catch (IOException e) {
				logger.warn("{} : S3 endpoint failed with a network error. Attempting failover. {}", instanceId, e.getMessage());
				return attemptFailoverAndAcquireLock(now, instanceId, objectKey);			
			} catch (S3HttpException e) {
				switch (e.getStatusCode()) {
				case 404:
					LockData newLock = new LockData(instanceId, now);
					PutRequest putrq = MinimalS3ClientCeph.createPutRequest(objectKey).withData(newLock.toJson().getBytes(StandardCharsets.UTF_8)).withIfNoneMatch("*");
					s3Client.putObject(putrq);
					logger.info("{} : Initial Lock created ", instanceId);
					return true;
				case 412:
					logger.warn("{} : Failed to acquire lock due to ETag mismatch. Another instance won.", instanceId);
					return false;
				default:
					logger.error("{} : Error reading or updating lock: {} {}. Attempting failover", instanceId, e.getStatusCode(), e.getMessage(), e);
					return attemptFailoverAndAcquireLock(now,instanceId, objectKey);				
				}
			}
		} catch (Exception e) {
			logger.warn("Unexpected error to acquire lock for {}: {}. Attempting failover", objectKey, e.getMessage(), e);
			return attemptFailoverAndAcquireLock(now, instanceId, objectKey);
		}
	}
	
	private boolean attemptFailoverAndAcquireLock(Instant now, String instanceId, String objectKey) {
	    // Switch the endpoint
	    switchEndpoint();
	    if (s3Client == null) {
	        logger.error("Failed to initialize failover S3 client. Lock acquisition failed.");
	        return false;
	    }
	    // Retry the operation with the new client
	    try {
	        return executeLockAcquisitionLogic(now, instanceId, objectKey);
	    } catch (Exception e) {
	        logger.error("Failover lock acquisition also failed. {}", e.getMessage());
	        return false;
	    }
	}	

	private boolean executeLockAcquisitionLogic(Instant now, String instanceId, String objectKey) throws Exception {
		try {
			GetResult getResult = s3Client.getObject(objectKey);
			String content = getResult.getPayload();
			String etag = getResult.getETag();

			LockData lock = LockData.fromJson(content);

			if (lock.instanceID.equals(instanceId)) {
				// Refresh the lock
				LockData refreshedLock = new LockData(instanceId, now);
				PutRequest putrq = MinimalS3ClientCeph.createPutRequest(objectKey).withData(refreshedLock.toJson().getBytes(StandardCharsets.UTF_8));
				try {
					s3Client.putObject(putrq);
					logger.info("{} : Lock (ETag:{}) refreshed (already leader).", instanceId, etag);
				} catch (Exception e) {
					logger.info("{} : Failed to refresh lock (ETag:{}):{}", instanceId, etag, e.getMessage());
				}
				return true;
			}

			if (Duration.between(lock.timestamp, now).compareTo(lockExpiryDuration) > 0) {
				// Lock expired
				logger.info("{}: Lock expired for {}. Attempting to acquire using ETag: {}", instanceId, objectKey, etag);
				LockData newLock = new LockData(instanceId, now);
				PutRequest putrq = MinimalS3ClientCeph.createPutRequest(objectKey).withData(newLock.toJson().getBytes(StandardCharsets.UTF_8)).withIfMatch(etag);
				s3Client.putObject(putrq);
				logger.info("{} : Lock refreshed via conditional PUT ETag: {}.", instanceId, etag);
				return true;
			}
			return false;

		} catch (S3HttpException e) {
			throw e;
		}
	}
}
