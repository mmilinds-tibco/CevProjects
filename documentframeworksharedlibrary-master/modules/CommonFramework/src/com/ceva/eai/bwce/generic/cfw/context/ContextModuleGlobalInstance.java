package com.ceva.eai.bwce.generic.cfw.context;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.tibco.bw.palette.shared.java.ModuleProperties;

public class ContextModuleGlobalInstance {
	private Logger logger = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + ContextModuleGlobalInstance.class.getSimpleName() + "]";
	private Map<String, Object> _moduleProperties = new HashMap<>();

	@ModuleProperties
	public <K, V> void loadProperties(Map<K, V> moduleProperties) {
		logger.debug(NAME + " ContextModule load properties " + moduleProperties.toString());
		for (Iterator<Map.Entry<K, V>> iterator = moduleProperties.entrySet().iterator(); iterator.hasNext();) {
			Map.Entry<K, V> nvpair = iterator.next();
			if (nvpair.getKey() != null && nvpair.getValue() != null) {
				System.setProperty(nvpair.getKey().toString(), nvpair.getValue().toString());
				this._moduleProperties.put(nvpair.getKey().toString(), nvpair.getValue());
			}
		}
		logger.info(NAME + " Injected all ModuleProperties into System Properties " + this._moduleProperties);
	}
	
	protected Map<String,Object> getSharedModuleProperties() {
		return _moduleProperties;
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


	public ContextModuleGlobalInstance() {
	}		
	
	public void cleanup() {		
		this._moduleProperties.clear();
		logger.debug(NAME + " Cleaned all module properties");
	}

}
