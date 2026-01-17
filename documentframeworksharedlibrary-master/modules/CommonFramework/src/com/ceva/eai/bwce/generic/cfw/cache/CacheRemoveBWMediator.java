package com.ceva.eai.bwce.generic.cfw.cache;

public class CacheRemoveBWMediator {

	protected Object CacheManager = null;
	protected String CacheName = "";
	protected String Key = "";
	protected String CacheStatus = "";

	public CacheRemoveBWMediator() {
	}

	public Object getCacheManager() {
		return CacheManager;
	}

	public void setCacheManager(Object val) {
		CacheManager = val;
	}

	public String getCacheName() {
		return CacheName;
	}

	public void setCacheName(String val) {
		CacheName = val;
	}

	public String getKey() {
		return Key;
	}

	public void setKey(String val) {
		Key = val;
	}

	public String getCacheStatus() {
		return CacheStatus;
	}

	public void setCacheStatus(String val) {
		CacheStatus = val;
	}

	public void invoke() throws Exception {
		if (!(getCacheManager() instanceof CacheManagerGlobalInstance)) {
			throw new Exception("CacheManager needs to be provided");
		}
		CacheManagerGlobalInstance cgi = (CacheManagerGlobalInstance) getCacheManager();
		cgi.removeFromCache(getCacheName(), getKey());
		setCacheStatus("Removed");
	}

}
