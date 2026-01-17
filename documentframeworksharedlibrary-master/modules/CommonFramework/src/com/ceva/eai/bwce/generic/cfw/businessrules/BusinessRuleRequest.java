package com.ceva.eai.bwce.generic.cfw.businessrules;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.businessrules.extractor.BusinessRuleResponseExtractor;
import com.ceva.eai.bwce.generic.cfw.businessrules.extractor.BusinessRuleResponseExtractor.ResultExpression;
import com.ceva.eai.bwce.generic.cfw.businessrules.model.BusinessRule;
import com.ceva.eai.bwce.generic.cfw.businessrules.model.PropertiesType;
import com.ceva.eai.bwce.generic.cfw.businessrules.model.PropertyExpressionType;
import com.ceva.eai.bwce.generic.cfw.businessrules.model.Response.Namespaces;
import com.ceva.eai.bwce.generic.cfw.businessrules.model.Response.ResultExpressions;
import com.ceva.eai.bwce.generic.cfw.http.BasicAuthentication;
import com.ceva.eai.bwce.generic.cfw.http.ContentProvider;
import com.ceva.eai.bwce.generic.cfw.http.HttpClient;
import com.ceva.eai.bwce.generic.cfw.http.HttpClientFault;
import com.ceva.eai.bwce.generic.cfw.http.HttpClientRequest;
import com.ceva.eai.bwce.generic.cfw.http.HttpClientResponse;
import com.ceva.eai.bwce.generic.cfw.http.HttpProxy;
import com.ceva.eai.bwce.generic.cfw.http.RequestSettings;
import com.ceva.eai.bwce.generic.cfw.http.RetryPolicyArgument;
import com.ceva.eai.bwce.generic.cfw.http.TransportHeader;
import com.ceva.eai.bwce.generic.cfw.http.TransportRetryPolicy;
import com.ceva.eai.bwce.generic.cfw.utils.io.UrlValidator;
import com.ceva.eai.bwce.generic.cfw.utils.serialize.ObjectToStringBuilder;
import com.ceva.eai.bwce.generic.cfw.utils.template.TemplateUtil;

import freemarker.template.Configuration;
import freemarker.template.Template;

public class BusinessRuleRequest {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + BusinessRuleRequest.class.getSimpleName() + "]";
	private final String ID;
	private final BusinessRule rule;
	private final BusinessRuleManagerGlobalInstance rulesManager;
	private final TemplateUtil templateUtil = TemplateUtil.getInstance("$[", "]");
	private Map<String, String> contextMap = new HashMap<>();
	private Map<String, String> argsMap = new HashMap<>();
	private Map<String, String> nsMap = new HashMap<>();
	private Map<String, String> headerMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
	private final BusinessRuleMapListResults<String, String> results = new BusinessRuleMapListResults<>();

	public BusinessRuleRequest(BusinessRuleManagerGlobalInstance brmgi, BusinessRule rule) {
		this.ID = UUID.randomUUID().toString();
		this.rule = rule;
		this.rulesManager = brmgi;
	}

	public String getID() {
		return ID;
	}

	public BusinessRuleRequest setContext(String name, String value) {
		contextMap.put(name, value);
		return this;
	}

	private Map<String, String> getContext() {
		if (contextMap.isEmpty()) {
			PropertiesType context = rule.getRequest().getContext();
			if (context != null) {
				context.getProperty().forEach((prop) -> {
					contextMap.put(prop.getName(), prop.getValue());
				});
			}
		}
		return contextMap;
	}

	private Map<String, String> getArguments() {
		if (argsMap.isEmpty()) {
			PropertiesType args = rule.getRequest().getArguments();
			if (args != null) {
				args.getProperty().forEach((prop) -> {
					argsMap.put(prop.getName(), prop.getValue());
				});
			}
		}
		return argsMap;
	}

	public BusinessRuleRequest setArgument(String name, String value) {
		argsMap.put(name, value);
		return this;
	}

	public BusinessRuleMapListResults<String, String> getResults() {
		return results;
	}

	public Map<String, String> getNamespaces() {
		if (nsMap.isEmpty()) {
			Namespaces namespaces = rule.getResponse().getNamespaces();
			if (namespaces != null) {
				namespaces.getNamespace().forEach((ns) -> {
					nsMap.put(ns.getPrefix(), ns.getValue());
				});
			}
		}
		return nsMap;
	}

	private Map<String, String> getHeaders() {
		if (headerMap.isEmpty()) {
			PropertiesType headers = rule.getRequest().getHeaders();
			if (headers != null) {
				headers.getProperty().forEach((prop) -> {
					headerMap.put(prop.getName(), prop.getValue());
				});
			}
		}
		return headerMap;
	}

	private String getRequest() throws Exception {
		Configuration templateConfig = rulesManager.getTemplateConfiguration();
		Map<String, Map<String, String>> templateArgs = new HashMap<>();
		templateArgs.put("Context", templateUtil.changeMacros(getContext()));
		templateArgs.put("Arguments", templateUtil.changeMacros(getArguments()));
		String myTemplateName = rule.getRequest().getTemplateName();
		if (myTemplateName == null || myTemplateName.length() == 0) {
			myTemplateName = rule.getAlias() + ".ftlh";
		}
		Template tmplt = templateConfig.getTemplate(myTemplateName);
		StringWriter serviceRequestWriter = new StringWriter();
		tmplt.process(templateArgs, serviceRequestWriter);
		String serviceRequest = serviceRequestWriter.toString();
		logger.debug("BusinessRules request payload:{}", serviceRequest);
		return serviceRequest;
	}

	private boolean isCaching() {
		return rule.getRequest().getCacheName() != null && !rule.getRequest().getCacheName().isEmpty();
	}

	private String getCacheKey() throws Exception {
		StringBuilder cacheKey = new StringBuilder();
		cacheKey.append(rule.getAlias()).append("~~");
		cacheKey.append(rule.getVersion()).append("~~");
		getArguments().entrySet().forEach((entry) -> {
			String name = entry.getKey();
			// if (isKeyName(name)) {
			String value = entry.getValue();
			cacheKey.append(name).append("==").append(value).append("~~");
			// }
		});
		return cacheKey.toString();
	}

	@SuppressWarnings("unchecked")
	private BusinessRuleMapListResults<String, String> getFromCache() throws Exception {
		BusinessRuleMapListResults<String, String> results = null;
		if (isCaching()) {
			String cacheName = rule.getRequest().getCacheName();
			results = rulesManager.getCacheResourceManager().retrieveObjectFromCache(cacheName, getCacheKey(),
					BusinessRuleMapListResults.class);
			if (results != null) {
				results.setCurrentRowNumber(0);
				if (logger.isDebugEnabled()) {
					logger.debug("Retrieved from cache {}:{}={}", cacheName, getCacheKey(), results);
				}
			}
		}
		return results;
	}

	private void putToCache(BusinessRuleMapListResults<String, String> result) throws Exception {
		if (result != null && isCaching()) {
			String cacheName = rule.getRequest().getCacheName();
			rulesManager.getCacheResourceManager().storeObjectInCache(cacheName, getCacheKey(), result,
					BusinessRuleMapListResults.class);
			if (logger.isDebugEnabled()) {
				logger.debug("Added to cache {}: {}={}", cacheName, getCacheKey(), result);
			}
		}
	}

	private String getContext(String name, String dflt) {
		String result;
		result = contextMap.getOrDefault(name, dflt);
		if (logger.isDebugEnabled()) {
			logger.debug("*** getContext: {} [{}] -> {} ", name, dflt, result);
		}
		return result;
	}

	private Map<String, String> getLookupMap() {
		HashMap<String, String> result = new HashMap<>();
		result.putAll(getContext());
		result.putAll(getArguments());
		result.entrySet().forEach(entry -> {
			String key = entry.getKey();
			String value = entry.getValue();
			if (value != null) {
				String newValue = templateUtil.changeMacros(value, getHeaders());
				if (newValue != null && !newValue.equals(value)) {
					result.put(key, newValue);
					logger.debug("Property with name:{} change value from {} to {}", key, value, newValue);
				}
			}
		});
		result.put("CurrentRuleAlias", rule.getAlias());
		return result;
	}

	private List<TransportHeader> getFinalHeaders(Map<String, String> lookupMap) {
		Map<String, String> finalHeaders = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		getHeaders().entrySet().forEach((entry) -> {
			String name = entry.getKey();
			String value = templateUtil.changeMacros(entry.getValue(), lookupMap);
			finalHeaders.put(name, value);
		});
		List<TransportHeader> transportHeaders = new ArrayList<>();
		finalHeaders.entrySet().forEach((entry) -> {
			String name = entry.getKey();
			String value = entry.getValue();
			TransportHeader hdr = new TransportHeader();
			hdr.setName(name);
			hdr.setValue(value);
			transportHeaders.add(hdr);
		});
		return transportHeaders;
	}

	private Map<String, ResultExpression> getResultExpressionMap() {
		Map<String, ResultExpression> expressionMap = new HashMap<>();
		ResultExpressions re = rule.getResponse().getResultExpressions();
		if (re != null) {
			List<PropertyExpressionType> expressionList = re.getExpression();
			if (expressionList != null) {
				expressionList.forEach((exp) -> {
					ResultExpression rexp = new BusinessRuleResponseExtractor.ResultExpression().setName(exp.getName())
							.setExpression(exp.getValue()).setExpressionType(exp.getExpressionType())
							.setDeflt(exp.getDefault());
					expressionMap.put(exp.getName(), rexp);
				});
			}
		}
		return expressionMap;
	}

	private TransportRetryPolicy getTransportRetryPolicy() {
		TransportRetryPolicy retryPolicy = new TransportRetryPolicy();
		String retryAlgorithm = Optional.ofNullable(rule.getRequest()
				.getRetryPolicy()
				.getPolicyAlgorithmName())
				.orElse(TransportRetryPolicy.RetryPolicyAlgorithm.GENERIC.name());
		retryPolicy.setRetryPolicy(retryAlgorithm);
		if (rule.getRequest().getRetryPolicy().getArguments() != null) {
			List<RetryPolicyArgument> policyArgList = new ArrayList<>();
			rule.getRequest().getRetryPolicy().getArguments().getProperty().forEach(p -> {
				String value = p.getValue();
				if (value!=null) {
					if (value.contains(",")) {
						String[] values = value.split(",");
						RetryPolicyArgument parg = new RetryPolicyArgument().withName(p.getName()).withValues(Arrays.asList(values));
						policyArgList.add(parg);						
					} else {
						RetryPolicyArgument parg = new RetryPolicyArgument().withName(p.getName()).withValue(p.getValue());
						policyArgList.add(parg);						
					}
				}
			});
			retryPolicy.setRetryPolicyArgument(policyArgList);
		}
		return retryPolicy;
	}

	public void invokeService() throws Exception {
		try {
			String myUrl = null;
			Map<String, String> lookupMap = null;
			BusinessRuleMapListResults<String, String> response = getFromCache();
			if (response == null) {
				if (lookupMap == null) {
					lookupMap = getLookupMap();
				}
				if (myUrl == null) {
					myUrl = templateUtil.changeMacros(rule.getRequest().getURL().getValue(), lookupMap);
				}
				if (!UrlValidator.isValid(myUrl)) {
					throw new Exception(String.format("Url %s for rule %s is not valid", myUrl, rule.getAlias()));
				}
				logger.debug("Making HTTP call for rule {} key: {} to url:{}", rule.getAlias(), getCacheKey(), myUrl);
				HttpClient httpClient = new HttpClient();
				httpClient.setEngine("apachehc");
				HttpClientRequest httpClientReq = new HttpClientRequest();
				httpClientReq.setBaseURL(myUrl);
				if (rule.getRequest().getProxyURL() != null) {
					HttpProxy proxy = new HttpProxy();
					proxy.setProxyURL(getContext("ProxyURL", rule.getRequest().getProxyURL().getValue()));
					proxy.setUserName(getContext("ProxyUserName", rule.getRequest().getProxyURL().getUserName()));
					proxy.setPassword(getContext("ProxyPassword", rule.getRequest().getProxyURL().getPassWord()));
					httpClientReq.setHttpProxy(proxy);
				}
				if (rule.getRequest().getURL().getUserName() != null) {
					BasicAuthentication auth = new BasicAuthentication();
					auth.setUserName(getContext("Username", rule.getRequest().getURL().getUserName()));
					auth.setPassword(getContext("Password", rule.getRequest().getURL().getPassWord()));
					auth.setNonPreemptive(Boolean.valueOf(getContext("NonPreemptive", "false")));
					httpClientReq.setBasicAuthentication(auth);
				}
				httpClientReq.setHttpMethod(getContext("Method", "POST"));
				RequestSettings reqSettings = new RequestSettings();
				int conntimeout = Optional.ofNullable(rule).map(r -> r.getRequest()).map(req -> req.getURL())
						.map(url -> url.getConnectTimeoutMs()).orElse(60000);
				int reqtimeout = Optional.ofNullable(rule).map(r -> r.getRequest()).map(req -> req.getURL())
						.map(url -> url.getReadTimeoutMs()).orElse(60000);
				reqSettings.setConnectionTimeoutMS(conntimeout);
				reqSettings.setRequestTimeoutMS(reqtimeout);
				reqSettings.setDisableChunking(Boolean.valueOf(getContext("DisableChunking", "false")));
				if (rule.getRequest().getRetryPolicy() != null) {
					TransportRetryPolicy retryPolicy = getTransportRetryPolicy();
					reqSettings.setRetryPolicy(retryPolicy);
				}
				httpClientReq.setRequestSettings(reqSettings);
				httpClientReq.getRequestHeaders().setContentType(getContext("Content-Type", "application/json"));
				httpClientReq.getRequestHeaders().setTransportHeader(getFinalHeaders(lookupMap));
				ContentProvider cp = new ContentProvider();
				cp.setContentText(getRequest());
				cp.setContentType(getContext("Content-Type", "application/json"));
				httpClientReq.setContent(cp);
				httpClient.setRequest(httpClientReq);
				httpClient.invoke();
				if (!httpClient.isSuccess()) {
					HttpClientFault fault = (HttpClientFault) httpClient.getFault();
					throw new Exception(String.format("Unable to execute rule for %s , fault:%s", rule.getAlias(),
							ObjectToStringBuilder.buildString(fault)));
				}

				HttpClientResponse httpResponse = (HttpClientResponse) httpClient.getResponse();
				String statusCode = httpResponse.getStatusCode();
				String statusText = httpResponse.getStatusText();
				String responsePayload = httpResponse.getContent().getContentText();
				if (logger.isDebugEnabled()) {
					logger.debug("Lookup for rule {}, result: [{}]{} : {}", rule.getAlias(), statusCode, statusText,
							responsePayload);
				}
				int statusCodeInt = Integer.parseInt(statusCode);
				if (statusCodeInt > 299) {
					throw new Exception(String.format("Lookup for rule %s, error: [%s]%s : %s", rule.getAlias(),
							statusCode, statusText, responsePayload));
				}

				String responseContentType = httpResponse.getContent().getContentType();
				if (responseContentType == null || responseContentType.length() == 0) {
					responseContentType = httpResponse.getResponseHeaders().getContentType();
				}

				BusinessRuleResponseExtractor extractor = new BusinessRuleResponseExtractor();
				extractor.setTemplateUtil(templateUtil);
				extractor.setVariableMap(lookupMap);

				String loopExpr = Optional.ofNullable(rule).map(r -> r.getResponse()).map(e -> e.getResultExpressions())
						.map(l -> l.getLoopExpression()).orElse("");
				if (!loopExpr.isEmpty()) {
					response = extractor.extractRepeatingResults(responsePayload, responseContentType, "Result",
							loopExpr, getResultExpressionMap());
				} else {
					response = extractor.extractResults(responsePayload, responseContentType, getResultExpressionMap());
				}
				putToCache(response);
			}
			this.results.getResults().addAll(response.getResults());
		} catch (Exception e) {
			logger.error("Error occurred on business rule invocation: {}", e.getMessage(), e);
			throw e;
		}
	}

}
