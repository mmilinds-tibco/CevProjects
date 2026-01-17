package com.ceva.eai.bwce.sftptechplugin.method;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.ceva.eai.bwce.generic.cfw.model.DocumentConstants;
import com.ceva.eai.bwce.generic.cfw.model.DocumentManagedFactory;
import com.ceva.eai.bwce.sftptechplugin.sshftp.SFtpConnection;

public class Get {
	protected Object SFTPConnection = null;
	protected String RemotePath = "";
	protected String RemoteName = "";
	protected String RemoteFlagName = "";
	protected boolean RemotePathCreateNotExists = false;
	protected String Encoding = "";
	protected boolean IsBinary = false;
	protected boolean SkipBOM = false;
	protected String RemoteArchive = "";
	protected String LocalTmpPath = "";
	protected String LocalPath = "";
	protected String LocalName = "";
	protected long DiskThresholdBytes = 0;
	protected boolean DelayArchiveOrDelete = false;
	protected int TimeoutMS = 0;
	protected String[] RemoteCommandBefore = null;
	protected String[] RemoteCommandAfter = null;
	protected String[] DocumentArgument = null;
	protected Object PullConfig = null;
	protected Object DocManager = null;
	protected String DocumentID = "";
	protected String jobID = "";

	private DocumentManagedFactory castDocManager() {
		return (DocumentManagedFactory) DocManager;
	}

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

	public String getRemoteName() {
		return RemoteName;
	}

	public void setRemoteName(String val) {
		RemoteName = val;
	}

	public String getRemoteFlagName() {
		return RemoteFlagName;
	}

	public void setRemoteFlagName(String val) {
		RemoteFlagName = val;
	}

	public boolean getRemotePathCreateNotExists() {
		return RemotePathCreateNotExists;
	}

	public void setRemotePathCreateNotExists(boolean val) {
		RemotePathCreateNotExists = val;
	}

	public String getEncoding() {
		return Encoding;
	}

	public void setEncoding(String val) {
		Encoding = val;
	}

	public boolean getIsBinary() {
		return IsBinary;
	}

	public void setIsBinary(boolean val) {
		IsBinary = val;
	}

	public boolean getSkipBOM() {
		return SkipBOM;
	}

	public void setSkipBOM(boolean val) {
		SkipBOM = val;
	}

	public String getRemoteArchive() {
		return RemoteArchive;
	}

	public void setRemoteArchive(String val) {
		RemoteArchive = val;
	}

	public String getLocalTmpPath() {
		return LocalTmpPath;
	}

	public void setLocalTmpPath(String val) {
		LocalTmpPath = val;
	}

	public String getLocalPath() {
		return LocalPath;
	}

	public void setLocalPath(String val) {
		LocalPath = val;
	}

	public String getLocalName() {
		return LocalName;
	}

	public void setLocalName(String val) {
		LocalName = val;
	}

	public long getDiskThresholdBytes() {
		return DiskThresholdBytes;
	}

	public void setDiskThresholdBytes(long val) {
		DiskThresholdBytes = val;
	}

	public boolean getDelayArchiveOrDelete() {
		return DelayArchiveOrDelete;
	}

	public void setDelayArchiveOrDelete(boolean val) {
		DelayArchiveOrDelete = val;
	}

	public int getTimeoutMS() {
		return TimeoutMS;
	}

	public void setTimeoutMS(int val) {
		TimeoutMS = val;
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

	public String[] getDocumentArgument() {
		return DocumentArgument;
	}

	public void setDocumentArgument(String[] val) {
		DocumentArgument = val;
	}

	public Object getPullConfig() {
		return PullConfig;
	}

	public void setPullConfig(Object val) {
		PullConfig = val;
	}

	public Object getDocManager() {
		return DocManager;
	}

	public void setDocManager(Object val) {
		DocManager = val;
	}

	public String getDocumentID() {
		return DocumentID;
	}

	public void setDocumentID(String val) {
		DocumentID = val;
	}

	public String getJobID() {
		return jobID;
	}

	public void setJobID(String val) {
		jobID = val;
	}

	public Get() {
	}

	private String propString(String category, String name, String value) {
		return category + DocumentConstants.PROP_CATEGORY_SEP + name + DocumentConstants.PROP_VALUE_SEP + value;
	}

	public void invoke() throws Exception {

		if (!(SFTPConnection instanceof SFtpConnection)) {
			throw new Exception("Invalid SFTP connection instance.");
		}
		SFtpConnection sftp = (SFtpConnection) SFTPConnection;
		if (RemoteCommandBefore != null) {
			for (String cmd : RemoteCommandBefore) {
				sftp.doRemoteCommand(cmd);
			}
		}
		SFtpConnection.PullConfig config = new SFtpConnection.PullConfig();
		config.delayArchiveDelete = getDelayArchiveOrDelete();
		config.diskThresholdBytes = getDiskThresholdBytes();
		config.encoding = getEncoding();
		config.isBinary = getIsBinary();
		config.localName = getLocalName();
		config.localPath = getLocalPath();
		config.localTmpPath = getLocalTmpPath();
		config.remoteArchive = getRemoteArchive();
		config.remoteFlagName = getRemoteFlagName();
		config.remoteName = getRemoteName();
		config.remotePath = getRemotePath();
		config.remoteCreatePaths = getRemotePathCreateNotExists();
		config.stripBOM = getSkipBOM();
		config.dataTimeoutMS = getTimeoutMS();

		SFtpConnection.DocData docData = sftp.pullDynamicFromServer(config);
		List<String> docArgs = new ArrayList<>();		
		docArgs.add(propString("Doc", "DocumentIsReference", Boolean.toString(docData.isReference)));
		docArgs.add(propString("Doc", "DocumentIsBinary", Boolean.toString(docData.isBinary)));
		docArgs.add(propString("Doc", "DocumentEncoding", docData.encoding));
		docArgs.add(propString("Doc", "OriginalFileName", docData.remoteName));
		docArgs.add(propString("Doc", "OriginalFileFolder", config.remotePath));
		docArgs.add(propString("Doc", "OriginalTimestamp", Long.toString(docData.remoteTimestamp)));
		docArgs.add(propString("Doc", "OriginalSizeBytes", Long.toString(docData.remoteSize)));
		if (docData.isBinary) {
			if (docData.isReference) {
				docArgs.add(propString("Doc", "DocumentIsBase64", "false"));
			} else {
				docArgs.add(propString("Doc", "DocumentIsBase64", "true"));
			}
		} else {
			docArgs.add(propString("Doc", "DocumentIsBase64", "false"));
		}
		if (docData.localName != null && docData.localName.length() > 0) {
			docArgs.add(propString("Doc", "DocumentName", docData.localName));
		} else {
			docArgs.add(propString("Doc", "DocumentName", docData.remoteName));
		}
		docArgs.addAll(Arrays.asList(getDocumentArgument()));
		String[] docArgsArray = docArgs.toArray(new String[0]);
		String docID = castDocManager().createDocument(jobID, docData.data, docArgsArray);
		castDocManager().addDocumentProperties(jobID, docID, docArgsArray);
		setPullConfig(config);
		setDocumentID(docID);

		if (RemoteCommandAfter != null) {
			for (String cmd : RemoteCommandAfter) {
				sftp.doRemoteCommand(cmd);
			}
		}
	}

}
