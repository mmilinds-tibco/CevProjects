package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.AttributesImpl;

import com.ceva.eai.bwce.generic.cfw.utils.xmlio.in.SimpleImportHandler;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.in.SimpleImporter;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.in.SimplePath;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 *
 * @author nlou
 */
public class SimpleXMLToStringMap {

    private boolean silent = false;
    private boolean useQNames = true;
    private boolean useFullPath = false;
    private List<SimplePath> excludePaths = new ArrayList<>();
    private List<SimplePath> includePaths = new ArrayList<>();

    public void setSilent(boolean silent) {
        this.silent = silent;
    }

    public boolean isSilent() {
        return silent;
    }

    public void setUseQNames(boolean useQNames) {
        this.useQNames = useQNames;
    }

    public boolean isUseQNames() {
        return useQNames;
    }

    public void addExcludePaths(List<String> excludePaths) {
        for (String p : excludePaths) {
            this.excludePaths.add(new SimplePath(p));
        }
    }

    public void addIncludePaths(List<String> includePaths) {
        for (String p : includePaths) {
            this.includePaths.add(new SimplePath(p));
        }
    }

    public void setExcludePaths(List<SimplePath> excludePaths) {
        this.excludePaths = excludePaths;
    }

    public void setIncludePaths(List<SimplePath> includePaths) {
        this.includePaths = includePaths;
    }

    public List<SimplePath> getExcludePaths() {
        return excludePaths;
    }

    public List<SimplePath> getIncludePaths() {
        return includePaths;
    }

    public boolean isUseFullPath() {
        return useFullPath;
    }

    public void setUseFullPath(boolean useFullPath) {
        this.useFullPath = useFullPath;
    }

    final private class ExtractHandler implements SimpleImportHandler {

        private String currentData;
        private String nameAttrVal;
        private final Map<String, String> map = new HashMap<>();

        public ExtractHandler() {

        }

        @Override
        public void startDocument() {
        }

        @Override
        public void endDocument() {
        }

        @Override
        public void cData(SimplePath path, String cdata) {
            currentData = cdata;
        }

        @Override
        public void startElement(SimplePath path, String name, AttributesImpl attributes, String leadingCDdata) {
        	if (attributes!=null) {
        		String _nameAttrVal = attributes.getValue("name");
        		if (_nameAttrVal==null) {
        			_nameAttrVal = attributes.getValue("Name");
        		}
        		if (_nameAttrVal!=null && !_nameAttrVal.isEmpty()) {
        			nameAttrVal = _nameAttrVal;
        		} else {
        			nameAttrVal = null;
        		}
        	}
        }

        @Override
        public void endElement(SimplePath path, String name) {
            if (currentData != null && currentData.length() > 0) {
                if ((includePaths.isEmpty() || path.matchsAny(includePaths)) && (excludePaths.isEmpty() || !path.matchsAny(excludePaths))) {
                	String key;
                    if (useFullPath) {
                    	key = path.toString();
                    	if (nameAttrVal!=null) {
                    		key = key + "."+ nameAttrVal;
                    	}
                        map.put(key, currentData);
                    } else {
                    	key = name;
                    	if (nameAttrVal!=null) {
                    		key = nameAttrVal;
                    	}      
                        map.put(key, currentData);
                    }
                	//System.out.println(key+"="+currentData);
                    currentData = null;
                }
            }
        }

        public Map<String, String> getMap() {
            return map;
        }
    }

    public Map<String, String> extract(String data) throws Exception {
        Map<String, String> result;
        try (Reader reader = new BufferedReader(new StringReader(data))) {
            result = extract(reader);
        }
        return result;
    }

    public Map<String, String> extract(Reader reader) throws Exception {
        SimpleImporter importer = new SimpleImporter();
        ExtractHandler extractHandler = new ExtractHandler();
        try {
            importer.addSimpleImportHandler(extractHandler);
            importer.setIncludeLeadingCDataIntoStartElementCallback(false);
            importer.setTrimContent(true);
            importer.setZeroLengthIsNull(true);
            importer.setMakeCopy(false);
            importer.setFullDebugMode(false);
            importer.setValidating(false);
            importer.setLoadExternal(false);
            importer.setFailOnErr(!silent);
            importer.setFailOnFatal(!silent);
            importer.setFailOnWarn(false);
            importer.setUseQName(useQNames);
            importer.parse(new InputSource(reader));
        } catch (IOException | ParserConfigurationException | SAXException e) {
            if (!silent) {
                throw e;
            }
        }
        return extractHandler.getMap();
    }
    
    public String toJSON(Map<String, String> map) {
        String jsonResult;
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            jsonResult = objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Unable to create json string from event " + e, e);
        }
        return jsonResult;
    }
    
    /* static public void main(String[] args) throws Exception {
    	String xmlString = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><ns:DocumentEvent xmlns:ns=\"urn:ceva:eai:bwce:cfw:doc:event\" xmlns:tns2=\"www.tibco.com/plugin/java/xmlSchema/com.ceva.eai.bwce.generic.cfw.model.Document\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:strutils=\"urn:ceva:eai:bwce:cfw:doc:xpathfnc:strutils\" xmlns:bw=\"http://www.tibco.com/bw/xpath/bw-custom-functions\" xmlns:dateutil=\"urn:ceva:eai:bwce:cfw:doc:xpathfnc:dateutil\" xmlns:tib=\"http://www.tibco.com/bw/xslt/custom-functions\"><Event><EventID>e6fb6f7d-5dfc-441b-82d1-c772195d4975</EventID><EventType>Feed</EventType></Event><DocID><DocumentID>a910ed4c-9270-4284-9725-3ef844b2022b</DocumentID><DocumentCorrelationID>a910ed4c-9270-4284-9725-3ef844b2022b</DocumentCorrelationID><DocumentSourceID /></DocID><DocMeta><DocumentPriority>4</DocumentPriority><DocumentCategory /><DocumentName>DOC_a910ed4c-9270-4284-9725-3ef844b2022b</DocumentName><DocumentType>DOC</DocumentType><DocumentPartnerCode /><DocumentCustomerCode /><DocumentBusinessUnitCode /><IsSource>true</IsSource><DocumentInterfaceName>DOC</DocumentInterfaceName><DocumentSourceSystemCode>CommonFWTest</DocumentSourceSystemCode><DocumentTargetSystemCode /><DocumentTimestampUTC>2024-06-26T13:21:03.794Z</DocumentTimestampUTC><DocumentTimestampEPOC>1719408063794</DocumentTimestampEPOC><DocumentMetaAttributes><Attribute name=\"DocumentCompressionType\" category=\"Doc\" type=\"string\">NONE</Attribute><Attribute name=\"DocumentCorrelationID\" category=\"Doc\" type=\"string\">a910ed4c-9270-4284-9725-3ef844b2022b</Attribute><Attribute name=\"DocumentEncoding\" category=\"Doc\" type=\"string\">UTF-8</Attribute><Attribute name=\"DocumentID\" category=\"Doc\" type=\"string\">a910ed4c-9270-4284-9725-3ef844b2022b</Attribute><Attribute name=\"DocumentInterfaceName\" category=\"Doc\" type=\"string\">DOC</Attribute><Attribute name=\"DocumentIsBase64\" category=\"Doc\" type=\"boolean\">false</Attribute><Attribute name=\"DocumentIsBinary\" category=\"Doc\" type=\"boolean\">false</Attribute><Attribute name=\"DocumentIsCompressed\" category=\"Doc\" type=\"boolean\">false</Attribute><Attribute name=\"DocumentIsReference\" category=\"Doc\" type=\"boolean\">false</Attribute><Attribute name=\"DocumentMimeType\" category=\"Doc\" type=\"string\">text/plain</Attribute><Attribute name=\"DocumentName\" category=\"Doc\" type=\"string\">DOC_a910ed4c-9270-4284-9725-3ef844b2022b</Attribute><Attribute name=\"DocumentPriority\" category=\"Doc\" type=\"integer\">4</Attribute><Attribute name=\"DocumentReferenceIsURL\" category=\"Doc\" type=\"boolean\">false</Attribute><Attribute name=\"DocumentSizeBytes\" category=\"Doc\" type=\"long\">10</Attribute><Attribute name=\"DocumentSourceSystemCode\" category=\"Doc\" type=\"string\">CommonFWTest</Attribute><Attribute name=\"DocumentType\" category=\"Doc\" type=\"string\">DOC</Attribute><Attribute name=\"IsRegistered\" category=\"Doc\" type=\"boolean\">false</Attribute></DocumentMetaAttributes></DocMeta><EAIContext><EAIDeployment>CommonFWTest</EAIDeployment><EAIHostname>nlou-HP-ZBook</EAIHostname><EAIInstance>Main</EAIInstance><EAIProcessStarter>commonfwtest.module.Process/SubmitDoc</EAIProcessStarter><EAIProcessPath>commonfwtest.module.Process/SubmitDoc</EAIProcessPath><EAICallstack>commonfwtest.module.Process/SubmitDoc&gt;CommonCore.Mediation.Utilities.Log.SubmitDocument/EventProps</EAICallstack></EAIContext><Content><ContentEncoding>UTF-8</ContentEncoding><ContentMimeType>text/plain</ContentMimeType><ContentSizeBytes>10</ContentSizeBytes></Content></ns:DocumentEvent>";
    	SimpleXMLToStringMap util = new SimpleXMLToStringMap();
    	util.useFullPath=false;
    	System.out.println(util.toJSON(util.extract(xmlString)));
    			
    }*/
}
