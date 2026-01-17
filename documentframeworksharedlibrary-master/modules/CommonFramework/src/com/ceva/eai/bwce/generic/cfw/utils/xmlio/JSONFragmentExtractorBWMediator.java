package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.*;
import de.odysseus.staxon.json.JsonXMLConfig;
import de.odysseus.staxon.json.JsonXMLConfigBuilder;
import de.odysseus.staxon.json.JsonXMLInputFactory;

import com.ceva.eai.bwce.generic.cfw.model.Document;

public class JSONFragmentExtractorBWMediator {

	protected String outputNamespace = "";
	protected boolean silent = false;
	protected Object expressions = null;
	protected String XMLResult = "";
	protected String rootTagName = "";
	protected String detailTagNameAttr = "";
	protected boolean createDOM = false;
	protected boolean resultAsNVP = false;
	protected String detailsTagName = "";
	protected String detailTagName = "";
	protected String content = "";
	protected Object document = null;

	public JSONFragmentExtractorBWMediator() {
	}

	public void extract() throws Exception {
		if (!(getExpressions() instanceof com.ceva.eai.bwce.generic.cfw.utils.xmlio.ExtractExpressions)) {
			throw new Exception("ExtractExpressions missing or object not of correct class.");
		}
        if ( (getContent()==null || getContent().isEmpty()) && !(getDocument() instanceof com.ceva.eai.bwce.generic.cfw.model.Document)) {
        	throw new Exception("Content or Document missing or object not of correct class.");
        }
        		
		ExtractExpressions extractExpressions = (ExtractExpressions) getExpressions();

		JsonXMLConfigBuilder builder = new JsonXMLConfigBuilder();
		builder.virtualRoot("Root");
		JsonXMLConfig config = builder.multiplePI(false).build();
		JsonXMLInputFactory factory = new JsonXMLInputFactory(config, new de.odysseus.staxon.json.stream.impl.JsonStreamFactoryImpl());

		XmlDogFragmentExtractor extractor = new XmlDogFragmentExtractor();
		extractor.setSilent(isSilent());
		extractor.setNamespaceAware(false);
		extractor.setUseSTAX(true);
		extractor.setCreateDOM(isCreateDOM());
		extractor.setStaxXmlInputfactory(factory);

		Map<String, Object> values;
        InputStream is = null;
        String encoding = "UTF-8";
        
        if (getDocument()!=null) {
        	Document doc = (Document) getDocument();
        	if (doc.getDocumentEncoding()!=null && !doc.getDocumentEncoding().isEmpty()) {
        		encoding = doc.getDocumentEncoding();
        	}
        	is = doc.retrieveContentStream();
        } else {
        	is = new ByteArrayInputStream (content.getBytes());
        }

		Reader reader = new InputStreamReader(is, encoding);
		try {
			values = extractor.extract(reader, extractExpressions.getExpression());
		} finally {
			reader.close();
		}
		if (resultAsNVP) {
			setXMLResult(XMLMapConvertUtility.mapToXMLNameValuePairs(getRootTagName(), getOutputNamespace(), getDetailsTagName(), getDetailTagName(), getDetailTagNameAttr(), values));

		} else {
			setXMLResult(XMLMapConvertUtility.mapToXMLElement(getRootTagName(), getOutputNamespace(), getDetailsTagName() , values));
		}
	}

	public String getOutputNamespace() {
		return outputNamespace;
	}

	public void setOutputNamespace(String val) {
		outputNamespace = val;
	}

	public boolean isSilent() {
		return silent;
	}

	public void setSilent(boolean val) {
		silent = val;
	}

	public Object getExpressions() {
		return expressions;
	}

	public void setExpressions(Object val) {
		expressions = val;
	}

	public String getXMLResult() {
		return XMLResult;
	}

	public void setXMLResult(String val) {
		XMLResult = val;
	}

	public String getRootTagName() {
		return rootTagName;
	}

	public void setRootTagName(String val) {
		rootTagName = val;
	}

	public String getDetailTagNameAttr() {
		return detailTagNameAttr;
	}

	public void setDetailTagNameAttr(String val) {
		detailTagNameAttr = val;
	}

	public boolean isCreateDOM() {
		return createDOM;
	}

	public void setCreateDOM(boolean val) {
		createDOM = val;
	}

	public boolean isResultAsNVP() {
		return resultAsNVP;
	}

	public void setResultAsNVP(boolean val) {
		resultAsNVP = val;
	}

	public String getDetailsTagName() {
			return detailsTagName;
		}
	public void setDetailsTagName(String val) {
			detailsTagName = val;
		}

	public String getDetailTagName() {
			return detailTagName;
		}
	public void setDetailTagName(String val) {
			detailTagName = val;
		}

	public String getContent() {
			return content;
		}
	public void setContent(String val) {
			content = val;
		}

	public Object getDocument() {
			return document;
		}
	public void setDocument(Object val) {
			document = val;
		}

}
