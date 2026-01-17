package com.ceva.eai.bwce.generic.s3plugin;

import com.tibco.bw.runtime.ActivityResourceFault;
import com.tibco.bw.runtime.SerializableActivityResource;

public class S3ConnectionConfigSerializableResource extends SerializableActivityResource {
	private static final long serialVersionUID = 5201215449047238302L;
	private String accessKey = null;
	private String secretKey = null;
	private String token = null;
	private String region = null;
	private String clientType = null;
	private boolean useProxy = false;
	private int clientExecutionTimeout = 0;
	private int clientConnectionTimeout = 0;
	private boolean useGzip = false;
	private int maxErrorRetry = 0;
	private boolean preemptiveBasicAuth = false;
	private String proxyDomain = null;
	private String proxyHost = null;
	private String proxyPassword = null;
	private int proxyPort = 0;
	private String proxyUserName = null;
	private String proxyWorkstation = null;
	private int requestTimeout = 0;
	private String nonProxyHosts = null;
	
	static public S3ConnectionConfigSerializableResource fromS3ConnectionConfig (S3ConnectionConfig s3Config) {
		S3ConnectionConfigSerializableResource resource = new S3ConnectionConfigSerializableResource();
		resource.setAccessKey(s3Config.getAccessKey());
		resource.setSecretKey(s3Config.getSecretKey());
		resource.setToken(s3Config.getToken());
		resource.setRegion(s3Config.getRegion());
		resource.setClientType(s3Config.getClientType());
		resource.setUseProxy(s3Config.isUseProxy());
		resource.setClientExecutionTimeout(s3Config.getClientExecutionTimeout());
		resource.setClientConnectionTimeout(s3Config.getClientConnectionTimeout());
		resource.setUseGzip(s3Config.isUseGzip());
		resource.setMaxErrorRetry(s3Config.getMaxErrorRetry());
		resource.setPreemptiveBasicAuth(s3Config.isPreemptiveBasicAuth());
		resource.setProxyDomain(s3Config.getProxyDomain());
		resource.setProxyHost(s3Config.getProxyHost());
		resource.setProxyPassword(s3Config.getProxyPassword());
		resource.setProxyPort(s3Config.getProxyPort());
		resource.setProxyUserName(s3Config.getProxyUserName());
		resource.setProxyWorkstation(s3Config.getProxyWorkstation());
		resource.setRequestTimeout(s3Config.getRequestTimeout());
		resource.setNonProxyHosts(s3Config.getNonProxyHosts());
		return resource;
	}
	
	public String getAccessKey() {
		return accessKey;
	}

	public void setAccessKey(String accessKey) {
		this.accessKey = accessKey;
	}

	public String getSecretKey() {
		return secretKey;
	}

	public void setSecretKey(String secretKey) {
		this.secretKey = secretKey;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getClientType() {
		return clientType;
	}

	public void setClientType(String clientType) {
		this.clientType = clientType;
	}

	public boolean isUseProxy() {
		return useProxy;
	}

	public void setUseProxy(boolean useProxy) {
		this.useProxy = useProxy;
	}

	public int getClientExecutionTimeout() {
		return clientExecutionTimeout;
	}

	public void setClientExecutionTimeout(int clientExecutionTimeout) {
		this.clientExecutionTimeout = clientExecutionTimeout;
	}

	public int getClientConnectionTimeout() {
		return clientConnectionTimeout;
	}

	public void setClientConnectionTimeout(int clientConnectionTimeout) {
		this.clientConnectionTimeout = clientConnectionTimeout;
	}

	public boolean isUseGzip() {
		return useGzip;
	}

	public void setUseGzip(boolean useGzip) {
		this.useGzip = useGzip;
	}

	public int getMaxErrorRetry() {
		return maxErrorRetry;
	}

	public void setMaxErrorRetry(int maxErrorRetry) {
		this.maxErrorRetry = maxErrorRetry;
	}

	public boolean isPreemptiveBasicAuth() {
		return preemptiveBasicAuth;
	}

	public void setPreemptiveBasicAuth(boolean preemptiveBasicAuth) {
		this.preemptiveBasicAuth = preemptiveBasicAuth;
	}

	public String getProxyDomain() {
		return proxyDomain;
	}

	public void setProxyDomain(String proxyDomain) {
		this.proxyDomain = proxyDomain;
	}

	public String getProxyHost() {
		return proxyHost;
	}

	public void setProxyHost(String proxyHost) {
		this.proxyHost = proxyHost;
	}

	public String getProxyPassword() {
		return proxyPassword;
	}

	public void setProxyPassword(String proxyPassword) {
		this.proxyPassword = proxyPassword;
	}

	public int getProxyPort() {
		return proxyPort;
	}

	public void setProxyPort(int proxyPort) {
		this.proxyPort = proxyPort;
	}

	public String getProxyUserName() {
		return proxyUserName;
	}

	public void setProxyUserName(String proxyUserName) {
		this.proxyUserName = proxyUserName;
	}

	public String getProxyWorkstation() {
		return proxyWorkstation;
	}

	public void setProxyWorkstation(String proxyWorkstation) {
		this.proxyWorkstation = proxyWorkstation;
	}

	public int getRequestTimeout() {
		return requestTimeout;
	}

	public void setRequestTimeout(int requestTimeout) {
		this.requestTimeout = requestTimeout;
	}

	public String getNonProxyHosts() {
		return nonProxyHosts;
	}

	public void setNonProxyHosts(String nonProxyHosts) {
		this.nonProxyHosts = nonProxyHosts;
	}

	@Override
	public void release(boolean arg0) throws ActivityResourceFault {
		// TODO Auto-generated method stub
	}

}
