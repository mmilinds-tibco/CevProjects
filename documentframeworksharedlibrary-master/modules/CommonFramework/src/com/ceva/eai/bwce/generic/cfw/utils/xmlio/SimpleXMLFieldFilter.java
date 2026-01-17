package com.ceva.eai.bwce.generic.cfw.utils.xmlio;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.io.StringReader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import com.ceva.eai.bwce.generic.cfw.utils.xmlio.in.SimpleImportHandler;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.in.SimpleImporter;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.in.SimplePath;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.out.XMLOutputStreamWriter;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.out.XMLStringWriter;
import com.ceva.eai.bwce.generic.cfw.utils.xmlio.out.XMLWriter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.InputSource;
import org.xml.sax.helpers.AttributesImpl;

public class SimpleXMLFieldFilter {
	private final Logger logger = LoggerFactory.getLogger(getClass().getName());

	private String anEncoding = "UTF-8";
	private boolean writeXMLDecl = true;
	private boolean prettyPrint = true;
	private boolean trimContent = true;
	private boolean useQNames = true;
	private boolean silent = false;
	private String[] excludeList = new String[0];
	private String[] includeList = new String[0];
	private String[] msgAttrQueryList = new String[0];
	private final MsgAttributes msgAttributes = new MsgAttributes();

	public MsgAttributes getMsgAttributes() {
		return msgAttributes;
	}

	public void setMsgAttrQueryList(String[] msgAttrQueryList) {
		this.msgAttrQueryList = msgAttrQueryList;
	}

	public String[] getMsgAttrQueryList() {
		return msgAttrQueryList;
	}

	public void setExcludeList(String[] excludeList) {
		this.excludeList = excludeList;
	}

	public String[] getExcludeList() {
		return excludeList;
	}

	public void setIncludeList(String[] includeList) {
		this.includeList = includeList;
	}

	public String[] getIncludeList() {
		return includeList;
	}

	public void setTrimContent(boolean trimContent) {
		this.trimContent = trimContent;
	}

	public boolean isTrimContent() {
		return trimContent;
	}

	public void setOutputEncoding(String xmlString) {
		anEncoding = xmlString;
	}

	public String getOutputEncoding() {
		return anEncoding;
	}

	public void setWriteXMLDeclaration(boolean toggle) {
		writeXMLDecl = toggle;
	}

	public void setPrettyPrint(boolean toggle) {
		prettyPrint = toggle;
	}

	public void setNamespaceAware(boolean aware) {
		useQNames = aware;
	}

	public boolean getNamespaceAware() {
		return useQNames;
	}

	public void setSilent(boolean silent) {
		this.silent = silent;
	}

	public boolean getSilent() {
		return silent;
	}

	private XMLWriter openWriter(Writer writer) throws Exception {
		XMLWriter out = new XMLWriter(writer);
		if (writeXMLDecl) {
			out.setXMLDeclarationWritten(false);
			out.writeXMLDeclaration();
		}
		out.setPrettyPrintMode(prettyPrint);
		return out;
	}

	private XMLWriter openWriter(OutputStream outStream) throws Exception {
		XMLWriter out = new XMLOutputStreamWriter(outStream, anEncoding);
		if (writeXMLDecl) {
			out.setXMLDeclarationWritten(false);
			out.writeXMLDeclaration();
		}
		out.setPrettyPrintMode(prettyPrint);
		return out;
	}

	private XMLWriter openWriter(File file) throws Exception {
		return openWriter(new FileOutputStream(file));
	}

	private XMLStringWriter openWriter() throws Exception {
		return XMLStringWriter.create();
	}

	private void closeWriter(XMLWriter out) throws Exception {
		if (out != null) {
			try {
				out.flush();
			} finally {
				out.close();
			}
		}
	}

	static final public class MsgAttributes {

		private final Map<String, List<String>> map = new HashMap<>();

		public List<String> get(String key) {
			return this.map.get(key);
		}

		public void put(String key, String value) {
			List<String> list = get(key);
			if (list == null) {
				list = new ArrayList<>();
				this.map.put(key, list);
			}
			if (!list.contains(value)) {
				list.add(value);
			}
		}

		public Map<String, List<String>> getAttributeMap() {
			return Collections.unmodifiableMap(map);
		}

		@Override
		public String toString() {
			StringBuilder builder = new StringBuilder();
			for (Map.Entry<String, List<String>> entry : map.entrySet()) {
				String key = entry.getKey();
				List<String> list = entry.getValue();
				for (String value : list) {
					builder.append(key).append('=').append(value).append((char) 10);
				}
			}
			return builder.toString();
		}
	}

	final private class FieldFilterHandler implements SimpleImportHandler {

		private boolean ignoreContent = false;
		private final XMLWriter aWriter;
		private final Stack<Node> nodeStack = new Stack<>();
		private Node lastNodeStarted;
		private final SimpleXMLFieldFilter aFilter;

		public FieldFilterHandler(SimpleXMLFieldFilter filter, XMLWriter writer) {
			aWriter = writer;
			aFilter = filter;
		}

		@Override
		public void startDocument() {
		}

		@Override
		public void endDocument() {
		}

		private class Node {

			private final SimplePath path;
			private final String name;
			private final AttributesImpl attributes;
			private final StringBuilder cData = new StringBuilder();
			private boolean started = false;

			public Node(SimplePath path, String name, AttributesImpl attributes) {
				this.path = path;
				this.name = name;
				this.attributes = attributes;
			}

			public boolean hasCData() {
				return (cData.length() > 0);
			}

			public boolean hasAttributes() {
				return (attributes != null && attributes.getLength() > 0);
			}

			public void addCData(String cdata) {
				this.cData.append(cdata);
			}

			public String getCData() {
				return this.cData.toString();
			}

			public void writeSimple(XMLWriter writer) throws IOException {
				writer.writeStartTag(XMLWriter.createStartTag(name, attributes), false);
				writer.writeCData(cData.toString());
				writer.writeEndTag(XMLWriter.createEndTag(name));
			}

			public void startComplex(XMLWriter writer) throws IOException {
				writer.writeStartTag(XMLWriter.createStartTag(name, attributes), false);
				started = true;
			}

			public void endComplex(XMLWriter writer) throws IOException {
				writer.writeEndTag(XMLWriter.createEndTag(name));
				started = false;
			}
		}

		@Override
		public void cData(SimplePath path, String cdata) {
			if (!ignoreContent) {
				try {
					if (lastNodeStarted != null) {
						lastNodeStarted.addCData(cdata);
					}
					// aWriter.writeCData(cdata);
				} catch (Exception ex) {
					throw new RuntimeException(ex);
				}
			}
		}

		private AttributesImpl localAttributes(final AttributesImpl attributes) {
			AttributesImpl attr = new AttributesImpl();
			for (int i = 0; i < attributes.getLength(); i++) {
				attr.addAttribute(attributes.getURI(i), attributes.getLocalName(i), attributes.getLocalName(i), attributes.getType(i), attributes.getValue(i));
			}
			return attr;
		}

		@Override
		public void startElement(SimplePath path, String name, AttributesImpl attributes, String leadingCDdata) {
			logger.debug("StartElement " + path);
			try {
				AttributesImpl _attributes = attributes;
				if (!useQNames) {
					_attributes = localAttributes(attributes);
				}
				lastNodeStarted = new Node(path, name, _attributes);

				nodeStack.push(lastNodeStarted);
				ignoreContent = !(!path.matchsAny(aFilter.excludeList) || (aFilter.includeList.length > 0 && path.matchsAny(aFilter.includeList)));
				if (ignoreContent) {
					logger.debug("****** " + path + " is ignored!");
				}
			} catch (Exception ex) {
				throw new RuntimeException(ex);
			}

		}

		@Override
		public void endElement(SimplePath path, String name) {
			logger.debug("EndElement " + path);
			try {
				Node node = nodeStack.pop();
				if (node == null || !node.path.equals(path)) {
					throw new RuntimeException("Xml not well formatted.");
				}

				boolean isSimple = node.equals(lastNodeStarted);
				if (isSimple && (!path.matchsAny(aFilter.excludeList) || (aFilter.includeList.length > 0 && path.matchsAny(aFilter.includeList)))) {
					if (node.hasCData() || node.hasAttributes()) {
						for (Node par : nodeStack) {
							if (!par.started) {
								par.startComplex(aWriter);
							}
						}
						node.writeSimple(aWriter);
						if (aFilter.msgAttrQueryList.length > 0 && path.matchsAny(aFilter.msgAttrQueryList)) {
							aFilter.msgAttributes.put(node.name, node.getCData());
						}
					}
				} else if (node.started) {
					node.endComplex(aWriter);
				}
				ignoreContent = true;
			} catch (IOException | RuntimeException ex) {
				throw new RuntimeException(ex);
			}

		}
	}

	private void parse(Reader reader, XMLWriter writer) throws Exception {
		SimpleImporter importer = new SimpleImporter();
		SimpleXMLFieldFilter.FieldFilterHandler filterHandler = new SimpleXMLFieldFilter.FieldFilterHandler(this, writer);
		importer.addSimpleImportHandler(filterHandler);
		importer.setIncludeLeadingCDataIntoStartElementCallback(false);
		importer.setTrimContent(isTrimContent());
		importer.setZeroLengthIsNull(true);
		importer.setUseQName(useQNames);
		importer.setMakeCopy(false);
		importer.setFullDebugMode(false);
		importer.setValidating(false);
		importer.setLoadExternal(false);
		importer.setFailOnErr(!silent);
		importer.setFailOnFatal(!silent);
		importer.setFailOnWarn(false);
		for (String exclude : excludeList) {
			logger.debug("Exclude path:" + exclude);
		}
		for (String include : includeList) {
			logger.debug("Include path:" + include);
		}
		for (String attr : msgAttrQueryList) {
			logger.debug("Attr query path:" + attr);
		}
		importer.parse(new InputSource(reader));

	}

	public File parse(File source, File destination, String encoding) throws Exception {

		try (Reader reader = new BufferedReader(new InputStreamReader(new FileInputStream(source), encoding))) {
			XMLWriter out = openWriter(destination);
			try {
				parse(reader, out);
			} finally {
				closeWriter(out);
			}
		}
		return destination;
	}

	public void parse(InputStream source, OutputStream destination, String encoding) throws Exception {

		try (Reader reader = new BufferedReader(new InputStreamReader(source, encoding))) {
			XMLWriter out = openWriter(destination);
			try {
				parse(reader, out);
			} finally {
				closeWriter(out);
			}
		}
	}

	public void parse(Reader source, Writer destination) throws Exception {
		try (Reader reader = new BufferedReader(source)) {
			XMLWriter out = openWriter(destination);
			try {
				parse(reader, out);
			} finally {
				closeWriter(out);
			}
		}
	}

	public String parse(String source) throws Exception {
		String destination;
		try (Reader reader = new StringReader(source)) {
			XMLStringWriter out = openWriter();
			try {
				parse(reader, out);
			} finally {
				closeWriter(out);
			}
			destination = out.toString();
		}
		return destination;
	}

}
