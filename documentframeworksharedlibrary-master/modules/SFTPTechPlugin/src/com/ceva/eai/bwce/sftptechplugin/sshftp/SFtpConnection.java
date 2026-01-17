/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ceva.eai.bwce.sftptechplugin.sshftp;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import org.apache.commons.codec.binary.Base64OutputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.input.BOMInputStream;
import org.apache.commons.io.input.ReaderInputStream;
import org.apache.commons.lang.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.model.Document;
import com.ceva.eai.bwce.generic.cfw.utils.io.GzipCompressingInputStream;
import com.ceva.eai.bwce.generic.cfw.utils.io.ZipCompressingInputStream;
import com.ceva.eai.bwce.sftptechplugin.cmdline.Commandline;
import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.ChannelSftp.LsEntry;
import com.jcraft.jsch.ConfigRepository;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Proxy;
import com.jcraft.jsch.ProxyHTTP;
import com.jcraft.jsch.ProxySOCKS4;
import com.jcraft.jsch.ProxySOCKS5;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpATTRS;
import com.jcraft.jsch.SftpException;
import com.jcraft.jsch.UserInfo;

public class SFtpConnection implements Serializable {

	private static final long serialVersionUID = 1L;
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	private final static int NONE = 0;
	private final static int HTTP = 1;
	private final static int SOCKS4 = 2;
	private final static int SOCKS5 = 3;
	private String user = "";
	private String password = "";
	private String host = "";
	private String passphrase;
	private int port = 22;
	private String proxy_host;
	private int proxy_port;
	private int proxyType = NONE; // NONE, SOCKS5, HTTP
	private String privateKey = "";
	private int timeout = 30000;
	private final JSch jsch = new JSch();
	private Session session = null;
	private String openSSHConfig = null;
	private ChannelSftp sftpChannel = null;
	private Proxy proxy = null;
	private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss");
	private final Properties config = new Properties();

	public SFtpConnection() {
	}

	public void setDebug(boolean enable) {
		JSch.setLogger(new MyLogger(enable));
	}

	public String getUser() {
		return user;
	}

	public void setUser(String user) {
		this.user = user;
	}

	public String getPrivateKey() {
		return privateKey;
	}

	public void setPrivateKey(String privateKey) {
		this.privateKey = privateKey;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPassphrase() {
		return passphrase;
	}

	public void setPassphrase(String passphrase) {
		this.passphrase = passphrase;
	}

	public String getHost() {
		return host;
	}

	public void setHost(String host) {
		this.host = host;
	}

	public int getPort() {
		return port;
	}

	public void setPort(int port) {
		this.port = port;
	}

	public String getProxyHost() {
		return proxy_host;
	}

	public void setProxyHost(String proxy_host) {
		this.proxy_host = proxy_host;
	}

	public int getProxyPort() {
		return proxy_port;
	}

	public void setProxyPort(int proxy_port) {
		this.proxy_port = proxy_port;
	}

	public void setProxyType(String proxyType) {
		if ("NONE".equalsIgnoreCase(proxyType)) {
			this.proxyType = NONE;
		} else if ("SOCKS4".equalsIgnoreCase(proxyType)) {
			this.proxyType = SOCKS4;
		} else if ("SOCKS5".equalsIgnoreCase(proxyType)) {
			this.proxyType = SOCKS5;
		} else if ("HTTP".equalsIgnoreCase(proxyType)) {
			this.proxyType = HTTP;
		} else {
			this.proxyType = NONE;
		}
	}

	public String getProxyType() {
		String type;
		switch (proxyType) {
		case SOCKS4:
			type = "SOCKS4";
			break;
		case SOCKS5:
			type = "SOCKS5";
			break;
		case HTTP:
			type = "HTTP";
			break;
		default:
			type = "NONE";
			break;
		}
		return type;
	}

	public int getTimeout() {
		return timeout;
	}

	public void setTimeout(int timeout) {
		this.timeout = timeout;
	}

	public void addConfig(String key, String value) {
		this.config.put(key, value);
	}

	private void setSSHSessionTimeout(int timeoutMSec) throws Exception {
		if (session != null && session.isConnected()) {
			session.setTimeout(timeoutMSec);
		}
	}

	public void setOpenSSHConfig(String openSSHConfig) {
		this.openSSHConfig = openSSHConfig;
	}

	public class MyLogger implements com.jcraft.jsch.Logger {

		private boolean debug = false;

		public MyLogger(boolean debug) {
			this.debug = debug;
		}

		@Override
		public boolean isEnabled(int level) {
			boolean enabled;
			switch (level) {
			case DEBUG:
				enabled = debug && logger.isDebugEnabled();
				break;
			case INFO:
				enabled = debug && logger.isInfoEnabled();
				break;
			case WARN:
				enabled = debug && logger.isWarnEnabled();
				break;
			case ERROR:
				enabled = true;
				break;
			case FATAL:
				enabled = true;
				break;
			default:
				enabled = true;
				break;
			}
			return enabled;
		}

		@Override
		public void log(int level, String message) {
			switch (level) {
			case DEBUG:
				if (debug && logger.isDebugEnabled()) {
					logger.debug("DEBUG:" + message);
				}
				break;
			case INFO:
				if (debug && logger.isDebugEnabled()) {
					logger.info("INFO:" + message);
					break;
				}
			case WARN:
				if (debug && logger.isDebugEnabled()) {
					logger.warn("WARN:" + message);
				}
				break;
			case ERROR:
				logger.error("ERROR:" + message);
				break;
			case FATAL:
				logger.error("FATAL:" + message);
				break;
			default:
				if (debug && logger.isDebugEnabled()) {
					logger.debug("DEFAULT:" + message);
				}
				break;
			}
		}
	}

	public static class NoLogger implements com.jcraft.jsch.Logger {

		@Override
		public boolean isEnabled(int level) {
			return false;
		}

		@Override
		public void log(int level, String message) {
		}
	}

	private String getTimeStamp() {
		return dateFormat.format(new Date());
	}

	private Session getSSHSession() throws Exception {
		if (session == null || !session.isConnected()) {
			if (openSSHConfig != null && openSSHConfig.length() > 0) {
				ConfigRepository configRepository = com.jcraft.jsch.OpenSSHConfig.parseFile(openSSHConfig);
				logger.debug("Use opensshconfig: " + openSSHConfig);
				jsch.setConfigRepository(configRepository);
			} else {
				if (!this.config.contains("StrictHostKeyChecking")) {
					this.config.setProperty("StrictHostKeyChecking", "no");
				}
				if (!this.config.contains("PreferredAuthentications")) {
					this.config.setProperty("PreferredAuthentications", "publickey,keyboard-interactive,password");
				}
			}

			if (privateKey != null && privateKey.length() > 0) {
				if (passphrase != null && passphrase.length() != 0) {
					jsch.addIdentity(privateKey, passphrase);
				} else {
					jsch.addIdentity(privateKey);
				}

				logger.debug("Identify added:" + privateKey);
			}
			logger.debug("creating session for :" + user + "@" + host + ":" + port);

			session = jsch.getSession(user, host, port);
			session.setTimeout(getTimeout());
			session.setConfig(config);
			// session.setDaemonThread(true);
			UserInfo ui = new MyUserInfo(this);
			session.setUserInfo(ui);
			if (password != null && password.length() > 0) {
				session.setPassword(password);
				logger.debug("Password set to:" + password);
			}
			switch (proxyType) {
			case SOCKS5:
				proxy = new ProxySOCKS5(proxy_host, proxy_port);
				logger.debug("Set SOCKS5 proxy " + proxy_host + ":" + proxy_port);
				break;
			case SOCKS4:
				proxy = new ProxySOCKS4(proxy_host, proxy_port);
				logger.debug("Set SOCKS4 proxy " + proxy_host + ":" + proxy_port);
				break;
			case HTTP:
				proxy = new ProxyHTTP(proxy_host, proxy_port);
				logger.debug("Set HTTP proxy " + proxy_host + ":" + proxy_port);
				break;
			default:
				break;
			}

			if (this.proxy != null) {
				session.setProxy(proxy);
			}

			// session.rekey();
			session.connect(getTimeout());

			logger.debug("Session connected " + session.getServerVersion());
		}
		return session;
	}

	public class MyUserInfo implements UserInfo {

		private final SFtpConnection sftp;

		public MyUserInfo(SFtpConnection sftp) {
			this.sftp = sftp;
		}

		@Override
		public String getPassphrase() {
			return sftp.getPassphrase();
		}

		@Override
		public String getPassword() {
			return sftp.getPassword();
		}

		@Override
		public boolean promptPassword(String message) {
			return true;
		}

		@Override
		public boolean promptPassphrase(String message) {
			return true;
		}

		@Override
		public boolean promptYesNo(String message) {
			return true;
		}

		@Override
		public void showMessage(String message) {
			logger.info("User Info message:" + message);
		}
	}

	private ChannelSftp getFTPChannel() throws Exception {
		if (sftpChannel == null || sftpChannel.isClosed() || !sftpChannel.isConnected()) {
			Session s = getSSHSession();
			Channel channel = s.openChannel("sftp");
			channel.connect(getTimeout());
			sftpChannel = (ChannelSftp) channel;
			logger.debug("Channel connected home:" + sftpChannel.getHome());
		}
		return sftpChannel;
	}

	public void connect() throws Exception {
		ChannelSftp sftp = getFTPChannel();
		if (sftp.isConnected()) {
			logger.debug("Connected to :" + getHost() + ":" + getPort());
		} else {
			logger.error("Disconnected from:" + getHost() + ":" + getPort());
			throw new Exception("Disconnected from:" + getHost() + ":" + getPort());
		}
	}

	public void disconnect() {
		if (sftpChannel != null) {
			try {
				sftpChannel.quit();
			} catch (Exception e) {
				// ignore
			}
			try {
				sftpChannel.exit();
			} catch (Exception e) {
				// ignore
			}
			sftpChannel = null;
		}
		if (session != null) {
			try {
				session.disconnect();
			} catch (Exception e) {
				// ignore
			}
			session = null;
		}
		if (proxy != null) {
			try {
				proxy.close();
			} catch (Exception e) {
				// ignore
			}
			proxy = null;
		}
	}

	private boolean remoteFileExists(String remoteDir, boolean createRemoteDir, String file) throws Exception {
		boolean exists;
		checkConnected(remoteDir, createRemoteDir);
		changeDir(remoteDir, createRemoteDir);
		ChannelSftp sftp = getFTPChannel();
		try {
			exists = sftp.stat(file) != null;
		} catch (SftpException ex) {
			if (ex.id != ChannelSftp.SSH_FX_NO_SUCH_FILE) {
				logger.warn("stat on " + file + " gives error:" + ex, ex);
				throw ex;
			}
			exists = false;
		}
		return exists;
	}

	private boolean checkExistence(String file, ChannelSftp channel) throws IOException, SftpException {
		try {
			return channel.stat(file) != null;
		} catch (SftpException ex) {
			if (ex.id != ChannelSftp.SSH_FX_NO_SUCH_FILE) {
				logger.warn("stat on " + file + " gives error:" + ex, ex);
				throw ex;
			}
			return false;
		}
	}

	private String createFlagName(String dataFile, String flagExtension) throws Exception {
		if (dataFile == null || dataFile.length() == 0) {
			throw new Exception("No data file specified as basis for flagfile");
		}

		String myFlagExtension = ".flg";
		if (flagExtension != null && flagExtension.length() > 0) {
			if (flagExtension.startsWith(".")) {
				myFlagExtension = flagExtension;
			} else {
				myFlagExtension = "." + flagExtension;
			}
		}

		String myFlagName;
		if (dataFile.indexOf('.') >= 0) {
			myFlagName = dataFile.substring(0, dataFile.lastIndexOf('.')) + myFlagExtension;
		} else {
			myFlagName = dataFile + myFlagExtension;
		}
		return myFlagName;
	}

	private void uploadFlagFile(String remoteName, String content, ChannelSftp channel) throws Exception {
		String myContent = "OK";
		if (content != null && content.length() > 0) {
			myContent = content;
		}
		try (InputStream inputStream = new ByteArrayInputStream(myContent.getBytes())) {
			channel.put(inputStream, remoteName);
		}
		logger.info("Uploaded flagfile :" + remoteName);
	}

	private String addPathDelimiter(String path) {
		String newPath = path;
		if (newPath != null && newPath.length() > 0) {
			if (!newPath.endsWith("\\") && !newPath.endsWith("/")) {
				String separator;
				if (path.indexOf('/') >= 0) {
					separator = "/";
				} else {
					separator = "\\";
				}
				newPath = path + separator;
			}
		}
		return newPath;
	}

	public void checkConnected(String remoteDir, boolean create) throws Exception {
		if (!isConnected()) {
			logger.debug("Client was disconnected, reconnecting...");
			disconnect();
			connect();
			if (remoteDir != null && remoteDir.length() > 0) {
				changeDir(remoteDir, create);
			}
		}
	}

	public boolean isConnected() {
		boolean isConnected = false;
		try {
			ChannelSftp c = getFTPChannel();
			logger.debug("Status according to local client, connected:" + c.isConnected());
			if (c.isConnected()) {
				c.pwd();
				isConnected = true;
			}
			logger.debug("Real status, connected:" + isConnected);
		} catch (Exception e) {
			if (e instanceof SftpException) {
				SftpException se = (SftpException) e;
				// is the exception fatal ?
				if (se.id == ChannelSftp.SSH_FX_CONNECTION_LOST || se.id == ChannelSftp.SSH_FX_FAILURE || se.id == ChannelSftp.SSH_FX_NO_CONNECTION) {
					isConnected = false;
				} else {
					logger.warn("Warning on isConnected check:" + se, se);
					isConnected = true;
				}
			}
		}
		return isConnected;
	}

	public void changeDir(final String remotePath, boolean create) throws Exception {
		if (remotePath != null && remotePath.length() > 0) {
			ChannelSftp c = getFTPChannel();
			logger.debug("Current remote path:" + c.pwd());
			if (!c.pwd().equals(remotePath)) {
				checkRemotePath(remotePath, create);
				c.cd(remotePath);
				logger.debug("New remote path:" + c.pwd());
			}
		}
	}

	public String checkRemotePath(final String remotePath, boolean create) throws Exception {
		if (remotePath != null && remotePath.length() > 0) {
			ChannelSftp c = getFTPChannel();
			String curDir = c.pwd();
			SftpATTRS attrs = null;
			try {
				attrs = c.stat(remotePath);
			} catch (SftpException fe) {
				if (fe.id != ChannelSftp.SSH_FX_NO_SUCH_FILE) {
					throw (fe);
				}
			}
			if (attrs != null) {
				if (!attrs.isDir()) {
					logger.warn(String.format("Remote resource %s exists but is not a directory (working dir: %s)", remotePath, curDir));
					throw new Exception(String.format("Remote resource %s exists but is not a directory (working dir: %s)", remotePath, curDir));
				} else {
					logger.debug(String.format("Remote resource %s exists (working dir: %s)", remotePath, curDir));
				}
			} else if (create) {
				c.mkdir(remotePath);
				logger.debug(String.format("Remote missing resource %s created (working dir: %s)", remotePath, curDir));
			} else {
				throw new Exception(String.format("Remote path %s does not exists(working dir: %s)", remotePath, curDir));
			}
		}
		return remotePath;
	}

	public String getCurrentDir() throws Exception {
		ChannelSftp c = getFTPChannel();
		return c.pwd();
	}

	private SftpATTRS getFileAttrs(final String remotePath, final boolean createRemoteDir, final String remoteName) throws Exception {
		SftpATTRS attrs = null;
		try {
			checkConnected(remotePath, createRemoteDir);
			changeDir(remotePath, createRemoteDir);
			ChannelSftp c = getFTPChannel();
			attrs = c.stat(remoteName);
		} catch (SftpException fe) {
			if (fe.id != ChannelSftp.SSH_FX_NO_SUCH_FILE) {
				throw (fe);
			} else {
				logger.warn("No file was found with name:" + remoteName + " in path " + remotePath);
			}
		}
		return attrs;
	}

	public long fileSize(final String remotePath, final boolean createRemoteDir, final String remoteName) throws Exception {
		long fsize = -1;
		try {
			checkConnected(remotePath, createRemoteDir);
			changeDir(remotePath, createRemoteDir);
			ChannelSftp c = getFTPChannel();
			SftpATTRS atts = c.stat(remoteName);
			if (atts != null) {
				fsize = atts.getSize();
			}
		} catch (SftpException fe) {
			if (fe.id != ChannelSftp.SSH_FX_NO_SUCH_FILE) {
				throw (fe);
			} else {
				logger.warn("No file was found with name:" + remoteName + " in path " + remotePath);
			}

		}
		return fsize;
	}

	public void doRemoteCommand(final String command) throws Exception {
		ChannelSftp c = getFTPChannel();
		logger.debug("Current remote path:" + c.pwd());
		Commandline cmdline = new Commandline(command);
		String cmd = cmdline.getExecutable();
		if (cmd != null) {
			String[] args = cmdline.getArguments();
			switch (cmd.toLowerCase()) {
			case "chgrp":
				if (args == null || args.length < 2) {
					throw new Exception("Unsufficient number of arguments for command " + cmd);
				}
				c.chgrp(Integer.parseInt(args[0]), args[1]);
				logger.info("Remote command issued:" + cmdline.toString());
				break;
			case "chmod":
				if (args == null || args.length < 2) {
					throw new Exception("Unsufficient number of arguments for command " + cmd);
				}
				c.chmod(Integer.parseInt(args[0], 8), args[1]);
				logger.info("Remote command issued:" + cmdline.toString());
				break;
			case "chown":
				if (args == null || args.length < 2) {
					throw new Exception("Unsufficient number of arguments for command " + cmd);
				}
				c.chown(Integer.parseInt(args[0]), args[1]);
				logger.info("Remote command issued:" + cmdline.toString());
				break;
			case "mkdir":
				if (args == null || args.length < 1) {
					throw new Exception("Unsufficient number of arguments for command " + cmd);
				}
				c.mkdir(args[0]);
				logger.info("Remote command issued:" + cmdline.toString());
				break;
			case "quit":
				c.quit();
				logger.info("Remote command issued:" + cmdline.toString());
				break;
			case "rename":
				if (args == null || args.length < 2) {
					throw new Exception("Unsufficient number of arguments for command " + cmd);
				}
				c.rename(args[0], args[1]);
				logger.info("Remote command issued:" + cmdline.toString());
				break;
			case "rm":
				if (args == null || args.length < 1) {
					throw new Exception("Unsufficient number of arguments for command " + cmd);
				}
				c.rm(args[0]);
				logger.info("Remote command issued:" + cmdline.toString());
				break;
			case "rmdir":
				if (args == null || args.length < 1) {
					throw new Exception("Unsufficient number of arguments for command " + cmd);
				}
				c.rmdir(args[0]);
				logger.info("Remote command issued:" + cmdline.toString());
				break;
			case "symlink":
				if (args == null || args.length < 2) {
					throw new Exception("Unsufficient number of arguments for command " + cmd);
				}
				c.symlink(args[0], args[1]);
				logger.info("Remote command issued:" + cmdline.toString());
				break;
			case "hardlink":
				if (args == null || args.length < 2) {
					throw new Exception("Unsufficient number of arguments for command " + cmd);
				}
				c.hardlink(args[0], args[1]);
				logger.info("Remote command issued:" + cmdline.toString());
				break;
			case "mtime":
				if (args == null || args.length < 2) {
					throw new Exception("Unsufficient number of arguments for command " + cmd);
				}
				c.setMtime(args[0], Integer.parseInt(args[1]));
				logger.info("Remote command issued:" + cmdline.toString());
				break;
			case "version":
				logger.info(String.format("ClientVersion:%s ServerVersion:%s", c.version(), Integer.toString(c.getServerVersion())));
				logger.info("Remote command issued:" + cmdline.toString());
				break;
			default:
				throw new RuntimeException("Unknown command " + cmd);
			}
		}
	}

	// PULL DATA ===================================
	static public class PullConfig implements Serializable {
		private static final long serialVersionUID = 1L;
		public String remotePath;
		public String remoteName;
		public String remoteFlagName;
		public String encoding;
		public boolean isBinary;
		public boolean delayArchiveDelete;
		public boolean stripBOM;
		public String remoteArchive;
		public boolean remoteCreatePaths;
		public String localTmpPath;
		public String localPath;
		public String localName;
		public long diskThresholdBytes = 0L;
		public int dataTimeoutMS = 30000;
	}

	static public class DocData implements Serializable {
		private static final long serialVersionUID = 1L;
		public String data;
		public String encoding;
		public boolean isReference;
		public boolean isBinary;
		public String remoteName;
		public String remoteArchive;
		public String localName;
		public long remoteTimestamp;
		public long localTimestamp;
		public long remoteSize;
		public long localSize;
		public String remoteUser;
	}

	public DocData pullDynamicFromServer(final PullConfig config) throws Exception {
		// 0: data
		// 1: encoding
		// 2: isReference
		// 3: isBinary
		// 4 : remoteName
		// 5 : localName
		DocData result = new DocData();
		// long size = fileSize(config.remotePath, config.remoteName);
		SftpATTRS attr = getFileAttrs(config.remotePath, config.remoteCreatePaths, config.remoteName);
		long size = attr.getSize();
		if (size >= config.diskThresholdBytes) {
			File dstFile = pullFileFromServer(config);
			if (dstFile != null) {
				result.data = dstFile.getAbsolutePath();
				result.encoding = (config.encoding != null) ? config.encoding : "UTF-8";
				result.isReference = true;
				result.isBinary = config.isBinary;
				result.remoteName = config.remoteName;
				result.remoteArchive = config.remoteArchive;
				result.localName = config.localName;
				result.remoteTimestamp = attr.getMTime();
				result.localTimestamp = dstFile.lastModified();
				result.remoteSize = attr.getSize();
				result.localSize = dstFile.length();
				result.remoteUser = attr.getGId() + ":" + attr.getUId();
			}
		} else {
			result.data = pullDataFromServer(config);
			result.encoding = (config.encoding != null) ? config.encoding : "UTF-8";
			result.isReference = false;
			result.isBinary = config.isBinary;
			result.remoteName = config.remoteName;
			result.remoteArchive = config.remoteArchive;
			result.localName = config.localName;
			result.remoteTimestamp = attr.getMTime();
			result.localTimestamp = System.currentTimeMillis();
			result.remoteSize = attr.getSize();
			result.localSize = attr.getSize();
			result.remoteUser = attr.getGId() + ":" + attr.getUId();
		}
		return result;
	}

	private File pullFileFromServer(final PullConfig config) throws Exception {
		checkConnected(config.remotePath, config.remoteCreatePaths);
		String myLocalName = config.localName;
		if (myLocalName == null || myLocalName.length() == 0) {
			myLocalName = config.remoteName;
		}
		// check if dest file already exists. If so delete
		File destFile = new File(config.localPath + '/' + myLocalName);
		if (destFile.exists()) {
			if (!destFile.delete()) {
				throw new Exception("Can not delete existing local file:" + destFile.getAbsolutePath());
			}
		}
		if (destFile.getParentFile() != null && !destFile.getParentFile().exists()) {
			destFile.getParentFile().mkdirs();
		}
		// check if tmp file already exists. If so delete
		File tmpFile = new File(config.localTmpPath + '/' + myLocalName);
		if (tmpFile.exists()) {
			if (!tmpFile.delete()) {
				throw new Exception("Can not delete existing local file:" + tmpFile.getAbsolutePath());
			}
		}
		if (tmpFile.getParentFile() != null && !tmpFile.getParentFile().exists()) {
			tmpFile.getParentFile().mkdirs();
		}
		try {
			// get the remote file
			logger.info("Getting file:" + config.remoteName + " to " + myLocalName + " local dir: " + config.localPath + " via:" + config.localTmpPath);
			checkConnected(config.remotePath, config.remoteCreatePaths);
			if (config.dataTimeoutMS > 0) {
				setSSHSessionTimeout(config.dataTimeoutMS);
			}
			downloadFile(config.remotePath, config.remoteCreatePaths, config.remoteName, destFile.getAbsolutePath(), config.localTmpPath, config.stripBOM);
			// delete or archive
			if (!config.delayArchiveDelete) {
				archiveOrDeleteFileFromServer(config);
			}
		} catch (Exception e) {
			destFile.delete();
			tmpFile.delete();
			throw e;
		}
		return destFile;
	}

	private boolean pullStreamFromServer(final PullConfig config, final OutputStream outputStream) throws Exception {
		checkConnected(config.remotePath, config.remoteCreatePaths);
		try {
			if (config.dataTimeoutMS > 0) {
				setSSHSessionTimeout(config.dataTimeoutMS);
			}
			// get the remote file
			logger.info("Getting file:" + config.remoteName);
			if (config.stripBOM) {
				downloadStreamSkipBOM(config.remotePath, config.remoteCreatePaths, config.remoteName, outputStream);
			} else {
				downloadStream(config.remotePath, config.remoteCreatePaths, config.remoteName, outputStream);
			}
			// delete or archive
			if (!config.delayArchiveDelete) {
				archiveOrDeleteFileFromServer(config);
			}
			if (config.dataTimeoutMS > 0) {
				setSSHSessionTimeout(timeout);
			}
		} catch (Exception e) {
			logger.error("Exception happened in pullStreamFromServer:" + e, e);
			throw e;
		}
		return true;
	}

	private String pullDataFromServer(final PullConfig config) throws Exception {
		String data = "";
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		OutputStream out = baos;
		try {
			if (config.isBinary) {
				out = new Base64OutputStream(baos, true, 0, new byte[0]);
			}
			pullStreamFromServer(config, out);
			if (config.encoding != null && config.encoding.length() > 0) {
				data = baos.toString(config.encoding);
			} else {
				data = baos.toString();
			}
		} finally {
			IOUtils.closeQuietly(out);
		}
		return data;
	}

	public void archiveOrDeleteFileFromServer(final PullConfig config) throws Exception {
		checkConnected(config.remotePath, config.remoteCreatePaths);
		try {
			ChannelSftp c = getFTPChannel();
			// delete or archive
			if (config.dataTimeoutMS > 0) {
				setSSHSessionTimeout(config.dataTimeoutMS);
			}
			if (config.remoteArchive != null && config.remoteArchive.length() > 0) {
				checkRemotePath(config.remoteArchive, config.remoteCreatePaths);
				String archiveDir = addPathDelimiter(config.remoteArchive);
				String archiveName = archiveDir + config.remoteName + "." + getTimeStamp();
				try {
					while (checkExistence(archiveName, c)) {
						checkConnected(config.remotePath, config.remoteCreatePaths);
						TimeUnit.MILLISECONDS.sleep(5);
						archiveName = archiveDir + config.remoteName + "." + getTimeStamp();
					}
					checkConnected(config.remotePath, config.remoteCreatePaths);
					c.rename(config.remoteName, archiveName);
					logger.info("Archived " + config.remoteName + " to " + archiveName);
				} catch (Exception e) {
					checkConnected(config.remotePath, config.remoteCreatePaths);
					if (checkExistence(config.remoteName, c)) {
						c.rm(config.remoteName);
						logger.info("Deleted " + config.remoteName);
					}
				}
			} else {
				checkConnected(config.remotePath, config.remoteCreatePaths);
				if (checkExistence(config.remoteName, c)) {
					c.rm(config.remoteName);
					logger.info("Deleted " + config.remoteName);
				}
				logger.info("Deleted " + config.remoteName);
			}
			// if applicable delete flagfile
			if (config.remoteFlagName != null && config.remoteFlagName.length() > 0) {
				checkConnected(config.remotePath, config.remoteCreatePaths);
				if (checkExistence(config.remoteFlagName, c)) {
					c.rm(config.remoteFlagName);
					logger.info("Deleted flagFile " + config.remoteFlagName);
				}
			}
			if (config.dataTimeoutMS > 0) {
				setSSHSessionTimeout(timeout);
			}
		} catch (Exception e) {
			logger.error("Exception happened in archiveOrDeleteFileFromServer:" + e, e);
			throw e;
		}
	}

	private void downloadStream(final String remotePath, final boolean createRemotePath, String remoteName, final OutputStream outStream) throws Exception {
		checkConnected(remotePath, createRemotePath);
		changeDir(remotePath, createRemotePath);
		ChannelSftp c = getFTPChannel();
		try {
			InputStream inStream = c.get(remoteName);
			try {
				IOUtils.copyLarge(inStream, outStream);
			} finally {
				IOUtils.closeQuietly(inStream);
			}
		} finally {
			IOUtils.closeQuietly(outStream);
		}
	}

	@SuppressWarnings("deprecation")
	private void downloadStreamSkipBOM(final String remotePath, final boolean createRemotePath, final String remoteName, final OutputStream outStream) throws Exception {
		checkConnected(remotePath, createRemotePath);
		changeDir(remotePath, createRemotePath);
		ChannelSftp c = getFTPChannel();
		if (!remoteFileExists(remotePath, createRemotePath, remoteName)) {
			throw new Exception("Remote file " + remoteName + " does not exists at location " + remotePath);
		}
		try {
			InputStream inStream = new BOMInputStream(c.get(remoteName), false);
			try {
				IOUtils.copyLarge(inStream, outStream);
			} finally {
				IOUtils.closeQuietly(inStream);
			}
		} finally {
			IOUtils.closeQuietly(outStream);
		}
	}

	private File checkPath(File file) {
		File parent = file.getParentFile();
		if (parent != null && !parent.exists()) {
			parent.mkdirs();
		}
		return file;
	}

	private File downloadFile(final String remotePath, final boolean createRemotePath, final String remoteName, final String localFullName, final String localTmpDir, boolean stripBOM) throws Exception {
		File localTmpFile = checkPath(new File(addPathDelimiter(localTmpDir) + remoteName));
		OutputStream outputStream = new FileOutputStream(localTmpFile);
		try {
			if (stripBOM) {
				downloadStreamSkipBOM(remotePath, createRemotePath, remoteName, outputStream);
			} else {
				downloadStream(remotePath, createRemotePath, remoteName, outputStream);
			}
		} finally {
			IOUtils.closeQuietly(outputStream);
		}

		if (!localTmpFile.exists()) {
			String info = "Download file " + remoteName + " failed. Local file does not exist.";
			logger.error(info);
			throw new Exception(info);
		}
		File destFile = checkPath(new File(localFullName));
		if (!destFile.equals(localTmpFile)) {
			if (destFile.exists()) {
				if (!destFile.delete()) {
					String info = "Unable to delete existing destination file " + destFile.getAbsolutePath();
					logger.error(info);
					throw new Exception(info);
				}
			}
			// move the file to the destination
			try {
				FileUtils.moveFile(localTmpFile, destFile);
			} catch (IOException e) {
				String info = "Unable to move local temp file " + localTmpFile.getAbsolutePath() + " to  " + destFile.getAbsolutePath();
				logger.error(info);
				throw new Exception(info);
			}
			// remove the temp file
			if (localTmpFile.exists() && !localTmpFile.delete()) {
				String info = "Unable to delete temporary file " + localTmpFile.getAbsolutePath();
				logger.error(info);
				throw new Exception(info);
			}
			localTmpFile = destFile;
			logger.info("Downloaded " + remoteName + " to " + localTmpFile.getAbsolutePath());
		}

		return localTmpFile;
	}

	// LIST FUNCTIONS ===================================
	static public class ListConfig implements Serializable {
		private static final long serialVersionUID = 1L;
		public String remotePath;
		public boolean remoteCreatePaths;
		public String remoteMask;
		public boolean isRegExp = false;
		public boolean isFlag = false;
		public String dataExtension = "";
		public int maxFiles;
		public long stableTimeMSec = -1;
		public long serverOffsetMSec = 0L;
		public int dataTimeoutMS = 30000;
		public boolean allowZeroSize = false;
		public String outRootName = "RFiles";
		public String outItemName = "RFile";
		public String outNamespace= "urn:com:ceva:eai:bwce:sftp:remotelist";
	}

	private List<LsEntry> getRemoteFileList(ListConfig config) throws Exception {
		final List<LsEntry> rFiles = new ArrayList<>();
		ChannelSftp c = getFTPChannel();
		checkConnected(config.remotePath, config.remoteCreatePaths);
		changeDir(config.remotePath, config.remoteCreatePaths);
		String regexpmask = "^.*$ ";
		String remoteMask = config.remoteMask;
		if (config.isRegExp) {
			remoteMask = "*";
			regexpmask = config.remoteMask;
		}
		final Pattern pmask = Pattern.compile(regexpmask);
		final long currentDT = System.currentTimeMillis();

		try {
			c.ls(remoteMask, new ChannelSftp.LsEntrySelector() {
				int filecount = 0;

				@Override
				public int select(LsEntry le) {
					int result = ChannelSftp.LsEntrySelector.CONTINUE;
					boolean isOK = false;
					if (config.maxFiles <= 0 || filecount < config.maxFiles) {
						long filestamp = (le.getAttrs().getMTime() * 1000L) + config.serverOffsetMSec;
						long stableMSM = currentDT - filestamp;
						long size = le.getAttrs().getSize();
						logger.debug("File " + le.getFilename() + " size:" + size + " systemstamp: " + currentDT + ", filestamp:" + filestamp + " (" + le.getAttrs().getMtimeString() + "), stable for:" + stableMSM + " required:" + config.stableTimeMSec);
						isOK = (config.allowZeroSize || size > 0) && !le.getAttrs().isDir() && stableMSM > config.stableTimeMSec;
						if (!isOK) {
							logger.debug("File " + le.getFilename() + " not added because of size:" + size + " or not file:" + !le.getAttrs().isDir() + " or not stable:" + stableMSM + " (ts:" + le.getAttrs().getMtimeString() + ")");
						}
						if (isOK && config.isRegExp) {
							isOK = pmask.matcher(le.getFilename()).matches();
							if (!isOK) {
								logger.debug("File " + le.getFilename() + " not added because name does not match regexp " + config.remoteMask);
							}
						}
					} else {
						logger.debug("File " + le.getFilename() + " not added because maxfiles " + config.maxFiles + " are reached");
						result = ChannelSftp.LsEntrySelector.BREAK;
					}
					if (isOK) {
						rFiles.add(le);
						filecount++;
					}

					return result;
				}
			});
		} catch (SftpException fe) {
			if (fe.id != ChannelSftp.SSH_FX_NO_SUCH_FILE) {
				throw (fe);
			} else {
				logger.warn("No files were found.");
			}

		}

		Collections.sort(rFiles, (LsEntry f1, LsEntry f2) -> {
			int result;
			try {
				long f1lm = f1.getAttrs().getMTime();
				long f2lm = f2.getAttrs().getMTime();
				result = Long.valueOf(f1lm).compareTo(f2lm);
				if (result == 0) {
					result = f1.getFilename().compareTo(f2.getFilename());
				}
			} catch (Exception ex) {
				result = 0;
			}
			return result;
		});

		return rFiles;
	}

	public String getRemoteFilelistXML(final ListConfig config) throws Exception {
		StringBuilder filesXML = new StringBuilder();
        int fileCount=0;
		filesXML.append("<").append(config.outRootName).append(" xmlns=\"").append(config.outNamespace).append("\">");
		try {

			ChannelSftp c = getFTPChannel();
			if (config.dataTimeoutMS > 0) {
				setSSHSessionTimeout(config.dataTimeoutMS);
			}
			checkConnected(config.remotePath, config.remoteCreatePaths);
			logger.debug("Current remote path:" + c.pwd());
			if (config.remotePath != null && config.remotePath.length() > 0) {
				changeDir(config.remotePath, config.remoteCreatePaths);
			}

			String myDataExtension = "";
			if (config.dataExtension != null) {
				myDataExtension = config.dataExtension;
			}
			String myFlagExtension = ".tmp";
			if (config.isFlag) {
				int i = config.remoteMask.lastIndexOf(".");
				if (i >= 0) {
					myFlagExtension = config.remoteMask.substring(i).replaceAll("\\*|\\?", "");
				}
				if (myDataExtension.length() > 0 && !myDataExtension.startsWith(".")) {
					myDataExtension = "." + myDataExtension;
				}
			}

			try {
				List<LsEntry> list = getRemoteFileList(config);
				if (list != null) {
					int maxNumber = list.size();
					if (config.maxFiles > 0 && maxNumber > config.maxFiles) {
						maxNumber = config.maxFiles;
					}
					for (int i = 0; i < maxNumber; i++) {
						try {
							LsEntry lsEntry = list.get(i);
							if (!lsEntry.getAttrs().isDir()) {
								String myRemoteName = lsEntry.getFilename();
								String myFlagName = "";
								long mTime = lsEntry.getAttrs().getMTime() + config.serverOffsetMSec;
								long size = lsEntry.getAttrs().getSize();
								// check when using flags / trigger files
								if (config.isFlag) {
									myFlagName = lsEntry.getFilename();
									myRemoteName = myRemoteName.replaceAll(myFlagExtension, myDataExtension);
									// check if data file exists
									checkConnected(config.remotePath, config.remoteCreatePaths);
									SftpATTRS myDataFile = getFileAttrs(config.remotePath, config.remoteCreatePaths, myRemoteName);
									if (myDataFile == null) {
										logger.warn("Data file:" + myRemoteName + " which belongs to flagfile:" + myFlagName + " does not exist.");
										// delete flag file
										checkConnected(config.remotePath, config.remoteCreatePaths);
										c.rm(myFlagName);
										// continue with next file
										continue;
									}
									mTime = myDataFile.getMTime() + config.serverOffsetMSec;
									size = myDataFile.getSize();
								}

								filesXML.append("<").append(config.outItemName).append(">");
								filesXML.append("<name>").append(StringEscapeUtils.escapeXml(myRemoteName)).append("</name>");
								filesXML.append("<size>").append(StringEscapeUtils.escapeXml(Long.toString(size))).append("</size>");
								filesXML.append("<lastModified>").append(StringEscapeUtils.escapeXml(Long.toString(mTime))).append("</lastModified>");
								if (config.isFlag) {
									filesXML.append("<flagName>").append(StringEscapeUtils.escapeXml(myFlagName)).append("</flagName>");
								}
								filesXML.append("</").append(config.outItemName).append(">");
								fileCount++;
							}

						} catch (Exception e) {
							if (e instanceof SftpException) {
								SftpException se = (SftpException) e;
								// is the exception fatal ?
								if (se.id == ChannelSftp.SSH_FX_CONNECTION_LOST || se.id == ChannelSftp.SSH_FX_FAILURE || se.id == ChannelSftp.SSH_FX_NO_CONNECTION) {
									throw se;
								} else {
									logger.warn("Warning during listing:" + se.getMessage(), se);
								}
							} else {
								logger.warn("Warning during listing:" + e.getMessage(), e);
							}
						}
					}
				}
				if (config.dataTimeoutMS > 0) {
					setSSHSessionTimeout(timeout);
				}
			} catch (SftpException fe) {
				if (fe.id != ChannelSftp.SSH_FX_NO_SUCH_FILE) {
					throw (fe);
				} else {
					logger.warn("No files were found.");
				}

			}
		} catch (Exception e) {
			if (fileCount==0) {
				throw e;
			} else {
				if (e instanceof SftpException) {
					SftpException se = (SftpException) e;
					logger.error("Exception was thrown listing on " + getHost() + ":" + getPort() + ":" + se.id + ":" + e, e);

				} else {
					logger.error("Exception was thrown listing on " + getHost() + ":" + getPort() + ":" + e, e);
				}
			}
		}
		filesXML.append("</").append(config.outRootName).append(">");		
		return filesXML.toString();
	}

	// PUSH DATA ===================================
	static public class PushConfig implements Serializable {
		private static final long serialVersionUID = 1L;
		public String remoteTmpPath;
		public String remotePath;
		public boolean remoteCreatePaths;
		public String remoteName;
		public String remoteTmpName;
		public String remoteEncoding;
		public boolean rename;
		public boolean useFlag;
		public String flagExtension;
		public String flagContent;
		public int dataTimeoutMS;
		public boolean forceBinary;
		public String compressionMethod;
	}

	public class DocPushData implements Serializable {
		private static final long serialVersionUID = 1L;
		private String remoteTmpPath;
		private String remotePath;
		private String remoteName;
		private String remoteTmpName;
		private String remoteFlagName;
		private final List<String> additionalInfo = new ArrayList<>();

		public String getRemoteName() {
			return remoteName;
		}

		public String getRemotePath() {
			return remotePath;
		}

		public String getRemoteTmpName() {
			return remoteTmpName;
		}

		public String getRemoteTmpPath() {
			return remoteTmpPath;
		}

		public String getRemoteFlagName() {
			return remoteFlagName;
		}

		public DocPushData withRemoteTmpPath(String path) {
			this.remoteTmpPath = path;
			return this;
		}

		public DocPushData withRemotePath(String path) {
			this.remotePath = path;
			return this;
		}

		public DocPushData withRemoteName(String name) {
			this.remoteName = name;
			return this;
		}

		public DocPushData withRemoteTmpName(String name) {
			this.remoteTmpName = name;
			return this;
		}

		public DocPushData withRemoteFlagName(String name) {
			this.remoteFlagName = name;
			return this;
		}

		public DocPushData addAdditionalInfo(String info) {
			logger.info(info);
			this.additionalInfo.add(info);
			return this;
		}

		public String[] getAdditionalInfo() {
			return additionalInfo.stream().toArray(String[]::new);
		}

	}

	@SuppressWarnings("unchecked")
	private DocPushData pushStreamToServer(final InputStream _stream, final PushConfig config, final String _streamName) throws Exception {
		DocPushData dpdata = new DocPushData().withRemoteName(_streamName).withRemotePath(config.remotePath).withRemoteTmpName(config.remoteTmpName).withRemoteTmpPath(config.remoteTmpPath);
		String streamName = _streamName;
		InputStream stream = _stream;
		if (config.compressionMethod != null) {
			switch (config.compressionMethod.toUpperCase()) {
			case "ZIP":
				stream = new ZipCompressingInputStream(_streamName, _stream);
				streamName = FilenameUtils.removeExtension(_streamName) + ".zip";
				break;
			case "GZIP":
				stream = new GzipCompressingInputStream(_stream);
				streamName = _streamName + ".gz";
				break;
			default:
				stream = _stream;
				break;
			}
		}
		logger.info("pushStreamToServer:" + "Name:" + streamName + ((config.compressionMethod != null) ? ", inArchiveName:" + _streamName + ", compression:" + config.compressionMethod : "") + ",remoteTmpPath:" + config.remoteTmpPath + ",remotePath:" + config.remotePath + ",remoteName:" + config.remoteName + ",rename:" + config.rename + ",useFlag:" + config.useFlag + ",flagExtension:" + config.flagExtension + ",flagContent:" + config.flagContent);

		ChannelSftp c = getFTPChannel();
		logger.debug("Channel connected. Current remote path:" + c.pwd());
		logger.debug("Current remote path:" + c.pwd());
		logger.debug("Current local path:" + c.lpwd());
		checkRemotePath(config.remotePath, config.remoteCreatePaths);
		c.cd(config.remotePath);
		logger.debug("Changed dir:" + c.pwd());

		try {
			if (config.dataTimeoutMS > 0) {
				setSSHSessionTimeout(config.dataTimeoutMS);
			}
			String rName = config.remoteName;
			if (rName == null || rName.length() <= 0) {
				rName = streamName;
			}
			String rTmpName = config.remoteTmpName;
			if (rTmpName == null || rTmpName.length() <= 0) {
				rTmpName = rName;
			}
			try {
				logger.debug("Checking if " + rName + " already exists.");
				List<String> list = c.ls(rName);
				if (list != null && !list.isEmpty()) {
					logger.debug(rName + " already exists, trying to delete.");
					c.rm(rName);
					logger.debug(rName + " deleted.");
				} else {
					logger.debug(rName + " does not already exist.");
				}
			} catch (SftpException se) {
				if (se.id != ChannelSftp.SSH_FX_NO_SUCH_FILE && se.id != ChannelSftp.SSH_FX_BAD_MESSAGE && se.id != ChannelSftp.SSH_FX_OP_UNSUPPORTED) {
					throw (se);
				}
			}
			if (config.remoteTmpPath != null && config.remoteTmpPath.length() > 0 && !config.remoteTmpPath.equals(config.remotePath)) {
				checkRemotePath(config.remoteTmpPath, config.remoteCreatePaths);
				c.cd(config.remoteTmpPath);
				logger.debug("Changed to remote tmp dir:" + c.pwd());
				int mode = ChannelSftp.OVERWRITE;
				logger.debug("Putting file:" + rTmpName + "(" + streamName + ") to " + c.pwd());
				try {
					c.put(stream, rTmpName, mode);
				} finally {
					IOUtils.closeQuietly(stream);
				}
				dpdata.remoteName = rName;
				dpdata.remoteTmpName = rTmpName;
				dpdata.addAdditionalInfo("Put file:" + rTmpName + " to " + c.pwd());
				logger.debug("Renaming:" + rTmpName + " to " + config.remotePath + '/' + rName);
				c.rename(rTmpName, config.remotePath + '/' + rName);
				dpdata.addAdditionalInfo("Renamed:" + rTmpName + " to " + config.remotePath + '/' + rName);
			} else {
				checkRemotePath(config.remotePath, config.remoteCreatePaths);
				c.cd(config.remotePath);
				logger.debug("Changed dir:" + c.pwd());
				int mode = ChannelSftp.OVERWRITE;
				if (config.rename) {
					if (rTmpName.equals(rName)) {
						rTmpName = "~" + rName + ".tmp";
					}
					logger.debug("Putting file:" + rTmpName + "(" + streamName + ") to " + c.pwd());
					try {
						c.put(stream, rTmpName, mode);
					} finally {
						IOUtils.closeQuietly(stream);
					}
					dpdata.remoteName = rName;
					dpdata.remoteTmpName = rTmpName;
					dpdata.addAdditionalInfo("Put file:" + rTmpName + " to " + c.pwd());
					logger.debug("Renaming:" + rTmpName + " to " + rName);
					c.rename(rTmpName, rName);
					dpdata.addAdditionalInfo("Renamed:" + rTmpName + " to " + rName);
				} else {
					logger.debug("Putting file:" + rName + "(" + streamName + ") to " + c.pwd());
					try {
						c.put(stream, rName, mode);
					} finally {
						IOUtils.closeQuietly(stream);
					}
					dpdata.remoteName = rName;
					dpdata.addAdditionalInfo("Put file:" + rName + " to " + c.pwd());
				}
			}
			if (config.useFlag) {
				checkRemotePath(config.remotePath, config.remoteCreatePaths);
				c.cd(config.remotePath);
				logger.debug("Changed dir:" + c.pwd());
				String flagName = createFlagName(rName, config.flagExtension);
				if (checkExistence(flagName, c)) {
					c.rm(flagName);
					logger.debug("Removed existing triggerfile " + flagName + " from " + c.pwd());
				}
				uploadFlagFile(flagName, config.flagContent, c);
				dpdata.remoteFlagName = flagName;
				dpdata.addAdditionalInfo("Put flag file with name " + flagName + " to folder " + config.remotePath);
			}
			if (config.dataTimeoutMS > 0) {
				setSSHSessionTimeout(timeout);
			}
		} catch (Exception e) {
			String error;
			if (e instanceof SftpException) {
				SftpException se = (SftpException) e;
				error = "SFTP Exception occured during send:code:" + se.id + ", msg:" + se.getMessage();
				logger.error(error, se);
			} else {
				error = "Exception occured during send:" + e.getClass().getName() + " : " + e.getMessage();
				logger.error("Exception occured during send:" + e.getClass().getName() + " : " + e.getMessage(), e);
			}
			throw new Exception(error, e);
		}
		return dpdata;
	}

	@SuppressWarnings("deprecation")
	public DocPushData pushDocumentToServer(final Document doc, final PushConfig config) throws Exception {
		if (doc == null) {
			throw new Exception("No document was assigned for transfer!");
		}
		if (config == null) {
			throw new Exception("No push config was assigned for transfer!");
		}
		InputStream dis;
		if (!config.forceBinary && config.remoteEncoding != null && config.remoteEncoding.length() > 0 && !config.remoteEncoding.equalsIgnoreCase(doc.getDocumentEncoding())) {
			dis = new ReaderInputStream(doc.retrieveContentReader(), config.remoteEncoding);
		} else {
			dis = doc.retrieveContentStream();
		}
		DocPushData dpdata;
		try {
			dpdata = pushStreamToServer(dis, config, doc.getDocumentName());
		} finally {
			IOUtils.closeQuietly(dis);
		}
		return dpdata;
	}

}
