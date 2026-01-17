package com.ceva.eai.bwce.generic.cfw.context;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class ModulePropertiesUtils {
	protected static final String TIBCO_GV_MODULE_NAME = "//CommonFramework//";
	
	private static String substringAfter(final String str, final String separator) {
		if (isEmpty(str)) {
			return str;
		}
		if (separator == null) {
			return "";
		}
		final int pos = str.indexOf(separator);
		if (pos == -1) {
			return "";
		}
		return str.substring(pos + separator.length());
	}

	private static boolean isEmpty(final CharSequence cs) {
		return cs == null || cs.length() == 0;
	}	

	public static String retrieveEnvString(final Map<?, ?> mp, final String name) {
		if (!mp.containsKey(name)) {
			throw new RuntimeException(String.format("Env property: %s cannot be found.", name));			
		}
	    Object val = mp.get(name);
	    if (val==null) {
			throw new RuntimeException(String.format("Env property: %s is null.", name));				    	
	    }
		return val.toString();
	}

	public static String retrieveEnvStringWithDefault(final Map<?, ?> mp, final String name, final String defaultValue) {
		String value = defaultValue;
		if (mp.containsKey(name)) {
		    Object val = mp.get(name);
		    if (val!=null) {
				value = val.toString();				    	
		    }
		}
		return value;
	}

	public static long retrieveEnvLongWithDefault(final Map<?, ?> mp, final String name, long defaultValue) {
		String defval = Long.toString(defaultValue);
	    return Long.valueOf(retrieveEnvStringWithDefault(mp, name, defval));
	}

	public static int retrieveEnvIntWithDefault(final Map<?, ?> mp, final String name, final int defaultValue) {
		String defval = Integer.toString(defaultValue);
	    return Integer.valueOf(retrieveEnvStringWithDefault(mp, name, defval));
	}

	public static boolean retrieveEnvBoolWithDefault(final Map<?, ?> mp, final String name, final boolean defaultValue) {
		String defval = Boolean.toString(defaultValue);
	    return Boolean.valueOf(retrieveEnvStringWithDefault(mp, name, defval));
	}
	
	public static long retrieveEnvLong(final Map<?, ?> mp, final String name) {
		long result = Long.parseLong(retrieveEnvString(mp, name));
		return result;
	}

	public static int retrieveEnvInt(final Map<?, ?> mp, final String name) {
		int result = Integer.parseInt(retrieveEnvString(mp, name));
		return result;
	}	

	public static boolean retrieveEnvBoolean(final Map<?, ?> mp, final String name) {
		boolean result = Boolean.parseBoolean(retrieveEnvString(mp, name));
		return result;
	}	
		
	public static Map<String, String> getContextPathFlatAsMap(final Map<?, ?> mp, String path) {
		Map<String, String> hm = new HashMap<>();
		Iterator<?> it = mp.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<?, ?> entry = (Map.Entry<?, ?>) it.next();
			String key = entry.getKey().toString();
			if (!key.startsWith(path)) {
				continue;
			}
			String propName = substringAfter(key, path);
			String propValue = entry.getValue().toString();
			hm.put(propName, propValue);
		}
		return hm;
	}	
	
}
