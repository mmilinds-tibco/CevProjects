package com.ceva.eai.bwce.generic.cfw.validation;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlSchema;
import javax.xml.bind.annotation.XmlType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.businessrules.BusinessRuleManagerGlobalInstance;
import com.ceva.eai.bwce.generic.cfw.businessrules.BusinessRuleRequest;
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
import com.ceva.eai.bwce.generic.cfw.utils.template.TemplateUtil;
import com.ceva.eai.bwce.generic.cfw.validation.DocumentPropertiesValidator.RuleTarget;
import com.ceva.eai.bwce.generic.cfw.validation.DocumentPropertiesValidator.SimpleValidator.LogicalOperator;
import com.ceva.eai.bwce.generic.cfw.validation.DocumentPropertiesValidator.SimpleValidator.ValidationGroup;
import com.ceva.eai.bwce.generic.cfw.validation.DocumentPropertiesValidator.SimpleValidator.ValidationResult;
import com.ceva.eai.bwce.generic.cfw.validation.DocumentPropertiesValidator.SimpleValidator.ValidationRuleKey;
import com.ceva.eai.bwce.generic.cfw.validation.model.ArgType;
import com.ceva.eai.bwce.generic.cfw.validation.model.Condition;
import com.ceva.eai.bwce.generic.cfw.validation.model.Field;
import com.ceva.eai.bwce.generic.cfw.validation.model.Group;
import com.ceva.eai.bwce.generic.cfw.validation.model.Rule;
import com.ceva.eai.bwce.generic.cfw.validation.model.ValidationConfig;
import com.tibco.bw.palette.shared.java.ModuleProperties;

public class DocumentPropertiesValidatorGlobalInstance {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + DocumentPropertiesValidatorGlobalInstance.class.getSimpleName() + "]";
	private ConfigResourcesGlobalInstance configResourceManager;
	private ContextManagerGlobalInstance contextResourceManager;
	private DocumentManagedFactory documentResourceManager;
	private BusinessRuleManagerGlobalInstance bizzRuleManager;
	private boolean initialized = false;
	private String documentManagerGlobalInstanceRef;
	private String contextManagerGlobalInstanceRef;
	private String configResourcesGlobalInstanceRef;
	private String bizzRuleManagerGlobalInstanceRef;
	private final Map<String, DocumentPropertiesValidator> validators = new ConcurrentHashMap<>();
	private final Map<String, DocumentPropertiesValidator> validatorsStageArea = new ConcurrentHashMap<>();
	private String appName;
	private String appVersion;
	
	@ModuleProperties
	public <K, V> void loadProperties(Map<K, V> moduleProperties) {
		logger.debug("{} setting module properties {} ", NAME, moduleProperties);
		appName = ModulePropertiesUtils.retrieveEnvStringWithDefault(moduleProperties, "BW.APPLICATION.NAME", "");
		appVersion = ModulePropertiesUtils.retrieveEnvStringWithDefault(moduleProperties, "BW.APPLICATION.VERSION", "");		
		try {
			initializeValidatorManager();
		} catch (Exception e) {
			logger.error("{} Unable to initialize document properties validate manager {}", NAME, e, e);
		}
	}

	public DocumentPropertiesValidatorGlobalInstance(String configResourcesGlobalInstanceRef, String contextManagerGlobalInstanceRef, String documentManagerGlobalInstanceRef, String bizzRuleManagerGlobalInstanceRef) throws Exception {
		logger.info("{} Initializing document properties validating manager: configManagerJGI:{}, contextManagerJGI:{}, documentManagerJGI:{}, bizzRuleManagerJGI:{}", NAME, configResourcesGlobalInstanceRef, contextManagerGlobalInstanceRef, documentManagerGlobalInstanceRef, bizzRuleManagerGlobalInstanceRef);
		this.configResourcesGlobalInstanceRef = configResourcesGlobalInstanceRef;
		this.contextManagerGlobalInstanceRef = contextManagerGlobalInstanceRef;
		this.documentManagerGlobalInstanceRef = documentManagerGlobalInstanceRef;
		this.bizzRuleManagerGlobalInstanceRef = bizzRuleManagerGlobalInstanceRef;
		initializeValidatorManager();
		logger.info("{} Initialized document properties validating manager: configManagerJGI:{}, contextManagerJGI:{},  documentManagerJGI:{}, bizzRuleManagerJGI:{}", NAME, configResourcesGlobalInstanceRef, contextManagerGlobalInstanceRef, documentManagerGlobalInstanceRef,bizzRuleManagerGlobalInstanceRef);

	}

	synchronized private void initializeValidatorManager() throws Exception {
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
		if (!loadBizzRuleManagerGlobalInstance()) {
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
	
	private boolean loadBizzRuleManagerGlobalInstance() throws Exception {
		if (bizzRuleManager != null) {
			return true;
		}
		logger.info("{} Trying to load bizzRule manager : {}", NAME, bizzRuleManagerGlobalInstanceRef);
		String[] globalInstanceParts = bizzRuleManagerGlobalInstanceRef.split(":");
		String globalInstanceName = bizzRuleManagerGlobalInstanceRef;
		if (globalInstanceParts.length == 3) {
			globalInstanceName = globalInstanceParts[0];
			appName = globalInstanceParts[1];
			appVersion = globalInstanceParts[2];
		}
		GlobalInstanceLocatorUtility giu = new GlobalInstanceLocatorUtility();
		Object globalInstance = giu.getJavaGlobalInstanceObject(globalInstanceName, appName, appVersion);
		if (globalInstance instanceof BusinessRuleManagerGlobalInstance) {
			bizzRuleManager = (BusinessRuleManagerGlobalInstance) globalInstance;
			logger.info("{} Loaded bizzrule manager : {}", NAME, bizzRuleManagerGlobalInstanceRef);
			return true;
		} else {
			logger.info("{} BizzRule Manager: {} could not be located.", NAME, bizzRuleManagerGlobalInstanceRef);
			return false;
		}
	}	

	synchronized public void stageValidationRuleConfiguration(final String resourceString) throws Exception {
		try (Reader reader = new StringReader(resourceString)) {
			this.stageValidationRuleConfiguration(reader);
		}
	}

	synchronized public void stageValidationRuleConfiguration(final InputStream inStream, final String encoding) throws Exception {
		try (InputStreamReader isr = new InputStreamReader(inStream, encoding)) {
			stageValidationRuleConfiguration(isr);
		}
	}

	synchronized public void stageValidationRuleConfiguration(final Resource resource) throws Exception {
		try (Reader reader = new StringReader(resource.getContent("UTF-8"))) {
			stageValidationRuleConfiguration(reader);
		}
	}
	
	private String getConfigNamespace() {
		
	    XmlRootElement root = ValidationConfig.class.getAnnotation(XmlRootElement.class);
	    if (root != null && !"##default".equals(root.namespace())) {
	        return root.namespace();
	    }

	    XmlType type = ValidationConfig.class.getAnnotation(XmlType.class);
	    if (type != null && !"##default".equals(type.namespace())) {
	        return type.namespace();
	    }

	    XmlSchema schema = ValidationConfig.class.getPackage().getAnnotation(XmlSchema.class);
	    if (schema != null && !"##default".equals(schema.namespace())) {
	        return schema.namespace();
	    }

	    return null; 
	}	

	synchronized public void stageValidationRuleConfiguration(final Reader reader) throws Exception {
		ValidationConfig config = null;
		JAXBContext jc = JAXBContext.newInstance(ValidationConfig.class);
		Unmarshaller um = jc.createUnmarshaller();
		try {
			config = (ValidationConfig) um.unmarshal(reader);
		} finally {
			reader.close();
		}
		if (config != null) {			
			if (config.getAlias() == null || config.getAlias().isEmpty()) {
				throw new Exception("Configuration validation alias needs to have a non empty value");
			}
			if (validatorsStageArea.containsKey(config.getAlias())) {
				logger.warn("{} ValidationRules with alias:{} is already defined!", NAME, config.getAlias());
				return;
			}
			ConfigLoader loader = new ConfigLoader(this);
			DocumentPropertiesValidator validator = loader.toValidator(config).withAlias(config.getAlias());
			validators.put(validator.getAlias(), validator);
			logger.info("{} ValidationRules with alias:{} is staged ", NAME, config.getAlias());
		}	
	}

	private class ConfigLoader {
		
		private DocumentPropertiesValidatorGlobalInstance instance;
		
		protected ConfigLoader(DocumentPropertiesValidatorGlobalInstance instance) {
			this.instance = instance;
		}

		private String getArgWithName(String name, List<ArgType> args, String defaultVal) {
			String val = defaultVal;
			if (args!=null) {
				for (ArgType arg : args) {
					if (name.equalsIgnoreCase(arg.getName())) {
						if (arg.getValue()!=null && !arg.getValue().isEmpty()) {
							val = arg.getValue();
							break;
						}
					}
				}
			}
			return val;
		}

		private void configRule (RuleTarget target, ValidationRuleKey field, Rule ruleConfig) {
			RuleTarget validator = target;
			String type = ruleConfig.getType();
			String msg = ruleConfig.getMessage();
			switch(type) {
			case "required":
				validator.required(field, msg);
				break;
			case "charset":
				validator.charset(field, msg);
				break;
			case "mimeType":
				validator.mimeType(field, msg);
				break;
			case "email":
				validator.email(field, msg);
				break;
			case "minLength":						
				int minLen = Integer.parseInt(getArgWithName("minLen", ruleConfig.getArg(), "0"));
				validator.minLength(field, minLen, msg); 
				break;
			case "maxLength":
				int maxLen = Integer.parseInt(getArgWithName("maxLen", ruleConfig.getArg(), Integer.toString(Integer.MAX_VALUE)));
				validator.maxLength(field, maxLen, msg); 
				break;
			case "range":
				int min = Integer.parseInt(getArgWithName("min", ruleConfig.getArg(), "0"));
				int max = Integer.parseInt(getArgWithName("max", ruleConfig.getArg(), Integer.toString(Integer.MAX_VALUE)));
				validator.range(field, min, max, msg);
				break;
			case "regex":
				String pattern = getArgWithName("pattern", ruleConfig.getArg(), ".*");
				validator.regex(field, pattern, msg); 
				break;
			case "oneOf":
				String[] values = new String[0];
				if (ruleConfig.getArg()!=null) {
					values = ruleConfig.getArg().stream().map(a -> a.getValue()).toArray(String[]::new);
				}
				validator.oneOf(field, msg, values);
				break;
			case "numeric":
				validator.numeric(field, msg); 
				break;
			case "alpha":
				validator.alpha(field, msg); 
				break;
			case "alphanumeric":
				validator.alphaNumeric(field, msg); 
				break;
			case "internetdatetime":
				validator.internetdatetime(field, msg); 
				break;
			case "internetutcdatetime":
				validator.internetutcdatetime(field, msg); 
				break;

			case "url":
				validator.url(field, msg); 
				break;
			case "expression" :
				String expression = getArgWithName("expression", ruleConfig.getArg(), "");
				String engine = getArgWithName("engine", ruleConfig.getArg(), "jexl");
				validator.matchScript(field, msg, expression, engine);
				break;
			case "bizzrule" :
				String ruleName = getArgWithName("ruleName", ruleConfig.getArg(), "");				

				validator.custom(field, value ->  {
					//String jobID = Objects.toString(value.getContext().getContext().get("jobID"));
					//String requestID = Objects.toString(value.getContext().getContext().get("requestID"));					
					//if (requestID==null) {
					//	requestID = this.instance.bizzRuleManager.initRequest(jobID, ruleName);								
					//}
					BusinessRuleRequest req=  this.instance.bizzRuleManager.createRulesRequest(ruleName);
					String fieldValue  = Objects.toString(value.getValue());
					String reqFieldName = getArgWithName("reqFieldName", ruleConfig.getArg(), field.getName());
					req.setArgument(reqFieldName, fieldValue);
					TemplateUtil template = TemplateUtil.getInstance();
					Map<String,String> map = new HashMap<>();
					map.put(reqFieldName, field.getName());
					for (Map.Entry<String,Object> entry : value.getContext().getContextMap().entrySet() ) {
						map.put(entry.getKey(), Objects.toString(entry.getValue()));
					}
					for (DocumentProperty docProp : value.getContext().getData()) {
						map.put(docProp.getName(), docProp.getValue());
					}
					for (ArgType arg : ruleConfig.getArg()) {
						String name = arg.getName();
						String val = arg.getValue();
						val = template.changeMacros(val, map);
						req.setArgument(name, val);
					}
					boolean result = false;
					try {
						req.invokeService();
						String rspFieldName = getArgWithName("rspFieldName", ruleConfig.getArg(), "isValid");
						String rspFieldValue = getArgWithName("rspFieldValue", ruleConfig.getArg(), "true");
						String responseValue = req.getResults().getCurrentRow().getValue(rspFieldName,"");
						result = responseValue.equals(rspFieldValue);
					} catch (Exception e) {
						logger.warn("Unable to call bizzrule " + ruleName + ", error:"+e.getMessage(), e);
					}
					return result;
				}, msg);
			}

		}

		private void configCondition(ValidationGroup group, Condition conditionConfig) {
			ValidationRuleKey fieldKey = new ValidationRuleKey(conditionConfig.getCategory(), conditionConfig.getField())
					.withGroupName(group.getName());
			String conditionType = conditionConfig.getType();
			switch (conditionType) {
			case "fieldEquals":
				String eqVal = getArgWithName("value", conditionConfig.getArg(), "");
				group.whenFieldEquals(fieldKey, eqVal);
				break;
			case "fieldPresent":
				group.whenFieldPresent(fieldKey);
				break;
			case "fieldAbsent":
				group.whenFieldAbsent(fieldKey);
				break;
			case "fieldContains":
				String containVal = getArgWithName("value", conditionConfig.getArg(), "");
				group.whenFieldContains(fieldKey, containVal);
				break;
			case "fieldMatches":
				String regexVal = getArgWithName("match", conditionConfig.getArg(), ".*");
				group.whenFieldMatches(fieldKey, regexVal);
				break;
			case "fieldIsOneOf":
				String[] values = new String[0];
				if (conditionConfig.getArg()!=null) {
					values = conditionConfig.getArg().stream().map(a -> a.getValue()).toArray(String[]::new);
				}
				group.whenFieldIsOneOf(fieldKey, values);
				break;
			case "fieldInRange":
				int min = Integer.parseInt(getArgWithName("min", conditionConfig.getArg(), "0"));
				int max = Integer.parseInt(getArgWithName("max", conditionConfig.getArg(), Integer.toString(Integer.MAX_VALUE)));
				group.whenFieldInRange(fieldKey, min, max);
				break;
			case "expressionMatch":
				// For custom conditions, you'd need to implement a scripting engine
				// or use a simple expression evaluator
				String expression = getArgWithName("expression", conditionConfig.getArg(), "");
				String scriptEngine = getArgWithName("engine", conditionConfig.getArg(), "jexl");
				group.whenFieldMatchesCustomScript(fieldKey, expression, scriptEngine);
				break;
			}
		}	

		private DocumentPropertiesValidator toValidator(ValidationConfig config) {
			DocumentPropertiesValidator validator = DocumentPropertiesValidator.instance();
			if (config.getRules()!=null && config.getRules().getField()!=null) {
				for (Field fieldConfig : config.getRules().getField()) {
					String fieldName = fieldConfig.getName();
					String fieldCat = fieldConfig.getCategory();
					ValidationRuleKey fieldKey = new ValidationRuleKey(fieldCat, fieldName);
					for (Rule ruleConfig : fieldConfig.getRule()) {
						configRule(validator.config(), fieldKey, ruleConfig);
					}
				}		   
			}
			if (config.getGroups()!=null && config.getGroups().getGroup()!=null) {
				for (Group groupConfig : config.getGroups().getGroup()) {
					String groupName = groupConfig.getName();
					ValidationGroup valGroup = validator.config().group(groupName);
					if (groupConfig.getConditions()!=null && groupConfig.getConditions().getCondition()!=null) {
						String operator = groupConfig.getConditions().getOperator();
						if (operator!=null && !operator.isEmpty()) {
							valGroup.withLogicalOperator(LogicalOperator.valueOf(operator.toUpperCase()));
						}
						if (groupConfig.getConditions()!=null) {
							for (Condition conditionConfig : groupConfig.getConditions().getCondition()) {
								configCondition(valGroup, conditionConfig);
							}
						}
					}
					if (groupConfig.getRules()!=null && groupConfig.getRules().getField()!=null) {
						for (Field fieldConfig : groupConfig.getRules().getField()) {
							String fieldName = fieldConfig.getName();
							String fieldCat = fieldConfig.getCategory();
							ValidationRuleKey fieldKey = new ValidationRuleKey(fieldCat, fieldName).withGroupName(groupName);
							for (Rule ruleConfig : fieldConfig.getRule() ) {
								configRule(valGroup, fieldKey, ruleConfig);								
							}							
						}
					}
				}
			}
			return validator;
		}

	}

	synchronized public void commitValidationRuleConfiguration() throws Exception {
		if (!validatorsStageArea.isEmpty()) {
			int stageSize = validatorsStageArea.size();
			validators.clear();
			validators.putAll(validatorsStageArea);
			validatorsStageArea.clear();
			logger.info("{} All {} staged validate rules were committed", NAME, stageSize);
		}
	}

	synchronized public void unstageValidationRuleConfiguration() {
		if (!validatorsStageArea.isEmpty()) {
			validatorsStageArea.clear();
			logger.info("{} All staged validate rules cleared", NAME);
		}
	}

	synchronized public void cleanup() {
		validatorsStageArea.clear();
		validators.clear();
	}

	protected String validateDocumentPropsSet(String alias, DocumentPropertiesValidator.ValidationDataSetContext input, boolean silent) throws Exception {
		String resultStr = "";
		DocumentPropertiesValidator validator = validators.get(alias);
		if (validator == null) {
			throw new Exception("Validation rules for alias:" + alias + " cannot be found.");
		}
		ValidationResult result = validator.validate(input);
		if (!result.isValid()) {
			if (silent) {
				resultStr = result.toXMLString("ValidationResult", getConfigNamespace());
			} else {
				throw new Exception(result.toString());
			}
		} else {
			resultStr = result.toXMLString("ValidationResult", getConfigNamespace());
		}
		return resultStr;
	}

	public String validateDocumentProps(String jobID, String documentID, String alias, boolean silent) throws Exception {
		initializeValidatorManager();
		Document doc = documentResourceManager.fetchDocument(jobID, documentID);
		if (doc == null) {
			throw new Exception("Document with ID:" + documentID + " cannot be fetched");
		}
		DocumentPropertiesValidator.ValidationDataSetContext context = DocumentPropertiesValidator.createValidationContext(doc.getProperties().asDocumentPropertySet())
				.withContext("jobID", jobID)
				.withContext("documentID", documentID)
				.withContext("alias", alias);

		return validateDocumentPropsSet(alias, context, silent);
	}

	public String validateDocumentProps(String jobID, DocumentProperties inputProps, String alias, boolean silent) throws Exception {
		if (inputProps == null) {
			throw new Exception("Document Properties need to be provided");
		}
		initializeValidatorManager();		
		DocumentPropertiesValidator.ValidationDataSetContext context = DocumentPropertiesValidator.createValidationContext(inputProps.asDocumentPropertySet())
				.withContext("jobID", jobID)
				.withContext("alias", alias);
		return validateDocumentPropsSet(alias, context, silent);
	}

	public String validateDocumentPropsArray(String jobID, String alias, String[] inputProps, boolean silent) throws Exception {
		if (inputProps == null) {
			throw new Exception("Document Properties need to be provided");
		}
		initializeValidatorManager();		
		DocumentPropertySet<DocumentProperty> inputPropSet = DocumentPropertyUtils.parsePropertyArray(inputProps);
		DocumentPropertiesValidator.ValidationDataSetContext context = DocumentPropertiesValidator.createValidationContext(inputPropSet)
				.withContext("jobID", jobID)
				.withContext("alias", alias);

		return validateDocumentPropsSet(alias, context, silent);
	}
}
