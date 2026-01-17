package com.ceva.eai.bwce.sftptechplugin.method;

import com.ceva.eai.bwce.sftptechplugin.sshftp.*;

public class SetRemotePath {
	protected Object SFTPConnection = null;
	protected String RemotePath = "";
	protected String[] RemoteCommand = null;
	protected boolean RemotePathCreateNotExists = false;

	public Object getSFTPConnection() {
		return SFTPConnection;
	}

	public void setSFTPConnection(Object val) {
		SFTPConnection = val;
	}

	public String getRemotePath() {
		return RemotePath;
	}

	public void setRemotePath(String val) {
		RemotePath = val;
	}

	public boolean isRemotePathCreateNotExists() {
		return RemotePathCreateNotExists;
	}

	public void setRemotePathCreateNotExists(boolean val) {
		RemotePathCreateNotExists = val;
	}

	public String[] getRemoteCommand() {
		return RemoteCommand;
	}

	public void setRemoteCommand(String[] val) {
		RemoteCommand = val;
	}

	public SetRemotePath() {
	}

	public void invoke() throws Exception {

		if (!(SFTPConnection instanceof SFtpConnection)) {
			throw new Exception("Invalid SFTP connection instance.");
		}
		SFtpConnection sftp = (SFtpConnection) SFTPConnection;
		if (RemoteCommand != null) {
			for (int i = 0; i < RemoteCommand.length; i++) {
				sftp.doRemoteCommand(RemoteCommand[i]);
			}
		}
		sftp.changeDir(getRemotePath(), isRemotePathCreateNotExists());
		setRemotePath(sftp.getCurrentDir());

	}

}
