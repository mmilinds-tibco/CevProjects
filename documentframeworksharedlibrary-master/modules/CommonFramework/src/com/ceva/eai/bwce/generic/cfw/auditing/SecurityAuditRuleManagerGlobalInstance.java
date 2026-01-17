package com.ceva.eai.bwce.generic.cfw.auditing;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.events.XMLEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.config.ConfigResourcesGlobalInstance;
import com.ceva.eai.bwce.generic.cfw.context.ContextManagerGlobalInstance;
import com.ceva.eai.bwce.generic.cfw.context.GlobalInstanceLocatorUtility;
import com.ceva.eai.bwce.generic.cfw.context.ModulePropertiesUtils;
import com.ceva.eai.bwce.generic.cfw.model.Document;
import com.ceva.eai.bwce.generic.cfw.resources.Resource;
import com.tibco.bw.palette.shared.java.ModuleProperties;

import de.odysseus.staxon.json.JsonXMLConfig;
import de.odysseus.staxon.json.JsonXMLConfigBuilder;
import de.odysseus.staxon.json.JsonXMLInputFactory;

public class SecurityAuditRuleManagerGlobalInstance {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + SecurityAuditRuleManagerGlobalInstance.class.getSimpleName() + "]";
	private String rulesResourceURI = "/auditrules/**/";
	private String rulesResourcePattern = "vulnerability_patterns*.properties";
	private String contextManagerGlobalInstanceRef;
	private String configResourcesGlobalInstanceRef;
	private ConfigResourcesGlobalInstance configResourceManager;
	private ContextManagerGlobalInstance contextResourceManager;
	private boolean initialized = false;
	private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
	private long lastModifiedTime = 0L;
	private final Map<String, Pattern> regexPatterns = new HashMap<>();
	private String appName;
	private String appVersion;

	@ModuleProperties
	public <K, V> void loadProperties(Map<K, V> moduleProperties) {
		logger.debug("{} setting module properties {} ", NAME, moduleProperties);
		appName = ModulePropertiesUtils.retrieveEnvStringWithDefault(moduleProperties, "BW.APPLICATION.NAME", "");
		appVersion = ModulePropertiesUtils.retrieveEnvStringWithDefault(moduleProperties, "BW.APPLICATION.VERSION", "");		
		try {
			initializeSecurityAuditRuleManager();
		} catch (Exception e) {
			logger.error("{} Unable to initialize security audit rules manager {}", NAME, e, e);
		}
	}

	public String getRulesResourceURI() {
		return rulesResourceURI;
	}

	public String getRulesResourcePattern() {
		return rulesResourcePattern;
	}

	public SecurityAuditRuleManagerGlobalInstance(String configResourcesGlobalInstanceRef,
			String contextManagerGlobalInstanceRef, String resourceURI, String resourcePattern) throws Exception {
		logger.info(
				"{} Initializing security audit rules manager: configManagerJGI:{}, contextManagerJGI:{}, rules:{}{} ",
				NAME, configResourcesGlobalInstanceRef, contextManagerGlobalInstanceRef, resourceURI, resourcePattern);
		this.configResourcesGlobalInstanceRef = configResourcesGlobalInstanceRef;
		this.contextManagerGlobalInstanceRef = contextManagerGlobalInstanceRef;
		this.rulesResourceURI = resourceURI;
		this.rulesResourcePattern = resourcePattern;
		initializeSecurityAuditRuleManager();
		logger.info(
				"{} Initialized security audit rules rules manager: configManagerJGI:{}, contextManagerJGI:{}, rules:{}{}",
				NAME, configResourcesGlobalInstanceRef, contextManagerGlobalInstanceRef, resourceURI, resourcePattern);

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

	synchronized private void initializeSecurityAuditRuleManager() throws Exception {
		if (initialized) {
			return;
		}
		if (!loadConfigResourceGlobalInstance()) {
			return;
		}
		if (!loadContextManagerGlobalInstance()) {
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
			logger.info("{} Loaded configuration manager : ", NAME, configResourcesGlobalInstanceRef);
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

	private void loadRegexPatterns(Resource resource) {
		try {
			long currentModifiedTime = 0L;
			Properties properties = new Properties();

			if (resource.exists()) {
				currentModifiedTime = resource.lastModified();
				if (currentModifiedTime <= lastModifiedTime) {
					return; // No need to reload
				}
				try (Reader inputStream = new StringReader(resource.getContent(Charset.defaultCharset().toString()))) {
					properties.load(inputStream);
				}
			}
			lastModifiedTime = currentModifiedTime;
			for (String key : properties.stringPropertyNames()) {
				regexPatterns.put(key, Pattern.compile(properties.getProperty(key), Pattern.CASE_INSENSITIVE));
			}

			logger.info("Security Audit Rules Regex patterns successfully loaded.");
		} catch (IOException e) {
			logger.error("Error loading Security Audit Rules Regex properties file", e);
		}
	}

	private void checkVulnerabilities(String textContent, String elementName, List<String> vulnerabilities) {
		lock.readLock().lock();
		try {
			for (Map.Entry<String, Pattern> entry : regexPatterns.entrySet()) {
				Matcher matcher = entry.getValue().matcher(textContent);
				if (matcher.find()) {
					vulnerabilities.add("Warning: " + entry.getKey() + " detected in element: " + elementName + " - " + textContent);
				}
			}
		} finally {
			lock.readLock().unlock();
		}
	}

	private List<String> detectVulnerabilities(XMLStreamReader xmlReader, boolean isXML) throws Exception {
		List<String> vulnerabilities = new ArrayList<>();
		try {
			String currentElement = "";
			StringBuilder content = null;
			while (xmlReader.hasNext()) {
				int eventType = xmlReader.next();
				switch (eventType) {
				case XMLStreamConstants.DTD:
					vulnerabilities.add("Warning: Potential DTD vulnerability ");
					break;
				case XMLStreamConstants.PROCESSING_INSTRUCTION:
					if (isXML) {
						vulnerabilities.add("Warning: Potential Processing instruction vulnerability:" + xmlReader.getPITarget() + " " + xmlReader.getPIData());
					}
					break;
				case XMLStreamConstants.ENTITY_DECLARATION:
					break;
				case XMLStreamConstants.ENTITY_REFERENCE:
					break;
				case XMLStreamConstants.START_ELEMENT:
					currentElement = xmlReader.getLocalName();
					content = new StringBuilder();
					int attCount = xmlReader.getAttributeCount();
					for (int i = 0; i < attCount; i++) {
						String attName = xmlReader.getAttributeLocalName(i);
						String attVal = xmlReader.getAttributeValue(i);
						checkVulnerabilities(attVal, currentElement + "@" + attName, vulnerabilities);
					}
					break;
				case XMLStreamConstants.END_ELEMENT:
					if (content != null) {
						checkVulnerabilities(content.toString(), currentElement, vulnerabilities);
					}
					content = null;
					currentElement = "";
					break;
				case XMLStreamConstants.CDATA:
				case XMLStreamConstants.SPACE:
				case XMLStreamConstants.CHARACTERS:
					if (content != null) {
						content.append(xmlReader.getText());
					}
					break;
				}
			}

		} finally {
			xmlReader.close();
		}

		return vulnerabilities;
	}

	private boolean isXML(Document doc) throws IOException, Exception {
		boolean result;
		//System.setProperty("javax.xml.stream.XMLInputFactory", "com.ctc.wstx.stax.WstxInputFactory");
		XMLInputFactory xmlInputFactory = XMLInputFactory.newInstance();
		// logger.info("Using XMLFactory:" + xmlInputFactory.getClass().toString());
		// xmlInputFactory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
		// xmlInputFactory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES,
		// false);
		try (Reader docReader = doc.retrieveContentReader()) {
			result = canParse(docReader, xmlInputFactory);
		}
		return result;
	}

	private boolean isJSON(Document doc) throws IOException, Exception {
		boolean result;

		JsonXMLConfigBuilder builder = new JsonXMLConfigBuilder();
		// builder.virtualRoot("Root");
		JsonXMLConfig config = builder
				// .multiplePI(false)
				.build();
		JsonXMLInputFactory factory = new JsonXMLInputFactory(config);
		try (Reader docReader = doc.retrieveContentReader()) {
			result = canParse(docReader, factory);
		}
		return result;
	}

	private boolean canParse(Reader reader, XMLInputFactory factory) {
		boolean result = false;
		try {
			XMLEventReader xmlreader = factory.createXMLEventReader(reader);
			while (xmlreader.hasNext()) {
				XMLEvent nextEvent = xmlreader.nextEvent();
				if (nextEvent.isEndElement()) {
					result = true;
					break;
				}
			}
		} catch (RuntimeException | XMLStreamException ex) {
			result = false;
		}
		return result;
	}

	private XMLStreamReader getStreamReader(Reader reader, boolean isXML) throws XMLStreamException {
		XMLStreamReader xmlReader;
		if (isXML) {
			//System.setProperty("javax.xml.stream.XMLInputFactory", "com.ctc.wstx.stax.WstxInputFactory");
			XMLInputFactory xmlInputFactory = XMLInputFactory.newInstance();
			logger.info("Using XMLFactory:" + xmlInputFactory.getClass().toString());
			xmlReader = xmlInputFactory.createXMLStreamReader(reader);
		} else {
			JsonXMLConfigBuilder builder = new JsonXMLConfigBuilder();
			// builder.virtualRoot("Root");
			JsonXMLConfig config = builder
					// .multiplePI(false)
					.build();
			JsonXMLInputFactory factory = new JsonXMLInputFactory(config);
			xmlReader = factory.createXMLStreamReader(reader);
		}
		return xmlReader;

	}

	public void loadRulePatternResources() throws Exception {
		this.initializeSecurityAuditRuleManager();
		Set<Resource> ruleResources = configResourceManager.getResourceList(new String[] { rulesResourceURI }, rulesResourcePattern, true);
		lock.writeLock().lock();
		try {
			regexPatterns.clear();
			for (Resource ruleResource : ruleResources) {
				this.loadRegexPatterns(ruleResource);
			}
		} finally {
			lock.writeLock().unlock();
		}

	}

	public String[] auditDocument(Document document) throws Exception {
		String[] foundVulnerabilities = new String[0];
		try {
			logger.debug("Checking if document with id:{} is xml", document.getDocumentID());
			boolean isXML = isXML(document);
			boolean isJSON = false;
			if (!isXML) {
				logger.debug("Checking if document with id:{} is json", document.getDocumentID());
				isJSON = isJSON(document);
			}
			if (!isXML && !isJSON) {
				String errorMsg = String.format("Document with ID:%s is not valid parsable content ",
						document.getDocumentID());
				logger.error(errorMsg);
				throw new Exception(errorMsg);
			}
			logger.debug("Document with id:{} is xml: {} or json: {}", document.getDocumentID(), isXML, isJSON);
			

			this.initializeSecurityAuditRuleManager();
			// loadRegexPatterns();

			try (Reader docReader = document.retrieveContentReader()) {
				List<String> vulnerabilities = detectVulnerabilities(getStreamReader(docReader, isXML), isXML);

				if (!vulnerabilities.isEmpty()) {
					logger.warn("{} vulnerabilities found in document with ID:{}", vulnerabilities.size(),
							document.getDocumentID());
					for (String vulnerability : vulnerabilities) {
						logger.warn("--- DocumentID:%s => {}", document.getDocumentID(), vulnerability);
					}
					foundVulnerabilities = vulnerabilities.toArray(new String[0]);
				} else {
					logger.info("No vulnerabilities found in document with ID:{}", document.getDocumentID());
				}
			}
		} catch (Exception e) {
			logger.error("auditing of document failed:" + e, e);
			throw e;
		}
		return foundVulnerabilities;
	}

	public void cleanup() {
		lock.writeLock().lock();
		try {
			regexPatterns.clear();
		} finally {
			lock.writeLock().unlock();
		}
	}

}