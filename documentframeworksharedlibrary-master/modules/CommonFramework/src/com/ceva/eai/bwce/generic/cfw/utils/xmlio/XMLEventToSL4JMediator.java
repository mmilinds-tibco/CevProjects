package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

public class XMLEventToSL4JMediator {

	protected String[] includePath = null;
	protected String[] excludePath = null;
	protected boolean silent = false;
	protected boolean useFullpath = false;
	protected boolean nameSpaceAware = false;
	protected String loggerName = "";
	protected String logLevel = "";
	protected String defaultLoggerName = "";
	protected String defaultLogLevel = "";
	
	public XMLEventToSL4JMediator() {
	}

	public void log(String loggerName, String logLevel, String logMessage, String eventMeta) throws Exception {
		SimpleXMLToStringMap xmlToMap = new SimpleXMLToStringMap();
		if(includePath!=null) {
			List<String> includeList = new ArrayList<>();
			for (String path : includePath) {
				includeList.add(path);
			}
			xmlToMap.addIncludePaths(includeList);
		}
		if(excludePath!=null) {
			List<String> excludeList = new ArrayList<>();
			for (String path : excludePath) {
				excludeList.add(path);
			}
			xmlToMap.addIncludePaths(excludeList);
		}
		xmlToMap.setSilent(silent);
		xmlToMap.setUseFullPath(useFullpath);
		xmlToMap.setUseQNames(nameSpaceAware);
		String _loggerName = loggerName;
		if(_loggerName==null || _loggerName.isEmpty()) {
			_loggerName = defaultLoggerName;
		}
		if(_loggerName==null || _loggerName.isEmpty()) {
			_loggerName = this.getClass().getName();
		}
		String _logLevel = logLevel;
		if(_logLevel==null || _logLevel.isEmpty()) {
			_logLevel = defaultLogLevel;
		}
		if(_logLevel==null || _logLevel.isEmpty()) {
			_logLevel = "debug";
		}

		Logger logger = LoggerFactory.getLogger(_loggerName);
		Map<String, String> metaMap = xmlToMap.extract(eventMeta);
		for (Map.Entry<String, String> entry : metaMap.entrySet()) {
			MDC.put(entry.getKey(), entry.getValue());
		}
		switch (_logLevel.toLowerCase()) {
		case "debug":
			if (logger.isDebugEnabled()) {
				logger.debug(logMessage);
			}
			break;
		case "warning":
			if (logger.isWarnEnabled()) {
				logger.warn(logMessage);
			}
			break;
		case "error":
			if (logger.isErrorEnabled()) {
				logger.error(logMessage);
			}
			break;
		case "info":
		default:
			if(logger.isInfoEnabled()) {
				logger.info(logMessage);
			}
			break;
		}
		for (Map.Entry<String, String> entry : metaMap.entrySet()) {
			MDC.remove(entry.getKey());
		}
	}

	public String[] getIncludePath() {
			return includePath;
		}
	public void setIncludePath(String[] val) {
			includePath = val;
		}

	public String[] getExcludePath() {
			return excludePath;
		}
	public void setExcludePath(String[] val) {
			excludePath = val;
		}

	public boolean isSilent() {
			return silent;
		}
	public void setSilent(boolean val) {
			silent = val;
		}

	public boolean isUseFullpath() {
			return useFullpath;
		}
	public void setUseFullpath(boolean val) {
			useFullpath = val;
		}

	public boolean isNameSpaceAware() {
			return nameSpaceAware;
		}
	public void setNameSpaceAware(boolean val) {
			nameSpaceAware = val;
		}

	public String getLoggerName() {
			return loggerName;
		}
	public void setLoggerName(String val) {
			loggerName = val;
		}

	public String getLogLevel() {
			return logLevel;
		}
	public void setLogLevel(String val) {
			logLevel = val;
		}

	public String getDefaultLoggerName() {
			return defaultLoggerName;
		}
	public void setDefaultLoggerName(String val) {
			defaultLoggerName = val;
		}

	public String getDefaultLogLevel() {
			return defaultLogLevel;
		}
	public void setDefaultLogLevel(String val) {
			defaultLogLevel = val;
		}

}
