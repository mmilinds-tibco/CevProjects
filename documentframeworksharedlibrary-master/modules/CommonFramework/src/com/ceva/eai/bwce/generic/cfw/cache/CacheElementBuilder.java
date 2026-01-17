package com.ceva.eai.bwce.generic.cfw.cache;

import java.util.Map;

import com.ceva.eai.bwce.generic.cfw.cache.CacheElement.AdvancedProperties;

final public class CacheElementBuilder {
	private String key;
	private Map<String, String> meta;
	private String data;
	private long timestamp;
	private AdvancedProperties advancedProperties;

	public CacheElementBuilder() {
	}

	static public CacheElementBuilder builder() {
		return new CacheElementBuilder();
	}

	public CacheElementBuilder setKey(String key) {
		this.key = key;
		return this;
	}

	public CacheElementBuilder setMeta(Map<String, String> meta) {
		this.meta = meta;
		return this;
	}

	public CacheElementBuilder setData(String data) {
		this.data = data;
		return this;
	}

	public CacheElementBuilder setTimestamp(long timestamp) {
		this.timestamp = timestamp;
		return this;
	}

	public CacheElementBuilder setAdvancedProperties(AdvancedProperties props) {
		this.advancedProperties = props;
		return this;
	}

	public CacheElement createCacheElement() {
		CacheElement el = new CacheElement(key, meta, data, timestamp);
		if (this.advancedProperties != null) {
			el.setAdvancedProperties(advancedProperties);
		}
		return el;
	}

}
