package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.util.Map;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import com.ceva.eai.bwce.generic.cfw.model.Document;

public class XmlDogFragmentExtractorBWMediator {

	protected String outputNamespace = "";
	protected boolean silent = false;
	protected boolean namespaceAware = false;
	protected boolean useSTAX = false;
	protected String xmlResult = "";
	protected String rootTagName = "";
	protected Object expression = null;
	protected boolean createDOM = false;
	protected boolean resultAsNVP = false;
	protected String detailTagName = "";
	protected String detailTagNameAttr = "";
	protected String detailsTagName = "";
	protected Object document = null;
	protected String content = "";

	public String getOutputNamespace() {
		return outputNamespace;
	}

	public void setOutputNamespace(String val) {
		outputNamespace = val;
	}

	public boolean isSilent() {
		return silent;
	}

	public void setSilent(boolean silent) {
		this.silent = silent;
	}

	public boolean isNamespaceAware() {
		return namespaceAware;
	}

	public void setNamespaceAware(boolean nsaware) {
		this.namespaceAware = nsaware;
	}

	public boolean isUseSTAX() {
		return useSTAX;
	}

	public void setUseSTAX(boolean useStax) {
		this.useSTAX = useStax;
	}

	public String getXMLResult() {
		return xmlResult;
	}

	public void setXMLResult(String xmlResult) {
		this.xmlResult = xmlResult;
	}

	public void extract() throws Exception {
		if (!(getExpression() instanceof com.ceva.eai.bwce.generic.cfw.utils.xmlio.ExtractExpressions)) {
			throw new Exception("ExtractExpressions missing or object not of correct class.");
		}
		if ((getContent() == null || getContent().isEmpty()) && !(getDocument() instanceof com.ceva.eai.bwce.generic.cfw.model.Document)) {
			throw new Exception("Content or Document missing or object not of correct class.");
		}
		ExtractExpressions extractExpressions = (ExtractExpressions) getExpression();

		XmlDogFragmentExtractor extractor = new XmlDogFragmentExtractor();
		extractor.setSilent(isSilent());
		extractor.setNamespaceAware(isNamespaceAware());
		extractor.setUseSTAX(isUseSTAX());
		extractor.setCreateDOM(isCreateDOM());

		Map<String, Object> values;
		InputStream is = null;
		String encoding = "UTF-8";

		if (getDocument() != null) {
			Document doc = (Document) getDocument();
			if (doc.getDocumentEncoding() != null && !doc.getDocumentEncoding().isEmpty()) {
				encoding = doc.getDocumentEncoding();
			}
			is = doc.retrieveContentStream();
		} else {
			is = new ByteArrayInputStream(content.getBytes());
		}
		Reader reader = new InputStreamReader(is, encoding);
		try {
			values = extractor.extract(reader, extractExpressions.getExpression());
		} finally {
			reader.close();
		}
		if (isResultAsNVP()) {
			setXMLResult(XMLMapConvertUtility.mapToXMLNameValuePairs(getRootTagName(), getOutputNamespace(), getDetailsTagName(), getDetailTagName(), getDetailTagNameAttr(), values));
		} else {
			setXMLResult(XMLMapConvertUtility.mapToXMLElement(getRootTagName(), getOutputNamespace(), getDetailsTagName(), values));
		}
	}

	public String getRootTagName() {
		return rootTagName;
	}

	public void setRootTagName(String val) {
		rootTagName = val;
	}

	public Object getExpression() {
		return expression;
	}

	public void setExpression(Object val) {
		expression = val;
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

	public String getDetailTagName() {
		return detailTagName;
	}
	public void setDetailTagName(String val) {
		detailTagName = val;
	}

	public String getDetailTagNameAttr() {
		return detailTagNameAttr;
	}
	public void setDetailTagNameAttr(String val) {
		detailTagNameAttr = val;
	}

	public String getDetailsTagName() {
		return detailsTagName;
	}
	public void setDetailsTagName(String val) {
		detailsTagName = val;
	}

	public Object getDocument() {
		return document;
	}
	public void setDocument(Object val) {
		document = val;
	}

	public String getContent() {
		return content;
	}
	public void setContent(String val) {
		content = val;
	}

}
