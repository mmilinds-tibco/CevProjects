package com.ceva.eai.bwce.generic.cfw.http.uritemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.ceva.eai.bwce.generic.cfw.model.DocumentProperties;
import com.ceva.eai.bwce.generic.cfw.model.DocumentProperty;
import com.ceva.eai.bwce.generic.cfw.utils.template.TemplateUtil;


public class URITemplateUtility {

    public static URINameValuePairs parseURITemplate(String uriTemplate, String uri) throws URITemplateException {
        URINameValuePairs pairs = new URINameValuePairs();
        URITemplate template = new URITemplate(uriTemplate);
        Map<String, String> values = template.matches(uri);
        if (values != null) {
            List<URINameValuePair> nvPairList = new ArrayList<>();
            for (String key : values.keySet()) {
                URINameValuePair nvPair = new URINameValuePair();
                nvPair.setName(key);
                nvPair.setValue(values.get(key));
                nvPairList.add(nvPair);
            }
            pairs.setNameValuePairs(nvPairList.toArray(new URINameValuePair[0]));
        } else {
            throw new RuntimeException(String.format("URI %s does not match the template %s.", uri, uriTemplate));
        }
        return pairs;
    }
    
    public static DocumentProperties parseURITemplateToProps(String uriTemplate, String uri) throws URITemplateException {
    	DocumentProperties result = new DocumentProperties();
    	URITemplate template = new URITemplate(uriTemplate);
        Map<String, String> values = template.matches(uri);
        if (values != null) {
        	for (Map.Entry<String,String> value : values.entrySet()) {
        		result.addProperty(value.getKey(), "string", value.getValue());
        	}
        }
    	return result;
    }
    
    public static String renderURITemplateFromProps(String uriTemplate, DocumentProperties properties) {
    	if (uriTemplate==null || uriTemplate.isEmpty()) {
    		throw new RuntimeException("URI Template needs to be provided");
    	}
    	if (properties == null || properties.getProperty()==null ) {
    		throw new RuntimeException("URI Template name/value pairs needs to be provided");    		
    	}
    	TemplateUtil temp = TemplateUtil.getInstance("{","}");
    	Map<String,String> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (DocumentProperty docprop : properties.getProperty()) {
        	map.put(docprop.getName(), docprop.getValue());
        }     
        return temp.changeMacros(uriTemplate, map);
    }
    
    public static String renderURITemplate(String uriTemplate, URINameValuePairs nvPairList) {
    	if (uriTemplate==null || uriTemplate.isEmpty()) {
    		throw new RuntimeException("URI Template needs to be provided");
    	}
    	if (nvPairList == null || nvPairList.getNameValuePairs()==null || nvPairList.getNameValuePairs().length==0 ) {
    		throw new RuntimeException("URI Template name/value pairs needs to be provided");    		
    	}
    	TemplateUtil temp = TemplateUtil.getInstance("{","}");
    	Map<String,String> map =  new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (URINameValuePair pair : nvPairList.getNameValuePairs()) {
        	map.put(pair.getName(), pair.getValue());
        }     
        return temp.changeMacros(uriTemplate, map);
    }    
    
    public static String renderURITemplate(String uriTemplate, Map<String,Object> map) {
    	if (uriTemplate==null || uriTemplate.isEmpty()) {
    		throw new RuntimeException("URI Template needs to be provided");
    	}
    	if (map == null ) {
    		throw new RuntimeException("URI Template name/value map needs to be provided");    		
    	}
    	TemplateUtil temp = TemplateUtil.getInstance("{","}");
    	Map<String,String> contextMap =  new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
    	for (Map.Entry<String, Object> entry : map.entrySet()) {
    	    contextMap.put(entry.getKey(), String.valueOf(entry.getValue()));
    	}
        return temp.changeMacros(uriTemplate, contextMap);
    }      
    
    public static void main(String[] args) throws Exception {
    	String template = "type={type}/way={way}/itf={itf}/flow={flow}/partner={partner}/app={app}/year={year}/month={month}/day={day}/{docid}/{docname}";
    	String urlStr = "type=b2b/way=out/itf=emb/flow=raw/partner=SEATXX/app=SEAT_SLI/year=2025/month=09/day=18/7833ffb3-24ee-414d-8cd9-12f602cc3631/message-data.json";
        URINameValuePairs pairs = URITemplateUtility.parseURITemplate(template, urlStr);
        Map<String,String> map = new HashMap<>();
        for (URINameValuePair pair : pairs.getNameValuePairs()) {
        	map.put(pair.getName().toUpperCase(), pair.getValue());
            System.out.println(String.format("Name:%s, Value:%s", pair.getName(), pair.getValue()));
        }  
        System.out.println(urlStr);        
        System.out.println(URITemplateUtility.renderURITemplate(template, pairs));
    }
}
