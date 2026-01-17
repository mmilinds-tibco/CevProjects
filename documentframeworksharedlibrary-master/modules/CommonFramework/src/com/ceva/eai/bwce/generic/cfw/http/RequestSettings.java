package com.ceva.eai.bwce.generic.cfw.http;

import java.io.Serializable;

public class RequestSettings implements Serializable {

	private static final long serialVersionUID = 7488096101515964294L;
	private boolean followRedirect = false;
	private int requestTimeoutMS = 120000;
	private int connectionTimeoutMS = 60000;
	private String httpVersion;
	private String httpCookiePolicy;
	private String httpVirtualHost;
	private boolean useSingleThreadConnectionManager;
	private boolean disableChunking;
	private TransportRetryPolicy retryPolicy = new TransportRetryPolicy();	

	//private int maxConnectionsPerDestination;
	//private int idleTimeout;
	//private int connectTimeout;
	//private boolean tcpNoDelay;
	//private int maxRedirects;
	//private int requestBufferSize;
	//private int responseBufferSize;
	private int maxTotalConnections = 200;
	private int maxConnectionsPerHost = 20;	

	//private int socketTimeoutMS;
	//private int retryCount;
	//private String host;
	
	public TransportRetryPolicy getRetryPolicy() {
		return retryPolicy;
	}
	
	public void setRetryPolicy(TransportRetryPolicy retryPolicy) {
		this.retryPolicy = retryPolicy;
	}	
	
	public void setMaxConnectionsPerHost(int maxConnectionsPerHost) {
		this.maxConnectionsPerHost = maxConnectionsPerHost;
	}
	public int getMaxConnectionsPerHost() {
		return maxConnectionsPerHost;
	}
	
	public void setMaxTotalConnections(int maxTotalConnections) {
		this.maxTotalConnections = maxTotalConnections;
	}
	public int getMaxTotalConnections() {
		return maxTotalConnections;
	}
	
	public boolean isFollowRedirect() {
		return followRedirect;
	}

	public void setFollowRedirect(boolean followRedirect) {
		this.followRedirect = followRedirect;
	}

	public int getRequestTimeoutMS() {
		return requestTimeoutMS;
	}

	public void setRequestTimeoutMS(int requestTimeoutMS) {
		this.requestTimeoutMS = requestTimeoutMS;
	}
	
	public int getConnectionTimeoutMS() {
		return connectionTimeoutMS;
	}
	
	public void setConnectionTimeoutMS(int connectionTimeoutMS) {
		this.connectionTimeoutMS = connectionTimeoutMS;
	}
	
	public String getHttpVersion() {
		return httpVersion;
	}

	public void setHttpVersion(String httpVersion) {
		this.httpVersion = httpVersion;
	}

	public String getHttpCookiePolicy() {
		return httpCookiePolicy;
	}

	public void setHttpCookiePolicy(String httpCookiePolicy) {
		this.httpCookiePolicy = httpCookiePolicy;
	}

	public String getHttpVirtualHost() {
		return httpVirtualHost;
	}

	public void setHttpVirtualHost(String httpVirtualHost) {
		this.httpVirtualHost = httpVirtualHost;
	}
	
	public boolean isUseSingleThreadConnectionManager() {
		return useSingleThreadConnectionManager;
	}
	
	public void setDisableChunking(boolean disableChunking) {
		this.disableChunking = disableChunking;
	}
	
	public boolean isDisableChunking() {
		return disableChunking;
	}
	
}
