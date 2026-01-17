package com.ceva.eai.bwce.generic.cfw.oauth;

import java.io.Serializable;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.context.ContextManagerGlobalInstance;
import com.ceva.eai.bwce.generic.cfw.context.GlobalInstanceLocatorUtility;
import com.ceva.eai.bwce.generic.cfw.context.ModulePropertiesUtils;
import com.ceva.eai.bwce.generic.cfw.http.BasicAuthentication;
import com.ceva.eai.bwce.generic.cfw.http.ContentProvider;
import com.ceva.eai.bwce.generic.cfw.http.HttpClient;
import com.ceva.eai.bwce.generic.cfw.http.HttpClientFault;
import com.ceva.eai.bwce.generic.cfw.http.HttpClientRequest;
import com.ceva.eai.bwce.generic.cfw.http.HttpClientResponse;
import com.ceva.eai.bwce.generic.cfw.http.HttpHeaders;
import com.ceva.eai.bwce.generic.cfw.http.HttpProxy;
import com.ceva.eai.bwce.generic.cfw.http.QueryParamField;
import com.ceva.eai.bwce.generic.cfw.http.RequestSettings;
import com.ceva.eai.bwce.generic.cfw.http.TransportHeader;
import com.ceva.eai.bwce.generic.cfw.oauth.OAuthToken.MetaDataType;
import com.ceva.eai.bwce.generic.cfw.utils.serialize.ObjectToStringBuilder;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tibco.bw.palette.shared.java.ModuleProperties;

public class OAuthTokenManagerGlobalInstance implements Serializable {
	private static final long serialVersionUID = -5885208384036411047L;
	private Logger LOGGER = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + OAuthTokenManagerGlobalInstance.class.getSimpleName() + "]";
	private ConcurrentHashMap<String, OAuthToken> tokenStore = new ConcurrentHashMap<>();
	private ConcurrentHashMap<String, OAuthTokenConfig> tokenConfigStore = new ConcurrentHashMap<>();

	private String tokenManagerConfig;
	private String contextManagerGlobalInstanceRef;
	private ContextManagerGlobalInstance contextManager;
	private boolean initialized = false;
	private final Object lock = new Object();
	private String appName;
	private String appVersion;

	@ModuleProperties
	public <K, V> void loadProperties(Map<K, V> moduleProperties) {
		LOGGER.debug(NAME + " setting module properties " + moduleProperties);
		appName = ModulePropertiesUtils.retrieveEnvStringWithDefault(moduleProperties, "BW.APPLICATION.NAME", "");
		appVersion = ModulePropertiesUtils.retrieveEnvStringWithDefault(moduleProperties, "BW.APPLICATION.VERSION", "");
		try {
			initializeTokenManager();
		} catch (Exception e) {
			LOGGER.error(NAME + " Unable to initialize cache manager " + e, e);
		}
	}

	public OAuthTokenManagerGlobalInstance getInstance() throws Exception {
		initializeTokenManager();
		return this;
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

	public OAuthTokenManagerGlobalInstance(String tokenManagerConfig, String contextManagerGlobalInstanceRef) throws Exception {
		LOGGER.info(NAME + String.format(" Initializing token manager: managerConfig:%s, contextManagerJGI:%s", tokenManagerConfig, contextManagerGlobalInstanceRef));
		this.tokenManagerConfig = tokenManagerConfig;
		this.contextManagerGlobalInstanceRef = contextManagerGlobalInstanceRef;
		initializeTokenManager();
		LOGGER.info(NAME + String.format(" Initialized token manager: managerConfig:%s, contextManagerJGI:%s", tokenManagerConfig, contextManagerGlobalInstanceRef));
	}

	synchronized private void initializeTokenManager() throws Exception {
		if (initialized) {
			return;
		}
		if (!loadContextManagerGlobalInstance()) {
			return;
		}
		if (tokenManagerConfig == null) {
			throw new Exception("No token manager configuration was provided");
		}
	}

	private boolean isTokenExpired(OAuthToken token) {
		if (token==null) {
			return true;
		}
		long now = System.currentTimeMillis();
		boolean expired = ( now >= token.getExpires_ts());
		return expired;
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

	private OAuthTokenConfig createTokenConfig(final Map<String, String> props) {
		OAuthTokenConfig tokenConfig = new OAuthTokenConfig();
		tokenConfig.setClientID(props.getOrDefault(OAuthTokenConfig.PROP_CLIENTID, ""));
		tokenConfig.setClientSecret(props.getOrDefault(OAuthTokenConfig.PROP_CLIENTSECRET, ""));
		tokenConfig.setTimeoutMS(Integer.parseInt(props.getOrDefault(OAuthTokenConfig.PROP_TIMEOUT, "10000")));
		tokenConfig.setDefaultExpirySlackMS(Integer.parseInt(props.getOrDefault(OAuthTokenConfig.PROP_EXPIRY_SLACK, "10000")));
		tokenConfig.setHost(props.getOrDefault(OAuthTokenConfig.PROP_HOST, ""));
		tokenConfig.setHttpMethod(props.getOrDefault(OAuthTokenConfig.PROP_HTTPMETHOD, "POST"));
		tokenConfig.setRequestContentType(props.getOrDefault(OAuthTokenConfig.PROP_REQ_CONTENTTYPE, "application/json"));
		tokenConfig.setResourceURI(props.getOrDefault(OAuthTokenConfig.PROP_RESOURCEURI, "/"));
		tokenConfig.setUseAuthHeader(Boolean.parseBoolean(props.getOrDefault(OAuthTokenConfig.PROP_USE_AUTHHEADER, "false")));
		tokenConfig.setUseFormField(Boolean.parseBoolean(props.getOrDefault(OAuthTokenConfig.PROP_USE_FORMFIELD, "false")));
		tokenConfig.setUseProxy(Boolean.parseBoolean(props.getOrDefault(OAuthTokenConfig.PROP_USE_PROXY, "false")));
		Map<String, String> tokenParams = tokenConfig.getTokenParams();
		props.entrySet().stream().filter(t -> t.getKey().startsWith(OAuthTokenConfig.PROP_PARAMS_PREFIX)).forEach(t -> {
			tokenParams.put(t.getKey().substring(OAuthTokenConfig.PROP_PARAMS_PREFIX.length() + 1), t.getValue());
		});
		LOGGER.debug(NAME + " Added OAuthTokenConfig:" + tokenConfig.toString());
		return tokenConfig;
	}

	private OAuthTokenConfig fetchTokenConfig(String name) throws Exception {
		OAuthTokenConfig tokenConfig = tokenConfigStore.get(name);
		if (tokenConfig == null) {
			Map<String, String> configMap = contextManager.getContextPathFlatAsMap(getMainGVSectionName(tokenManagerConfig) + '/' + name + '/');
			if (configMap.isEmpty()) {
				throw new Exception("No token configuration can be found for " + name);
			}
			LOGGER.info(NAME + String.format(" Creating token config from properties from globals:%s", configMap));
			tokenConfig = createTokenConfig(configMap);
			tokenConfigStore.put(name, tokenConfig);
		}
		return tokenConfig;
	}

	private HttpClient createHttpClientTokenRequest(OAuthTokenConfig tokenConfig) {
		HttpClient httpClient = new HttpClient();
		httpClient.setEngine("apachehc");
		HttpClientRequest httpClientReq = new HttpClientRequest();
		httpClientReq.setHttpMethod(tokenConfig.getHttpMethod());
		httpClientReq.setBaseURL(tokenConfig.getHost() + tokenConfig.getResourceURI());
		httpClientReq.setRequestHeaders(new HttpHeaders());
		String scope = tokenConfig.getTokenParams().get("Scope");
		if (scope ==null || scope.length()==0) {
			scope = "EAI_" + UUID.randomUUID().toString();
		} 
		tokenConfig.getTokenParams().put("Scope", scope);
		if (tokenConfig.isUseFormField()) {
			List<ContentProvider> formFields = new ArrayList<>();
			ContentProvider grantTypeField = new ContentProvider();
			grantTypeField.setContentName("grant_type");
			grantTypeField.setContentText("client_credentials");
			formFields.add(grantTypeField);
			if (!tokenConfig.isUseAuthHeader()) {
				ContentProvider clientIdField = new ContentProvider();
				clientIdField.setContentName("client_id");
				clientIdField.setContentText(tokenConfig.getClientID());
				formFields.add(clientIdField);
				ContentProvider clientSecretField = new ContentProvider();
				clientSecretField.setContentName("client_secret");
				clientSecretField.setContentText(tokenConfig.getClientID());
				formFields.add(clientSecretField);            	
			}
			Set<Map.Entry<String, String>> params = tokenConfig.getTokenParams().entrySet();
			for (Map.Entry<String, String> param : params) {
				ContentProvider paramField = new ContentProvider();
				paramField.setContentName(param.getKey());
				paramField.setContentText(param.getValue());
				formFields.add(paramField);
			}
			httpClientReq.setContentUrlEncFormField(formFields);
			httpClientReq.getRequestHeaders().setContentType("application/x-www-form-urlencoded");
		} else {
			List<QueryParamField> paramFields = new ArrayList<>();
			QueryParamField grantTypeField = new QueryParamField();
			grantTypeField.setFieldName("grant_type");
			grantTypeField.setFieldValue("client_credentials");
			paramFields.add(grantTypeField);
			if (!tokenConfig.isUseAuthHeader()) {
				QueryParamField clientIdField = new QueryParamField();
				clientIdField.setFieldName("client_id");
				clientIdField.setFieldValue(tokenConfig.getClientID());
				paramFields.add(clientIdField);
				QueryParamField clientSecretField = new QueryParamField();
				clientSecretField.setFieldName("client_secret");
				clientSecretField.setFieldValue(tokenConfig.getClientID());
				paramFields.add(clientSecretField);            	
			}
			Set<Map.Entry<String, String>> params = tokenConfig.getTokenParams().entrySet();
			for (Map.Entry<String, String> param : params) {
				QueryParamField paramField = new QueryParamField();
				paramField.setFieldName(param.getKey());
				paramField.setFieldValue(param.getValue());
				paramFields.add(paramField);
			}
			httpClientReq.setQueryParamField(paramFields);
			httpClientReq.getRequestHeaders().setContentType("application/json");
		}
		if (tokenConfig.isUseAuthHeader()) {
			BasicAuthentication auth = new BasicAuthentication();
			auth.setUserName(tokenConfig.getClientID());
			auth.setPassword(tokenConfig.getClientSecret());
			httpClientReq.setBasicAuthentication(auth);
		}
		RequestSettings reqSettings = new RequestSettings();
		reqSettings.setConnectionTimeoutMS(tokenConfig.getTimeoutMS());
		reqSettings.setRequestTimeoutMS(tokenConfig.getTimeoutMS());
		reqSettings.setDisableChunking(false);
		httpClientReq.setRequestSettings(reqSettings);
		if (tokenConfig.isUseProxy() && tokenConfig.getProxyURL() != null && tokenConfig.getProxyURL().length() > 0) {
			HttpProxy proxy = new HttpProxy();
			proxy.setProxyURL(tokenConfig.getProxyURL());
			httpClientReq.setHttpProxy(proxy);
		}
		httpClient.setRequest(httpClientReq);
		return httpClient;
	}

	private OAuthToken generateNewToken(String name) throws Exception {
		OAuthToken token = null;
		OAuthTokenConfig tokenConfig = fetchTokenConfig(name);
		HttpClient httpClient = createHttpClientTokenRequest(tokenConfig);
		httpClient.invoke();
		if (!httpClient.isSuccess()) {
			HttpClientFault fault = (HttpClientFault) httpClient.getFault();
			throw new Exception(String.format("Unable to fetch new token for %s , fault:%s", name, ObjectToStringBuilder.buildString(fault)));
		}
		HttpClientResponse httpResponse = (HttpClientResponse) httpClient.getResponse();
		String statusCode = httpResponse.getStatusCode();
		String statusText = httpResponse.getStatusText();
		String responsePayload = httpResponse.getContent().getContentText();
		int statusCodeInt = Integer.parseInt(statusCode);
		if (statusCodeInt > 299) {
			throw new Exception(String.format("Unable to fetch new token for %s , statusCode:%s, statusText:%s, payload:%s", name, statusCode, statusText, responsePayload));
		}

		LOGGER.debug("Created new Token JSON:" + responsePayload);
		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		token = objectMapper.readValue(responsePayload, OAuthToken.class);

		long expiresTS = System.currentTimeMillis() + ((token.getExpires_in() * 1000) - tokenConfig.getDefaultExpirySlackMS());
		token.setExpires_ts(expiresTS);

		if (httpResponse.getResponseHeaders()!=null && httpResponse.getResponseHeaders().getTransportHeader()!=null) {
			for (TransportHeader hdr : httpResponse.getResponseHeaders().getTransportHeader()) {
				MetaDataType meta = new MetaDataType();
				meta.setName(hdr.getName());
				meta.setValue(hdr.getValue());
				token.getMeta_data().add(meta);
			}
		}

		return token;
	}

	public OAuthToken getToken(String name) throws Exception {
		initializeTokenManager();
		OAuthToken token = tokenStore.get(name);
		if (token == null || isTokenExpired(token)) {
			synchronized (lock) {
				token = tokenStore.get(name);
				if (token == null || isTokenExpired(token)) {				
					LOGGER.debug(NAME + String.format("*** Token with name: %s is unknown:%s or expired:%s", name, (token==null), isTokenExpired(token)));
					token = generateNewToken(name);
					tokenStore.put(name, token);
				}
			}
		}
		return token;
	}

	public String getTokenXML(String name) throws Exception {
		initializeTokenManager();
		OAuthToken token = getToken(name);
		StringWriter sw = new StringWriter();
		JAXBContext context = JAXBContext.newInstance(OAuthToken.class);
		Marshaller mar = context.createMarshaller();
		mar.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
		mar.marshal(token, sw);
		LOGGER.debug(NAME + String.format("Token with name : %s, TokenXML:%s", name ,sw.toString()));
		return sw.toString();
	}

	public void shutdown() {
		this.tokenConfigStore.clear();
		this.tokenStore.clear();
	}

}
