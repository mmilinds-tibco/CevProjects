package com.ceva.eai.bwce.generic.cfw.http;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class TransportSecurity implements Serializable {

	private static final long serialVersionUID = 1L;
	private List<String> TLSEnabledProtocol = new ArrayList<>();
	private List<String> TLSEnabledCipher = new ArrayList<>();
	private List<String> TLSDisabledProtocol = new ArrayList<>();
	private List<String> TLSDisabledCipher = new ArrayList<>();
	private boolean trustAll;
	private String keyStoreURL;
	private String keyStoreType;
	private String keyStorePassword;
	private String thrustStoreURL;
	private String thrustStoreType;
	private String thrustStorePassword;
	
	public void setTLSEnabledProtocol(List<String> tLSEnabledProtocol) {
		TLSEnabledProtocol = tLSEnabledProtocol;
	}
	
	public List<String> getTLSEnabledProtocol() {
		return TLSEnabledProtocol;
	}

    public List<String> getTLSDisabledProtocol() {
		return TLSDisabledProtocol;
	}
    
    public void setTLSDisabledProtocol(List<String> tLSDisabledProtocol) {
		TLSDisabledProtocol = tLSDisabledProtocol;
	}
    
    public List<String> getTLSEnabledCipher() {
		return TLSEnabledCipher;
	}
    
    public void setTLSEnabledCipher(List<String> tLSEnabledCipher) {
		TLSEnabledCipher = tLSEnabledCipher;
	}

	public List<String> getTLSDisabledCipher() {
		return TLSDisabledCipher;
	}

	public void setTLSDisabledCipher(List<String> tLSDisabledCipher) {
		TLSDisabledCipher = tLSDisabledCipher;
	}

	public boolean isTrustAll() {
		return trustAll;
	}

	public void setTrustAll(boolean trustAll) {
		this.trustAll = trustAll;
	}

	public String getKeyStoreURL() {
		return keyStoreURL;
	}

	public void setKeyStoreURL(String keyStoreURL) {
		this.keyStoreURL = keyStoreURL;
	}

	public String getKeyStoreType() {
		return keyStoreType;
	}

	public void setKeyStoreType(String keyStoreType) {
		this.keyStoreType = keyStoreType;
	}

	public String getKeyStorePassword() {
		return keyStorePassword;
	}

	public void setKeyStorePassword(String keyStorePassword) {
		this.keyStorePassword = keyStorePassword;
	}

	public String getThrustStoreURL() {
		return thrustStoreURL;
	}

	public void setThrustStoreURL(String thrustStoreURL) {
		this.thrustStoreURL = thrustStoreURL;
	}

	public String getThrustStoreType() {
		return thrustStoreType;
	}

	public void setThrustStoreType(String thrustStoreType) {
		this.thrustStoreType = thrustStoreType;
	}

	public String getThrustStorePassword() {
		return thrustStorePassword;
	}

	public void setThrustStorePassword(String thrustStorePassword) {
		this.thrustStorePassword = thrustStorePassword;
	}

}
