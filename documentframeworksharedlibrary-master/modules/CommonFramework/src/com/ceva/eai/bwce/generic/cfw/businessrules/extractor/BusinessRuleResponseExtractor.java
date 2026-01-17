package com.ceva.eai.bwce.generic.cfw.businessrules.extractor;

import java.util.Iterator;
import java.util.Map;

import org.apache.commons.jxpath.JXPathContext;
import org.apache.commons.jxpath.Pointer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.businessrules.BusinessRuleMapListResults;
import com.ceva.eai.bwce.generic.cfw.utils.template.TemplateUtil;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.StaxContentToMapConverter;

public class BusinessRuleResponseExtractor {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + BusinessRuleResponseExtractor.class.getSimpleName() + "]";
	private Map<String, String> varMap;
    private TemplateUtil templateUtil;

    public void setTemplateUtil(TemplateUtil templateUtil) {
        this.templateUtil = templateUtil;
    }

    public void setVariableMap(Map<String, String> varMap) {
        this.varMap = varMap;
    }
    
    private Map<String,Object> getContentMap(final String contentString, final String contentType, final String rootName) throws Exception {
    	Map<String,Object> contentMap;
        StaxContentToMapConverter converter = new StaxContentToMapConverter();
        if (contentType.toLowerCase().contains("json")) {
        	contentMap = converter.parseJson(contentString, rootName);
        } else {
        	contentMap = converter.parseXml(contentString);
        }
        logger.debug("Converted content map {}:", contentMap);
        return contentMap;    	
    }
    
    public String extractResult(final String contentString, final String contentType, final String rExpression) throws Exception {
    	Map<String,Object> contentMap = getContentMap(contentString, contentType, null);        
        JXPathContext jxcontext = JXPathContext.newContext(contentMap);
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
    
    public BusinessRuleMapListResults<String, String> extractRepeatingResults(final String contentString,
    		final String contentType,
    		final String rootName,
            final String loopExpression,
            final Map<String, ResultExpression> rExpressions) throws Exception {
    	Map<String,Object> contentMap = getContentMap(contentString, contentType, rootName);        
        JXPathContext jxcontext = JXPathContext.newContext(contentMap);
        jxcontext.setFunctions(BusinessRuleFunctionResolver.getXPathFunctionLibrary());
        if (varMap != null && !varMap.isEmpty()) {
            varMap.entrySet().forEach(entry -> {
                String key = entry.getKey();
                String value = entry.getValue();
                jxcontext.getVariables().declareVariable(key, value);
                logger.debug("Added xpath variable {}:{}", key, value);
            });
        }
        BusinessRuleMapListResults<String, String> results = new BusinessRuleMapListResults<>();
        Iterator<?> ittLoop = jxcontext.iteratePointers(loopExpression);
        while (ittLoop.hasNext()) {
            Pointer p = (Pointer) ittLoop.next();
            BusinessRuleMapListResults<String,String>.MapListResult result = results.addResult();
            Map<String, String> values = result.getResult();
            for (Map.Entry<String, ResultExpression> entry : rExpressions.entrySet()) {
                String alias = entry.getKey();
                ResultExpression expr = entry.getValue();
                String xpathQry = expr.getExpression();
                if (xpathQry != null && xpathQry.length() > 0) {
                    if (templateUtil != null) {
                        xpathQry = templateUtil.changeMacros(xpathQry, varMap);
                    }
                    JXPathContext pxcontext = jxcontext.getRelativeContext(p);
                    logger.debug("Evaluating alias {} within context: {}, xpath: {}", alias, p, xpathQry);
                    Iterator<?> itt = pxcontext.iterate(xpathQry);
                    StringBuilder cValue = new StringBuilder();
                    int i = 0;
                    while (itt.hasNext()) {
                        Object val = itt.next();
                        if (i++ > 0) {
                            cValue.append("||");
                        }
                        cValue.append(val.toString());
                    }
                    String value = cValue.toString();
                    if (value.length() <= 0) {
                        value = expr.getDeflt();
                    }
                    logger.debug("Added result alias {}={}", alias, value);
                    values.put(alias, value);
                }
            }
        }
        return results;
    }

    public BusinessRuleMapListResults<String, String> extractResults(final String contentString,
    		final String contentType, final Map<String, ResultExpression> rExpressions) throws Exception {
    	Map<String,Object> contentMap = getContentMap(contentString, contentType, null);        
        JXPathContext jxcontext = JXPathContext.newContext(contentMap);
        jxcontext.setFunctions(BusinessRuleFunctionResolver.getXPathFunctionLibrary());
        if (varMap != null && !varMap.isEmpty()) {
            varMap.entrySet().forEach(entry -> {
                String key = entry.getKey();
                String value = entry.getValue();
                jxcontext.getVariables().declareVariable(key, value);
                logger.debug("Added xpath variable {}:{}", key, value);
            });
        }

        BusinessRuleMapListResults<String, String> results = new BusinessRuleMapListResults<>();
        Map<String, String> values = results.addResult().getResult();
        rExpressions.entrySet().forEach((entry) -> {
            String alias = entry.getKey();
            ResultExpression expr = entry.getValue();
            String xpathQry = expr.getExpression();
            if (xpathQry != null && xpathQry.length() > 0) {
                if (templateUtil != null) {
                    xpathQry = templateUtil.changeMacros(xpathQry, varMap);
                }
                logger.debug("Evaluating alias {} with xpath: {}", alias, xpathQry);
                Iterator<?> itt = jxcontext.iterate(xpathQry);
                StringBuilder cValue = new StringBuilder();
                int i = 0;
                while (itt.hasNext()) {
                    Object val = itt.next();
                    if (i++ > 0) {
                        cValue.append("||");
                    }
                    cValue.append(val.toString());
                }
                String value = cValue.toString();
                if (value.length() <= 0) {
                    value = expr.getDeflt();
                }
                logger.debug("Added result alias {}={}", alias, value);
                values.put(alias, value);
            }
        });
        return results;
    }
    
    public static class ResultExpression {

        private String name = "";
        private String expression = "";
        private String expressionType = "xpath";
        private String deflt = "";

        public String getDeflt() {
            return deflt;
        }

        public ResultExpression setDeflt(String deflt) {
            this.deflt = deflt;
            return this;
        }

        public String getName() {
            return name;
        }

        public ResultExpression setName(String name) {
            this.name = name;
            return this;
        }

        public String getExpression() {
            return expression;
        }

        public String getExpressionType() {
            return expressionType;
        }

        public ResultExpression setExpressionType(String expressionType) {
            this.expressionType = expressionType;
            return this;
        }

        public ResultExpression setExpression(String expression) {
            this.expression = expression;
            return this;
        }

        public ResultExpression() {
        }
        
    }
    
	public static void main(String[] args) throws Exception {
		String json = "[{\"EUMember\":{\"type\":\"String\",\"value\":\"N\",\"valueInfo\":{}},\"CautionCountry\":{\"type\":\"String\",\"value\":\"Y\",\"valueInfo\":{}},\"EFTAMember\":{\"type\":\"String\",\"value\":\"N\",\"valueInfo\":{}},\"BlockedCountry\":{\"type\":\"String\",\"value\":\"N\",\"valueInfo\":{}}},{\"EUMember\":{\"type\":\"String\",\"value\":\"Y\",\"valueInfo\":{}},\"CautionCountry\":{\"type\":\"String\",\"value\":\"N\",\"valueInfo\":{}},\"EFTAMember\":{\"type\":\"String\",\"value\":\"N\",\"valueInfo\":{}},\"BlockedCountry\":{\"type\":\"String\",\"value\":\"N\",\"valueInfo\":{}}},{\"EUMember\":{\"type\":\"String\",\"value\":\"N\",\"valueInfo\":{}},\"CautionCountry\":{\"type\":\"String\",\"value\":\"N\",\"valueInfo\":{}},\"EFTAMember\":{\"type\":\"String\",\"value\":\"Y\",\"valueInfo\":{}},\"BlockedCountry\":{\"type\":\"String\",\"value\":\"N\",\"valueInfo\":{}}},{\"EUMember\":{\"type\":\"String\",\"value\":\"N\",\"valueInfo\":{}},\"CautionCountry\":{\"type\":\"String\",\"value\":\"N\",\"valueInfo\":{}},\"EFTAMember\":{\"type\":\"String\",\"value\":\"N\",\"valueInfo\":{}},\"BlockedCountry\":{\"type\":\"String\",\"value\":\"N\",\"valueInfo\":{}}}]";
		BusinessRuleResponseExtractor c = new BusinessRuleResponseExtractor();
		ResultExpression re = new ResultExpression();
		re.setName("Member");
		re.setExpression("EUMember/value");
		Map<String,ResultExpression> exprMap = Map.of("Member", re);
		BusinessRuleMapListResults<String, String> results = c.extractRepeatingResults(json, "application/json", "Result", "/Result", exprMap);
		System.out.println(results.toXML("Results", "Result"));
		
	}}
