package com.ceva.eai.bwce.generic.cfw.transcode;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.config.ConfigResourcesGlobalInstance;
import com.ceva.eai.bwce.generic.cfw.context.ContextManagerGlobalInstance;
import com.ceva.eai.bwce.generic.cfw.context.GlobalInstanceLocatorUtility;
import com.ceva.eai.bwce.generic.cfw.context.ModulePropertiesUtils;
import com.ceva.eai.bwce.generic.cfw.model.Document;
import com.ceva.eai.bwce.generic.cfw.model.DocumentManagedFactory;
import com.ceva.eai.bwce.generic.cfw.model.DocumentProperties;
import com.ceva.eai.bwce.generic.cfw.model.DocumentProperty;
import com.ceva.eai.bwce.generic.cfw.model.DocumentPropertySet;
import com.ceva.eai.bwce.generic.cfw.model.DocumentPropertyUtils;
import com.ceva.eai.bwce.generic.cfw.resources.Resource;
import com.ceva.eai.bwce.generic.cfw.scripting.ScriptFunctionFactory;
import com.ceva.eai.bwce.generic.cfw.transcode.DocumentPropertiesTranscoder.Direction;
import com.ceva.eai.bwce.generic.cfw.transcode.DocumentPropertiesTranscoder.DirectionSettings;
import com.ceva.eai.bwce.generic.cfw.transcode.model.DirectionRuleType;
import com.ceva.eai.bwce.generic.cfw.transcode.model.DirectionRuleType.Transformation;
import com.ceva.eai.bwce.generic.cfw.transcode.model.RuleType;
import com.ceva.eai.bwce.generic.cfw.transcode.model.TranscoderConfig;
import com.tibco.bw.palette.shared.java.ModuleProperties;

public class DocumentPropertiesTranscoderGlobalInstance {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + DocumentPropertiesTranscoderGlobalInstance.class.getSimpleName() + "]";
	private ConfigResourcesGlobalInstance configResourceManager;
	private ContextManagerGlobalInstance contextResourceManager;
	private DocumentManagedFactory documentResourceManager;
	private boolean initialized = false;
	private String documentManagerGlobalInstanceRef;
	private String contextManagerGlobalInstanceRef;
	private String configResourcesGlobalInstanceRef;
	private final Map<String, DocumentPropertiesTranscoder> transcoders = new ConcurrentHashMap<>();
	private final Map<String, DocumentPropertiesTranscoder> transcodersStageArea = new ConcurrentHashMap<>();
	private String appName;
	private String appVersion;

	@ModuleProperties
	public <K, V> void loadProperties(Map<K, V> moduleProperties) {
		logger.debug("{} setting module properties {} ", NAME, moduleProperties);
		appName = ModulePropertiesUtils.retrieveEnvStringWithDefault(moduleProperties, "BW.APPLICATION.NAME", "");
		appVersion = ModulePropertiesUtils.retrieveEnvStringWithDefault(moduleProperties, "BW.APPLICATION.VERSION", "");
		try {
			initializeTranscoderManager();
		} catch (Exception e) {
			logger.error("{} Unable to initialize document properties transcode manager {}", NAME, e, e);
		}
	}

	public DocumentPropertiesTranscoderGlobalInstance(String configResourcesGlobalInstanceRef, String contextManagerGlobalInstanceRef, String documentManagerGlobalInstanceRef) throws Exception {
		logger.info("{} Initializing document properties transcoding manager: configManagerJGI:{}, contextManagerJGI:{}, documentManagerJGI:{}", NAME, configResourcesGlobalInstanceRef, contextManagerGlobalInstanceRef, documentManagerGlobalInstanceRef);
		this.configResourcesGlobalInstanceRef = configResourcesGlobalInstanceRef;
		this.contextManagerGlobalInstanceRef = contextManagerGlobalInstanceRef;
		this.documentManagerGlobalInstanceRef = documentManagerGlobalInstanceRef;
		initializeTranscoderManager();
		logger.info("{} Initialized document properties transcoding manager: configManagerJGI:{}, contextManagerJGI:{},  documentManagerJGI:{}", NAME, configResourcesGlobalInstanceRef, contextManagerGlobalInstanceRef, documentManagerGlobalInstanceRef);

	}
	
	synchronized private void initializeTranscoderManager() throws Exception {
		if (initialized) {
			return;
		}
		if (!loadConfigResourceGlobalInstance()) {
			return;
		}
		if (!loadContextManagerGlobalInstance()) {
			return;
		}
		if (!loadDocumentManagerGlobalInstance()) {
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

	private boolean loadDocumentManagerGlobalInstance() throws Exception {
		if (documentResourceManager != null) {
			return true;
		}
		logger.info("{} Trying to load document manager : {}", NAME, documentManagerGlobalInstanceRef);
		String[] globalInstanceParts = documentManagerGlobalInstanceRef.split(":");
		String globalInstanceName = documentManagerGlobalInstanceRef;
		if (globalInstanceParts.length == 3) {
			globalInstanceName = globalInstanceParts[0];
			appName = globalInstanceParts[1];
			appVersion = globalInstanceParts[2];
		}
		GlobalInstanceLocatorUtility giu = new GlobalInstanceLocatorUtility();
		Object globalInstance = giu.getJavaGlobalInstanceObject(globalInstanceName, appName, appVersion);
		if (globalInstance instanceof DocumentManagedFactory) {
			documentResourceManager = (DocumentManagedFactory) globalInstance;
			logger.info("{} Loaded document manager : {}", NAME, documentManagerGlobalInstanceRef);
			return true;
		} else {
			logger.info("{} Document Manager: {} could not be located.", NAME, documentManagerGlobalInstanceRef);
			return false;
		}
	}

	synchronized public void stageTranscodeRuleConfiguration(final String resourceString) throws Exception {
		try (Reader reader = new StringReader(resourceString)) {
			this.stageTranscodeRuleConfiguration(reader);
		}
	}

	synchronized public void stageTranscodeRuleConfiguration(final InputStream inStream, final String encoding) throws Exception {
		try (InputStreamReader isr = new InputStreamReader(inStream, encoding)) {
			stageTranscodeRuleConfiguration(isr);
		}
	}

	synchronized public void stageTranscodeRuleConfiguration(final Resource resource) throws Exception {
		try (Reader reader = new StringReader(resource.getContent("UTF-8"))) {
			stageTranscodeRuleConfiguration(reader);
		}
	}

	synchronized public void stageTranscodeRuleConfiguration(final Reader reader) throws Exception {
		TranscoderConfig config = null;
		JAXBContext jc = JAXBContext.newInstance(TranscoderConfig.class);
		Unmarshaller um = jc.createUnmarshaller();
		try {
			config = (TranscoderConfig) um.unmarshal(reader);
		} finally {
			reader.close();
		}
		if (config != null && config.getRules() != null && config.getRules().getRule() != null && config.getRules().getRule().size() > 0) {
			if (config.getSystemAlias() == null || config.getSystemAlias().isEmpty()) {
				throw new Exception("Configuration systemAlias needs to have a non empty value");
			}
			if (transcodersStageArea.containsKey(config.getSystemAlias())) {
				logger.warn("{} TranscodeRules for system with alias:{} is already defined!", NAME, config.getSystemAlias());
				return;
			}
			DocumentPropertiesTranscoder transcoder = toTranscoder(config);
			transcoders.put(transcoder.getSystemAlias(), transcoder);
			logger.info("{} TranscodeRules for system with alias:{} is staged ", NAME, config.getSystemAlias());

		}
	}

	synchronized public void commitTranscodeRuleConfiguration() throws Exception {
		if (!transcodersStageArea.isEmpty()) {
			int stageSize = transcodersStageArea.size();
			transcoders.clear();
			transcoders.putAll(transcodersStageArea);
			transcodersStageArea.clear();
			logger.info("{} All {} staged transcode rules were committed", NAME, stageSize);
		}
	}

	synchronized public void unstageTranscodeRuleConfiguration() {
		if (!transcodersStageArea.isEmpty()) {
			transcodersStageArea.clear();
			logger.info("{} All staged transcode rules cleared", NAME);
		}
	}

	synchronized public void cleanup() {
		transcodersStageArea.clear();
		transcoders.clear();
	}

	private DirectionSettings createDirectionSetting(DirectionRuleType dirRuleType) throws Exception {
		DirectionRuleType.DefaultValue defaultVal = dirRuleType.getDefaultValue();
		DirectionRuleType.Validation validation = dirRuleType.getValidation();
		Transformation function = dirRuleType.getTransformation();

		return DirectionSettings.create()
				.withDefaultValue(defaultVal != null ? defaultVal.getValue() : null)
				.withDefaultValueIsExpr(defaultVal != null && Boolean.TRUE.equals(defaultVal.isIsExpression()))
				.withDefaultValueEngine(defaultVal != null ? defaultVal.getEngine() : null)
				.withRequired(Boolean.TRUE.equals(dirRuleType.isRequired()))
				.withValidationEngine(validation != null ? validation.getEngine() : null)
				.withValidationExpression(validation != null ? validation.getValue() : null)
				.withValidationErrorMessage(validation != null ? validation.getErrorMessage() : null)
				.withAction(dirRuleType.getAction())
				.withOperation(ScriptFunctionFactory.compile(function != null ? function.getValue() : null, function != null ? function.getEngine() : null));
	}

	private DocumentPropertiesTranscoder toTranscoder(TranscoderConfig config) throws Exception {
		List<DocumentPropertiesTranscoder.TranslationRule> rules = new ArrayList<>();
		
		for (RuleType  entry : config.getRules().getRule()) {
			String internal = entry.getInternal();
			String internalCategory = "";
			if (internal.contains(".")) {
				String[] parts = internal.split("\\.", 2);
				internalCategory = parts[0];
				internal = parts[1];
			}

			String external = entry.getExternal();
			String externalCategory = "";
			if (external.contains(".")) {
				String[] parts = external.split("\\.", 2);
				externalCategory = parts[0];
				external = parts[1];
			}
			if (externalCategory==null || externalCategory.isEmpty()) {
				externalCategory = config.getDefaultExternalCategory();
			}
			if (internalCategory==null || internalCategory.isEmpty()) {
				internalCategory = config.getDefaultInternalCategory();
			}

			DocumentPropertiesTranscoder.TranslationRule trule = new DocumentPropertiesTranscoder.TranslationRule(internal, internalCategory, external, externalCategory);
			if (entry.getForward() != null) {
				trule.withForwardSettings(createDirectionSetting(entry.getForward()));
			}
			if (entry.getReverse() != null) {
				trule.withReverseSettings(createDirectionSetting(entry.getReverse()));
			}

			rules.add(trule);
		}

		DocumentPropertiesTranscoder transcoder = new DocumentPropertiesTranscoder(config.getSystemAlias(), rules, config.getDefaultInternalCategory(), config.getDefaultExternalCategory());
		String transcodeMode = config.getTranscodeMode();
		if (transcodeMode!=null && !transcodeMode.isEmpty()) {			
		   transcoder.withTranscodeMode(DocumentPropertiesTranscoder.TranscodeMode.valueOf(transcodeMode));
		}
		return transcoder;
	}
	
	protected DocumentPropertySet<DocumentProperty> transcodeDocumentPropsSet(String systemAlias, DocumentPropertySet<DocumentProperty> input, Direction direction) throws Exception {
		DocumentPropertiesTranscoder transcoder = transcoders.get(systemAlias);
		if (transcoder == null) {
			throw new Exception("Transcoder rules for system with alias:" + systemAlias + " cannot be found.");
		}
		return transcoder.transcode(input, direction);
	}

	public String transcodeDocumentProps(String jobID, String documentID, String systemAlias, String direction) throws Exception {
		initializeTranscoderManager();
		Document doc = documentResourceManager.fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("Document with ID:" + documentID + " cannot be fetched");
		}
		Direction transcodeDirection = Direction.valueOf(direction);
		if (transcodeDirection == null) {
			throw new Exception("Transcode direction cannot be matched");
		}

		DocumentPropertySet<DocumentProperty> transcodedProps = transcodeDocumentPropsSet(systemAlias, doc.getProperties().asDocumentPropertySet(), transcodeDirection);
		if (transcodeDirection.isReturnOnlyMatches()) {
			documentResourceManager.resetDocumentProperties(jobID, documentID, transcodedProps);
		} else {
			documentResourceManager.addDocumentProperties(jobID, documentID, transcodedProps);
		}
		return doc.getDocumentID();
	}

	public DocumentProperties transcodeDocumentProps(DocumentProperties inputProps, String systemAlias, String direction) throws Exception {
		if (inputProps == null) {
			throw new Exception("Document Properties needs to be provided");
		}
		Direction transcodeDirection = Direction.valueOf(direction);
		if (transcodeDirection == null) {
			throw new Exception("Transcode direction cannot be matched");
		}
		boolean returnOnlyMatches = transcodeDirection.isReturnOnlyMatches();		
		DocumentPropertySet<DocumentProperty> transcodedProps = transcodeDocumentPropsSet(systemAlias, inputProps.asDocumentPropertySet(), transcodeDirection);
		DocumentProperties outputProps = new DocumentProperties();
		if (!returnOnlyMatches) {
			outputProps.asDocumentPropertySet().addAll(inputProps.asDocumentPropertySet());
		}
		outputProps.asDocumentPropertySet().addAll(transcodedProps);
		return outputProps;
	}

	public DocumentProperties transcodeDocumentPropsArray(String systemAlias, String[] inputProps, String direction) throws Exception {
		DocumentProperties outputProps = new DocumentProperties();
		if (inputProps != null && inputProps.length > 0) {
			Direction transcodeDirection = Direction.valueOf(direction);
			if (transcodeDirection == null) {
				throw new Exception("Transcode direction cannot be matched");
			}
			boolean returnOnlyMatches = (transcodeDirection == Direction.INTERNAL_TO_EXTERNAL);			
			DocumentPropertySet<DocumentProperty> inputPropSet = DocumentPropertyUtils.parsePropertyArray(inputProps);
			DocumentPropertySet<DocumentProperty> transcodedPropsSet = transcodeDocumentPropsSet(systemAlias, inputPropSet, transcodeDirection);
			if (!returnOnlyMatches) {
				outputProps.asDocumentPropertySet().addAll(inputPropSet);
			}
			outputProps.asDocumentPropertySet().addAll(transcodedPropsSet);
		}
		return outputProps;
	}

}
