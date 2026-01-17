package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import de.odysseus.staxon.json.JsonXMLConfig;
import de.odysseus.staxon.json.JsonXMLConfigBuilder;
import de.odysseus.staxon.json.JsonXMLInputFactory;
import java.io.InputStream;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.XMLEvent;

public class SimpleContentDetector {

	static boolean isXML(InputStream inStream) {
		XMLInputFactory factory = XMLInputFactory.newInstance();
		return canParse(inStream, factory);
	}

	static boolean isJSON(InputStream inStream) {
		JsonXMLConfigBuilder builder = new JsonXMLConfigBuilder();
		// builder.virtualRoot("Root");
		JsonXMLConfig config = builder
				// .multiplePI(false)
				.build();
		JsonXMLInputFactory factory = new JsonXMLInputFactory(config);
		return canParse(inStream, factory);
	}

	static boolean canParse(InputStream inStream, XMLInputFactory factory) {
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
			result = false;
		}
		return result;
	}

}
