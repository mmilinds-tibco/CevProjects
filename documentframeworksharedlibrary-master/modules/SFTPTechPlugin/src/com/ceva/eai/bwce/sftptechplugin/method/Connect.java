package com.ceva.eai.bwce.sftptechplugin.method;

import com.ceva.eai.bwce.sftptechplugin.sshftp.*;

public class Connect {
	protected String Host = "";
	protected int Port = 0;
	protected boolean EnableDebug = false;
	protected String Username = "";
	protected String Password = "";
	protected String PrivateKey = "";
	protected String ProxyHost = "";
	protected int ProxyPort = 0;
	protected String ProxyType = "";
	protected int Timeout = 0;
	protected String[] RemoteCommand = null;
	protected Object SFTPConnection = null;

	public String getHost() {
		return Host;
	}

	public void setHost(String val) {
		Host = val;
	}

	public int getPort() {
		return Port;
	}

	public void setPort(int val) {
		Port = val;
	}

	public boolean getEnableDebug() {
		return EnableDebug;
	}

	public void setEnableDebug(boolean val) {
		EnableDebug = val;
	}

	public String getUsername() {
		return Username;
	}

	public void setUsername(String val) {
		Username = val;
	}

	public String getPassword() {
		return Password;
	}

	public void setPassword(String val) {
		Password = val;
	}

	public String getPrivateKey() {
		return PrivateKey;
	}

	public void setPrivateKey(String val) {
		PrivateKey = val;
	}

	public String getProxyHost() {
		return ProxyHost;
	}

	public void setProxyHost(String val) {
		ProxyHost = val;
	}

	public int getProxyPort() {
		return ProxyPort;
	}

	public void setProxyPort(int val) {
		ProxyPort = val;
	}

	public String getProxyType() {
		return ProxyType;
	}

	public void setProxyType(String val) {
		ProxyType = val;
	}

	public int getTimeout() {
		return Timeout;
	}

	public void setTimeout(int val) {
		Timeout = val;
	}

	public String[] getRemoteCommand() {
		return RemoteCommand;
	}

	public void setRemoteCommand(String[] val) {
		RemoteCommand = val;
	}

	public Object getSFTPConnection() {
		return SFTPConnection;
	}

	public void setSFTPConnection(Object val) {
		SFTPConnection = val;
	}

	public Connect() {
	}

	public void invoke() throws Exception {

		SFtpConnection sftp = new SFtpConnection();
		sftp.setDebug(getEnableDebug());
		sftp.setHost(getHost());
		if (getPort() > 0) {
			sftp.setPort(getPort());
		}
		sftp.setUser(getUsername());
		if (getPassword() != null && getPassword().length() > 0) {
			sftp.setPassword(getPassword());
		}
		if (getPrivateKey() != null && getPrivateKey().length() > 0) {
			sftp.setPrivateKey(getPrivateKey());
		}
		if (getProxyHost() != null && getProxyHost().length() > 0) {
			sftp.setProxyHost(getProxyHost());
		}
		if (getProxyPort() > 0) {
			sftp.setProxyPort(getProxyPort());
		}
		if (getProxyType() != null && getProxyType().length() > 0) {
			sftp.setProxyType(getProxyType());
		}
		if (getTimeout() > 0) {
			sftp.setTimeout(getTimeout());
		}
		sftp.connect();
		setSFTPConnection(sftp);
		if (RemoteCommand != null) {
			for (int i = 0; i < RemoteCommand.length; i++) {
				sftp.doRemoteCommand(RemoteCommand[i]);
			}
		}
	}
}
