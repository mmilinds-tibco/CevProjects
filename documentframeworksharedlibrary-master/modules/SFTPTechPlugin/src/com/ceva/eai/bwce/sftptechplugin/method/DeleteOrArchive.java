package com.ceva.eai.bwce.sftptechplugin.method;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.sftptechplugin.sshftp.*;

public class DeleteOrArchive {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	
	protected Object SFTPConnection = null;
	protected Object PullConfig = null;
	protected String[] RemoteCommandAfter = null;

	public Object getSFTPConnection() {
		return SFTPConnection;
	}

	public void setSFTPConnection(Object val) {
		SFTPConnection = val;
	}

	public Object getPullConfig() {
		return PullConfig;
	}

	public void setPullConfig(Object val) {
		PullConfig = val;
	}

	public String[] getRemoteCommandAfter() {
		return RemoteCommandAfter;
	}

	public void setRemoteCommandAfter(String[] val) {
		RemoteCommandAfter = val;
	}

	public DeleteOrArchive() {
	}

	public void invoke() throws Exception {

		if (!(getSFTPConnection() instanceof SFtpConnection)) {
			throw new Exception("Invalid SFTP connection instance.");
		}
		if (!(getPullConfig() instanceof SFtpConnection.PullConfig)) {
			throw new Exception("Invalid SFTP Pull Config instance.");
		}

		SFtpConnection sftp = (SFtpConnection) getSFTPConnection();
		SFtpConnection.PullConfig config = (SFtpConnection.PullConfig) getPullConfig();
		if (config.delayArchiveDelete) {
			logger.debug("DelayArchiveDelete was enabled");
			sftp.archiveOrDeleteFileFromServer(config);
		} else {
			logger.debug("DelayArchiveDelete was not enabled");
		}
		if (RemoteCommandAfter != null) {
			for (String command : RemoteCommandAfter) {
				sftp.doRemoteCommand(command);
			}
		}
	}
}
