package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;

import de.odysseus.staxon.json.JsonXMLConfig;
import de.odysseus.staxon.json.JsonXMLConfigBuilder;
import de.odysseus.staxon.json.JsonXMLInputFactory;

import java.io.StringReader;
import java.util.*;

public class StaxContentToMapConverter {

	public Map<String, Object> parseJson(String jsonContent, String rootName) throws Exception {
		JsonXMLConfigBuilder builder = new JsonXMLConfigBuilder();
		if (rootName != null && !rootName.isEmpty()) {
			builder.virtualRoot(rootName);
		}
		JsonXMLConfig config = builder.multiplePI(false).build();
		JsonXMLInputFactory factory = new JsonXMLInputFactory(config, new de.odysseus.staxon.json.stream.impl.JsonStreamFactoryImpl());
		return parseXml(factory.createXMLStreamReader(new StringReader(jsonContent)));
	}

	public Map<String, Object> parseXml(String xmlContent) throws Exception {
		XMLInputFactory factory = XMLInputFactory.newInstance();
		XMLStreamReader reader = factory.createXMLStreamReader(new StringReader(xmlContent));
		return parseXml(reader);
	}

	@SuppressWarnings("unchecked")
	public Map<String, Object> parseXml(XMLStreamReader reader) throws Exception {
		Stack<Object> stack = new Stack<>();
		Stack<String> elementStack = new Stack<>();
		Stack<StringBuilder> textStack = new Stack<>();

		Map<String, Object> root = new LinkedHashMap<>();
		stack.push(root);

		while (reader.hasNext()) {
			int eventType = reader.next();

			switch (eventType) {
			case XMLStreamConstants.START_ELEMENT:
				String elementName = reader.getLocalName();
				Map<String, Object> newElement = new LinkedHashMap<>();
				Object currentParent = stack.peek();

				// Process attributes
				for (int i = 0; i < reader.getAttributeCount(); i++) {
					newElement.put(reader.getAttributeLocalName(i), reader.getAttributeValue(i));
				}

				if (currentParent instanceof Map) {
					Map<String, Object> parentMap = (Map<String, Object>) currentParent;
					if (parentMap.containsKey(elementName)) {
						Object existing = parentMap.get(elementName);
						if (existing instanceof List) {
							((List<Object>) existing).add(newElement);
						} else {
							List<Object> list = new ArrayList<>();
							list.add(existing);
							list.add(newElement);
							parentMap.put(elementName, list);
						}
					} else {
						parentMap.put(elementName, newElement);
					}
				} else if (currentParent instanceof List) {
					((List<Object>) currentParent).add(newElement);
				}

				stack.push(newElement);
				elementStack.push(elementName);
				textStack.push(new StringBuilder());
				break;

			case XMLStreamConstants.CHARACTERS:
				String text = reader.getText().trim();
				if (!text.isEmpty()) {
					textStack.peek().append(text);
				}
				break;

			case XMLStreamConstants.END_ELEMENT:
				String finishedElementName = elementStack.pop();
				Object finishedElement = stack.pop();
				String accumulatedText = textStack.pop().toString();

				// If text exists, process it
				if (!accumulatedText.isEmpty()) {
					if (finishedElement instanceof Map) {
						Map<String, Object> finishedMap = (Map<String, Object>) finishedElement;

						// If the map is empty, replace it with the text
						if (finishedMap.isEmpty()) {
							Object parent = stack.peek();
							if (parent instanceof Map) {
								((Map<String, Object>) parent).put(finishedElementName, accumulatedText);
							} else if (parent instanceof List) {
								((List<Object>) parent).add(accumulatedText);
							}
						} else {
							finishedMap.put("#text", accumulatedText);
						}
					}
				}

				// Flatten maps with only `#text`
				if (finishedElement instanceof Map) {
					Map<String, Object> finishedMap = (Map<String, Object>) finishedElement;
					if (finishedMap.size() == 1 && finishedMap.containsKey("#text")) {
						Object parent = stack.peek();
						if (parent instanceof Map) {
							((Map<String, Object>) parent).put(finishedElementName, finishedMap.get("#text"));
						} else if (parent instanceof List) {
							((List<Object>) parent).add(finishedMap.get("#text"));
						}
					}
				}
				break;

			default:
				break;
			}
		}

		return root;
	}

}
