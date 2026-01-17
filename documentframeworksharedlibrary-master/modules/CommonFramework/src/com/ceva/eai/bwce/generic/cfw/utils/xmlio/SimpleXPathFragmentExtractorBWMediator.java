package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.io.InputStreamReader;
import java.io.Reader;
import java.util.*;

import org.apache.commons.io.input.BoundedInputStream;

import com.ceva.eai.bwce.generic.cfw.model.Document;

public class SimpleXPathFragmentExtractorBWMediator {

	protected Object document = null;
	protected int nrOfChars = 0;
	protected boolean namespaceAware = false;
	protected String rootTagName = "";
	protected String outputNamespace = "";
	protected Object expression = null;
	protected String XMLResult = "";
	protected boolean silent = false;
	public SimpleXPathFragmentExtractorBWMediator() {
	}

	public void extract() throws Exception {
		if (!(getDocument() instanceof com.ceva.eai.bwce.generic.cfw.model.Document)) {
			throw new Exception("Document missing or object not of correct class.");
		}
		if (!(getExpression() instanceof com.ceva.eai.bwce.generic.cfw.utils.xmlio.ExtractExpressions)) {
			throw new Exception("ExtractExpressions missing or object not of correct class.");
		}
		Document doc = (Document) getDocument();
		ExtractExpressions extractExpressions = (ExtractExpressions) getExpression();
		SimpleXPathFragmentExtractor extractor = new SimpleXPathFragmentExtractor();
		extractor.setSilent(silent);
		extractor.setNamespaceAware(namespaceAware);
		Map<String, Object> values;
		Reader reader;
		if (getNrOfChars() <= 0) {
            reader = new InputStreamReader(doc.retrieveContentStream(), doc.getDocumentEncoding());
        } else {
            // reader = new BoundedReader(new InputStreamReader(doc.retrieveContentStream(), doc.getDocumentEncoding()), getNrOfChars());
            reader = new InputStreamReader(new BoundedInputStream(doc.retrieveContentStream(), getNrOfChars()), doc.getDocumentEncoding());
        }
        try {
            values = extractor.extract(reader, extractExpressions.getExpression());
        } finally {
            reader.close();
        }
		setXMLResult(XMLMapConvertUtility.mapToXMLElement(rootTagName, getOutputNamespace(), values));
	}

	public Object getDocument() {
		return document;
	}

	public void setDocument(Object val) {
		document = val;
	}

	public int getNrOfChars() {
		return nrOfChars;
	}

	public void setNrOfChars(int val) {
		nrOfChars = val;
	}

	public boolean isNamespaceAware() {
		return namespaceAware;
	}

	public void setNamespaceAware(boolean val) {
		namespaceAware = val;
	}

	public String getRootTagName() {
		return rootTagName;
	}

	public void setRootTagName(String val) {
		rootTagName = val;
	}

	public String getOutputNamespace() {
		return outputNamespace;
	}

	public void setOutputNamespace(String val) {
		outputNamespace = val;
	}

	public Object getExpression() {
		return expression;
	}

	public void setExpression(Object val) {
		expression = val;
	}

	public String getXMLResult() {
			return XMLResult;
		}
	public void setXMLResult(String val) {
			XMLResult = val;
		}

	public boolean isSilent() {
			return silent;
		}
	public void setSilent(boolean val) {
			silent = val;
		}

}
