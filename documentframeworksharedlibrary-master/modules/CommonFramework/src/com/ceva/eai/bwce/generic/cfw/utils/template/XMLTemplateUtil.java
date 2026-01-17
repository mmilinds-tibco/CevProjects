package com.ceva.eai.bwce.generic.cfw.utils.template;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.xml.stream.XMLEventFactory;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLEventWriter;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

public class XMLTemplateUtil {

	public static XMLTemplateUtil getInstance() {
		return new XMLTemplateUtil();
	}

	private XMLTemplateUtil() {

	}

	public void replaceTemplateSubstVars(InputStream is, OutputStream os) throws FileNotFoundException, IOException {
		XMLInputFactory inFactory = XMLInputFactory.newInstance();
		XMLOutputFactory factory = XMLOutputFactory.newInstance();
		try {
			XMLEventReader eventReader = inFactory.createXMLEventReader(is);
			try {
				XMLEventWriter writer = factory.createXMLEventWriter(os);
				try {
					XMLEventFactory eventFactory = XMLEventFactory.newInstance();
					StringBuilder characterBuffer = new StringBuilder();
					boolean elementStarted = false;
					while (eventReader.hasNext()) {
						XMLEvent event = eventReader.nextEvent();
						switch (event.getEventType()) {
						case XMLEvent.START_ELEMENT:
							elementStarted = true;
							StartElement se = event.asStartElement();
							List<Attribute> newAttributes = new ArrayList<>();
							for (Iterator<Attribute> iterator = se.getAttributes(); iterator.hasNext();) {
								Attribute attr = iterator.next();
								String attrValue = attr.getValue();
								if (attrValue != null && attrValue.length() > 0) {
									attrValue = TemplateUtil.getInstance().changeMacros(attrValue);
								}
								Attribute att = eventFactory.createAttribute(attr.getName(), attrValue);
								newAttributes.add(att);
							}
							writer.add(eventFactory.createStartElement(se.getName(), newAttributes.iterator(),
									se.getNamespaces()));
							break;
						case XMLEvent.CHARACTERS:
							if (elementStarted) {
								characterBuffer.append(event.asCharacters().getData());
							} else {
								writer.add(event);
							}
							break;
						case XMLEvent.END_ELEMENT:
							if (elementStarted) {
								writer.add(eventFactory.createCharacters(characterBuffer.toString()));
								characterBuffer.setLength(0);
								elementStarted = false;
							}
							writer.add(event);
							break;
						default:
							writer.add(event);
							break;
						}
					}
				} finally {
					writer.close();
				}
			} finally {
				eventReader.close();
			}
		} catch (XMLStreamException xmlException) {
			throw new IOException("XML exception occurred:" + xmlException, xmlException);
		}
	}
}
