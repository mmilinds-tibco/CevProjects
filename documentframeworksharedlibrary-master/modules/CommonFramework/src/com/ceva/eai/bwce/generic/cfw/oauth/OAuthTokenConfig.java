package com.ceva.eai.bwce.generic.cfw.oauth;

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;


public class OAuthTokenConfig implements Serializable {

	private static final long serialVersionUID = 1L;
	protected static final String PROP_HTTPMETHOD = "httpMethod";
	protected static final String PROP_HOST = "host";
	protected static final String PROP_TIMEOUT = "timeoutMS";
	protected static final String PROP_EXPIRY_SLACK = "defaultExpirySlackMS";
	protected static final String PROP_REQ_CONTENTTYPE = "requestContentType";
	protected static final String PROP_USE_AUTHHEADER = "useAuthHeader";
	protected static final String PROP_USE_FORMFIELD = "useFormField";
	protected static final String PROP_USE_PROXY = "useProxy";
	protected static final String PROP_CLIENTID = "clientID";
	protected static final String PROP_CLIENTSECRET = "clientSecret";
	protected static final String PROP_RESOURCEURI = "resourceURI";
	protected static final String PROP_PARAMS_PREFIX = "TokenParams";

	private String httpMethod = "POST";
	private String host;
	private int timeoutMS = 30000;
	private int defaultExpirySlackMS = 30000;
	private String requestContentType;
	private boolean useAuthHeader = false;
	private boolean useFormField = true;
	private boolean useProxy = false;
	private String clientID;
	private String clientSecret;
	private String resourceURI;
	private String proxyURL;
	private int retries;
	private int retryDelayMS;
	private Map<String, String> tokenParams = new TreeMap<>();

	public String getHttpMethod() {
		return httpMethod;
	}

	public void setHttpMethod(String httpMethod) {
		this.httpMethod = httpMethod;
	}

	public String getHost() {
		return host;
	}

	public void setHost(String host) {
		this.host = host;
	}

	public int getTimeoutMS() {
		return timeoutMS;
	}

	public void setTimeoutMS(int timeoutMS) {
		this.timeoutMS = timeoutMS;
	}

	public int getDefaultExpirySlackMS() {
		return defaultExpirySlackMS;
	}

	public void setDefaultExpirySlackMS(int defaultExpirySlackMS) {
		this.defaultExpirySlackMS = defaultExpirySlackMS;
	}

	public String getRequestContentType() {
		return requestContentType;
	}

	public void setRequestContentType(String requestContentType) {
		this.requestContentType = requestContentType;
	}

	public boolean isUseAuthHeader() {
		return useAuthHeader;
	}

	public void setUseAuthHeader(boolean useAuthHeader) {
		this.useAuthHeader = useAuthHeader;
	}

	public boolean isUseFormField() {
		return useFormField;
	}

	public void setUseFormField(boolean useFormField) {
		this.useFormField = useFormField;
	}

	public boolean isUseProxy() {
		return useProxy;
	}

	public void setUseProxy(boolean useProxy) {
		this.useProxy = useProxy;
	}

	public String getClientID() {
		return clientID;
	}

	public void setClientID(String clientID) {
		this.clientID = clientID;
	}

	public String getClientSecret() {
		return clientSecret;
	}

	public void setClientSecret(String clientSecret) {
		this.clientSecret = clientSecret;
	}

	public String getResourceURI() {
		return resourceURI;
	}

	public void setResourceURI(String resourceURI) {
		this.resourceURI = resourceURI;
	}

	public Map<String, String> getTokenParams() {
		return tokenParams;
	}

	public void setTokenParams(Map<String, String> tokenParams) {
		this.tokenParams.putAll(tokenParams);
	}
	
	public void setProxyURL(String proxyURL) {
		this.proxyURL = proxyURL;
	}
	
	public String getProxyURL() {
		return proxyURL;
	}
	
	public void setRetries(int retries) {
		this.retries = retries;
	}
	public int getRetries() {
		return retries;
	}
	
	public void setRetryDelayMS(int retryDelayMS) {
		this.retryDelayMS = retryDelayMS;
	}
	
	public int getRetryDelayMS() {
		return retryDelayMS;
	}
	
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		
		sb.append("method:").append(httpMethod).append(",");
		sb.append("host:").append(host).append(",");
		sb.append("timeoutMS:").append(timeoutMS).append(",");
		sb.append("defaultExpirySlackMS:").append(defaultExpirySlackMS).append(",");
		sb.append("requestContentType:").append(requestContentType).append(",");
		sb.append("useAuthHeader:").append(useAuthHeader).append(",");
		sb.append("useFormField:").append(useFormField).append(",");
		sb.append("useProxy:").append(useProxy).append(",");
		sb.append("proxyURL:").append(proxyURL).append(",");		
		sb.append("clientID:").append(clientID).append(",");
		sb.append("clientSecret:").append(clientSecret).append(",");
		sb.append("resourceURI:").append(resourceURI).append(",");
		sb.append("retries:").append(retries).append(",");
		sb.append("retryDelayMS:").append(retryDelayMS).append(",");
		tokenParams.entrySet().forEach(t-> {
			sb.append("param, name:")
			.append(t.getKey()).append(":")
			.append(t.getValue()).append(",");
		});
		return sb.toString();				
	}
}
