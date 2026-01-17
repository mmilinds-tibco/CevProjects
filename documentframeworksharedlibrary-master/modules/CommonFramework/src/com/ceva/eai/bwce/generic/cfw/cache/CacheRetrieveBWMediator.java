package com.ceva.eai.bwce.generic.cfw.cache;

public class CacheRetrieveBWMediator {

	protected String Key = "";
	protected String CacheName = "";
	protected String MD5Hash = "";
	protected String[] MetaData = null;
	protected long Timestamp = 0;
	protected String Data = "";
	protected Object CacheManager = null;

	public CacheRetrieveBWMediator() {
	}

	public Object getCacheManager() {
		return CacheManager;
	}

	public void setCacheManager(Object val) {
		CacheManager = val;
	}

	public String getKey() {
		return Key;
	}

	public void setKey(String val) {
		Key = val;
	}

	public String getCacheName() {
		return CacheName;
	}

	public void setCacheName(String val) {
		CacheName = val;
	}

	public String getMD5Hash() {
		return MD5Hash;
	}

	public void setMD5Hash(String val) {
		MD5Hash = val;
	}

	public String[] getMetaData() {
		return MetaData;
	}

	public void setMetaData(String[] val) {
		MetaData = val;
	}

	public long getTimestamp() {
		return Timestamp;
	}

	public void setTimestamp(long val) {
		Timestamp = val;
	}

	public String getData() {
		return Data;
	}

	public void setData(String val) {
		Data = val;
	}

	public void invoke() throws Exception {
		if (!(getCacheManager() instanceof CacheManagerGlobalInstance)) {
			throw new Exception("CacheManager needs to be provided");
		}
		CacheManagerGlobalInstance cgi = (CacheManagerGlobalInstance) getCacheManager();
		CacheElement elementOut = cgi.retrieveFromCache(getCacheName(), getKey());
		if (elementOut != null) {
			setKey(elementOut.getKey());
			setCacheName(CacheName);
			setTimestamp(elementOut.getTimestamp());
			setMD5Hash(elementOut.getMd5Hash());
			setData(elementOut.getData());
			setMetaData(CacheElement.getMetaDataArray(elementOut.getMeta()));
		}
	}

}
