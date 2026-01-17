package com.ceva.eai.bwce.generic.cfw.cache;

public class CacheStoreBWMediator {

	protected Object CacheManager = null;
	protected String CacheName = "";
	protected long Timestamp = 0;
	protected boolean AdvApplySettings = false;
	protected int AdvTimeToLiveSec = 0;
	protected int AdvTimeToIdleSec = 0;
	protected boolean AdvEternal = false;
	protected String Data = "";
	protected String Key = "";
	protected String CacheStatus = "";
	protected String[] MetaData = null;

	public CacheStoreBWMediator() {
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

	public long getTimestamp() {
		return Timestamp;
	}

	public void setTimestamp(long val) {
		Timestamp = val;
	}

	public boolean isAdvApplySettings() {
		return AdvApplySettings;
	}

	public void setAdvApplySettings(boolean val) {
		AdvApplySettings = val;
	}

	public int getAdvTimeToLiveSec() {
		return AdvTimeToLiveSec;
	}

	public void setAdvTimeToLiveSec(int val) {
		AdvTimeToLiveSec = val;
	}

	public int getAdvTimeToIdleSec() {
		return AdvTimeToIdleSec;
	}

	public void setAdvTimeToIdleSec(int val) {
		AdvTimeToIdleSec = val;
	}

	public boolean isAdvEternal() {
		return AdvEternal;
	}

	public void setAdvEternal(boolean val) {
		AdvEternal = val;
	}

	public String getData() {
		return Data;
	}

	public void setData(String val) {
		Data = val;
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

	public String[] getMetaData() {
		return MetaData;
	}

	public void setMetaData(String[] val) {
		MetaData = val;
	}

	public void invoke() throws Exception {
		if (!(getCacheManager() instanceof CacheManagerGlobalInstance)) {
			throw new Exception("CacheManager needs to be provided");
		}
		CacheManagerGlobalInstance cgi = (CacheManagerGlobalInstance) getCacheManager();
		CacheElement.AdvancedProperties props = null;
		if (AdvApplySettings) {
			props = new CacheElement.AdvancedProperties().withEternal(AdvEternal).withTimeToIdle(AdvTimeToIdleSec)
					.withTimeToLive(AdvTimeToLiveSec);
		}
		CacheElement elementIn = CacheElementBuilder.builder().setKey(getKey())
				.setMeta(CacheElement.getMetaDataMap(getMetaData())).setData(getData()).setAdvancedProperties(props)
				.setTimestamp(getTimestamp()).createCacheElement();
		cgi.storeInCache(getCacheName(), elementIn);
		setCacheStatus("Stored in cache");
	}

}
