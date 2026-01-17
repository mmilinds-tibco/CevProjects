package com.ceva.eai.bwce.sftptechplugin.method;

import com.ceva.eai.bwce.sftptechplugin.sshftp.*;

public class ListRemoteFiles {
	protected Object SFTPConnection = null;
	protected String RemotePath = "";
	protected String RemoteMask = "";
	protected boolean IsRegExp = false;
	protected boolean IsFlag = false;
	protected String DataExtension = "";
	protected int MaxFiles = 0;
	protected long StableTimeMS = 0;
	protected boolean AllowZerosize = false;
	protected long SystemOffsetMSec = 0;
	protected int TimeoutMS = 0;
	protected String[] RemoteCommand = null;
	protected boolean RemotePathCreateNotExists = false;
	protected String RemoteFiles = "";
	protected String OutRootname = "";
	protected String OutNamespace = "";
	protected String OutItemname = "";
	protected String RemoteListXML = "";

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

	public String getRemoteMask() {
		return RemoteMask;
	}

	public void setRemoteMask(String val) {
		RemoteMask = val;
	}

	public boolean getIsRegExp() {
		return IsRegExp;
	}

	public void setIsRegExp(boolean val) {
		IsRegExp = val;
	}

	public boolean getIsFlag() {
		return IsFlag;
	}

	public void setIsFlag(boolean val) {
		IsFlag = val;
	}

	public String getDataExtension() {
		return DataExtension;
	}

	public void setDataExtension(String val) {
		DataExtension = val;
	}

	public int getMaxFiles() {
		return MaxFiles;
	}

	public void setMaxFiles(int val) {
		MaxFiles = val;
	}

	public long getStableTimeMS() {
		return StableTimeMS;
	}

	public void setStableTimeMS(long val) {
		StableTimeMS = val;
	}

	public boolean getAllowZerosize() {
		return AllowZerosize;
	}

	public void setAllowZerosize(boolean val) {
		AllowZerosize = val;
	}

	public long getSystemOffsetMSec() {
		return SystemOffsetMSec;
	}

	public void setSystemOffsetMSec(long val) {
		SystemOffsetMSec = val;
	}

	public int getTimeoutMS() {
		return TimeoutMS;
	}

	public void setTimeoutMS(int val) {
		TimeoutMS = val;
	}

	public String[] getRemoteCommand() {
		return RemoteCommand;
	}

	public void setRemoteCommand(String[] val) {
		RemoteCommand = val;
	}

	public boolean isRemotePathCreateNotExists() {
		return RemotePathCreateNotExists;
	}

	public void setRemotePathCreateNotExists(boolean val) {
		RemotePathCreateNotExists = val;
	}

	public String getOutRootname() {
		return OutRootname;
	}

	public void setOutRootname(String val) {
		OutRootname = val;
	}

	public String getOutNamespace() {
		return OutNamespace;
	}

	public void setOutNamespace(String val) {
		OutNamespace = val;
	}

	public String getOutItemname() {
		return OutItemname;
	}

	public void setOutItemname(String val) {
		OutItemname = val;
	}

	public String getRemoteListXML() {
		return RemoteListXML;
	}

	public void setRemoteListXML(String val) {
		RemoteListXML = val;
	}

	public ListRemoteFiles() {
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
		long stableTime = 0;
		if (getStableTimeMS() > 0) {
			stableTime = getStableTimeMS();
		}
		SFtpConnection.ListConfig config = new SFtpConnection.ListConfig();
		config.dataExtension = getDataExtension();
		config.isFlag = getIsFlag();
		config.isRegExp = getIsRegExp();
		config.maxFiles = getMaxFiles();
		config.remoteMask = getRemoteMask();
		config.remotePath = getRemotePath();
		config.remoteCreatePaths = isRemotePathCreateNotExists();
		config.serverOffsetMSec = getSystemOffsetMSec();
		config.stableTimeMSec = stableTime;
		config.dataTimeoutMS = getTimeoutMS();
		config.allowZeroSize = getAllowZerosize();
		config.outRootName = getOutRootname();
		config.outNamespace = getOutNamespace();
		config.outItemName = getOutItemname();
		setRemoteListXML(sftp.getRemoteFilelistXML(config));
	}

}
