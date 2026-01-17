package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.XMLEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ceva.eai.bwce.generic.cfw.model.Document;
import com.ceva.eai.bwce.generic.cfw.model.DocumentManagedFactory;

import de.odysseus.staxon.json.JsonXMLConfig;
import de.odysseus.staxon.json.JsonXMLConfigBuilder;
import de.odysseus.staxon.json.JsonXMLInputFactory;

public class EvaluateCanParseBWMediator {
	private final Logger LOGGER = LoggerFactory.getLogger(getClass().getName());
	static final String NAME = "[" + EvaluateCanParseBWMediator.class.getSimpleName() + "]";
	
	protected Object DocManager = null;
	protected String JobID = "";
	protected boolean Parseable = false;
	protected boolean IsJSON = false;
	protected boolean IsXML = false;
	protected String ContentType = "";
	protected String Content = "";
	protected String DocumentID = "";

	public EvaluateCanParseBWMediator() {
	}

	public Object getDocManager() {
		return DocManager;
	}

	public void setDocManager(Object val) {
		DocManager = val;
	}

	public String getJobID() {
		return JobID;
	}

	public void setJobID(String val) {
		JobID = val;
	}

	public boolean isParseable() {
		return Parseable;
	}

	public void setParseable(boolean val) {
		Parseable = val;
	}

	public boolean isIsJSON() {
		return IsJSON;
	}

	public void setIsJSON(boolean val) {
		IsJSON = val;
	}

	public boolean isIsXML() {
		return IsXML;
	}

	public void setIsXML(boolean val) {
		IsXML = val;
	}

	public String getContentType() {
		return ContentType;
	}

	public void setContentType(String val) {
		ContentType = val;
	}

	private boolean isXML(InputStream is) {
		boolean result;
		try {
			XMLInputFactory factory = XMLInputFactory.newInstance();
			result = canParse(is, factory);
		} catch (Exception e) {
			result = false;
		}
		return result;
	}

	private boolean isJSON(InputStream is) {
		boolean result;
		try {
			
			JsonXMLConfigBuilder builder = new JsonXMLConfigBuilder();
			builder.virtualRoot("Root");
			JsonXMLConfig config = builder.multiplePI(false).build();
			JsonXMLInputFactory factory = new JsonXMLInputFactory(config, new de.odysseus.staxon.json.stream.impl.JsonStreamFactoryImpl());
			result = canParse(is, factory);
		} catch (Exception e) {
			LOGGER.debug("{} isJSON resulted in exception: {}", NAME, e.getMessage(),e );
			result = false;
		}
		return result;
	}

	private boolean canParse(InputStream inStream, XMLInputFactory factory) {
		boolean result = false;
		try {
			XMLEventReader reader = factory.createXMLEventReader(inStream);
			while (reader.hasNext()) {
				XMLEvent nextEvent = reader.nextEvent();
				if (nextEvent.isEndElement()) {
					result = true;
					break;
				}
			}
		} catch (RuntimeException | XMLStreamException ex) {
			LOGGER.debug("{} isXML resulted in exception: {}", NAME, ex.getMessage(),ex );
			result = false;
		}
		return result;
	}

	public void invoke() throws Exception {
		InputStream is = null;
		try {
			if (getDocumentID() != null && getDocumentID().length() > 0) {
				Document doc = castDocManager().fetchDocument(getJobID(), getDocumentID());
				is = doc.retrieveContentStream();
			} else {
				is = new ByteArrayInputStream(getContent().getBytes());
			}
			IsXML = isXML(is);
			if (!IsXML) {
				IsJSON = isJSON(is);
				if (!IsJSON) {
					ContentType = castDocManager().detectMimeType(getJobID(), getDocumentID());
				} else {
					ContentType = "application/json";
				}
			} else {
				ContentType = "application/xml";
			}
			setParseable(IsXML || IsJSON);
		} finally {
			if (is != null) {
				try {
					is.close();
				} catch (Exception e) {
					// ignore
				}
			}
		}
	}

	public DocumentManagedFactory castDocManager() {
		return (com.ceva.eai.bwce.generic.cfw.model.DocumentManagedFactory) DocManager;
	}

	public String getContent() {
		return Content;
	}

	public void setContent(String val) {
		Content = val;
	}

	public String getDocumentID() {
		return DocumentID;
	}

	public void setDocumentID(String val) {
		DocumentID = val;
	}

}
