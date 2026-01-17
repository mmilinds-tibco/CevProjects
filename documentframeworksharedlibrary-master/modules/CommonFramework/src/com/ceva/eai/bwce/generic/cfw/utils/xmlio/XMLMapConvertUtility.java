package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

import com.ceva.eai.bwce.generic.cfw.utils.xmlio.out.XMLEncode;

public class XMLMapConvertUtility {

	static public String[] mapToStringArray(Map<String, String> map) {
		String[] result = new String[map.size()];
		Iterator<Entry<String, String>> itt = map.entrySet().iterator();
		int i = 0;
		while (itt.hasNext()) {
			Map.Entry<String, String> entry = itt.next();
			result[i++] = entry.getKey() + "=" + entry.getValue();
		}
		return result;
	}

	static public String mapToXML(String namespace, Map<String, String> map) {
		StringBuilder result = new StringBuilder();
		if (namespace != null && namespace.length() > 0) {
			result.append("<map xmlns = \"").append(namespace).append("\">");
		} else {
			result.append("<map>");
		}
		map.entrySet().forEach(entry -> {
			String key = entry.getKey();
			if (key != null) {
				result.append("<entry>");
				result.append("<name>").append(XMLEncode.xmlEncodeText(entry.getKey())).append("</name>");
				String value = entry.getValue();
				if (value != null) {
					String val = entry.getValue();
					result.append("<value>").append(XMLEncode.xmlEncodeText(val)).append("</value>");
				} else {
					result.append("<value/>");
				}
				result.append("</entry>");
			}
		});
		result.append("</map>");
		return result.toString();
	}

	@SuppressWarnings("unchecked")
	static public String nestedMapToXML(Map<String, Object> map) {
		StringBuilder result = new StringBuilder();
		Iterator<Map.Entry<String, Object>> itt = map.entrySet().iterator();
		while (itt.hasNext()) {
			Map.Entry<String, Object> entry = itt.next();
			Object key = entry.getKey();
			if (key != null) {
				Object value = entry.getValue();
				result.append("<").append(entry.getKey()).append(">");
				if (value != null) {
					if (value instanceof Map<?, ?>) {
						result.append(nestedMapToXML((Map<String, Object>) value));
					} else {
						result.append(XMLEncode.xmlEncodeText(value.toString()));
					}
				}
				result.append("</").append(entry.getKey()).append(">");
			}
		}
		return result.toString();
	}

	static public String mapToXMLElement(String rootName, String namespace, Map<String, Object> map) {
		return mapToXMLElement(rootName, namespace, "", map);
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	static public String mapToXMLElement(String rootName, String namespace, String detailsTagName, Map<String, Object> map) {
		StringBuilder result = new StringBuilder();
		if (namespace != null && namespace.length() > 0) {
			result.append('<').append(rootName).append(" xmlns = \"").append(namespace).append("\">");
		} else {
			result.append('<').append(rootName).append('>');
		}
		if (detailsTagName != null && !detailsTagName.isBlank()) {
			result.append("<").append(detailsTagName).append(">");
		}
		Iterator<Entry<String, Object>> itt = map.entrySet().iterator();
		while (itt.hasNext()) {
			Map.Entry<String, Object> entry = itt.next();
			String key = entry.getKey();
			if (key != null) {
				Object value = entry.getValue();
				if (value instanceof Set) {
					Set values = (Set) value;
					for (Object val : values) {
						result.append("<").append(key).append(">");
						result.append(XMLEncode.xmlEncodeText(val.toString()));
						result.append("</").append(key.toString()).append(">");
					}
				} else if (value instanceof Map<?, ?>) {
					Map<String,Object> values = (Map<String, Object>) value;
					result.append("<").append(key).append(">");
					result.append(nestedMapToXML((Map<String,Object>)values));
					result.append("</").append(key.toString()).append(">");

				} else {
					result.append("<").append(key).append(">");
					if (value != null) {
						String val = value.toString();
						result.append(XMLEncode.xmlEncodeText(val));
					}
					result.append("</").append(key).append(">");
				}
			}
		}
		if (detailsTagName != null && !detailsTagName.isBlank()) {
			result.append("</").append(detailsTagName).append(">");
		}
		result.append("</").append(rootName).append(">");
		return result.toString();
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	static public String mapToXMLNameValuePairs(String rootTagName, String namespace, String detailsTagName, String detailTagName, String detailAttrName, Map<String, Object> map) {
		StringBuilder result = new StringBuilder();
		if (namespace != null && namespace.length() > 0) {
			result.append('<').append(rootTagName).append(" xmlns = \"").append(namespace).append("\">");
		} else {
			result.append('<').append(rootTagName).append('>');
		}
		if (detailsTagName != null && !detailsTagName.isBlank()) {
			result.append("<").append(detailsTagName).append(">");
		}
		Iterator<Entry<String, Object>> itt = map.entrySet().iterator();
		while (itt.hasNext()) {
			Map.Entry<String, Object> entry = itt.next();
			String key = entry.getKey();
			if (key != null) {
				Object value = entry.getValue();
				if (value instanceof Set) {
					Set values = (Set) value;
					for (Object val : values) {
						result.append("<").append(detailTagName).append(" ").append(detailAttrName).append("=").append(XMLEncode.xmlEncodeTextForAttribute(key, '"')).append(">");
						result.append(XMLEncode.xmlEncodeText(val.toString()));
						result.append("</").append(detailTagName).append(">");
					}
				} else if (value instanceof Map<?, ?>) {
					Map<String,Object> values = (Map<String, Object>) value;
					result.append("<").append(detailTagName).append(" ").append(detailAttrName).append("=").append(XMLEncode.xmlEncodeTextForAttribute(key, '"')).append(">");
					result.append(nestedMapToXML((Map<String,Object>)values));
					result.append("</").append(detailTagName).append(">");

				} else {
					result.append("<").append(detailTagName).append(" ").append(detailAttrName).append("=").append(XMLEncode.xmlEncodeTextForAttribute(key, '"')).append(">");
					if (value != null) {
						String val = value.toString();
						result.append(XMLEncode.xmlEncodeText(val));
					}
					result.append("</").append(detailTagName).append(">");
				}
			}
		}
		if (detailsTagName != null && !detailsTagName.isBlank()) {
			result.append("</").append(detailsTagName).append(">");
		}
		result.append("</").append(rootTagName).append(">");
		return result.toString();
	}

	/* public static void main(String[] args) throws Exception {
		Map<String, Object> stringMap = new HashMap<>();
		stringMap.put("key1", "value1");
		stringMap.put("key2", "value2");
		System.out.println(XMLMapConvertUtility.mapToXMLNameValuePairs("root", "", "items", "item", "name", stringMap));
	}*/

}
