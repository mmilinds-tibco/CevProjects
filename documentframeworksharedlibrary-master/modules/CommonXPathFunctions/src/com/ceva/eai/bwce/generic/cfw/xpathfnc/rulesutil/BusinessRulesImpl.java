package com.ceva.eai.bwce.generic.cfw.xpathfnc.rulesutil;

import com.ceva.eai.bwce.generic.cfw.businessrules.proxy.BusinessRulesFunctionInterface;
import com.ceva.eai.bwce.generic.cfw.xpathfnc.utils.GlobalInstanceUtility;
import com.tibco.xml.cxf.common.annotations.XPathFunction;
import com.tibco.xml.cxf.common.annotations.XPathFunctionGroup;
import com.tibco.xml.cxf.common.annotations.XPathFunctionParameter;

@XPathFunctionGroup(category = "Ceva Rules Utils", prefix = "rulesutil", namespace = "urn:ceva:eai:bwce:cfw:doc:xpathfnc:rulesutil", helpText = "Ceva Rules functions")
public class BusinessRulesImpl {

	private BusinessRulesFunctionInterface retrieveBusinessRulesFunctionImpl(ConfigurationKeys configKeys) {
		BusinessRulesFunctionInterface brfi;
		try {
			Object jgi = GlobalInstanceUtility.retrieveJavaGlobalInstanceObject(configKeys.javaGlobalSharedResourceName,
					configKeys.applicationName, configKeys.applicationVersion);
			if (jgi == null || !(jgi instanceof BusinessRulesFunctionInterface)) {
				throw new RuntimeException("BusinessRules implementation cannot be found");
			}
			brfi = (BusinessRulesFunctionInterface) jgi;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return brfi;
	}

	private class ConfigurationKeys {
		private String javaGlobalSharedResourceName;
		private String applicationName;
		private String applicationVersion;
		private String jobID = "";
		private String requestID = "";

		public ConfigurationKeys(String configurationKey) {
			String[] configParts = configurationKey.split("~");
			if (configParts.length < 3) {
				throw new RuntimeException("Rules configuration key is not complete");
			}
			this.javaGlobalSharedResourceName = configParts[0];
			this.applicationName = configParts[1];
			this.applicationVersion = configParts[2];
			if (configParts.length >= 4) {
				this.jobID = configParts[3];
			}
			if (configParts.length >= 5) {
				this.requestID = configParts[4];
			}
		}

		public String toFullKey() {
			StringBuilder sb = new StringBuilder();
			sb.append(javaGlobalSharedResourceName).append('~');
			sb.append(applicationName).append('~');
			sb.append(applicationVersion).append('~');
			sb.append(jobID).append('~');
			sb.append(requestID);
			return sb.toString();
		}

		public String toRequestKey() {
			StringBuilder sb = new StringBuilder();
			sb.append(jobID).append('~');
			sb.append(requestID);
			return sb.toString();
		}

	}

	private ConfigurationKeys getConfigKeys(String configurationKey) {
		return new ConfigurationKeys(configurationKey);
	}

	@XPathFunction(helpText = "Initialise the ruleEngine with given configuration and rule name. Use the generate request id for other request functions ", parameters = {
			@XPathFunctionParameter(name = "configuration", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "jobID", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "ruleName", optional = false, optionalValue = "") })
	public String initRequest(final String configuration, final String jobID, final String ruleName) {
		ConfigurationKeys configurationKeys = getConfigKeys(configuration);
		String requestID = retrieveBusinessRulesFunctionImpl(configurationKeys).initRequest(jobID, ruleName);
		configurationKeys.jobID = jobID;
		configurationKeys.requestID = requestID;
		return configurationKeys.toFullKey();
	}

	@XPathFunction(helpText = "Set context argument for the rule request with given key (from initRequest)", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "name", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = "") })
	public String setContext(final String key, String name, String value) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).setContext(configurationKeys.toRequestKey(), name,
				value);
	}

	@XPathFunction(helpText = "Set rule request argument for rule request with given request key (from initRequest)", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "name", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = "") })
	public String setArgument(final String key, final String name, final String value) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).setArgument(configurationKeys.toRequestKey(), name,
				value);
	}

	@XPathFunction(helpText = "Execute the rule request with given request key (from initRequest)", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""), })
	public String executeRequest(final String key) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return Boolean.toString(
				retrieveBusinessRulesFunctionImpl(configurationKeys).executeRequest(configurationKeys.toRequestKey()));
	}

	@XPathFunction(helpText = "Return the result of rule response for given request key (from initRequest) for current row position and result name", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "name", optional = false, optionalValue = "") })
	public String getResult(final String key, final String name) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).getResult(configurationKeys.toRequestKey(), name);
	}

	@XPathFunction(helpText = "Return the full result as xml with given nodeName as root element for request with specified key (from initRequest)", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "nodeName", optional = false, optionalValue = "") })
	public String getResultAsXML(final String key, final String nodeName) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).getResultAsXML(configurationKeys.toRequestKey(),
				nodeName);
	}

	@XPathFunction(helpText = "Return the full results for request with specified key (from initRequest) with given value and result delimiters", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "valueDelimiter", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "resultDelimiter", optional = false, optionalValue = "") })
	public String getResultDelimited(final String key, final String valueDelimiter, final String resultDelimiter) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).getResultDelimited(configurationKeys.toRequestKey(),
				valueDelimiter, resultDelimiter);
	}

	@XPathFunction(helpText = "Return result names for request with specified key (from initRequest) with given delimiter", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "delimiter", optional = false, optionalValue = "") })
	public String getResultNamesDelimited(final String key, final String delimiter) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys)
				.getResultNamesDelimited(configurationKeys.toRequestKey(), delimiter);
	}

	@XPathFunction(helpText = "Return result names for request with specified key (from initRequest) delimited with ','", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = "") })
	public String getResultNames(final String key) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).getResultNames(configurationKeys.toRequestKey());
	}

	@XPathFunction(helpText = "Return delimited results for request with specified key (from initRequest). Name/value delimited by '=', columns delimited by ',' and rows delimited by '|' ", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = "") })
	public String getResults(final String key) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).getResults(configurationKeys.toRequestKey());
	}

	@XPathFunction(helpText = "Return delimited results for request with specified key (from initRequest) with specified name/value, column and row Delimiter", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "valueDelimiter", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "resultDelimiter", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "rowDelimiter", optional = false, optionalValue = "") })
	public String getResultsDelimited(final String key, final String valueDelimiter, final String resultDelimiter,
			final String rowDelimiter) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys)
				.getResultsDelimited(configurationKeys.toRequestKey(), valueDelimiter, resultDelimiter, rowDelimiter);
	}

	@XPathFunction(helpText = "Return result(s) for request with provided key (from initRequest) and given evaluation expression", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "expression", optional = false, optionalValue = "") })
	public String getResultWithExpression(final String key, final String expression) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys)
				.getResultWithExpression(configurationKeys.toRequestKey(), expression);
	}

	@XPathFunction(helpText = "Return complete result set in xml for request with provided key (from initRequest). Rootname 'results' and child node-name as 'result' ", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = "") })
	public String getResultsAsXML(final String key) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).getResultsAsXML(configurationKeys.toRequestKey());
	}

	@XPathFunction(helpText = "Return complete result set in xml for request for specified key (from initRequest) with given rootName and nodeName", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "rootName", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "nodeName", optional = false, optionalValue = "") })
	public String getResultsAsXMLExt(final String key, final String rootName, final String nodeName) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).getResultsAsXMLExt(configurationKeys.toRequestKey(),
				rootName, nodeName);
	}

	@XPathFunction(helpText = "Remove the rule request and response with given request key from the process stack", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = "") })
	public boolean removeRequest(final String key) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).removeRequest(configurationKeys.toRequestKey());
	}

	@XPathFunction(helpText = "Clear the process for rule requests", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = "") })
	public boolean clearProcess(final String key) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).clearProcess(configurationKeys.jobID);
	}

	@XPathFunction(helpText = "Return total number of rows for rule response with given request key", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = "") })
	public int getRowCount(final String key) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).getRowCount(configurationKeys.toRequestKey());
	}

	@XPathFunction(helpText = "Return row numbers for rule response with given request key, delimited with ','", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = "") })
	public String getRowNumbers(final String key) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).getRowNumbers(configurationKeys.toRequestKey());

	}

	@XPathFunction(helpText = "Return row numbers for rule response with given request key and delimited with give separator", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "delimiter", optional = false, optionalValue = "") })
	public String getDelimitedRowNumbers(final String key, final String delimiter) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys)
				.getDelimitedRowNumbers(configurationKeys.toRequestKey(), delimiter);
	}

	@XPathFunction(helpText = "Return the current row number for rule response for given request key", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = "") })
	public int getRowNumber(final String key) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).getRowNumber(configurationKeys.toRequestKey());
	}

	@XPathFunction(helpText = "Set pointer to the specified row in rule response for given request key", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "rowNumber", optional = false, optionalValue = "") })
	public int setRowNumber(final String key, int rowNumber) {
		ConfigurationKeys configurationKeys = getConfigKeys(key);
		return retrieveBusinessRulesFunctionImpl(configurationKeys).setRowNumber(configurationKeys.toRequestKey(),
				rowNumber);
	}
}
