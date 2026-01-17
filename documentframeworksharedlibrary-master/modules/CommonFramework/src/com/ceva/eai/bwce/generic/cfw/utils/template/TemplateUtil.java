package com.ceva.eai.bwce.generic.cfw.utils.template;

import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import com.ceva.eai.bwce.generic.cfw.context.ContextManagerGlobalInstance;
import com.tibco.security.AXSecurityException;
import com.tibco.security.ObfuscationEngine;

/**
 *
 * @author nlou
 */
public class TemplateUtil {

    private String startMarker = "${";
    private String endMarker = "}";
    private ContextManagerGlobalInstance contextManager;
    
	private String decrypt(final String value) {
		String val = value;
		try {
			if (ObfuscationEngine.hasEncryptionPrefix(value)) {
				try {
					val = new String(ObfuscationEngine.decrypt(value));
				} catch (AXSecurityException sei) {
					throw new RuntimeException(sei);
				}
			}
		} catch (AXSecurityException se) {
			val = value;
		}
		return val;
	}  

    public static TemplateUtil getInstance() {
        return new TemplateUtil();
    }

    public static TemplateUtil getInstance(final String startMarker, final String endMarker) {
        TemplateUtil util = new TemplateUtil();
        util.startMarker = startMarker;
        util.endMarker = endMarker;
        return util;
    }    
    
    public TemplateUtil withContextManager(ContextManagerGlobalInstance contextManager) {
    	this.contextManager = contextManager;
    	return this;
    }

    public String changeMacros(final String value) {
        return changeMacros(value, Collections.emptyMap(), 0);
    }

    public String changeMacros(final String value, final Map<String, String> map) {
        return changeMacros(value, map, 0);
    }

    public Map<String, String> changeMacros(final Properties props) {
        HashMap<String, String> hm = new HashMap<>();
        Enumeration<?> e = props.propertyNames();
        while (e.hasMoreElements()) {
            String s = (String) e.nextElement();
            hm.put(s, props.getProperty(s));
        }
        return changeMacros(hm);
    }

    public Map<String, String> changeMacros(final Map<String, String> map) {
        Map<String, String> cmap = new HashMap<>();
        cmap.putAll(map);
        for (Map.Entry<String, String> keyPair : map.entrySet()) {
            String val = changeMacros(keyPair.getValue(), cmap);
            cmap.put(keyPair.getKey(), val);
        }
        return cmap;
    }

    public String changeMacros(String value, final Map<String, String> map, int level) {
        if (value == null || value.equals("")) {
            return value;
        }
        int startPos;
        int stopPos;
        int currentPos = 0;
        StringBuilder buff = new StringBuilder();
        int lenStartMarker = startMarker.length();
        int lenEndMarker = endMarker.length();
        while ((startPos = value.indexOf(startMarker, currentPos)) >= 0) {
            if (startPos > currentPos) {
                buff.append(value.substring(currentPos, startPos));
            }
            currentPos = startPos;
            stopPos = value.indexOf(endMarker, startPos + lenEndMarker);
            if (stopPos > startPos) {
                String macros = value.substring(startPos + lenStartMarker, stopPos);
                String macroValue = null;
                if (macroValue == null && contextManager!=null) {
                	macroValue = contextManager.getPropertyWithDefault(macroValue, null);
                }
                if (macroValue == null) {
                    macroValue = System.getProperty(macros);
                }
                if (macroValue == null) {
                    macroValue = System.getenv(macros);
                }
                if (macroValue == null && "UUID".equals(macros)) {
                    macroValue = UUID.randomUUID().toString();
                }
                if (macroValue == null && "TIMESTAMP".equals(macros)) {
                    macroValue = Long.toString(System.currentTimeMillis());
                }                
                if (macroValue == null && map != null && !map.isEmpty()) {
                    macroValue = (String) map.get(macros);
                }
                if (macroValue != null && macroValue.contains(startMarker) && !macroValue.contains(startMarker+macros+endMarker)) {
                    if (level > 10) {
                        throw new RuntimeException("Possible circular loop detected");
                    }
                    macroValue = changeMacros(macroValue, map, ++level);
                }
				if (macroValue != null && map != null) {
					try {
						map.put(macros, macroValue);
					} catch (UnsupportedOperationException e) {
					}
				}
                if (macroValue == null) {
                    macroValue = "";
                } else {
                	macroValue = decrypt(macroValue);
                	
                }
                buff.append(macroValue);
                currentPos = stopPos + 1;
            }
        }
        buff.append(value.substring(currentPos, value.length()));
        String result = buff.toString();

        return result;
    }
        
    public static void main(String[] args) throws Exception {
    	Map<String,String> customMap = Map.of("test","{user.home}", "test1", "{UUID}");
    	System.out.println(TemplateUtil.getInstance("{","}").changeMacros("{test} {test1}", customMap));
    }

 }
