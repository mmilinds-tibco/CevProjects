package com.ceva.eai.bwce.generic.cfw.xpathfnc.stringutil;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.StringTokenizer;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.CRC32;

import org.apache.commons.lang.StringEscapeUtils;
//import org.genxdm.Model;
//import org.genxdm.NodeKind;
//import org.genxdm.ProcessingContext;
//import org.genxdm.bridgekit.filters.NamespaceFixupFilter;
//import org.genxdm.io.ContentHandler;
//import org.genxdm.typed.TypedContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.xpathfnc.utils.Base62Converter;
import com.ceva.eai.bwce.generic.cfw.xpathfnc.utils.CommonUtils;
import com.ceva.eai.bwce.generic.cfw.xpathfnc.utils.DocumentPropertyUtils;
import com.ceva.eai.bwce.generic.cfw.xpathfnc.utils.GlobalInstanceUtilityOsgi;
import com.ceva.eai.bwce.generic.cfw.xpathfnc.utils.HostNameUtility;
import com.ceva.eai.bwce.generic.cfw.xpathfnc.utils.SnowflakeIdGeneratorV1;
import com.ceva.eai.bwce.generic.cfw.xpathfnc.utils.SnowflakeIdGeneratorV2;
import com.ceva.eai.bwce.generic.cfw.xpathfnc.utils.XMLChars;
import com.tibco.xml.cxf.common.annotations.XPathFunction;
import com.tibco.xml.cxf.common.annotations.XPathFunctionGroup;
import com.tibco.xml.cxf.common.annotations.XPathFunctionParameter;
//import com.tibco.genxdm.extras.helpers.NamespaceHelper;
//import com.tibco.genxdm.extras.io.EscapingWriter;
//import com.tibco.genxdm.extras.io.PrettyPrintFilter;
//import com.tibco.genxdm.extras.io.RootPrefixChangingFilter;
import com.tibco.security.AXSecurityException;
import com.tibco.security.ObfuscationEngine;


@XPathFunctionGroup(category = "Ceva String Functions", prefix = "strutils", namespace = "urn:ceva:eai:bwce:cfw:doc:xpathfnc:strutils", helpText = "CEVA String functions")
public class StringTypeUtilsImpl {
	
	Logger logger = LoggerFactory.getLogger(StringTypeUtilsImpl.class);
	
	private String decrypt(final String value) {
		String val = value;
		try {
			if (ObfuscationEngine.hasEncryptionPrefix(value)) {
				try {
					val = new String(ObfuscationEngine.decrypt(value));
				} catch (AXSecurityException sei) {
					throw new RuntimeException(sei);
				}
			}
		} catch (AXSecurityException se) {
			val = value;
		}
		return val;
	} 	

	private Map<String, String> stringToMap(final String inputStr) {
		Map<String, String> map = new HashMap<>();
		if (inputStr != null && inputStr.length() > 0) {
			String[] entries = inputStr.split("\\|\\|");
			for (String entry : entries) {
				String[] keyValPair = entry.split("==");
				if (keyValPair.length == 2) {
					map.put(keyValPair[0], keyValPair[1]);
				} else if (keyValPair.length == 1) {
					map.put(keyValPair[0], "");
				}
			}
		}
		return map;
	}

	// Function to convert options string to Pattern flags
	private int getPatternFlags(String options) {
		int flags = 0;
		if (options == null || options.isEmpty()) {
			return flags;
		}
		// Map string options to corresponding Pattern flags
		for (char option : options.toCharArray()) {
			switch (option) {
			case 'i': // Case Insensitive
				flags |= Pattern.CASE_INSENSITIVE;
				break;
			case 'm': // Multiline
				flags |= Pattern.MULTILINE;
				break;
			case 's': // Dotall (Allows . to match newlines)
				flags |= Pattern.DOTALL;
				break;
			case 'u': // Unicode case
				flags |= Pattern.UNICODE_CASE;
				break;
			case 'x': // Ignore whitespace/comments (Free-spacing mode)
				flags |= Pattern.COMMENTS;
				break;
			default:
				throw new IllegalArgumentException("Unknown option: " + option);
			}
		}
		return flags;
	}
	

	
	@XPathFunction(helpText = "Returns formatted document property string with category, name, type and value", parameters = {
			@XPathFunctionParameter(name = "category", optional = true, optionalValue = DocumentPropertyUtils.CATEGORY),
			@XPathFunctionParameter(name = "name", optional = false),
			@XPathFunctionParameter(name = "type", optional = true, optionalValue = DocumentPropertyUtils.PROP_STRING_TYPE),
			@XPathFunctionParameter(name = "value", optional = false)
			})
	public String getDocPropString(String category, String name, String type, String value) {
		return DocumentPropertyUtils.getDocPropertyString(category, name, type, value);		
	}
		
	@XPathFunction(helpText = "Returns formatted document property string from header key (formatted or unformatted) and header value", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = "")
			})
	public String getDocPropFromHeaderString(String key, String value) {
		return DocumentPropertyUtils.getDocPropertyStringFromKeyValue(key, value);
	}	

	@XPathFunction(helpText = "Returns formatted header name from document property", parameters = {
			@XPathFunctionParameter(name = "name", optional = false, optionalValue = "")
			})
	public String getDocPropToHeaderName(String name) {
		return DocumentPropertyUtils.getHeaderNameFromDocProperty(name);
	}	
	
	@XPathFunction(helpText = "Returns formatted header name from document property with custom category", parameters = {
			@XPathFunctionParameter(name = "category", optional = false),
			@XPathFunctionParameter(name = "name", optional = false)
			})
	public String getDocPropWithCategoryToHeaderName(String category, String name) {
		return DocumentPropertyUtils.getHeaderNameFromDocPropertyWithCategory(category,name);
	}	
	
	@XPathFunction(helpText = "Returns formatted document property string from header key (formatted or unformatted), optional header data type and header value", parameters = {
			@XPathFunctionParameter(name = "key", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "datatype", optional = true, optionalValue = ""),
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = "")
			})
	public String getDocPropFromTypedHeaderString(String key, String datatype, String value) {
		return DocumentPropertyUtils.getDocPropertyStringFromKeyValue(key, datatype, value);
	}	
	

	@XPathFunction(helpText = "Returns the globally unique identifier GUID, possible types: UID, VMID, UISFV1, UISFV2, UUID, UIDC, UUIDA, UUIDJ", parameters = {
			@XPathFunctionParameter(name = "typeGUID", optional = false, optionalValue = "") })
	public String getGUID(String typeGUID) {
		String GUID;
		switch (typeGUID) {
		case "UID":
			GUID = (new java.rmi.server.UID()).toString();
			break;
		case "VMID":
			GUID = (new java.rmi.dgc.VMID()).toString();
			break;
		case "UISFV1":
			GUID = Long.toString(SnowflakeIdGeneratorV1.getInstance().nextId());
			break;
		case "UISFV2":
			GUID = Long.toString(SnowflakeIdGeneratorV2.getInstance().nextId());
			break;
		case "UUID":
		case "UIDC":
		case "UUIDA":
		case "UUIDJ":
		default:
			GUID = java.util.UUID.randomUUID().toString();
			break;
		}
		return GUID;
	}

	@XPathFunction(helpText = "Returns the implementation class with given parameters", parameters = {
			@XPathFunctionParameter(name = "javaGlobalSharedResourceName", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "applicationName", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "applicationVersion", optional = false, optionalValue = ""), })
	public String getGlobalInstanceImplClass(String javaGlobalSharedResourceName, String applicationName,
			String applicationVersion) {
		String result = "";
		try {
			Object globalInstanceObject = GlobalInstanceUtilityOsgi.retrieveJavaGlobalInstanceObject(
					javaGlobalSharedResourceName, applicationName, applicationVersion);
			result = globalInstanceObject.getClass().getName();
		} catch (Exception e) {
			result = e.getMessage();
		}
		return result;
	}
	
	@XPathFunction(helpText = "Get System Hostname safely", parameters = { })	
	public String getHostName() {
		return HostNameUtility.getHostName();
	}
	
	@XPathFunction(helpText = "Returns system property first from JVM then from environment", parameters = {
			@XPathFunctionParameter(name = "name", optional = false) })	
	public String getSystemEnvProperty (String name) {
		String result = System.getProperty(name);
		if (isEmpty(result)) {
			result = System.getenv(name);
		} else {
			result = "";
		}
		return result;
	}

	@XPathFunction(helpText = "", parameters = {
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = "") })
	public String changeSysVars(String value) {
		return changeSysVarsMap(value, null);
	}

	@XPathFunction(helpText = "", parameters = {
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "additionalMap", optional = false, optionalValue = "")
			/*
			 * ,@XPathFunctionParameter(name = "typedContext", type = "TypedContext",
			 * optional = true, hidden = true)
			 */ })
	public String changeSysVarsMap(String value,
			String additionalMap/* ,TypedContext<N, A> paramTypedContext */) {
		return changeSysVarsMapExt(value, additionalMap, false/* , paramTypedContext */);
	}
	
	@XPathFunction(helpText = "", parameters = {
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "additionalMap", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "returnsXML", optional = false, optionalValue = "")
			/*
			 * ,@XPathFunctionParameter(name = "typedContext", type = "TypedContext",
			 * optional = true, hidden = true)
			 */ })
	public String changeSysVarsMapExt(String value, String additionalMap, boolean returnsXML
	/* ,TypedContext<N, A> paramTypedContext */) {
		if (value == null || value.equals("")) {
			return value;
		}
		Map<String, String> customMap = stringToMap(additionalMap);		
		return _changeSysVarsMapExt(value, customMap, returnsXML, 0);
	}
	
	private String _changeSysVarsMapExt(String value, Map<String, String> customMap, boolean returnsXML, int level) {
		if (value == null || value.equals("")) {
			return value;
		}
		int startPos;
		int stopPos;
		int currentPos = 0;		
		StringBuilder buff = new StringBuilder();
		while ((startPos = value.indexOf("${", currentPos)) >= 0) {
			if (startPos > currentPos) {
				buff.append(value.substring(currentPos, startPos));
			}
			currentPos = startPos;
			stopPos = value.indexOf('}', startPos + 1);
			if (stopPos > startPos) {
				String macros = value.substring(startPos + 2, stopPos);
				String macroValue = null;
				if (macroValue == null) {
					macroValue = customMap.get(macros);
				}
				//if (macroValue == null) {
					// macroValue = getModuleVariable(macroValue, paramTypedContext);
					// macroValue = PluginProperties.getProperty(macros);
				//}
				if (macroValue == null) {
					macroValue = System.getProperty(macros);
				}
				if (macroValue == null) {
					macroValue = System.getenv(macros);
				}
				if (macroValue == null && "UUID".equals(macros)) {
					macroValue = UUID.randomUUID().toString();
				}
				if (macroValue == null && "TIMESTAMP".equals(macros)) {
					macroValue = Long.toString(System.currentTimeMillis());
				}
				if (macroValue != null && macroValue.contains("${") && !macroValue.contains("${"+macros+"}" )) {
					if (level > 10) {
                        throw new RuntimeException("Possible circular loop detected");
                    }
					macroValue = _changeSysVarsMapExt(macroValue, customMap, returnsXML, ++level);
				}
				if (macroValue == null) {
					macroValue = "${" + macros + "}";
				} else {
					macroValue = decrypt(macroValue);
				}
				if (returnsXML) {
					macroValue = StringEscapeUtils.escapeXml(macroValue);
					// macroValue = XmlUtils.normalize(macroValue);
				}
				buff.append(macroValue);
				currentPos = stopPos + 1;
			}
		}
		buff.append(value.substring(currentPos, value.length()));
		return buff.toString();		
	}

	@XPathFunction(helpText = "Returns string after replacing the pattern with replaceStr", parameters = {
			@XPathFunctionParameter(name = "data", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "pattern", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "replaceStr", optional = false, optionalValue = "") })
	public String replaceStr(String data, String pattern, String replaceStr) {
		String result = data;
		if (data != null) {
			result = data.replaceAll(pattern, replaceStr);
		}
		return result;
	}

	@XPathFunction(helpText = "Options= i:Case Insensitive, m:Multiline, s:Dotall (Allows . to match newlines), u:Unicode case,x:Ignore whitespace/comments (Free-spacing mode)", parameters = {
			@XPathFunctionParameter(name = "data", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "pattern", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "groupnr", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "firstOnly", optional = false, optionalValue = "") })
	public String substringRegExp(String data, String pattern, int groupnr, boolean firstOnly) {
		return substringRegExpWithOptions(data, pattern, "", groupnr, firstOnly);
	}

	@XPathFunction(helpText = "Options= i:Case Insensitive, m:Multiline, s:Dotall (Allows . to match newlines), u:Unicode case,x:Ignore whitespace/comments (Free-spacing mode)", parameters = {
			@XPathFunctionParameter(name = "data", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "pattern", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "options", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "groupnr", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "firstOnly", optional = false, optionalValue = "") })
	public String substringRegExpWithOptions(String data, String pattern, String options, int groupnr,
			boolean firstOnly) {
		StringBuilder result = new StringBuilder();
		if (data != null) {
			int patternFlags = getPatternFlags(options);
			Pattern pat = Pattern.compile(pattern, patternFlags);
			Matcher mat = pat.matcher(data);
			while (mat.find()) {
				result.append(mat.group(groupnr));
				if (firstOnly) {
					break;
				}
			}
		}
		return result.toString();
	}

	@XPathFunction(helpText = "Options= i:Case Insensitive, m:Multiline, s:Dotall (Allows . to match newlines), u:Unicode case,x:Ignore whitespace/comments (Free-spacing mode)", parameters = {
			@XPathFunctionParameter(name = "patternStr", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "options", optional = false, optionalValue = "") })
	public String validateRegExpWithOptions(String patternStr, String value, String options) {
		return validateRegExpSafeWithOptions(patternStr, value, options, true, false);
	}

	@XPathFunction(helpText = "Options= i:Case Insensitive, m:Multiline, s:Dotall (Allows . to match newlines), u:Unicode case,x:Ignore whitespace/comments (Free-spacing mode)", parameters = {
			@XPathFunctionParameter(name = "patternStr", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "throwException", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "defaultResult", optional = false, optionalValue = "") })
	public String validateRegExpSafe(String patternStr, String value, boolean throwException,
			boolean defaultResult) {
		return validateRegExpSafeWithOptions(patternStr, value, "", throwException, defaultResult);
	}

	@XPathFunction(helpText = "Options= i:Case Insensitive, m:Multiline, s:Dotall (Allows . to match newlines), u:Unicode case,x:Ignore whitespace/comments (Free-spacing mode)", parameters = {
			@XPathFunctionParameter(name = "patternStr", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = "")})
	public String validateRegExp(String patternStr, String value) {
		return validateRegExpSafe(patternStr, value, true, false);
	}

	@XPathFunction(helpText = "Options= i:Case Insensitive, m:Multiline, s:Dotall (Allows . to match newlines), u:Unicode case,x:Ignore whitespace/comments (Free-spacing mode)", parameters = {
			@XPathFunctionParameter(name = "patternStr", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "options", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "throwException", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "defaultResult", optional = false, optionalValue = "") })
	public String validateRegExpSafeWithOptions(String patternStr, String value, String options,
			boolean throwException, boolean defaultResult) {
		int patternFlags = getPatternFlags(options);
		String result = Boolean.toString(defaultResult);
		try {
			if (value != null && patternStr != null) {

				Pattern pattern = Pattern.compile(patternStr, Pattern.DOTALL | patternFlags);
				Matcher matcher = pattern.matcher(value);

				boolean match = matcher.matches();
				if (match) {
					result = "true";
				} else {
					result = "false";
				}
			}
		} catch (Throwable e) {
			if (throwException) {
				throw new RuntimeException(e);
			}

		}
		return result;
	}

	@XPathFunction(helpText = "Options= i:Case Insensitive, m:Multiline, s:Dotall (Allows . to match newlines), u:Unicode case,x:Ignore whitespace/comments (Free-spacing mode)", parameters = {
			@XPathFunctionParameter(name = "patternStr", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "options", optional = true, optionalValue = ""),
			@XPathFunctionParameter(name = "throwException", optional = true, optionalValue = ""),
			@XPathFunctionParameter(name = "defaultResult", optional = true, optionalValue = "") })
	public String validateRegExpX(String patternStr, String value, String options, boolean throwException,
			boolean defaultResult) {
		int patternFlags = getPatternFlags(options);
		String result = Boolean.toString(defaultResult);
		try {
			if (value != null && patternStr != null) {

				Pattern pattern = Pattern.compile(patternStr, Pattern.DOTALL | patternFlags);
				Matcher matcher = pattern.matcher(value);

				boolean match = matcher.matches();
				if (match) {
					result = "true";
				} else {
					result = "false";
				}
			}
		} catch (Throwable e) {
			if (throwException) {
				throw new RuntimeException(e);
			}

		}
		return result;
	}

	@XPathFunction(helpText = "Options= i:Case Insensitive, m:Multiline, s:Dotall (Allows . to match newlines), u:Unicode case,x:Ignore whitespace/comments (Free-spacing mode)", parameters = {
			@XPathFunctionParameter(name = "patternStr", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = "") })
	public int findNumberMatchesRegExp(String patternStr, String value) {
		return findNumberMatchesRegExpWithOptions(patternStr, value, "");
	}

	@XPathFunction(helpText = "Options= i:Case Insensitive, m:Multiline, s:Dotall (Allows . to match newlines), u:Unicode case,x:Ignore whitespace/comments (Free-spacing mode)", parameters = {
			@XPathFunctionParameter(name = "patternStr", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "options", optional = false, optionalValue = "") })
	public int findNumberMatchesRegExpWithOptions(String patternStr, String value, String options) {
		int result = 0;
		try {
			if (value != null && patternStr != null) {
				int patternFlags = getPatternFlags(options);
				Pattern pattern = Pattern.compile(patternStr, Pattern.DOTALL | patternFlags);
				Matcher matcher = pattern.matcher(value);
				while (matcher.find()) {
					result++;
				}
			}
		} catch (Throwable e) {
			throw new RuntimeException(e);

		}
		return result;
	}

	@XPathFunction(helpText = "Returns the RuntimeException with given exception string", parameters = {
			@XPathFunctionParameter(name = "exception", optional = false, optionalValue = "") })
	public String throwException(String exception) {
		throw new RuntimeException(exception);
	}
	
	private String checkNull(String val) {
		if (val==null) {
			return "";
		} else {
			return val;
		}
	}
	
	@XPathFunction(helpText = "Returns the components of the url (protocol[1], host[2], port[3], path[4] and query[5] separated by the provided delimiter", parameters = {
			@XPathFunctionParameter(name = "urlStr", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "delimiter", optional = true, optionalValue = ",") })
	public String splitURL(String urlStr, String delimiter) {
		StringBuilder result = new StringBuilder();
		try {
			URL url = new URL(urlStr);
			result.append(checkNull(url.getProtocol())).append(delimiter);
			result.append(checkNull(url.getHost())).append(delimiter);
			int port = url.getPort();
			if (port == -1) {
				port = url.getDefaultPort();
			}			
			result.append(port).append(delimiter);
			result.append(checkNull(url.getPath())).append(delimiter);
			result.append(checkNull(url.getQuery()));
		} catch (MalformedURLException e) {
			throw new RuntimeException(e);
		}
		return result.toString();
	}

	@XPathFunction(helpText = "Returns the cause string from given stackTrace and delimiter", parameters = {
			@XPathFunctionParameter(name = "stackTrace", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "delimiter", optional = false, optionalValue = "") })
	public String getCauses(String stackTrace, String delimiter) {
		List<String> causeArray = new ArrayList<>();
		Pattern pattern = Pattern.compile("[c,C]aused by:.*");
		Pattern pattern2 = Pattern.compile("^\\s+at.*");
		try (Scanner scanner = new Scanner(stackTrace)) {
			while (scanner.hasNextLine()) {
				String line = scanner.findInLine(pattern);
				if (line != null) {
					StringBuilder causeStr = new StringBuilder(line);
					if (scanner.hasNextLine()) {
						scanner.nextLine();
						String nextLine = scanner.findInLine(".*");
						if (nextLine != null) {
							Matcher matcher = pattern2.matcher(nextLine);
							if (!matcher.matches()) {
								causeStr.append(" ").append(nextLine);
								scanner.nextLine();
							}
						}
					}
					causeArray.add(causeStr.toString());
				} else {
					scanner.nextLine();
				}
			}
		}
		StringBuilder causeResult = new StringBuilder();
		for (Iterator<String> iterator = causeArray.iterator(); iterator.hasNext();) {
			String next = iterator.next();
			causeResult.append(next);
			if (iterator.hasNext()) {
				causeResult.append(delimiter);
			}
		}
		return causeResult.toString();
	}

	@XPathFunction(helpText = "Returns the string with removing invalid characters from the given stackTrace", parameters = {
			@XPathFunctionParameter(name = "stackTrace", optional = false, optionalValue = "") })
	public String cleanStackTrace(String stackTrace) {
		int MAX_LINE_LENGTH = 250;
		int MAX_LINES = 1024;

		StringBuilder result = new StringBuilder();
		if (stackTrace != null) {
			try {
				String patternStr = "^((?!.*at .*\\..*\\..*(\\(.*\\.java.*:[0-9]*\\)|\\(Unknown Source\\)).*).)*$";
				Pattern pattern = Pattern.compile(patternStr, Pattern.MULTILINE);

				BufferedReader reader;
				reader = new BufferedReader(new StringReader(stackTrace));
				// }
				try {
					int lineCount = 0;
					String line = reader.readLine();
					while (line != null) {
						if (lineCount++ > MAX_LINES) {
							break;
						}
						if (line.length() > MAX_LINE_LENGTH) {
							line = line.substring(0, MAX_LINE_LENGTH) + "...";
						}
						Matcher matcher = pattern.matcher(line);
						// Read the lines
						while (matcher.find()) {
							// Get the line with the line termination character sequence
							String mline = matcher.group();
							// Get the line without the line termination character sequence
							result.append(mline).append('\n');
						}
						line = reader.readLine();

					}
				} finally {
					reader.close();
				}
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
		if (result.length() > 0) {
			return result.toString();
		} else {
			return stackTrace;
		}
	}

	public static final String SPECIAL_FILENAME_CHARS = "/\\?%*:|\"<> #&{}?$!'@";
	public static final String SPECIAL_FILENAME_REPLACE_CHARS = "--------------------";

	@XPathFunction(helpText = "Returns the string without special chars", parameters = {
			@XPathFunctionParameter(name = "str", optional = false, optionalValue = "") })
	public String removeSpecialFilenameChars(String str) {
		return replaceAllChars(str, SPECIAL_FILENAME_CHARS, SPECIAL_FILENAME_REPLACE_CHARS);
	}

	@XPathFunction(helpText = "Returns true if string is empty", parameters = {
			@XPathFunctionParameter(name = "str", optional = false, optionalValue = "") })
	public boolean isEmpty(String str) {
		return CommonUtils.isEmpty(str);
	}

	@XPathFunction(helpText = "Returns String after replacing searchChars with replaceChars", parameters = {
			@XPathFunctionParameter(name = "str", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "searchChars", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "replaceChars", optional = false, optionalValue = "") })
	public String replaceAllChars(String str, String searchChars, String replaceChars) {
		if (isEmpty(str) || isEmpty(searchChars)) {
			return str;
		}
		if (replaceChars == null) {
			replaceChars = "";
		}
		boolean modified = false;
		int replaceCharsLength = replaceChars.length();
		int strLength = str.length();
		StringBuilder buf = new StringBuilder(strLength);
		for (int i = 0; i < strLength; i++) {
			char ch = str.charAt(i);
			int index = searchChars.indexOf(ch);
			if (index >= 0) {
				modified = true;
				if (index < replaceCharsLength) {
					buf.append(replaceChars.charAt(index));
				} else if (replaceChars.length() >= 1) {
					buf.append(replaceChars.charAt(0));
				}
			} else {
				buf.append(ch);
			}
		}
		if (modified) {
			return buf.toString();
		}
		return str;
	}

	@XPathFunction(helpText = "Returns the Delimeter after decode", parameters = {
			@XPathFunctionParameter(name = "delimiter", optional = false, optionalValue = "") })
	public String decodeDelimiter(String delimiter) {
		StringBuilder returnValue = new StringBuilder();
		StringTokenizer tokenizer = new StringTokenizer(delimiter, " ");

		while (tokenizer.hasMoreTokens()) {
			String token = tokenizer.nextToken();

			if (Character.isDigit(token.charAt(0))) {
				returnValue.append((char) Byte.decode(token).byteValue());
			} else {
				returnValue.append(token);
			}
		}
		return returnValue.toString();
	}

	@XPathFunction(helpText = "Returns the Delimeter after encode", parameters = {
			@XPathFunctionParameter(name = "delimiter", optional = false, optionalValue = "") })
	public String encodeDelimiter(String delimiter) {
		StringBuilder returnValue = new StringBuilder();
		if (delimiter != null) {
			for (int i = 0; i < delimiter.length(); i++) {
				int c = (int) delimiter.charAt(i);
				returnValue.append("0x").append(Integer.toHexString(c)).append(" ");
			}
		}
		return returnValue.toString();
	}

	@XPathFunction(helpText = "Returns string with CRC23 value", parameters = {
			@XPathFunctionParameter(name = "input", optional = false, optionalValue = "") })
	public String calculateCRC23(String input) {
		CRC32 crc = new CRC32();
		crc.update(input.getBytes());
		return String.format("%X", crc.getValue());
	}

	@XPathFunction(helpText = "Returns the string with CRC", parameters = {
			@XPathFunctionParameter(name = "input", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "format", optional = false, optionalValue = "") })
	public String getStringWithCRC(String input, String format) {
		String crc32 = calculateCRC23(input);
		String strWithCrc = String.format(format, input, crc32);
		return strWithCrc;
	}

	@XPathFunction(helpText = "URL Encode provided value", parameters = {
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = "") })
	public String urlEncode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}

	@XPathFunction(helpText = "URL Decode provided value", parameters = {
			@XPathFunctionParameter(name = "value", optional = false, optionalValue = "") })
	public String urlDecode(String value) {
		return URLDecoder.decode(value, StandardCharsets.UTF_8);
	}

	@XPathFunction(helpText = "Converts wildcard to regularexp", parameters = {
			@XPathFunctionParameter(name = "wildcard", optional = false, optionalValue = "") })
	public String wildcardToRegex(String wildcard) {
		StringBuilder s = new StringBuilder(wildcard.length());
		s.append('^');
		for (int i = 0, is = wildcard.length(); i < is; i++) {
			char c = wildcard.charAt(i);
			switch (c) {
			case '*':
				s.append(".*");
				break;
			case '?':
				s.append(".");
				break;
			case '(':
			case ')':
			case '[':
			case ']':
			case '$':
			case '^':
			case '.':
			case '{':
			case '}':
			case '|':
			case '\\':
				s.append("\\");
				s.append(c);
				break;
			default:
				s.append(c);
				break;
			}
		}
		s.append('$');
		return (s.toString());
	}

	@XPathFunction(helpText = "Generates the sequence of numbers with specified delimiter", parameters = {
			@XPathFunctionParameter(name = "nrOfItems", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "delimiter", optional = false, optionalValue = "") })
	public String generateSequence(int nrOfItems, String delimiter) {
		StringBuilder result = new StringBuilder();
		for (int i = 0; i < nrOfItems; i++) {
			result.append(i);
			result.append(delimiter);
		}
		return result.toString();
	}

	@XPathFunction(helpText = "Returns Key Sequence with given key value pairs and multiplier", parameters = {
			@XPathFunctionParameter(name = "kvpairs", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "multiplier", optional = false, optionalValue = "") })
	public String generateKeyedSequence(String kvpairs, int multiplier) {
		StringBuilder result = new StringBuilder();
		Map<String, Integer> map = new TreeMap<>();
		String[] kvpair = kvpairs.split("\\|");
		for (String kvpair1 : kvpair) {
			String[] kv = kvpair1.split("=");
			String key = kv[0];
			String val = kv[1];
			map.put(key, Integer.valueOf(val));
		}
		int grp = 0;
		for (Map.Entry<String, Integer> entry : map.entrySet()) {
			String key = entry.getKey();
			Integer val = entry.getValue();
			for (int i = 0; i < val; i++) {
				result.append((int) Math.ceil(grp++ / multiplier)).append('=').append(key).append("|");
			}
		}
		return result.toString();
	}

	@XPathFunction(helpText = "Replaces invalid characters and returns ValidName", parameters = {
			@XPathFunctionParameter(name = "name", optional = false, optionalValue = "") })
	public String formatValidTagName(final String name) {
		return XMLChars.formatValidName(name);
	}

	@XPathFunction(helpText = "Validates the Tag Name and returns the true else false", parameters = {
			@XPathFunctionParameter(name = "name", optional = false, optionalValue = "") })
	public boolean isValidTagName(String name) {
		return XMLChars.isValidName(name);
	}

	@XPathFunction(helpText = "This will make a case insensitive compare between two strings to equal", parameters = {
			@XPathFunctionParameter(name = "text1", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "text2", optional = false, optionalValue = "") })
	public boolean equalsIgnoreCase(String text1, String text2) {
	    if (text1 == null && text2 == null) {
	        return true;
	    }
	    if (text1 == null || text2 == null) {
	        return false;
	    }
	    return text1.equalsIgnoreCase(text2);
	}
	
	@XPathFunction(helpText = "This will make a case insensitive compare between two strings to not equal", parameters = {
			@XPathFunctionParameter(name = "text1", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "text2", optional = false, optionalValue = "") })
	public boolean notEqualsIgnoreCase(String text1, String text2) {
	    if (text1 == null && text2 == null) {
	        return false;
	    }
	    if (text1 == null || text2 == null) {
	        return true; 
	    }
	    return !text1.equalsIgnoreCase(text2);
	}	

	// ------------------------------------------------------------------

	@XPathFunction(helpText = "Returns 7 digit Unique ID", parameters = {})
	synchronized public String getSevenDigitUniqueID() {
		Calendar c = Calendar.getInstance();
		long now = c.getTimeInMillis();
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);
		long passed = now - c.getTimeInMillis();
		long secondsPassed = passed / 10;
		String result = String.format("%07d", secondsPassed);
		try {
			TimeUnit.MILLISECONDS.sleep(10);
		} catch (InterruptedException ie) {
			// ignore
		}
		return result;
	}
	
	@XPathFunction(helpText = "Converts string to pascal case (first letter capital)", parameters = {
			@XPathFunctionParameter(name = "input", optional = false) })	
    public String toPascalCase(String input) {
        return CommonUtils.toPascalCase(input);
    }	
	
	@XPathFunction(helpText = "Returns base62 encoded 11 character Unique ID with optional prefix", parameters = {
			@XPathFunctionParameter(name = "serviceId", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "prefix", optional = false, optionalValue = ""),
	})
	public String getBase62EncodedSnowflakeId(long serviceId, String prefix) {
		long sfid = SnowflakeIdGeneratorV2.getInstance(serviceId).nextId();
		return Base62Converter.encode(prefix, sfid);
	}

	@XPathFunction(helpText = "Helps to calculate the exponential delay in milli seconds", parameters = {
			@XPathFunctionParameter(name = "minDelayMillis", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "maxDelayMillis", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "backoffCoefficient", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "attempt", optional = false, optionalValue = "") })
	public long calculateExpDelayMS(long minDelayMillis, long maxDelayMillis, double backoffCoefficient,
			long attempt) {
		double x = Math.pow(backoffCoefficient, attempt);
		if (Double.isNaN(x)) {
			x = maxDelayMillis;
		} else if (Double.isInfinite(x)) {
			x = maxDelayMillis;
		}
		x = x * minDelayMillis;
		if (Double.isNaN(x)) {
			x = maxDelayMillis;
		} else if (Double.isInfinite(x)) {
			x = maxDelayMillis;
		}
		if (x >= maxDelayMillis) {
			x = maxDelayMillis;
		}
		if (x < minDelayMillis) {
			x = minDelayMillis;
		}
		return (long) x;
	}

	@XPathFunction(helpText = "Helps to calculate the exponential dely in milli seconds with default backoffCoefficient as 2", parameters = {
			@XPathFunctionParameter(name = "minDelayMillis", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "maxDelayMillis", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "attempt", optional = false, optionalValue = "") })
	public long calculateExpDelayDefaultMS(long minDelayMillis, long maxDelayMillis, long attempt) {
		return calculateExpDelayMS(minDelayMillis, maxDelayMillis, 2, attempt);
	}

	@XPathFunction(helpText = "Helps to calculate the exponential dely in milli seconds considering the jiiterMS", parameters = {
			@XPathFunctionParameter(name = "minDelayMillis", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "maxDelayMillis", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "backoffCoefficient", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "attempt", optional = false, optionalValue = "") })
	public long calculateExpDelayFullJitterMS(long minDelayMillis, long maxDelayMillis,
			double backoffCoefficient, long attempt) {
		long delay = calculateExpDelayMS(minDelayMillis, maxDelayMillis, backoffCoefficient, attempt);
		if (delay > minDelayMillis) {
			delay = ThreadLocalRandom.current().nextLong(minDelayMillis, delay);
		}
		return delay;
	}

	@XPathFunction(helpText = "Helps to calculate the exponential dely in milli seconds considering the jiiterMS", parameters = {
			@XPathFunctionParameter(name = "minDelayMillis", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "maxDelayMillis", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "attempt", optional = false, optionalValue = "") })
	public long calculateExpDelayFullJitterDefaultMS(long minDelayMillis, long maxDelayMillis, long attempt) {
		return calculateExpDelayFullJitterMS(minDelayMillis, maxDelayMillis, 2, attempt);
	}

	@XPathFunction(helpText = "Returns the TimeStamp after adding the Jitter or ExpDelay", parameters = {
			@XPathFunctionParameter(name = "minDelayMillis", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "maxDelayMillis", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "backoffCoefficient", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "attempt", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "addJitter", optional = false, optionalValue = "") })
	public String calculateNextTimeStamp(long minDelayMillis, long maxDelayMillis, double backoffCoefficient,
			long attempt, boolean addJitter) {
		long delay;
		if (addJitter) {
			delay = calculateExpDelayFullJitterMS(minDelayMillis, maxDelayMillis, backoffCoefficient, attempt);
		} else {
			delay = calculateExpDelayMS(minDelayMillis, maxDelayMillis, backoffCoefficient, attempt);
		}
		return String.format("%d", System.currentTimeMillis() + delay);
	}

	@XPathFunction(helpText = "Returns the TimeStamp after adding the Jitter or ExpDelay", parameters = {
			@XPathFunctionParameter(name = "minDelayMillis", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "maxDelayMillis", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "attempt", optional = false, optionalValue = ""),
			@XPathFunctionParameter(name = "addJitter", optional = false, optionalValue = "") })
	public String calculateNextTimeStampDefault(long minDelayMillis, long maxDelayMillis, long attempt,
			boolean addJitter) {
		return calculateNextTimeStamp(minDelayMillis, maxDelayMillis, 2, attempt, addJitter);
	}

//	@XPathFunction(helpText = "RenderXML Node to String Advanced", parameters = {
//			@XPathFunctionParameter(name = "node", type = "node"),
//			@XPathFunctionParameter(name = "omitXmlDeclaration"),
//			@XPathFunctionParameter(name = "indent"),
//			@XPathFunctionParameter(name = "useDefaultNS"),
//			@XPathFunctionParameter(name = "typedContext", type = "TypedContext", optional = true, hidden = true) }, displayName = "renderXmlAdv")	
//	public <N, A> String renderXmlAdv(N node, boolean omitXmlDeclaration, boolean indent, boolean useDefaultNS, TypedContext<N, A> tcx) throws IOException {
//		if (node == null) {
//			return ""; 
//		}
//		StringWriter sw = new StringWriter();
//		ProcessingContext<N> pcx = tcx.getProcessingContext();
//		NamespaceHelper.ensureNSContext4Serialization(pcx, node);
//		NamespaceFixupFilter contentHandler = new NamespaceFixupFilter();
//		EscapingWriter escapingWriter = new EscapingWriter(sw);
//		if (omitXmlDeclaration) {
//			escapingWriter.suppressXmlDeclaration(); 
//		}
//		ContentHandler outputContentHandler = (ContentHandler)escapingWriter;
//		if (indent) {
//			@SuppressWarnings("resource")
//			PrettyPrintFilter ppHandler = new PrettyPrintFilter((ContentHandler)escapingWriter);
//			outputContentHandler = (ContentHandler)ppHandler;
//		}
//		if (useDefaultNS) {
//			@SuppressWarnings("resource")
//			RootPrefixChangingFilter rpcHandler = new RootPrefixChangingFilter(outputContentHandler);
//			outputContentHandler = (ContentHandler)rpcHandler;
//		}
//		contentHandler.setOutputContentHandler(outputContentHandler);
//		Model<N> model = pcx.getModel();
//		NodeKind nodeKind = model.getNodeKind(node);
//		if (nodeKind == NodeKind.ELEMENT) {
//			contentHandler.startDocument(null, null);
//			model.stream(node, (ContentHandler)contentHandler);
//			contentHandler.endDocument();
//		} else if (nodeKind == NodeKind.DOCUMENT) {
//			model.stream(node, (ContentHandler)contentHandler);
//		} 
//		contentHandler.flush();
//		String serializedXML = sw.toString();
//		contentHandler.close();
//		return serializedXML;
//	}
	  
	@SuppressWarnings({ "unchecked", "rawtypes" })
	@XPathFunction(helpText = "RenderXML Node to String Advanced using reflection", parameters = {
			@XPathFunctionParameter(name = "node", type = "node"),
			@XPathFunctionParameter(name = "omitXmlDeclaration"),
			@XPathFunctionParameter(name = "indent"),
			@XPathFunctionParameter(name = "useDefaultNS"),
			@XPathFunctionParameter(name = "typedContext", type = "TypedContext", optional = true, hidden = true) }, displayName = "renderXmlAdv")	
	public <N, A> String renderXmlAdv(N node, boolean omitXmlDeclaration, boolean indent, boolean useDefaultNS, Object tcx ) throws IOException {
		if (node == null) {
			return "";
		}

		StringWriter sw = new StringWriter();

		try {
			// --- Reflection setup ---

			// Get ProcessingContext from TypedContext
			Method getProcessingContext = tcx.getClass().getMethod("getProcessingContext");
			Object pcx = getProcessingContext.invoke(tcx);
			
			Class<?> namespaceHelperClass = Class.forName("com.tibco.genxdm.extras.helpers.NamespaceHelper");
			Class<?> processingContextClass = Class.forName("org.genxdm.ProcessingContext");
			Method ensureNSContext4Serialization = namespaceHelperClass.getDeclaredMethod(
			    "ensureNSContext4Serialization",
			    processingContextClass,
			    Object.class
			);

			// invoke as static method (target = null)
			ensureNSContext4Serialization.invoke(null, pcx, node);

			// Instantiate NamespaceFixupFilter
			Class<?> nsFixupFilterClass = Class.forName("org.genxdm.bridgekit.filters.NamespaceFixupFilter");
			Object contentHandler = nsFixupFilterClass.getDeclaredConstructor().newInstance();

			// EscapingWriter(sw)
			Class<?> escapingWriterClass = Class.forName("com.tibco.genxdm.extras.io.EscapingWriter");
			Object escapingWriter = escapingWriterClass
					.getDeclaredConstructor(Writer.class)
					.newInstance(sw);

			// omitXmlDeclaration → call suppressXmlDeclaration()
			if (omitXmlDeclaration) {
				Method suppressXmlDecl = escapingWriterClass.getMethod("suppressXmlDeclaration");
				suppressXmlDecl.invoke(escapingWriter);
			}

			Object outputContentHandler = escapingWriter;

			// --- If indent → PrettyPrintFilter ---
			if (indent) {
				Class<?> ppFilterClass = Class.forName("com.tibco.genxdm.extras.io.PrettyPrintFilter");
				Constructor<?> ppCtor = ppFilterClass.getDeclaredConstructor(Class.forName("org.genxdm.io.ContentHandler"));
				outputContentHandler = ppCtor.newInstance(escapingWriter);
			}

			// --- If useDefaultNS → RootPrefixChangingFilter ---
			if (useDefaultNS) {
				Class<?> rpcFilterClass = Class.forName("com.tibco.genxdm.extras.io.RootPrefixChangingFilter");
				Constructor<?> rpcCtor = rpcFilterClass.getDeclaredConstructor(Class.forName("org.genxdm.io.ContentHandler"));
				outputContentHandler = rpcCtor.newInstance(outputContentHandler);
			}

			// contentHandler.setOutputContentHandler(outputContentHandler)
			Method setOutputCH = nsFixupFilterClass.getMethod("setOutputContentHandler", Class.forName("org.genxdm.io.ContentHandler"));
			setOutputCH.invoke(contentHandler, outputContentHandler);

			// pcx.getModel()
			Method getModel = pcx.getClass().getMethod("getModel");
			Object model = getModel.invoke(pcx);

			// model.getNodeKind(node)
			Method getNodeKind = model.getClass().getMethod("getNodeKind", Object.class);
			Object nodeKind = getNodeKind.invoke(model, node);

			// Load NodeKind enum class
			Class<?> nodeKindClass = Class.forName("org.genxdm.NodeKind");
			Object elementKind = Enum.valueOf((Class<Enum>) nodeKindClass.asSubclass(Enum.class), "ELEMENT");
			Object documentKind = Enum.valueOf((Class<Enum>) nodeKindClass.asSubclass(Enum.class), "DOCUMENT");

			// --- Start streaming ---
			Method startDocument = nsFixupFilterClass.getMethod("startDocument", URI.class, String.class);
			Method endDocument = nsFixupFilterClass.getMethod("endDocument");
			Method stream = model.getClass().getMethod("stream", Object.class, Class.forName("org.genxdm.io.ContentHandler"));
			Method flush = nsFixupFilterClass.getMethod("flush");
			Method close = nsFixupFilterClass.getMethod("close");

			if (nodeKind.equals(elementKind)) {
				startDocument.invoke(contentHandler, null, null);
				stream.invoke(model, node, contentHandler);
				endDocument.invoke(contentHandler);
			} else if (nodeKind.equals(documentKind)) {
				stream.invoke(model, node, contentHandler);
			}

			flush.invoke(contentHandler);
			String serializedXML = sw.toString();
			close.invoke(contentHandler);

			return serializedXML;

		} catch (ReflectiveOperationException e) {
			logger.error("Error using reflection during XML rendering: {}", e.getMessage(), e);
			throw new IOException("Error using reflection during XML rendering", e);
		}
	}

	@XPathFunction(helpText = "Evaluate template against provided node-set", parameters = {
			@XPathFunctionParameter(name = "template"),
			@XPathFunctionParameter(name = "node-set", type = "node-set"),
			@XPathFunctionParameter(name = "typedContext", type = "TypedContext", optional = true, hidden = true) }, displayName = "applyTemplate")
	public <N, A> String applyTemplate(String template, Iterable<N> nodeSet, Object tcx) {
		if (nodeSet != null && tcx != null) {
			try {
				Iterator<N> it = nodeSet.iterator();

				// Use reflection to access the restricted methods
				Class<?> tcxClass = tcx.getClass();

				// Get getProcessingContext() method
				java.lang.reflect.Method getProcessingContextMethod = tcxClass.getMethod("getProcessingContext");
				Object processingContext = getProcessingContextMethod.invoke(tcx);

				// Get getModel() method from ProcessingContext
				Class<?> processingContextClass = processingContext.getClass();
				java.lang.reflect.Method getModelMethod = processingContextClass.getMethod("getModel");
				Object model = getModelMethod.invoke(processingContext);

				// Get getStringValue() method from Model
				Class<?> modelClass = model.getClass();
				java.lang.reflect.Method getStringValueMethod = modelClass.getMethod("getStringValue", Object.class);
				Map<String, String> valueMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
				while (it.hasNext()) {
					N node = it.next();
					String nodeName = getNodeName(node);					
					// Invoke getStringValue using reflection
					String nodeValue = (String) getStringValueMethod.invoke(model, node);
					logger.debug("template var -> name:{} = {}", nodeName, nodeValue);
					if (nodeName != null && nodeValue != null) {
						// add to map
						valueMap.put(nodeName, nodeValue);
					}
				}
				return _changeSysVarsMapExt(template, valueMap, false, 0);

			} catch (Exception e) {
				// Handle reflection exceptions appropriately
				// You might want to log the error or throw a runtime exception
				logger.warn("Error accessing TypeContext via reflection: " + e.getMessage());
				return ""; // or throw new RuntimeException(e);
			}
		}
		return "";
	}	
	
	private <N> String getNodeName(N node) {
	    if (node == null) {
	        return "null";
	    }
	    
	    try {
	        Class<?> nodeClass = node.getClass();        
	        try {
	            java.lang.reflect.Method getLocalNameMethod = nodeClass.getMethod("getLocalName");
	            Object localName = getLocalNameMethod.invoke(node);
	            if (localName != null) return localName.toString();
	        } catch (NoSuchMethodException e) {
	            // Continue to next method
	        }
	        
	        return nodeClass.getSimpleName() + ": " + node.toString();        
	    } catch (Exception e) {
	        return "Error: " + e.getMessage();
	    }
	}	
	
	
	/*
	 * @XPathFunction(helpText =
	 * "Concatenates the string value of each node in order, using a string separator between entries. "
	 * , parameters = {
	 * 
	 * @XPathFunctionParameter(name = "node-set", type =
	 * "node-set"), @XPathFunctionParameter(name = "separator"),
	 * 
	 * @XPathFunctionParameter(name = "excludeEmpty", optional = true, optionalValue
	 * = "false"),
	 * 
	 * @XPathFunctionParameter(name = "typedContext", type = "TypedContext",
	 * optional = true, hidden = true) }, displayName =
	 * "concat-sequence-format-ext") public static <N, A> String
	 * concatSequenceFormat(Iterable<N> paramIterable, String paramString, boolean
	 * paramBoolean, TypedContext<N, A> paramTypedContext) { if (paramIterable !=
	 * null) { StringBuilder stringBuilder = new StringBuilder(); boolean bool =
	 * true; Iterator<N> iterator = paramIterable.iterator(); while
	 * (iterator.hasNext()) { String str =
	 * paramTypedContext.getProcessingContext().getModel().getStringValue(iterator.
	 * next()); if (!paramBoolean || str.length() != 0) { if (bool) { bool = false;
	 * } else { stringBuilder.append(paramString); } stringBuilder.append(str); } }
	 * return stringBuilder.toString(); } return ""; }
	 */

	
//	static private <N, A> String getModuleVariable(String name, TypedContext<N, A> paramTypedContext) {
//	String result = "";
//	Focus<N, A> focus = new DefaultFocus<N, A>();
//	XPath2Toolkit xPath2Toolkit = new XPath2Toolkit();
//	StaticContext staticContext = (StaticContext) paramTypedContext;//
//	xPath2Toolkit.newDynamicContextArgs(paramTypedContext);
//	ExprResult exprResult = xPath2Toolkit.prepare(String.format("bw:getModuleProperty(\"%s\")", name),
//			(SequenceType) paramTypedContext.getTypesBridge().documentType(null), staticContext, paramTypedContext);
//	Expr expr = exprResult.getExpr();
//	ItemIterable<N, A> itemIterable = expr.evaluate(focus, (DynamicContext<N, A>) staticContext, paramTypedContext);
//	if (itemIterable != null)
//		if (itemIterable.isAtomIterable() && itemIterable.atomIterable().iterator().hasNext()) {
//			result = itemIterable.atomIterable().iterator().next().toString();
//		} else if (itemIterable.isNodeIterable() && itemIterable.nodeIterable().iterator().hasNext()) {
//			result = itemIterable.nodeIterable().iterator().next().toString();
//		}
//	return result;
//}	
}
