package com.ceva.eai.bwce.generic.cfw.businessrules;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.businessrules.model.BusinessRule;
import com.ceva.eai.bwce.generic.cfw.businessrules.model.BusinessRulesConfiguration;
import com.ceva.eai.bwce.generic.cfw.cache.CacheManagerGlobalInstance;
import com.ceva.eai.bwce.generic.cfw.config.ConfigResourcesGlobalInstance;
import com.ceva.eai.bwce.generic.cfw.context.ContextManagerGlobalInstance;
import com.ceva.eai.bwce.generic.cfw.context.GlobalInstanceLocatorUtility;
import com.ceva.eai.bwce.generic.cfw.context.ModulePropertiesUtils;
import com.ceva.eai.bwce.generic.cfw.resources.Resource;
import com.tibco.bw.palette.shared.java.ModuleProperties;

import freemarker.template.Configuration;

public class BusinessRuleManagerGlobalInstance implements com.ceva.eai.bwce.generic.cfw.businessrules.proxy.BusinessRulesFunctionInterface {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + BusinessRuleManagerGlobalInstance.class.getSimpleName() + "]";
    static final String PROP_VERSION_UPDATE_INTERVAL = "VersionUpdateInterval";
    static final String PROP_VERSION_UPDATE_INTERVAL_TIME_UNIT = "VersionUpdateIntervalTimeUnit";
    static final String PROP_VERSION_UPDATE_POOLSIZE = "VersionUpdatePoolSize";
	private String contextManagerGlobalInstanceRef;
	private String configResourcesGlobalInstanceRef;
	private String cacheManagerGlobalInstanceRef;
	private String versionConfigPropGroup;
	private ConfigResourcesGlobalInstance configResourceManager;
	private ContextManagerGlobalInstance contextResourceManager;
	private CacheManagerGlobalInstance cacheResourceManager;
	private BusinessRulesVersionUpdater versionUpdater;
	private BusinessRulesTemplateLoader templateLoader;
	private final Map<String, BusinessRule> bizzRules = new ConcurrentHashMap<>();
	private final Map<String, BusinessRule> bizzRulesStageArea = new ConcurrentHashMap<>();
	private final Map<String, Map<String, BusinessRuleRequest>> jobRequestMap = new ConcurrentHashMap<>();
	private boolean initialized = false;
	private String appName;
	private String appVersion;	
	

	@ModuleProperties
	public <K, V> void loadProperties(Map<K, V> moduleProperties) {
		logger.debug("{} setting module properties {} ",NAME ,moduleProperties);
		appName = ModulePropertiesUtils.retrieveEnvStringWithDefault(moduleProperties, "BW.APPLICATION.NAME", "");
		appVersion = ModulePropertiesUtils.retrieveEnvStringWithDefault(moduleProperties, "BW.APPLICATION.VERSION", "");		
		try {
			initializeBusinessRulesManager();
			createVersionUpdater(moduleProperties, versionConfigPropGroup);
		} catch (Exception e) {
			logger.error("{} Unable to initialize business rules manager {}",NAME, e, e);
		}
	}
	
	public BusinessRuleManagerGlobalInstance(String cacheManagerGlobalInstanceRef, String configResourcesGlobalInstanceRef, String contextManagerGlobalInstanceRef, String versionConfigPropGroup) throws Exception {
		logger.info("{} Initializing business rules manager: cacheManagerJGI:{}, configManagerJGI:{}, contextManagerJGI:{}", NAME, cacheManagerGlobalInstanceRef, configResourcesGlobalInstanceRef, contextManagerGlobalInstanceRef);
		this.cacheManagerGlobalInstanceRef = cacheManagerGlobalInstanceRef;
		this.configResourcesGlobalInstanceRef = configResourcesGlobalInstanceRef;
		this.contextManagerGlobalInstanceRef = contextManagerGlobalInstanceRef;
		this.versionConfigPropGroup = versionConfigPropGroup; 
		initializeBusinessRulesManager();        
		logger.info("{} Initialized business rules manager: cacheManagerJGI:{}, configManagerJGI:{}, contextManagerJGI:{}", NAME, cacheManagerGlobalInstanceRef, configResourcesGlobalInstanceRef, contextManagerGlobalInstanceRef);
	}
	
	protected CacheManagerGlobalInstance getCacheResourceManager() {
		try {
			loadCacheManagerGlobalInstance();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}		
		return cacheResourceManager;
	}

	protected ConfigResourcesGlobalInstance getConfigResourceManager() {
		try {
			loadConfigResourceGlobalInstance();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return configResourceManager;
	}

	protected ContextManagerGlobalInstance getContextResourceManager() {
		try {
			loadContextManagerGlobalInstance();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}			
		return contextResourceManager;
	}

	synchronized private void initializeBusinessRulesManager() throws Exception {
		if (initialized) {
			return;
		}
		if (!loadConfigResourceGlobalInstance()) {
			return;
		}
		if (!loadContextManagerGlobalInstance()) {
			return;
		}
		if (!loadCacheManagerGlobalInstance()) {
			return;
		}
		initialized = true;
	}

	private boolean loadConfigResourceGlobalInstance() throws Exception {
		if (configResourceManager != null) {
			return true;
		}
		logger.info("{} Trying to load configuration manager : {}", NAME, configResourcesGlobalInstanceRef);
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
			configResourceManager = (ConfigResourcesGlobalInstance) globalInstance;
			logger.info("{} Loaded configuration manager : ",NAME, configResourcesGlobalInstanceRef);
			return true;
		} else {
			logger.info("{} Configuration Manager: {} could not be located.", NAME, configResourcesGlobalInstanceRef);
			return false;
		}

	}

	private boolean loadContextManagerGlobalInstance() throws Exception {
		if (contextResourceManager != null) {
			return true;
		}
		logger.info("{} Trying to load context manager : {}", NAME, contextManagerGlobalInstanceRef);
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
			contextResourceManager = (ContextManagerGlobalInstance) globalInstance;
			logger.info("{} Loaded context manager : {}", NAME, contextManagerGlobalInstanceRef);
			return true;
		} else {
			logger.info("{} Context Manager: {} could not be located.", NAME, contextManagerGlobalInstanceRef);
			return false;
		}
	}

	private boolean loadCacheManagerGlobalInstance() throws Exception {
		if (cacheResourceManager != null) {
			return true;
		}
		logger.info("{} Trying to load cache manager : {}",NAME, cacheManagerGlobalInstanceRef);
		String[] globalInstanceParts = cacheManagerGlobalInstanceRef.split(":");
		String globalInstanceName = cacheManagerGlobalInstanceRef;
		if (globalInstanceParts.length == 3) {
			globalInstanceName = globalInstanceParts[0];
			appName = globalInstanceParts[1];
			appVersion = globalInstanceParts[2];
		}
		GlobalInstanceLocatorUtility giu = new GlobalInstanceLocatorUtility();
		Object globalInstance = giu.getJavaGlobalInstanceObject(globalInstanceName, appName, appVersion);
		if (globalInstance instanceof CacheManagerGlobalInstance) {
			cacheResourceManager = (CacheManagerGlobalInstance) globalInstance;
			logger.info("{} Loaded cache manager : {}", NAME, cacheManagerGlobalInstanceRef);
			return true;
		} else {
			logger.info("{} Cache Manager: {} could not be located", NAME, cacheManagerGlobalInstanceRef);
			return false;
		}
	}
	
	synchronized final public void createVersionUpdater(final Map<?,?> modProps, final String versionConfigReference) throws IOException {
		if (versionUpdater == null) {
			Map<String, String> versionConfigMap = ModulePropertiesUtils.getContextPathFlatAsMap(modProps, versionConfigReference);
			logger.info("{} Creating version update manager:{}, props:{}", NAME, versionConfigReference, versionConfigMap);
            if (versionConfigMap.isEmpty()) {
                logger.warn("{} Version manager properties are empty. Taking hardcoded defaults", NAME);
            }		
            int poolSize = Integer.parseInt(versionConfigMap.getOrDefault(PROP_VERSION_UPDATE_POOLSIZE, "5"));
            int updateInterval = Integer.parseInt(versionConfigMap.getOrDefault(PROP_VERSION_UPDATE_INTERVAL, "2"));
            TimeUnit updateIntervalTimeUnit = TimeUnit.valueOf(versionConfigMap.getOrDefault(PROP_VERSION_UPDATE_INTERVAL_TIME_UNIT, "MINUTES"));
			versionUpdater = new BusinessRulesVersionUpdater(this, poolSize, updateInterval, updateIntervalTimeUnit);
			versionUpdater.startSchedule();													
		}
	}
	
    synchronized public void shutdown() {
        this.shutdownVersionUpdater();
    }	
    
    synchronized private void shutdownVersionUpdater() {
        if (versionUpdater != null) {
            versionUpdater.shutdownSchedule();
        }
    }    

	protected List<BusinessRule> getBusinessRules() {
		Collection<BusinessRule> rulesCol = bizzRules.values();
		List<BusinessRule> rulesList;
		if (rulesCol instanceof List) {
			rulesList = (List<BusinessRule>) rulesCol;
		} else {
			rulesList = new ArrayList<>(rulesCol);
		}
		return rulesList;
	}

	protected boolean hasBusinessRule(final String alias) {
		return bizzRules.containsKey(alias);
	}

	public boolean hasVersionUpdater(final String alias) {
		boolean hasUpdater = false;
		BusinessRule rule = findBusinessRule(alias);
		if (rule != null && rule.getRequest() != null && rule.getRequest().getUpdateURL() != null && rule.getRequest().getUpdateURL().getValue() != null) {
			hasUpdater = true;
		}
		return hasUpdater;
	}

	public String getBusinessRuleVersion(final String alias) {
		String version = "";
		if (hasBusinessRule(alias)) {
			BusinessRule rule = findBusinessRule(alias);
			if (rule.getVersion() != null) {
				version = rule.getVersion();
			}
		}
		return version;
	}

	protected void setBusinessRuleVersion(final String alias, final String newversion) {
		if (newversion == null || newversion.length() == 0) {
			return;
		}

		String curversion = "";
		if (hasBusinessRule(alias)) {
			BusinessRule rule = findBusinessRule(alias);
			if (rule.getVersion() != null) {
				curversion = rule.getVersion();
			}
			logger.debug("{} Rule {} version check cur: {}, new:{}", NAME, alias, curversion, newversion);
			if (!curversion.equals(newversion)) {
				logger.debug("{} Rule {} version changed from {} to {}, updating version", NAME, alias, curversion, newversion);
				rule.setVersion(newversion);
			}
		}
	}

	public BusinessRule findBusinessRule(final String bizzRuleAlias) {
		BusinessRule result = bizzRules.get(bizzRuleAlias);
		return result;
	}

	public BusinessRuleRequest createRulesRequest(final String bizzRuleAlias) {
		try {
			initializeBusinessRulesManager();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		BusinessRuleRequest request;
		BusinessRule rule = findBusinessRule(bizzRuleAlias);
		if (rule == null) {
			throw new RuntimeException(String.format("Business rule %s cannot be found.", bizzRuleAlias));
		}
		request = new BusinessRuleRequest(this, rule);
		return request;
	}
	
	synchronized public void stageBizzRuleConfiguration (final String resourceString) throws Exception {
		try (Reader reader = new StringReader(resourceString)) {
			this.stageBizzRuleConfiguration(reader);
		}
	}

	synchronized public void stageBizzRuleConfiguration(final InputStream inStream, final String encoding) throws Exception {
		try (InputStreamReader isr = new InputStreamReader(inStream, encoding)) {
			stageBizzRuleConfiguration(isr);
		}
	}

	synchronized public void stageBizzRuleConfiguration(final Resource resource) throws Exception {
		try (Reader reader = new StringReader(resource.getContent("UTF-8"))) {
			stageBizzRuleConfiguration(reader);
		}
	}

	synchronized public void stageBizzRuleConfiguration(final Reader reader) throws Exception {
		versionUpdater.pauzeSchedule();
		BusinessRulesConfiguration bizzConfig = null;
		JAXBContext jc = JAXBContext.newInstance(BusinessRulesConfiguration.class);
		Unmarshaller um = jc.createUnmarshaller();
		try {
			bizzConfig = (BusinessRulesConfiguration) um.unmarshal(reader);
		} finally {
			reader.close();
		}
		if (bizzConfig != null && bizzConfig.getBusinessRule() != null) {
			for (BusinessRule rule : bizzConfig.getBusinessRule()) {
				if (bizzRulesStageArea.containsKey(rule.getAlias())) {
					throw new Exception(String.format("BusinessRule with alias:%s is already defined!", rule.getAlias()));
				}
				bizzRulesStageArea.put(rule.getAlias(), rule);
				logger.info("{} BusinessRule with alias:{} staged ", NAME, rule.getAlias());
			}
		}
	}

	synchronized public void commitBizzRuleConfiguration() throws Exception {
		if (!bizzRulesStageArea.isEmpty()) {
			// commitCacheConfiguration(this.bizzRulesStageArea.values());
			int stageSize = bizzRulesStageArea.size();
			if (templateLoader != null) {
				templateLoader.clear();
			}
			bizzRules.clear();
			bizzRules.putAll(bizzRulesStageArea);
			bizzRulesStageArea.clear();
			logger.info("{} All {} staged business rules were committed", NAME, stageSize);
			if (versionUpdater != null) {
				versionUpdater.startSchedule();
			}
		}
	}

	synchronized public void unstageBizzRuleConfiguration() {
		if (!bizzRulesStageArea.isEmpty()) {
			bizzRulesStageArea.clear();
			logger.info("{} All staged rules cleared", NAME);
		}
		if (versionUpdater != null) {
			versionUpdater.startSchedule();
		}
	}
	
	protected BusinessRulesTemplateLoader getTemplateLoader() {
		if (templateLoader == null) {
			templateLoader = new BusinessRulesTemplateLoader(this.getConfigResourceManager().getResourceManager());
		}
		return templateLoader;
	}

	public Configuration getTemplateConfiguration() throws Exception {
		return getTemplateLoader().getTemplateConfiguration();
	}

	// ****************************************************************
	// **** BusinessRulesFunctionInterface implementation methods ****
	// ****************************************************************

	private String[] getRequestKeys(String key) {
		String[] keys = key.split("~");
		if (keys.length < 2) {
			throw new RuntimeException(String.format("Invalid composed key %s", key));
		}
		return keys;
	}

	private BusinessRuleRequest getRequest(String key) {
		String[] keys = getRequestKeys(key);
		String jobID = keys[0];
		Map<String, BusinessRuleRequest> processMap = jobRequestMap.get(jobID);
		if (processMap == null) {
			throw new RuntimeException(String.format("Request map for job with ID %s was not found", jobID));
		}
		String requestID = keys[1];
		BusinessRuleRequest request = processMap.get(requestID);
		if (request == null) {
			throw new RuntimeException(String.format("Request %s was not found", requestID));
		}
		return request;
	}

	@Override
	public String initRequest(final String jobID, final String ruleName) {
		try {
			Map<String, BusinessRuleRequest> processRequests = this.jobRequestMap.get(jobID);
			BusinessRuleRequest request = createRulesRequest(ruleName);
			String key = request.getID();
			if (processRequests == null) {
				synchronized (jobRequestMap) {
					processRequests = new HashMap<>();
					jobRequestMap.put(jobID, processRequests);
				}
			}
			processRequests.put(request.getID(), request);
			return key;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public String setContext(final String key, String name, String value) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		request.setContext(name, value);
		return value;
	}

	@Override
	public String setArgument(final String key, final String name, final String value) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		request.setArgument(name, value);
		return value;
	}

	@Override
	public boolean executeRequest(final String key) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		try {
			request.invokeService();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return true;
	}

	@Override
	public String getResult(final String key, final String name) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		return request.getResults().getCurrentRow().getValue(name);
	}

	@Override
	public String getResultAsXML(final String key, final String nodeName) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		return request.getResults().getCurrentRow().toXML(nodeName);
	}

	@Override
	public String getResultDelimited(final String key, final String valueDelimiter, final String resultDelimiter) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		return request.getResults().getCurrentRow().getResultsDelimited(valueDelimiter, resultDelimiter);
	}

	@Override
	public String getResultNamesDelimited(final String key, final String delimiter) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		return request.getResults().getCurrentRow().getResultNamesDelimited(delimiter);
	}

	@Override
	public String getResultNames(final String key) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		return request.getResults().getCurrentRow().getResultNamesDelimited(",");
	}

	@Override
	public String getResults(final String key) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		return request.getResults().getResultsDelimited("=", ",", "|");
	}

	@Override
	public String getResultsDelimited(final String key, final String valueDelimiter, final String resultDelimiter, final String rowDelimiter) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		return request.getResults().getResultsDelimited(valueDelimiter, resultDelimiter, rowDelimiter);
	}

	@Override
	public String getResultWithExpression(final String key, final String expression) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		return request.getResults().getResultWithExpression(expression);
	}

	@Override
	public String getResultsAsXML(final String key) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		return request.getResults().toXML("results", "result");
	}

	@Override
	public String getResultsAsXMLExt(final String key, final String rootName, final String nodeName) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		return request.getResults().toXML(rootName, nodeName);
	}

	@Override
	public boolean removeRequest(final String key) {
		String[] keys = getRequestKeys(key);
		String jobID = keys[0];
		Map<String, BusinessRuleRequest> processMap = jobRequestMap.get(jobID);
		if (processMap == null) {
			throw new RuntimeException(String.format("Request map for job with ID %s was not found", jobID));
		}
		String requestID = keys[1];
		processMap.remove(requestID);
		logger.debug("{} Remove request with key {} from requestcache for job with ID:{}", NAME, key, jobID);
		return true;
	}

	@Override
	public boolean clearProcess(final String jobID) {
		boolean result = false;
		if (jobRequestMap.containsKey(jobID)) {
			try {
				Map<String, BusinessRuleRequest> processMap = jobRequestMap.get(jobID);
				processMap.clear();
				logger.debug("{} Cleared rule-requests for jobID:{}", NAME, jobID);
			} finally {
				jobRequestMap.remove(jobID);
				logger.debug("{} Removed job with ID:{} from rules requestcache", NAME, jobID);
			}
			result = true;
		}
		return result;
	}

	@Override
	public int getRowCount(final String key) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		return request.getResults().getRowCount();

	}

	@Override
	public String getRowNumbers(final String key) {
		return getDelimitedRowNumbers(key, ",");
	}

	@Override
	public String getDelimitedRowNumbers(final String key, final String delimiter) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		int[] rows = request.getResults().getRowNumbers();
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < rows.length; i++) {
			sb.append(rows[i]);
			if (i < rows.length - 1) {
				sb.append(delimiter);
			}
		}
		return sb.toString();
	}

	@Override
	public int getRowNumber(final String key) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		return request.getResults().getCurrentRowNumber();
	}

	@Override
	public int setRowNumber(final String key, int rowNumber) {
		BusinessRuleRequest request = getRequest(key);
		if (request == null) {
			throw new RuntimeException("Request was not initialized.");
		}
		request.getResults().setCurrentRowNumber(rowNumber);
		return request.getResults().getCurrentRowNumber();
	}
}
