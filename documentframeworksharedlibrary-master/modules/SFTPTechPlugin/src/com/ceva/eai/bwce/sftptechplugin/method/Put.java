package com.ceva.eai.bwce.sftptechplugin.method;

import com.ceva.eai.bwce.sftptechplugin.sshftp.*;
import com.ceva.eai.bwce.generic.cfw.model.Document;
import com.ceva.eai.bwce.generic.cfw.model.DocumentManagedFactory;


public class Put {
	protected String RemoteTmpPath = "";
	protected String RemotePath = "";
	protected String RemoteName = "";
	protected String RemoteTmpName = "";
	protected boolean RemotePathCreateNotExists = false;
	protected String RemoteEncoding = "";
	protected String CompressionMethod = "";
	protected boolean ForceBinary = false;
	protected boolean UseRename = false;
	protected boolean UseFlag = false;
	protected String FlagExtension = "";
	protected String FlagContent = "";
	protected int DataTimeoutMS = 0;
	protected String[] RemoteCommandBefore = null;
	protected String[] RemoteCommandAfter = null;
	protected String OutputRemoteName = "";
	protected String OutputRemotePath = "";
	protected String OutputRemoteTmpName = "";
	protected String OutputRemoteTmpPath = "";
	protected String OutputRemoteFlagName = "";
	protected String[] OutputAdditionalInfo = null;
	protected Object SFTPConnection = null;
	protected String remotePath = "";
	protected Object DocManager = null;
	protected String jobID = "";
	protected String documentID = "";

	private DocumentManagedFactory castDocManager() {
		return (DocumentManagedFactory) DocManager;
	}

	public Object getDocManager() {
		return DocManager;
	}

	public void setDocManager(Object val) {
		DocManager = val;
	}

	public String getJobID() {
		return jobID;
	}

	public void setJobID(String val) {
		jobID = val;
	}

	public String getDocumentID() {
		return documentID;
	}

	public void setDocumentID(String val) {
		documentID = val;
	}

	public String getRemoteTmpPath() {
		return RemoteTmpPath;
	}

	public void setRemoteTmpPath(String val) {
		RemoteTmpPath = val;
	}

	public String getRemotePath() {
		return RemotePath;
	}

	public void setRemotePath(String val) {
		RemotePath = val;
	}

	public String getRemoteName() {
		return RemoteName;
	}

	public void setRemoteName(String val) {
		RemoteName = val;
	}

	public String getRemoteTmpName() {
		return RemoteTmpName;
	}

	public void setRemoteTmpName(String val) {
		RemoteTmpName = val;
	}

	public boolean getRemotePathCreateNotExists() {
		return RemotePathCreateNotExists;
	}

	public void setRemotePathCreateNotExists(boolean val) {
		RemotePathCreateNotExists = val;
	}

	public String getRemoteEncoding() {
		return RemoteEncoding;
	}

	public void setRemoteEncoding(String val) {
		RemoteEncoding = val;
	}

	public String getCompressionMethod() {
		return CompressionMethod;
	}

	public void setCompressionMethod(String val) {
		CompressionMethod = val;
	}

	public boolean getForceBinary() {
		return ForceBinary;
	}

	public void setForceBinary(boolean val) {
		ForceBinary = val;
	}

	public boolean getUseRename() {
		return UseRename;
	}

	public void setUseRename(boolean val) {
		UseRename = val;
	}

	public boolean getUseFlag() {
		return UseFlag;
	}

	public void setUseFlag(boolean val) {
		UseFlag = val;
	}

	public String getFlagExtension() {
		return FlagExtension;
	}

	public void setFlagExtension(String val) {
		FlagExtension = val;
	}

	public String getFlagContent() {
		return FlagContent;
	}

	public void setFlagContent(String val) {
		FlagContent = val;
	}

	public int getDataTimeoutMS() {
		return DataTimeoutMS;
	}

	public void setDataTimeoutMS(int val) {
		DataTimeoutMS = val;
	}

	public String[] getRemoteCommandBefore() {
		return RemoteCommandBefore;
	}

	public void setRemoteCommandBefore(String[] val) {
		RemoteCommandBefore = val;
	}

	public String[] getRemoteCommandAfter() {
		return RemoteCommandAfter;
	}

	public void setRemoteCommandAfter(String[] val) {
		RemoteCommandAfter = val;
	}

	public String getOutputRemoteName() {
		return OutputRemoteName;
	}

	public void setOutputRemoteName(String val) {
		OutputRemoteName = val;
	}

	public String getOutputRemotePath() {
		return OutputRemotePath;
	}

	public void setOutputRemotePath(String val) {
		OutputRemotePath = val;
	}

	public String getOutputRemoteTmpName() {
		return OutputRemoteTmpName;
	}

	public void setOutputRemoteTmpName(String val) {
		OutputRemoteTmpName = val;
	}

	public String getOutputRemoteTmpPath() {
		return OutputRemoteTmpPath;
	}

	public void setOutputRemoteTmpPath(String val) {
		OutputRemoteTmpPath = val;
	}

	public String getOutputRemoteFlagName() {
		return OutputRemoteFlagName;
	}

	public void setOutputRemoteFlagName(String val) {
		OutputRemoteFlagName = val;
	}

	public String[] getOutputAdditionalInfo() {
		return OutputAdditionalInfo;
	}

	public void setOutputAdditionalInfo(String[] val) {
		OutputAdditionalInfo = val;
	}

	public Object getSFTPConnection() {
		return SFTPConnection;
	}

	public void setSFTPConnection(Object val) {
		SFTPConnection = val;
	}

	public Put() {
	}

	public void invoke() throws Exception {

		if (!(SFTPConnection instanceof SFtpConnection)) {
			throw new Exception("Invalid SFTP connection instance.");
		}
		if (!(DocManager instanceof com.ceva.eai.bwce.generic.cfw.model.DocumentManagedFactory)) {
			throw new Exception("Invalid document instance.");
		}
		
		SFtpConnection sftp = (SFtpConnection) SFTPConnection;
		Document doc = castDocManager().fetchDocument(jobID, documentID);
		
		if (RemoteCommandBefore != null) {
			for (int i = 0; i < RemoteCommandBefore.length; i++) {
				sftp.doRemoteCommand(RemoteCommandBefore[i]);
			}
		}
		SFtpConnection.PushConfig config = new SFtpConnection.PushConfig();
		config.dataTimeoutMS = getDataTimeoutMS();
		config.flagContent = getFlagContent();
		config.flagExtension = getFlagExtension();
		config.remoteName = getRemoteName();
		config.remoteTmpName = getRemoteTmpName();
		config.remotePath = getRemotePath();
		config.remoteTmpPath = getRemoteTmpPath();
		config.remoteCreatePaths = getRemotePathCreateNotExists();
		config.remoteEncoding = getRemoteEncoding();
		config.rename = getUseRename();
		config.useFlag = getUseFlag();
		config.forceBinary = getForceBinary();
		config.compressionMethod = getCompressionMethod();

		SFtpConnection.DocPushData pushData = sftp.pushDocumentToServer(doc, config);
		setOutputRemotePath(pushData.getRemotePath());
		setOutputRemoteName(pushData.getRemoteName());
		setOutputRemoteTmpPath(pushData.getRemoteTmpPath());
		setOutputRemoteTmpName(pushData.getRemoteTmpName());
		setOutputRemoteFlagName(pushData.getRemoteFlagName());
		setOutputAdditionalInfo(pushData.getAdditionalInfo());
		if (RemoteCommandAfter != null) {
			for (String RemoteCommandAfter1 : RemoteCommandAfter) {
				sftp.doRemoteCommand(RemoteCommandAfter1);
			}
		}
	}
}
