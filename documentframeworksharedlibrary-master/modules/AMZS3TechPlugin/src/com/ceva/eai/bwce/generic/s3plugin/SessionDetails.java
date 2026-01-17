package com.ceva.eai.bwce.generic.s3plugin;

import java.io.Serializable;

public class SessionDetails implements Serializable {

	private static final long serialVersionUID = 1L;
	private String accessKey;
	private String secretKey;
	private String sessionToken;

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

	public String getSessionToken() {
		return sessionToken;
	}

	public void setSessionToken(String sessionToken) {
		this.sessionToken = sessionToken;
	}

}