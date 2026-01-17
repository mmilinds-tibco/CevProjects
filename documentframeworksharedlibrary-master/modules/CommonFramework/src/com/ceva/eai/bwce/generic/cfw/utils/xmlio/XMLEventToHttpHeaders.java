package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class XMLEventToHttpHeaders {
	private Set<String> headerFilter = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

	
    private static String toPascalCase(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }
    	String[] words = input.split("\\s");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            sb.append(word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase());
        }
        return sb.toString();
    } 	
	/**
	 * Cleans an HTTP header name 
	 * @param headerName The header name string to clean.
	 * @return A cleaned and validated header name, or null if it contains invalid
	 *         characters.
	 */
	private static String cleanHeaderName(String headerName) {
		if (headerName == null || headerName.isEmpty()) {
			return null;
		}

		// Tchar characters as defined by RFC 7230
		for (int i = 0; i < headerName.length(); i++) {
			char c = headerName.charAt(i);
			if (!isTchar(c)) {
				return null; // Invalid character found
			}
		}

		// Normalize to lowercase as a best practice
		return toPascalCase(headerName);
	}

	/**
	 * Checks if a character is a valid 'tchar' according to RFC 7230. This is the
	 * character set for HTTP header names.
	 */
	private static boolean isTchar(char c) {
		return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '!' || c == '#'
				|| c == '$' || c == '%' || c == '&' || c == '\'' || c == '*' || c == '+' || c == '-' || c == '.'
				|| c == '^' || c == '_' || c == '`' || c == '|' || c == '~';
	}

	/**
	 * Cleans an HTTP header value by manually checking for invalid control
	 * characters.
	 * 
	 * @param headerValue The header value string to clean.
	 * @return A cleaned and validated header value.
	 */
	private static String cleanHeaderValue(String headerValue) {
		if (headerValue == null) {
			return null;
		}

		// Trim leading and trailing whitespace first
		String trimmedValue = headerValue.trim();

		// Use a StringBuilder to build the cleaned string without invalid characters
		StringBuilder cleaned = new StringBuilder(trimmedValue.length());
		for (int i = 0; i < trimmedValue.length(); i++) {
			char c = trimmedValue.charAt(i);
			// Check for control characters (ASCII 0-31) and the DELETE character (127)
			if (c >= 0x20 && c <= 0x7E || c == 0x09) { // 0x09 is HTAB, which is allowed
				cleaned.append(c);
			}
		}
		return cleaned.toString();
	}

	public XMLEventToHttpHeaders() {
		Collections.addAll(headerFilter, "Accept", "Accept-Charset", "Accept-Encoding", "Accept-Language",
				"Authorization", "Cache-Control", "Connection", "Content-Length", "Content-Type", "Cookie", "Date",
				"Expect", "From", "Host", "If-Match", "If-Modified-Since", "If-None-Match", "If-Range",
				"If-Unmodified-Since", "Max-Forwards", "Origin", "Pragma", "Proxy-Authorization", "Range", "Referer",
				"TE", "Trailer", "Transfer-Encoding", "Upgrade", "User-Agent", "Via", "Warning");
	}

	private Map<String, Object> filterMetaMap(Map<String, String> metaMap) {
		// Create a new case-insensitive TreeMap
		Map<String, Object> filteredMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		for (Map.Entry<String, String> entry : metaMap.entrySet()) {
			String originalKey = entry.getKey();
			String transformedKey = originalKey.replace('_', '-');
			String finalKey = headerFilter.contains(originalKey) ? "HTTP-" + transformedKey : transformedKey;
			filteredMap.put(cleanHeaderName(finalKey), cleanHeaderValue(entry.getValue()));
		}
		return filteredMap;
	}

	public String extractHeadersBasic(String rootName, String rootNS, String itemName, String attrName, String eventMeta,
			String[] metaFilter) throws Exception {
		return extractHeadersFiltered(rootName, rootNS, itemName, attrName, eventMeta, "false", "false", "false", metaFilter, null, null);
	}

	public String extractHeadersFiltered(String rootName, String rootNS, String itemName, String attrName, String eventMeta,
			String silent, String useFullpath, String nameSpaceAware,
			String[] metaFilter, String[] includePath, String[] excludePath) throws Exception {
		if (metaFilter != null) {
			for (String filter : metaFilter) {
				headerFilter.add(filter);
			}
		}
		SimpleXMLToStringMap xmlToMap = new SimpleXMLToStringMap();
		if (includePath != null) {
			List<String> includeList = new ArrayList<>();
			for (String path : includePath) {
				includeList.add(path);
			}
			xmlToMap.addIncludePaths(includeList);
		}
		if (excludePath != null) {
			List<String> excludeList = new ArrayList<>();
			for (String path : excludePath) {
				excludeList.add(path);
			}
			xmlToMap.addExcludePaths(excludeList);
		}
		xmlToMap.setSilent(Boolean.parseBoolean(silent));
		xmlToMap.setUseFullPath(Boolean.parseBoolean(useFullpath));
		xmlToMap.setUseQNames(Boolean.parseBoolean(nameSpaceAware));
		Map<String, String> metaMap = xmlToMap.extract(eventMeta);
		Map<String, Object> objectMap = filterMetaMap(metaMap);
		return XMLMapConvertUtility.mapToXMLNameValuePairs(rootName, rootNS, "", itemName, attrName, objectMap);
	}	

}
