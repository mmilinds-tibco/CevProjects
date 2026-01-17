package com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff;

import org.w3c.dom.*;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeItem;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

public class DOMBuilder extends XMLBuilder {
	private static final DocumentBuilder domBuilder;
	static {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(true);
		try {
			domBuilder = factory.newDocumentBuilder();
		} catch (ParserConfigurationException ex) {
			throw new RuntimeException(ex);
		}
	}

	private Document document = domBuilder.newDocument();
	private Node curNode;

	@Override
	protected Object onStartDocument() {
		return curNode = document;
	}

	@Override
	protected Object onStartElement(Event event) {
		Element element = document.createElementNS(event.namespaceURI(), event.qualifiedName());
		if (curNode != null)
			curNode.appendChild(element);
		return curNode = element;
	}

	@Override
	protected Object onEvent(Event event) {
		switch (event.type()) {
		case NodeType.ATTRIBUTE:
			Attr attr = document.createAttributeNS(event.namespaceURI(), event.qualifiedName());
			attr.setNodeValue(event.value());
			if (curNode != null)
				((Element) curNode).setAttributeNodeNS(attr);
			return attr;
		case NodeType.COMMENT:
			Comment comment = document.createComment(event.value());
			if (curNode != null)
				curNode.appendChild(comment);
			return comment;
		case NodeItem.PI:
			ProcessingInstruction pi = document.createProcessingInstruction(event.localName(), event.value());
			if (curNode != null)
				curNode.appendChild(pi);
			return pi;
		case NodeItem.TEXT:
			Text text = document.createTextNode(event.value());
			if (curNode != null)
				curNode.appendChild(text);
			return text;
		case NodeItem.NAMESPACE:
			String qname = event.localName().length() == 0 ? "xmlns" : "xmlns:" + event.localName();
			attr = document.createAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, qname);
			attr.setNodeValue(event.value());
			if (curNode != null)
				((Element) curNode).setAttributeNodeNS(attr);
			return attr;
		}
		throw new RuntimeException("event.type: " + event.type());
	}

	@Override
	protected Object onEndElement() {
		return curNode = curNode.getParentNode();
	}

	@Override
	protected void onEndDocument() {
		document = null;
	}

	@Override
	protected void clearCurNode() {
		curNode = null;
	}

	@Override
	protected void removeFromParent(Object node) {
		if (node instanceof Attr) {
			Attr attr = (Attr) node;
			Element owner = attr.getOwnerElement();
			if (owner != null)
				owner.removeAttributeNode(attr);
		} else {
			Node child = (Node) node;
			Node parent = child.getParentNode();
			if (parent != null)
				parent.removeChild(child);
		}
	}

	@Override
	protected boolean hasParent() {
		return curNode.getParentNode() != null;
	}
}
