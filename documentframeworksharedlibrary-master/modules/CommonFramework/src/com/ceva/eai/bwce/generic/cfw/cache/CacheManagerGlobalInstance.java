package com.ceva.eai.bwce.generic.cfw.cache;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.config.ConfigResourcesGlobalInstance;
import com.ceva.eai.bwce.generic.cfw.context.ContextManagerGlobalInstance;
import com.ceva.eai.bwce.generic.cfw.context.GlobalInstanceLocatorUtility;
import com.ceva.eai.bwce.generic.cfw.context.ModulePropertiesUtils;
import com.ceva.eai.bwce.generic.cfw.resources.Resource;
import com.ceva.eai.bwce.generic.cfw.utils.serialize.ObjectToStringBuilder;
import com.ceva.eai.bwce.generic.cfw.utils.template.TemplateUtil;
import com.ceva.eai.bwce.generic.cfw.utils.template.XMLTemplateUtil;
import com.tibco.bw.palette.shared.java.ModuleProperties;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
import net.sf.ehcache.config.CacheConfiguration;
import net.sf.ehcache.config.DiskStoreConfiguration;
import net.sf.ehcache.store.MemoryStoreEvictionPolicy;

public class CacheManagerGlobalInstance implements Serializable {
	private static final long serialVersionUID = 5760808094501074636L;
	private Logger LOGGER = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + CacheManagerGlobalInstance.class.getSimpleName() + "]";
	public final String PROP_DEFAULT_MAX_IN_MEMORY = "defaultMaxElementsInMemory";
	public final String PROP_DEFAULT_EVICTION_POLICY = "defaultMemoryStoreEvictionPolicy";
	public final String PROP_DEFAULT_IS_ETERNAL = "defaultIsEternal";
	public final String PROP_DEFAULT_TTL_SECS = "defaultTimeToLiveSeconds";
	public final String PROP_DEFAULT_TTI_SECS = "defaultTimeToIdleSeconds";
	public final String PROP_DEFAULT_DISK_OVERFLOW = "defaultDiskOverflow";
	public final String PROP_DEFAULT_DISK_IS_PERSISTENT = "defaultDiskPersistent";
	public final String PROP_DEFAULT_DISK_EXP_INT_SECS = "defaultDiskExpiryThreadIntervalSeconds";
	public final String PROP_DEFAULT_DISK_STORE_PATH = "defaultDiskStorePath";
	private static final SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS");
	private CacheManager cacheManager;
	private String cacheManagerConfig;
	private boolean cacheManagerConfigEmbedded;
	private String contextManagerGlobalInstanceRef;
	private String configResourcesGlobalInstanceRef;
	private ConfigResourcesGlobalInstance configResources;
	private ContextManagerGlobalInstance contextManager;
	private String defaultCacheName = "DefaultCache";
	private boolean initialized = false;
	private String appName;
	private String appVersion;	

	@ModuleProperties
	public <K, V> void loadProperties(Map<K, V> moduleProperties) {
		LOGGER.debug(NAME + " setting module properties " + moduleProperties);
		appName = ModulePropertiesUtils.retrieveEnvStringWithDefault(moduleProperties, "BW.APPLICATION.NAME", "");
		appVersion = ModulePropertiesUtils.retrieveEnvStringWithDefault(moduleProperties, "BW.APPLICATION.VERSION", "");		
		try {
			initializeCacheManager();
		} catch (Exception e) {
			LOGGER.error(NAME + " Unable to initialize cache manager " + e, e);
		}
	}

	public CacheManagerGlobalInstance getInstance() throws Exception {
		initializeCacheManager();
		return this;
	}

	private boolean loadConfigResourceGlobalInstance() throws Exception {
		if (configResources != null) {
			return true;
		}
		LOGGER.info(NAME + " Trying to load configuration manager : " + configResourcesGlobalInstanceRef);
		String[] globalInstanceParts = configResourcesGlobalInstanceRef.split(":");
		String globalInstanceName = configResourcesGlobalInstanceRef;
		if (globalInstanceParts.length == 3) {
			globalInstanceName = globalInstanceParts[0];
			appName = globalInstanceParts[1];
			appVersion = globalInstanceParts[2];
		}
		GlobalInstanceLocatorUtility giu = new GlobalInstanceLocatorUtility();
		Object globalInstance = giu.getJavaGlobalInstanceObject(globalInstanceName, appName, appVersion);
		if (globalInstance instanceof ConfigResourcesGlobalInstance) {
			configResources = (ConfigResourcesGlobalInstance) globalInstance;
			LOGGER.info(NAME + " Loaded configuration manager : " + configResourcesGlobalInstanceRef);
			return true;
		} else {
			LOGGER.info(NAME + " Configuration Manager: " + configResourcesGlobalInstanceRef + " could not be located.");
			return false;
		}

	}

	private boolean loadContextManagerGlobalInstance() throws Exception {
		if (contextManager != null) {
			return true;
		}
		LOGGER.info(NAME + " Trying to load context manager : " + contextManagerGlobalInstanceRef);
		String[] globalInstanceParts = contextManagerGlobalInstanceRef.split(":");
		String globalInstanceName = contextManagerGlobalInstanceRef;
		if (globalInstanceParts.length == 3) {
			globalInstanceName = globalInstanceParts[0];
			appName = globalInstanceParts[1];
			appVersion = globalInstanceParts[2];
		}
		GlobalInstanceLocatorUtility giu = new GlobalInstanceLocatorUtility();
		Object globalInstance = giu.getJavaGlobalInstanceObject(globalInstanceName, appName, appVersion);
		if (globalInstance instanceof ContextManagerGlobalInstance) {
			contextManager = (ContextManagerGlobalInstance) globalInstance;
			LOGGER.info(NAME + " Loaded context manager : " + contextManagerGlobalInstanceRef);
			return true;
		} else {
			LOGGER.info(NAME + " Context Manager: " + contextManagerGlobalInstanceRef + " could not be located.");
			return false;
		}
	}

	public CacheManagerGlobalInstance(String cacheManagerConfig, String defaultCacheName, String configResourcesGlobalInstanceRef, String contextManagerGlobalInstanceRef) throws Exception {
		System.setProperty("net.sf.ehcache.skipUpdateCheck", "true");
		LOGGER.info(NAME + String.format(" Initializing cache manager: managerConfig:%s, defaultCacheName:%s, configManagerJGI:%s, contextManagerJGI:%s", cacheManagerConfig, defaultCacheName, configResourcesGlobalInstanceRef, contextManagerGlobalInstanceRef));
		this.cacheManagerConfig = cacheManagerConfig;
		if (defaultCacheName != null && defaultCacheName.length() > 0) {
			this.defaultCacheName = defaultCacheName;
		}
		this.configResourcesGlobalInstanceRef = configResourcesGlobalInstanceRef;
		this.contextManagerGlobalInstanceRef = contextManagerGlobalInstanceRef;
		initializeCacheManager();
	}

	synchronized private void initializeCacheManager() throws Exception {
		if (initialized) {
			return;
		}
		if (!loadConfigResourceGlobalInstance()) {
			return;
		}
		if (!loadContextManagerGlobalInstance()) {
			return;
		}
		if (cacheManagerConfig == null) {
			throw new Exception("No cache manager configuration was provided");
		}
		if (cacheManagerConfig.endsWith(".xml") && Files.exists(Paths.get(cacheManagerConfig))) {
			LOGGER.info(NAME + String.format(" Loading cache manager properties from xml resource:%s", cacheManagerConfig));
			byte[] config;
			try {
				try (FileInputStream fis = new FileInputStream(cacheManagerConfig); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
					XMLTemplateUtil.getInstance().replaceTemplateSubstVars(fis, baos);
					config = baos.toByteArray();
				}
				try (ByteArrayInputStream bais = new ByteArrayInputStream(config)) {
					this.cacheManager = CacheManager.create(bais);
				}
				cacheManagerConfigEmbedded = false;
			} catch (IOException e) {
				throw new RuntimeException("Unable to load cache configuration " + e, e);
			}
		} else {
			try {
				this.createCacheManager(cacheManagerConfig);
				cacheManagerConfigEmbedded = true;
			} catch (IOException ioe) {
				LOGGER.error(NAME + " Unable to create cachemanager " + ioe, ioe);
				throw new RuntimeException("Unable to create cachemanager " + ioe, ioe);
			}
		}
		LOGGER.info(NAME + " Cachemanager was created from config:" + cacheManagerConfig + " default cache name is:" + defaultCacheName);
		initialized = true;

	}

	private CacheConfig getCacheConfig(final Map<String, String> props) {
		final int MAX_IN_MEMORY = Integer.parseInt(props.getOrDefault(PROP_DEFAULT_MAX_IN_MEMORY, "10000"));
		final String EVICTION_POLICY = props.getOrDefault(PROP_DEFAULT_EVICTION_POLICY, "LFU");
		final boolean IS_ETERNAL = Boolean.parseBoolean(props.getOrDefault(PROP_DEFAULT_IS_ETERNAL, "false"));
		final int TTL_SECS = Integer.parseInt(props.getOrDefault(PROP_DEFAULT_TTL_SECS, "300"));
		final int TTI_SECS = Integer.parseInt(props.getOrDefault(PROP_DEFAULT_TTI_SECS, "600"));
		final boolean DISK_OVERFLOW = Boolean.parseBoolean(props.getOrDefault(PROP_DEFAULT_DISK_OVERFLOW, "true"));
		final boolean DISK_IS_PERSISTENT = Boolean.parseBoolean(props.getOrDefault(PROP_DEFAULT_DISK_IS_PERSISTENT, "true"));
		final int DISK_EXP_INT_SECS = Integer.parseInt(props.getOrDefault(PROP_DEFAULT_DISK_EXP_INT_SECS, "120"));
		CacheConfig config = new CacheConfig().setDiskExpiryThreadIntervalSeconds(DISK_EXP_INT_SECS).setDiskPersistent(DISK_IS_PERSISTENT).setEternal(IS_ETERNAL).setMaxElementsInMemory(MAX_IN_MEMORY).setMemoryStoreEvictionPolicy(EVICTION_POLICY).setOverflowToDisk(DISK_OVERFLOW).setTimeToIdleSeconds(TTI_SECS).setTimeToLiveSeconds(TTL_SECS);
		return config;
	}

	private CacheConfiguration getDefaultCacheConfig(final Map<String, String> props) {
		final int DEFAULT_MAX_IN_MEMORY = Integer.parseInt(props.getOrDefault(PROP_DEFAULT_MAX_IN_MEMORY, "10000"));
		final String DEFAULT_EVICTION_POLICY = props.getOrDefault(PROP_DEFAULT_EVICTION_POLICY, "LFU");
		final boolean DEFAULT_IS_ETERNAL = Boolean.parseBoolean(props.getOrDefault(PROP_DEFAULT_IS_ETERNAL, "false"));
		final int DEFAULT_TTL_SECS = Integer.parseInt(props.getOrDefault(PROP_DEFAULT_TTL_SECS, "300"));
		final int DEFAULT_TTI_SECS = Integer.parseInt(props.getOrDefault(PROP_DEFAULT_TTI_SECS, "600"));
		final boolean DEFAULT_DISK_OVERFLOW = Boolean.parseBoolean(props.getOrDefault(PROP_DEFAULT_DISK_OVERFLOW, "true"));
		final boolean DEFAULT_DISK_IS_PERSISTENT = Boolean.parseBoolean(props.getOrDefault(PROP_DEFAULT_DISK_IS_PERSISTENT, "true"));
		final int DEFAULT_DISK_EXP_INT_SECS = Integer.parseInt(props.getOrDefault(PROP_DEFAULT_DISK_EXP_INT_SECS, "120"));
		// final int DEFAULT_MAX_ON_DISK = -1;
		// final boolean DEFAULT_CLEAR_ON_FLUSH = false;
		// final int DEFAULT_SPOOLBUFFER_SIZE_MB= 10;
		CacheConfiguration dCacheConfig = new CacheConfiguration();
		dCacheConfig.setName(defaultCacheName);
		dCacheConfig.setMaxElementsInMemory(DEFAULT_MAX_IN_MEMORY);
		dCacheConfig.setMemoryStoreEvictionPolicy(DEFAULT_EVICTION_POLICY);
		dCacheConfig.setOverflowToDisk(DEFAULT_DISK_OVERFLOW);
		dCacheConfig.setEternal(DEFAULT_IS_ETERNAL);
		dCacheConfig.setTimeToLiveSeconds(DEFAULT_TTL_SECS);
		dCacheConfig.setTimeToIdleSeconds(DEFAULT_TTI_SECS);
		dCacheConfig.setDiskPersistent(DEFAULT_DISK_IS_PERSISTENT);
		dCacheConfig.setDiskExpiryThreadIntervalSeconds(DEFAULT_DISK_EXP_INT_SECS);
		// defaultCacheConfig.setClearOnFlush(DEFAULT_CLEAR_ON_FLUSH);
		// defaultCacheConfig.setMaxElementsOnDisk(DEFAULT_MAX_ON_DISK);
		// defaultCacheConfig.setDiskSpoolBufferSizeMB(DEFAULT_SPOOLBUFFER_SIZE_MB);
		return dCacheConfig;
	}

	synchronized final public void createCacheManager(final String cacheConfigReference) throws IOException {
		if (cacheManager == null) {
			LOGGER.info(NAME + " Trying to locate CacheConfig " + cacheConfigReference);
			Resource cacheResource = null;
			try {
				cacheResource = configResources.findResource(cacheConfigReference);
			} catch (Exception e) {
				LOGGER.debug(NAME + " Unable to locate cache config in resource manager " + e.getMessage());
			}
			Map<String, String> cachePropMap;
			if (cacheResource != null) {
				LOGGER.info(NAME + String.format(" Loading cache manager properties from resource:%s", cacheResource.getURL()));
				try (InputStream resourceStream = new ByteArrayInputStream(cacheResource.getContent("UTF-8").getBytes())) {
					Properties cacheProperties = new Properties();
					cacheProperties.load(resourceStream);
					cachePropMap = TemplateUtil.getInstance().changeMacros(cacheProperties);
				}
			} else {
				LOGGER.info(NAME + String.format(" Loading cache manager properties from globals:%s", cacheConfigReference));
				cachePropMap = contextManager.getContextPathFlatAsMap(cacheConfigReference);
				cachePropMap = TemplateUtil.getInstance().changeMacros(cachePropMap);
			}
			if (cachePropMap.isEmpty()) {
				LOGGER.warn(NAME + " Cache manager properties are empty. Taking hardcoded defaults");
			}
			net.sf.ehcache.config.Configuration conf = new net.sf.ehcache.config.Configuration();
			CacheConfiguration defaultCacheConfig = getDefaultCacheConfig(cachePropMap);
			LOGGER.info(NAME + String.format(" Default cache configuration : %s", ObjectToStringBuilder.buildString(defaultCacheConfig)));
			conf.addDefaultCache(defaultCacheConfig);
			conf.setDefaultCacheConfiguration(defaultCacheConfig);
			conf.setUpdateCheck(false);
			conf.setName(cacheConfigReference);
			String defaultDiskStorePath = cachePropMap.getOrDefault(PROP_DEFAULT_DISK_STORE_PATH, System.getProperty("java.io.tmpdir"));
			LOGGER.info(String.format(NAME + " Default cache disk store location : %s", defaultDiskStorePath));
			DiskStoreConfiguration diskStore = new DiskStoreConfiguration();
			diskStore.setPath(defaultDiskStorePath);
			conf.addDiskStore(diskStore);
			conf.setSource(cacheConfigReference);
			cacheManager = new CacheManager(conf);
			cacheManager.setName(cacheConfigReference);
			LOGGER.info(String.format(NAME + " Created cache manager: %s, props:%s : %s", cacheManager.getName(), cachePropMap.toString(), ObjectToStringBuilder.buildString(conf)));
		}
	}

	public String getCacheManagerConfig() {
		return cacheManagerConfig;
	}

	public String getDefaultCacheName() {
		return defaultCacheName;
	}

	public void shutdown() {
		if (cacheManager != null) {
			cacheManager.shutdown();
			LOGGER.info(NAME + " Shutdown cacheManager with config:" + cacheManagerConfig);
		}
	}

	public void clearNamedCache(final String name) {
		if (cacheManager != null && cacheManager.cacheExists(name)) {
			try {
				Cache cache = getCache(name);
				cache.removeAll();
				LOGGER.info(NAME + " Cleared caches with name:" + name);
			} catch (Exception e) {
				LOGGER.warn(NAME + " Warning during clear names cached " + name + " " + e);
			}
		}
	}

	public void clearAllCaches() {
		if (cacheManager != null) {
			cacheManager.clearAll();
			LOGGER.info(NAME + " Cleared all caches");
		}
	}

	private String removeLastDelimiter(final String value) {
		if (value == null) {
			return "";
		}
		String newVal = value;
		if (value.endsWith("/")) {
			newVal = value.substring(0, value.length() - 1);
		}
		return newVal;
	}

	private String getMainGVSectionName(final String path) {
		if (path == null) {
			return "";
		}
		String[] gvparts = removeLastDelimiter(path).split("/");
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < gvparts.length - 1; i++) {
			String gvpart = gvparts[i];
			sb.append(gvpart);
			if (i < gvparts.length - 2) {
				sb.append("/");
			}
		}
		return sb.toString();
	}

	synchronized private Cache getCache(final String cacheName) throws Exception {
		initializeCacheManager();
		String _cacheName = cacheName;
		if (cacheName == null || cacheName.length() == 0) {
			if (defaultCacheName != null && defaultCacheName.length() > 0) {
				_cacheName = defaultCacheName;
				LOGGER.debug(NAME + " Retrieved default cache " + defaultCacheName);
			} else {
				throw new Exception("No cacheName provide and no default available");
			}
		}

		Cache cache;
		if (cacheManager.cacheExists(_cacheName)) {
			cache = cacheManager.getCache(_cacheName);
			LOGGER.debug(NAME + " Retrieved cache " + _cacheName);
		} else {
			CacheConfig cconfig = null;
			if (this.cacheManagerConfigEmbedded) {
				Map<String, String> configMap = contextManager.getContextPathFlatAsMap(getMainGVSectionName(cacheManagerConfig) + '/' + _cacheName + '/');
				if (!configMap.isEmpty()) {
					cconfig = getCacheConfig(configMap);
					LOGGER.info(NAME + String.format(" Creating cache from properties from globals:%s", configMap));
				}
			}
			cache = addCache(_cacheName, cconfig);
		}

		return cache;
	}

	synchronized private Cache addCache(final String cacheName, final CacheConfig cacheConfig) throws Exception {
		Cache cache;
		if (cacheConfig == null) {
			try {
				cacheManager.addCache(cacheName);
				LOGGER.warn(NAME + " Cache " + cacheName + " was created from configuration default");
			} catch (net.sf.ehcache.ObjectExistsException oee) {
			}
			cache = cacheManager.getCache(cacheName);
			LOGGER.info(NAME + " Cache " + cacheName + " was created.");
		} else {
			String diskStorePath = cacheManager.getDiskStorePath();
			if (cacheConfig.getDiskStorePath() != null && cacheConfig.getDiskStorePath().length() > 0) {
				diskStorePath = cacheConfig.getDiskStorePath();
			}
			cache = new Cache(cacheName, cacheConfig.getMaxElementsInMemory(), MemoryStoreEvictionPolicy.fromString(cacheConfig.getMemoryStoreEvictionPolicy()), cacheConfig.isOverflowToDisk(), diskStorePath, cacheConfig.isEternal(), cacheConfig.getTimeToLiveSeconds(), cacheConfig.getTimeToIdleSeconds(), cacheConfig.isDiskPersistent(), cacheConfig.getDiskExpiryThreadIntervalSeconds(), null);
			if (cacheManager.cacheExists(cacheName)) {
				cacheManager.removeCache(cacheName);
				LOGGER.warn(NAME + String.format(" Removed duplicate cache with alias:%s", cacheName));
			}
			cacheManager.addCache(cache);
			LOGGER.info(NAME + String.format(" Cache with alias: %s added to cache manager, configuration:%s", cacheName, ObjectToStringBuilder.buildString(cacheConfig)));
		}
		return cache;
	}

	public void storeInCache(final String cacheName, final CacheElement cElement) throws Exception {
		Cache cache = getCache(cacheName);
		Element element = new Element(cElement.getKey(), cElement);
		if (cElement.getAdvancedProperties() != null) {
			element.setEternal(cElement.getAdvancedProperties().isEternal());
			if (cElement.getAdvancedProperties().getTimeToIdleSec() > 0) {
				element.setTimeToIdle(cElement.getAdvancedProperties().getTimeToIdleSec());
			}
			if (cElement.getAdvancedProperties().getTimeToLiveSec() > 0) {
				element.setTimeToLive(cElement.getAdvancedProperties().getTimeToLiveSec());
			}
		}
		cache.put(element);
	}

	private String epochToStr(long epoch) {
		return dateTimeFormat.format(new Date(epoch));
	}

	public CacheElement retrieveFromCache(final String cacheName, final String key) throws Exception {
		CacheElement cElement = null;
		Cache cache = getCache(cacheName);
		if (cache.isKeyInCache(key)) {
			Element element = cache.get(key);
			if (element != null) {
				Object value = element.getObjectValue();
				if (value != null && value instanceof CacheElement) {
					cElement = (CacheElement) value;
					cElement.getMeta().put("CacheCreationTime", epochToStr(element.getCreationTime()));
					cElement.getMeta().put("CacheExpirationTime", epochToStr(element.getExpirationTime()));
					cElement.getMeta().put("CacheLastAccessTime", epochToStr(element.getLastAccessTime()));
					cElement.getMeta().put("CacheLastUpdateTime", epochToStr(element.getLastUpdateTime()));
					cElement.getMeta().put("CacheHitcount", Long.toString(element.getHitCount()));
					cElement.getMeta().put("CacheTimeToIdle", Integer.toString(element.getTimeToIdle()));
					cElement.getMeta().put("CacheTimeToLive", Integer.toString(element.getTimeToLive()));
				}
			}
		}
		return cElement;
	}

	public <K> K retrieveObjectFromCache(final String cacheName, final String key, final Class<K> clazz) throws Exception {
		K result = null;
		Cache cache = getCache(cacheName);
		if (cache.isKeyInCache(key)) {
			Element element = cache.get(key);
			if (element != null) {
				Object value = element.getObjectValue();
				if (value != null && clazz.isInstance(value)) {
					result = clazz.cast(value);
				}
			}
		}
		return result;

	}

	public <K> void storeObjectInCache(final String cacheName, final String key, final K cElement, final Class<K> clazz) throws Exception {
		Cache cache = getCache(cacheName);
		Element element = new Element(key, cElement);
		cache.put(element);
	}

	public void removeFromCache(final String cacheName, final String key) throws Exception {
		Cache cache = getCache(cacheName);
		if (cache.isKeyInCache(key)) {
			cache.remove(key);
		}
	}

	public void moveToCache(final String fromCacheName, final String toCacheName, final String key) throws Exception {
		CacheElement cElement = retrieveFromCache(fromCacheName, key);
		if (cElement != null) {
			storeInCache(toCacheName, cElement);
			removeFromCache(fromCacheName, key);
		}
	}

	public CacheElement reconcileWithCache(final String cacheName, final CacheElement cElement) throws Exception {
		if (cElement == null) {
			throw new Exception("No element was assigned for compare");
		}
		CacheElement latest = cElement;
		CacheElement cachedElement = retrieveFromCache(cacheName, cElement.getKey());
		if (cachedElement != null) {
			if (!cachedElement.getMd5Hash().equals(cElement.getMd5Hash())) {
				if (cachedElement.getTimestamp() > cElement.getTimestamp()) {
					latest = cachedElement;
				}
			}
		}
		if (latest != cachedElement) {
			storeInCache(cacheName, latest);
		}
		return latest;
	}
}
