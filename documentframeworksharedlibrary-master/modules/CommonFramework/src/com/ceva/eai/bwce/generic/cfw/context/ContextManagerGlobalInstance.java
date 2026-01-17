package com.ceva.eai.bwce.generic.cfw.context;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.osgi.framework.BundleContext;
import org.osgi.framework.InvalidSyntaxException;
import org.osgi.framework.ServiceReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.utils.xmlio.XMLMapConvertUtility;
import com.tibco.bw.palette.shared.java.ModuleProperties;
import com.tibco.bw.sharedresource.runtime.Activator;
import com.tibco.bw.thor.frwk.api.ApplicationProperties;
import com.tibco.bw.thor.frwk.api.Property;

public class ContextManagerGlobalInstance {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + ContextManagerGlobalInstance.class.getSimpleName() + "]";
	private Map<String, Object> _moduleProperties = new HashMap<>();
	private Map<String, Object> _contextMap = new TreeMap<>();
	private BundleContext context = Activator.getBundleContext();


	@ModuleProperties
	public <K, V> void loadProperties(Map<K, V> moduleProperties) {
		logger.debug(NAME + " ContextManager load properties " + moduleProperties.toString());
		for (Iterator<Map.Entry<K, V>> iterator = moduleProperties.entrySet().iterator(); iterator.hasNext();) {
			Map.Entry<K, V> nvpair = iterator.next();
			if (nvpair.getKey() != null && nvpair.getValue() != null) {
				System.setProperty(nvpair.getKey().toString(), nvpair.getValue().toString());
				this._moduleProperties.put(nvpair.getKey().toString(), nvpair.getValue());
			}
		}
		logger.info(NAME + " Injected all ModuleProperties into System Properties " + this._moduleProperties);
		organizeProperties();	
		logger.info(NAME + " Context map " + this._contextMap);
	}

	public void synchronizeContextModules() {
		GlobalInstanceLocatorUtility giu = new GlobalInstanceLocatorUtility();
		try {			
			this.loadProperties(loadApplicationProperties(getApplicationProperties(context)));
			List<ContextModuleGlobalInstance> instanceList = giu.listJavaGlobalInstanceReferencesByClass(ContextModuleGlobalInstance.class);
			for (ContextModuleGlobalInstance cm : instanceList) {
				logger.debug(NAME + " Synchronizing properties from modules " + cm.getSharedModuleProperties());
				this.loadProperties(cm.getSharedModuleProperties());
			}
		} catch (Exception e) {
			logger.error(NAME + " Error synchronizing contexts " + e.getMessage(), e);
		}
	}
	
	private ApplicationProperties getApplicationProperties(BundleContext ctx) throws InvalidSyntaxException {
		StringBuilder filter = new StringBuilder();
		filter.append("(&").append("(objectClass=").append(ApplicationProperties.class.getName()).append("))");
		Collection<ServiceReference<ApplicationProperties>> refs = ctx.getServiceReferences(ApplicationProperties.class, filter.toString());
		ApplicationProperties service = null;
		if (refs!=null) {
			ServiceReference<ApplicationProperties> reference = refs.iterator().next();
			if (reference!=null) try {
				service = (ApplicationProperties) ctx.getService(reference);
			} finally {
				ctx.ungetService(reference);
			}
		}
		return service;
	}
	
	private Map<String,String> loadApplicationProperties(ApplicationProperties props) {
		Map<String,String> appProperties = new HashMap<>();
		this.logger.debug("{} ----------common props -------------------", NAME);
		Map<String, Property> comMap = props.getCommonProperties();
		for (Property p : comMap.values()) {
			appProperties.put(p.getName(), (p.getValue()==null) ? "" : p.getValue().toString());			
			this.logger.debug("{}    {}={}",NAME, p.getName(), p.getValue());
		}
		this.logger.debug("{} ----------module props -------------------", NAME);
		for (String module : props.getModuleNames()) {
			Map<String, Property> modMap = props.getProperties(module);
			for (Property p : modMap.values()) {
				appProperties.put(p.getName(), (p.getValue()==null) ? "" : p.getValue().toString());
				this.logger.debug("{}    {}={}", NAME, p.getName(), p.getValue());
			}
		}
		return appProperties;
	}	
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	private void organizeProperties() {
		// _contextMap.clear();
		for (Map.Entry nvpair : _moduleProperties.entrySet()) {
			if (nvpair.getKey() != null && nvpair.getValue() != null) {
				String keyStr = nvpair.getKey().toString();
				String[] keyArray = keyStr.split("/");
				Map<String, Object> gmap = _contextMap;
				for (int i = 1; i < keyArray.length; i++) {
					String ke = keyArray[i];
					if (i < keyArray.length - 1) {
						// we are in a group;
						if (gmap.containsKey(ke)) {
							gmap = (Map<String, Object>) gmap.get(ke);
						} else {
							Map gcmap = new TreeMap<>();
							gmap.put(ke, gcmap);
							gmap = gcmap;
						}
					} else {
						gmap.put(ke, nvpair.getValue());
					}
				}
			}
		}

	}

	public String getProperty(String name) {
		String value = "";
		if (_moduleProperties.containsKey(name)) {
			value = _moduleProperties.get(name).toString();
		}
		return value;
	}

	public String getPropertyWithDefault(String name, String defaultValue) {
		String value = defaultValue;
		if (_moduleProperties.containsKey(name)) {
			value = _moduleProperties.get(name).toString();
		}
		return value;
	}

	public String[] getPropertyNames() {
		HashSet<String> result = new HashSet<>();
		Iterator<?> it = _moduleProperties.keySet().iterator();
		while (it.hasNext()) {
			result.add(it.next().toString());
		}
		return result.toArray(new String[0]);
	}

	private String nativeToXsdType(Object value) {
		if (value instanceof Integer) {
			return "integer";
		} else if (value instanceof Long) {
			return "long";
		} else if (value instanceof Double) {
			return "double";
		} else if (value instanceof Boolean) {
			return "boolean";
		} else {
			return "string";
		}
	}

	@SuppressWarnings("unchecked")
	private String mapToXSD(String name, Map<String, Object> map) {
		StringBuilder result = new StringBuilder();
		Iterator<Map.Entry<String, Object>> itt = map.entrySet().iterator();
		result.append("<xs:element name=\"").append(name).append("\">").append("<xs:complexType><xs:sequence>");
		while (itt.hasNext()) {
			Map.Entry<String, Object> entry = itt.next();
			Object key = entry.getKey();
			if (key != null) {
				Object value = entry.getValue();
				if (value != null) {
					if (value instanceof Map<?, ?>) {
						result.append(mapToXSD(key.toString(), (Map<String, Object>) value));
					} else {
						result.append("<xs:element name=\"").append(key.toString()).append("\" type=\"xs:").append(nativeToXsdType(value)).append("\" />");
					}
				}
			}
		}
		result.append("</xs:sequence></xs:complexType></xs:element>");
		return result.toString();
	}

	public String getContextXSD(String rootName, String outputNsprefix, String outputNamespace) {
		StringBuilder sb = new StringBuilder();
		sb.append(String.format("<xs:schema xmlns:%1$s=\"%2$s\" xmlns:xs=\"http://www.w3.org/2001/XMLSchema\" targetNamespace=\"%2$s\" elementFormDefault=\"unqualified\" attributeFormDefault=\"unqualified\">", outputNsprefix, outputNamespace));
		sb.append(mapToXSD(rootName, _contextMap));
		sb.append("</xs:schema>");
		return sb.toString();
	}

	public String getContextXML(String rootName, String outputNsprefix, String outputNamespace) {
		StringBuilder sb = new StringBuilder();
		sb.append(String.format("<%1$s:%2$s xmlns:%1$s=\"%3$s\">", outputNsprefix, rootName, outputNamespace));
		sb.append(XMLMapConvertUtility.nestedMapToXML(_contextMap));
		sb.append(String.format("</%1$s:%2$s>", outputNsprefix, rootName));
		return sb.toString();
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private <T> T getNestedValue(Map map, String... keys) {
		Object value = map;
		StringBuilder keyPath = new StringBuilder();
		for (String key : keys) {
			if (!(value instanceof Map)) {
				throw new RuntimeException("Path " + keyPath.toString() + " is not referencing a complex element");
			}
			if (!((Map) value).containsKey(key)) {
				throw new RuntimeException("Path " + keyPath.toString() + " does not contain element:" + key);
			}
			value = ((Map) value).get(key);
			keyPath.append('/').append(key);
		}

		return (T) value;
	}

	public Map<String, Object> getContextPathMap(String xpath) {
		String[] xpathParts = Arrays.stream(xpath.split("/")).filter(t -> !t.isEmpty()).toArray(String[]::new);
		return getNestedValue(_contextMap, xpathParts);
	}

	public Map<String, Object> getContextPathMatchMap(String xpath) {
		String[] xpathParts = Arrays.stream(xpath.split("/")).filter(t -> !t.isEmpty()).toArray(String[]::new);
		int offset = xpathParts.length > 0 && xpathParts[0].isEmpty() ? 1 : 0;
		String[] partsExcludingLast = Arrays.copyOfRange(xpathParts, offset, xpathParts.length - 1);
		String lastElement = xpathParts.length > 0 ? xpathParts[xpathParts.length - 1] : "";

		Map<String, Object> resultMap = new TreeMap<>();
		Map<String, Object> parentMap = getNestedValue(_contextMap, partsExcludingLast);
		if (parentMap != null) {
			Iterator<Map.Entry<String, Object>> itt = parentMap.entrySet().iterator();
			while (itt.hasNext()) {
				Map.Entry<String, Object> entry = itt.next();
				if (entry.getKey().startsWith(lastElement)) {
					resultMap.put(entry.getKey(), entry.getValue());
				}
			}
		}
		return resultMap;
	}

	@SuppressWarnings("unchecked")
	public String getContextXPath(String rootName, String outputNsprefix, String outputNamespace, String xpath) {
		StringBuilder sb = new StringBuilder();
		Object val = getContextPathMap(xpath);
		if (val instanceof Map) {
			sb.append(String.format("<%1$s:%2$s xmlns:%1$s=\"%3$s\">", outputNsprefix, rootName, outputNamespace));
			sb.append(XMLMapConvertUtility.nestedMapToXML((Map<String, Object>) val));
			sb.append(String.format("</%1$s:%2$s>", outputNsprefix, rootName));

		} else {
			sb.append(String.format("<%1$s:%2$s xmlns:%1$s=\"%3$s\">", outputNsprefix, rootName, outputNamespace));
			if (val != null) {
				sb.append(val.toString());
			}
			sb.append(String.format("</%1$s:%2$s>", outputNsprefix, rootName));
		}
		return sb.toString();

	}

	public String getContextRepeatingXPath(String rootName, String outputNsprefix, String outputNamespace, String xpath) {
		String[] xpathParts = Arrays.stream(xpath.split("/")).filter(t -> !t.isEmpty()).toArray(String[]::new);
		String lastElement = xpathParts.length > 0 ? xpathParts[xpathParts.length - 1] : "";
		StringBuilder sb = new StringBuilder();
		Map<String, Object> values = getContextPathMatchMap(xpath);
		sb.append(XMLMapConvertUtility.mapToXMLNameValuePairs(rootName, outputNamespace, "", lastElement, "name", values));
		return sb.toString();
	}

	public Map<String, String> getContextPathFlatAsMap(String path) {
		return ModulePropertiesUtils.getContextPathFlatAsMap(this._moduleProperties, path);
	}

	public ContextManagerGlobalInstance() {
		logger.info(NAME + " Initialized ContextManagerGlobalInstance");
	}

	public void cleanup() {
		this._moduleProperties.clear();
		logger.debug(NAME + " Cleaned all module properties");
		this._contextMap.clear();
		logger.debug(NAME + " Cleaned all context map properties");
	}

}
