package com.ceva.eai.bwce.generic.cfw.businessrules.extractor;

import java.util.Map;

import org.apache.commons.jxpath.JXPathContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.businessrules.BusinessRuleMapListResults;
import com.ceva.eai.bwce.generic.cfw.utils.template.TemplateUtil;

public class BusinessRuleMapListExtractor<K, V> {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + BusinessRuleMapListExtractor.class.getSimpleName() + "]";
	private final BusinessRuleMapListResults<K, V> results;
	private Map<String, String> varMap;
	private TemplateUtil templateUtil;

	public BusinessRuleMapListExtractor(BusinessRuleMapListResults<K, V> results) {
		this.results = results;
	}

	public void setTemplateUtil(TemplateUtil templateUtil) {
		this.templateUtil = templateUtil;
	}

	public void setVariableMap(Map<String, String> varMap) {
		this.varMap = varMap;
	}

	public BusinessRuleMapListResults<K, V> getResults() {
		return results;
	}

	public String extractResult(final String rExpression) throws Exception {
		JXPathContext jxcontext = JXPathContext.newContext(this);
		jxcontext.setFunctions(BusinessRuleFunctionResolver.getXPathFunctionLibrary());
		if (varMap != null && !varMap.isEmpty()) {
			varMap.entrySet().forEach(entry -> {
				String key = entry.getKey();
				String value = entry.getValue();
				jxcontext.getVariables().declareVariable(key, value);
				logger.debug("Added xpath variable {}:{}", key, value);
			});
		}
		String xpathQry = rExpression;
		if (templateUtil != null) {
			xpathQry = templateUtil.changeMacros(rExpression, varMap);
		}
		logger.debug("Evaluating xpath: {}", xpathQry);
		return (String) jxcontext.getValue(xpathQry);
	}
}
