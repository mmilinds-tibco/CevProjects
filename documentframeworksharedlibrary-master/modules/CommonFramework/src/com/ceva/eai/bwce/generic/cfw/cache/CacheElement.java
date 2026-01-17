package com.ceva.eai.bwce.generic.cfw.cache;

import java.io.Serializable;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 *
 * @author nlou
 */
public class CacheElement implements Serializable {
	private static final long serialVersionUID = 1499850122231443114L;
	private final String key;
	private final String data;
	private final String md5Hash;
	private final long timestamp;
	private AdvancedProperties advancedProperties;

	public AdvancedProperties getAdvancedProperties() {
		return advancedProperties;
	}

	public void setAdvancedProperties(AdvancedProperties advancedProperties) {
		this.advancedProperties = advancedProperties;
	}

	public static class AdvancedProperties implements Serializable {
		private static final long serialVersionUID = 1086980789003129600L;
		private boolean eternal = false;
		private int timeToIdleSec;
		private int timeToLiveSec;

		public int getTimeToIdleSec() {
			return timeToIdleSec;
		}

		public int getTimeToLiveSec() {
			return timeToLiveSec;
		}

		public boolean isEternal() {
			return eternal;
		}

		public AdvancedProperties withTimeToIdle(int timeToIdle) {
			this.timeToIdleSec = timeToIdle;
			return this;
		}

		public AdvancedProperties withTimeToLive(int timeToLive) {
			this.timeToLiveSec = timeToLive;
			return this;
		}

		public AdvancedProperties withEternal(boolean eternal) {
			this.eternal = eternal;
			return this;
		}

	}

	private final Map<String, String> meta = new TreeMap<>();

	public String getKey() {
		return key;
	}

	public String getData() {
		return data;
	}

	public long getTimestamp() {
		return timestamp;
	}

	public String getMd5Hash() {
		return md5Hash;
	}

	public Map<String, String> getMeta() {
		return meta;
	}

	private String bytesToHex(byte[] hash) {
		StringBuilder hexString = new StringBuilder();
		for (byte h : hash) {
			String hex = Integer.toHexString(0xff & h);
			if (hex.length() == 1) {
				hexString.append('0');
			}
			hexString.append(hex);
		}
		return hexString.toString().toUpperCase();
	}

	private String calculateMD5Hash() {
		String myHash = "";
		if (data != null) {
			try {
				MessageDigest md = MessageDigest.getInstance("MD5");
				md.update(data.getBytes());
				byte[] digest = md.digest();
				myHash = bytesToHex(digest);
			} catch (NoSuchAlgorithmException e) {
			}
		}
		return myHash;
	}

	public static Map<String, String> getMetaDataMap(final String[] metaDataArray) {
		HashMap<String, String> mmap = new HashMap<>();
		if (metaDataArray != null) {
			for (String keyValPair : metaDataArray) {
				String[] keyValArray = keyValPair.split("==");
				if (keyValArray.length > 1) {
					mmap.put(keyValArray[0], URLDecoder.decode(keyValArray[1], StandardCharsets.UTF_8));
				}
			}
		}
		return mmap;
	}

	/* public static void printMetaDataArray(final String[] metaDataArray) {
		if (metaDataArray != null) {
			for (String keyValPair : metaDataArray) {
				String[] keyValArray = keyValPair.split("==");
				if (keyValArray.length > 1) {
					System.out.println("Key:" + keyValArray[0] + " value:" + keyValArray[1]);
				}
			}
		}
	}*/

	public static String[] getMetaDataArray(final Map<String, String> map) {
		String[] outArray = new String[0];
		if (map != null) {
			outArray = new String[map.size()];
			int i = 0;
			for (Map.Entry<String, String> entry : map.entrySet()) {
				String key = entry.getKey();
				String val = entry.getValue();
				outArray[i++] = key + "==" + URLEncoder.encode(val, StandardCharsets.UTF_8);
			}
		}
		return outArray;
	}

	protected CacheElement(final String key, final Map<String, String> meta, final String data, final long timestamp) {
		this.key = key;
		if (meta != null) {
			this.meta.putAll(meta);
		}
		this.timestamp = timestamp;
		this.data = data;
		md5Hash = calculateMD5Hash();
	}
}