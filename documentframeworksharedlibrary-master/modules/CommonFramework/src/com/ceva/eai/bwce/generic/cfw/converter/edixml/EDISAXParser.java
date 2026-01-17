package com.ceva.eai.bwce.generic.cfw.converter.edixml;

import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Pattern;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.*;

import com.ceva.eai.bwce.generic.cfw.converter.format.FormatDescription;
import com.ceva.eai.bwce.generic.cfw.converter.format.FormatException;
import com.ceva.eai.bwce.generic.cfw.converter.format.ValueFormatter;
import com.ceva.eai.bwce.generic.cfw.converter.utils.Messages;

public final class EDISAXParser implements XMLReader {

	/**
	 * Value formatter to format field from edi to xml
	 */
	protected ValueFormatter form = new ValueFormatter();
	/**
	 * Indicator to enable debug messages to stdout
	 */
	protected boolean debug = false;
	/**
	 * printstream to write debug messages to
	 */
	protected PrintStream debugStream = null;
	/**
	 * Tokenizer to get tokens of the EDI data
	 */
	protected EDITokenizer tokenizer = null;
	/**
	 * DOM tree to store the format description
	 */
	protected FormatDescription format = null;
	/**
	 * Message Properties to set for the message node
	 */
	protected Map<String, String> messageHashMap = null;
	/**
	 * Runtime-changing delimiters, key=path, value=delimiter, this is null if no
	 * delimiter references are used in the format description
	 */
	protected Map<String, String> hashMapDelimiters = null;
	/**
	 * hold list of escape references
	 */
	protected Map<String, String> hashMapEscapeReference = null;
	/**
	 * Path to escape character, if exist
	 */
	protected String escapeReference = null;
	/**
	 * holds SAX error handler
	 */
	protected ErrorHandler errorHandler;
	/**
	 * holds SAX content handler
	 */
	protected ContentHandler contentHandler;
	/**
	 * holds EDIXMLOutput helper
	 */
	protected EDIXMLOutput ediXMLOutput;

	/**
	 * Creates new EDIParser
	 *
	 * @param format                 FormatDescription in w3.org DOM tree format
	 * @param messageHashMap         HashMpa that contains the messages attributes
	 * @param hashMapDelimiters      Hashmap that contains runtime-changing
	 *                               delimiters
	 * @param hashMapEscapeReference HashMap with many informations about the escape
	 *                               delimiter: if this parameter is null, no escape
	 *                               is defined, if it contains the key $ESCAPE, a
	 *                               fix escape character is defined, else it
	 *                               contains a runtime path to an element
	 */
	public EDISAXParser(FormatDescription format, Map<String, String> messageHashMap,
			Map<String, String> hashMapDelimiters, Map<String, String> hashMapEscapeReference) {
		this.format = format;
		this.messageHashMap = messageHashMap;
		this.hashMapDelimiters = hashMapDelimiters;
		this.hashMapEscapeReference = hashMapEscapeReference;
		this.ediXMLOutput = new EDIXMLOutput();
		this.debugStream = System.err;
	}

	public EDISAXParser(FormatDescription format, Map<String, String> messageHashMap) throws Exception {
		this.ediXMLOutput = new EDIXMLOutput();
		this.debugStream = System.err;
		this.format = format;
		this.messageHashMap = messageHashMap;
		this.createEscapeReference();
		if (format.getDisableDefaultingDelimiters()) {
			this.hashMapDelimiters = format.getDelimiterReferenceMap();
			if (hashMapDelimiters.isEmpty()) {
				hashMapDelimiters = null;
			}
		}
	}

	public void setDebug(boolean value) {
		this.debug = value;
	}

	public boolean getDebug() {
		return this.debug;
	}

	public void setDebugStream(PrintStream stream) {
		if (stream == null) {
			return;
		}

		this.debugStream = stream;
	}

	public PrintStream getDebugStream() {
		return this.debugStream;
	}

	protected void createEscapeReference() throws Exception {
		// No escape character defined: return
		if (format.getEscape().length() == 0) {
			writeDebug("No escape was set");
			return;
		}
		this.hashMapEscapeReference = new HashMap<>(1);
		// escape character is NOT a reference
		if (!format.hasEscapeReference()) {
			this.hashMapEscapeReference.put("$ESCAPE", FormatDescription.decodeDelimiter(format.getEscape()));
		} else {
			// found a reference: insert the reference!
			String path = format.getEscapeReference();
			this.hashMapEscapeReference.put(path, FormatDescription
					.decodeDelimiter(format.getDefaultReferenceValue(path, format.getDocument().getDocumentElement())));
		}
		writeDebug("Escape reference map:" + this.hashMapEscapeReference);
	}

	/*
	 * XMLReader interface implementation methods
	 */
	@Override
	public boolean getFeature(String s) throws SAXNotRecognizedException, SAXNotSupportedException {
		return false;
	}

	@Override
	public void setFeature(String s, boolean flag) throws SAXNotRecognizedException, SAXNotSupportedException {
		// not implemented
	}

	@Override
	public Object getProperty(String s) throws SAXNotRecognizedException, SAXNotSupportedException {
		return null;
	}

	@Override
	public void setProperty(String s, Object obj) throws SAXNotRecognizedException, SAXNotSupportedException {
		// not supported
	}

	@Override
	public void setEntityResolver(EntityResolver entityresolver) {
		// not implemented
	}

	@Override
	public EntityResolver getEntityResolver() {
		return null;
	}

	@Override
	public void setDTDHandler(DTDHandler dtdhandler) {
		// not implemented
	}

	@Override
	public DTDHandler getDTDHandler() {
		return null;
	}

	@Override
	public void setContentHandler(ContentHandler contenthandler) {
		this.contentHandler = contenthandler;
		this.ediXMLOutput.setHandler(this.contentHandler);
	}

	@Override
	public ContentHandler getContentHandler() {
		return this.contentHandler;
	}

	@Override
	public void setErrorHandler(ErrorHandler errorhandler) {
		this.errorHandler = errorhandler;
	}

	@Override
	public ErrorHandler getErrorHandler() {
		return this.errorHandler;
	}

	/*
	 * custom methods
	 */
	protected void writeDebug(final String msg) {
		if (this.debug && (this.debugStream != null)) {
			this.debugStream.println(msg);
		}
	}

	protected void warning(final String warn) throws SAXException {
		String ewarn = "Warning at pos " + this.tokenizer.pos + ":" + warn;
		writeDebug(ewarn);

		if (this.errorHandler != null) {
			this.errorHandler.warning(new SAXParseException(ewarn, this.tokenizer));
		} else {
			// no-op
		}
	}

	protected void warning(final String warn, Node node) throws SAXException {
		this.warning(format.getNodePath(node) + ":" + warn);
	}

	protected void error(final String err) throws SAXException {
		String eerr = "Error at pos " + this.tokenizer.pos + ":" + err;
		writeDebug(eerr);

		if (this.errorHandler != null) {
			this.errorHandler.error(new SAXParseException(eerr, this.tokenizer));
		} else {
			// throw new SAXParseException(err, this.tokenizer);
		}
	}

	protected void error(final String err, Node node) throws SAXException {
		this.error(format.getNodePath(node) + ":" + err);
	}

	protected void fatalError(final String fatal) throws SAXException {
		String efatal = "Fatal error at pos " + this.tokenizer.pos + ":" + fatal;
		writeDebug(efatal);

		if (this.errorHandler != null) {
			// throw new SAXParseException(fatal, this.tokenizer);
			this.errorHandler.fatalError(new SAXParseException(efatal, this.tokenizer));
		} else {
			throw new SAXParseException(efatal, this.tokenizer);
		}
	}

	protected void fatalError(final String fatal, Node node) throws SAXException {
		if (ediXMLOutput != null && ediXMLOutput.inOptionalElement()) {
			ediXMLOutput.addError(format.getNodePath(node) + ":" + fatal);
		} else {
			this.fatalError(format.getNodePath(node) + ":" + fatal);
		}
	}

	protected String getDelimiter(Element element) throws SAXException {
		String delimiter;

		// see if element has a reference to a delimiter...
		if (format.hasDelimiterReference(element)) {
			// use runtime referenced delimiter...
			if (this.hashMapDelimiters == null) {
				this.hashMapDelimiters = new HashMap<>();
			}

			String delRef = format.getDelimiterReference(element);
			// see if delimiterreference was queried before...
			if (this.hashMapDelimiters.containsKey(delRef)) {
				// get it from the delimiter hashmap
				delimiter = (String) this.hashMapDelimiters.get(format.getDelimiterReference(element));
			} else {
				// otherwise put an entry in the hashmap
				try {
					delimiter = format.getDefaultReferenceValue(delRef, element);
					this.hashMapDelimiters.put(delRef, delimiter);
				} catch (Exception e) {
					throw new SAXParseException(e.getMessage(), this.tokenizer, e); // SAXException(e);
				}
			}
		} else {
			// no delimiter reference found for this element
			delimiter = format.getDelimiter(element);
		}

		return delimiter;
	}

	@Override
	public void parse(InputSource inputsource) throws IOException, SAXException {
		if (this.contentHandler == null) {
			throw new SAXException("No ContentHandler specified.");
		}

		if (inputsource == null) {
			throw new SAXException("No inputsource specified.");
		}
		// provide default namespace for the resulting xml document
		ediXMLOutput.setDefaultNS(format.getDefaultOutputNamespace());
		this.writeDebug("Default namespace set to: " + ediXMLOutput.getDefaultNS());
		/*
		 * start document
		 */
		ediXMLOutput.createDocument(format.getDocumentName());

		/*
		 * create edi tokenizer
		 */
		if (inputsource.getByteStream() != null) {
			this.tokenizer = new EDITokenizer(
					new com.ceva.eai.bwce.generic.cfw.converter.io.BufferedStreamCharacterIterator(inputsource.getByteStream()));
		} else if (inputsource.getCharacterStream() != null) {
			this.tokenizer = new EDITokenizer(
					new com.ceva.eai.bwce.generic.cfw.converter.io.BufferedReaderCharacterIterator(inputsource.getCharacterStream()));
		} else {
			throw new IOException("Inputsource does not contain a bytestream or characterstream.");
		}

		/*
		 * determine Identifier length statically or dynamically
		 */
		int maxIdLength = this.format.getDocumentMaxIdentifierLength();
		if (maxIdLength <= 0) {
			maxIdLength = this.format.getMaxIdentifierLength(0);
		}
		/*
		 * get maximum identifier length from formatdescription and update tokenizer
		 */
		this.tokenizer.setMaxIdentifierLength(maxIdLength);

		/*
		 * if escape references were specified, set them in tokenizer
		 */
		try {
			this.createEscapeReference();
			if (format.getDisableDefaultingDelimiters()) {
				this.hashMapDelimiters = format.getDelimiterReferenceMap();
				if (hashMapDelimiters.isEmpty()) {
					hashMapDelimiters = null;
				}
			}
		} catch (Exception e) {
			throw new SAXException(e);
		}
		if (hashMapEscapeReference != null) {
			// fix escape character defined
			if (hashMapEscapeReference.containsKey("$ESCAPE")) {
				this.tokenizer.setEscapeCharacter(((String) hashMapEscapeReference.get("$ESCAPE")).charAt(0));
			} else {
				// a reference path is defined
				Iterator<String> iterator = hashMapEscapeReference.keySet().iterator();
				if (iterator.hasNext()) {
					this.escapeReference = iterator.next();
					this.tokenizer.setEscapeCharacter((hashMapEscapeReference.get(this.escapeReference)).charAt(0));
				}
			}
		}

		/*
		 * ok begin the actual parsing
		 */
		Document rulesTree = this.format.getDocument();

		// get first element node of rules tree that is segment
		Element sgSegElement = this.getNextSegSg(rulesTree, true);

		// init ACTUAL repeat of rules tree
		format.initRepeatRecursive(rulesTree.getChildNodes());

		while (true) {
			if (this.tokenizer.endOfData() || !this.tokenizer.hasNewIdentifier()) {
				break;
			}

			// get next identifier of buffer
			String identifier = this.tokenizer.getIdentifier();
			this.writeDebug("Next identifier is " + identifier);
			this.writeDebug("Actual data node is " + format.getSimpleNodePath(sgSegElement));

			// find next matching structure..this will throw some exceptions
			// if end of rules or end of data is reached..
			sgSegElement = this.matchNextStructure(sgSegElement, identifier);

			if (sgSegElement == null) {
				break;
			}

			// NCL 24-02-2003 added hideElement condition
			if (!format.getHideElement(sgSegElement)) {
				// Add description as comment
				ediXMLOutput.outputComment(format.getDescription(sgSegElement));

				// Segment or SegmentGroup node found: create Data Subnode without text
				boolean optional = format.getMinRepeat(sgSegElement) == 0;
				ediXMLOutput.startElement(format.getName(sgSegElement), optional);
				this.writeDebug("Data Node " + format.getSimpleNodePath(sgSegElement) + " added, optional:" + optional);
			}

			// if it is a segment, look for subelements, else this isn't necessary
			if (sgSegElement.getTagName().equals(FormatDescription.SG)) {
				this.writeDebug("Descending into Segment Group " + format.getName(sgSegElement));

				// last parameter is irrelevant, it will descent because it is a SG
				sgSegElement = this.getNextElement(sgSegElement, true, false);
			} else {
				// ok, we are in a segment: try to match the sub elements
				// look for the delimiter of the segment, this may be a reference!
				// if it is a reference, get the actual runtime value
				String sgSegDelimiter = this.getDelimiter(sgSegElement);
				this.parseFields(sgSegElement.getChildNodes(), sgSegDelimiter, "");

				// NCL 24-02-2003 added hideElement condition
				if (!format.getHideElement(sgSegElement)) {
					ediXMLOutput.endElement(format.getName(sgSegElement)); // ???
				}
			}
		}

		if (!this.tokenizer.endOfData() && this.tokenizer.hasNewIdentifier()) {
			this.fatalError(MessageFormat.format(Messages.UNEXPECTED_ENDOFRULES,
					new Object[] { this.tokenizer.getPos() + "", this.tokenizer.getString(10) }));
		}

		/*
		 * close document
		 */
		if (sgSegElement != null) {
			// NCL 21-10-2002 search for next structure in order to
			// be sure everything was parsed
			matchNextStructure(sgSegElement, "");
		}

		// ediXMLOutput.endElement(format.getDocumentName());
		ediXMLOutput.endDocument();
	}

	@Override
	public void parse(String s) throws IOException, SAXException {
		InputSource input = new InputSource(new StringReader(s));
		this.parse(input);
	}

	protected boolean idMatches(String id, String value) {
		boolean matches = false;
		if (id != null && value != null) {
			if (id.startsWith("^")) {
				matches = Pattern.matches(id + ".*", value);
			} else {
				matches = value.startsWith(id);
			}
		}
		return matches;
	}

	/*
	 * extended methods
	 */
	/**
	 * Tries to match the segment to the given match string.
	 *
	 * @param match String that matches the segments identifier
	 * @parameter elment Element to start search from
	 * @return Element that is Segment or SegmentGroup and which id matches the
	 *         passed match string
	 * @throws SAXException if a mandatory structure is overrun or the match is not
	 *                      found
	 */
	protected Element matchNextStructure(Element element, String match) throws SAXException {
		// store the search start element for error messages
		// Element startElement = element;
		// check if id matches or max repeat is overrun
		boolean matches = idMatches(format.getId(element), match);
		while (!matches || ((format.getRepeat(element) + 1) > format.getMaxRepeat(element))) {
			if (debug) {
				if (!matches) {
					this.writeDebug("Actual rules node " + format.getSimpleNodePath(element) + " does not match.");
				}

				if ((format.getRepeat(element) + 1) > format.getMaxRepeat(element)) {
					this.writeDebug("Actual rules node " + format.getSimpleNodePath(element) + ": maxRepeat reached.");
				}
			}

			// check if minRepeat is reached!
			if (!matches && (format.getRepeat(element) < format.getMinRepeat(element))) {
				this.fatalError(MessageFormat.format(Messages.MANDATORY_STRUCTURE_WITHID_BELOW_MINREPEAT, new Object[] {
						format.getName(element), format.getId(element), format.getMinRepeat(element) + "", match }),
						element);
			}

			// get next segment or segment group
			element = this.getNextSegSg(element, false);
			// documents root reached without match....
			if (element == null) {
				return null;
			}

			if (debug) {
				this.writeDebug("New rules node is " + format.getSimpleNodePath(element));
				this.writeDebug("Checking node " + format.getName(element) + " Actual Repeat: "
						+ format.getRepeat(element) + " MAX Repeat: " + format.getMaxRepeat(element));
			}

			// Check if it is possible to jump over this element if it does not match...
			// NCL do not see what this does....so changed match to !match to make sense
			matches = idMatches(format.getId(element), match);
			if (!matches && (format.getRepeat(element) + 1 < format.getMinRepeat(element))) {
				this.fatalError(MessageFormat.format(Messages.MANDATORY_STRUCTURE_WITHID_MISSING,
						new Object[] { format.getName(element), format.getId(element), match }), element);
			}
		}

		this.writeDebug("Match !!! " + format.getSimpleNodePath(element));

		format.incRepeat(element, 1);
		format.initRepeatRecursive(element.getChildNodes());

		return element;
	}

	/**
	 * Parses the dataelements of the found segment
	 *
	 * @param nodeList              List of nodes that are fields or fieldgroups
	 * @param parentDelimiter       delimiter of the parent structure
	 * @param parentParentDelimiter delimiter of the parents parent structure
	 */
	protected void parseFields(NodeList nodeList, String parentDelimiter, String parentParentDelimiter)
			throws SAXException {
		for (int i = 0; i < nodeList.getLength(); i++) {
			// if current item is not an element, continue with next
			if (nodeList.item(i).getNodeType() != Node.ELEMENT_NODE) {
				continue;
			}
			Element element = (Element) nodeList.item(i);
			// Check if the element has a delimiter reference. If so, take the
			// actual referenced value else take the normal delimiter value
			String delimiter = this.getDelimiter(element);
			// Data element group: recursive parsing
			if (element.getTagName().equals(FormatDescription.DEG)) {
				this.writeDebug("Recursive call to " + format.getName(element));

				// repeat this structure maxrepeat times until parent parents delimiter
				// stops this
				for (int ii = 0; ii < format.getMaxRepeat(element); ii++) {
					// NCL 24-02-2003 added hideElement condition
					if (!format.getHideElement(element)) {
						// Add description as comment
						ediXMLOutput.outputComment(format.getDescription(element));
						// Add subgroup to actual data node
						boolean optional = format.getMinRepeat(element) == 0;
						ediXMLOutput.startElement(format.getName(element), optional);
					}

					// increment actual repeat and init all child repeats
					format.incRepeat(element, 1);
					format.initRepeatRecursive(element.getChildNodes());
					this.parseFields(element.getChildNodes(), delimiter, parentDelimiter);

					// NCL 24-02-2003 added hideElement condition
					if (!format.getHideElement(element)) {
						ediXMLOutput.endElement(format.getName(element));
					}

					// check if parents delimiter was found, if yes then break loop
					if (this.tokenizer.getLastDelimiter().equals(parentDelimiter)
							&& !parentDelimiter.equals(delimiter)) {
						break;
					}
				}

				if (format.getRepeat(element) < format.getMinRepeat(element)) {
					this.fatalError(MessageFormat.format(Messages.MINREPEAT_NOT_REACHED,
							new Object[] { format.getMinRepeat(element) + "" }), element);
				}
			} else {
				/*
				 * is a field: parse it!
				 */
				this.parseField(element, parentDelimiter, parentParentDelimiter);
			}

			// End of structure reached if parent structures delimiter or
			// parent delimiter found
			if (this.tokenizer.getLastDelimiter().length() <= 0) {
				continue;
			}

			if (this.tokenizer.getLastDelimiter().equals(parentDelimiter) && !parentDelimiter.equals(delimiter)) {
				this.writeDebug("Parent delimiter [" + parentDelimiter + "] found --> escaping to parent structure");
				Element mandatoryNode = format.getNextMandatoryElement(element);
				// No mandatory node found --> escape to parent structure
				if (mandatoryNode == null) {
					break;
				}
				// Its not allowed to run over this structure!
				mandatoryNode.setAttribute(FormatDescription.REPEAT, "1");
				this.fatalError(MessageFormat.format(Messages.MANDATORY_STRUCTURE_WITHOUTID_MISSING,
						new Object[] { mandatoryNode.getTagName(), format.getNodePath(mandatoryNode) }));
			}

			// Check for parentParentDelimiter
			if (!this.tokenizer.getLastDelimiter().equals(parentParentDelimiter)
					|| parentParentDelimiter.equals(delimiter)) {
				continue;
			}

			// Parents parent delimiter found
			this.writeDebug("Parents Parent delimiter [" + parentParentDelimiter
					+ "] found --> escaping to parent parent structure");
			Element mandatoryNode = format.getNextMandatoryElement(element);

			// No mandatory node found --> escape to parent structure
			if (mandatoryNode == null) {
				break;
			}

			// Its not allowed to run over this structure!
			mandatoryNode.setAttribute(FormatDescription.REPEAT, "1");
			this.fatalError(MessageFormat.format(Messages.MANDATORY_STRUCTURE_WITHOUTID_MISSING,
					new Object[] { mandatoryNode.getTagName(), format.getNodePath(mandatoryNode) }));
		}
	}

	/**
	 * Parses an element that is a FIELD
	 *
	 * @param element               Element node to parse
	 * @param parentDelimiter       Delimiter of the parent structure
	 * @param parentParentDelimiter parents parent delimiter, this is a string with
	 *                              the length 0 if no parents parent exists
	 */
	protected void parseField(Element element, String parentDelimiter, String parentParentDelimiter)
			throws SAXException {
		/**
		 * Stores the fields value
		 */
		String value;
		this.writeDebug("parsing field " + format.getSimpleNodePath(element));

		int maxLength = format.getMaxLength(element);
		int minLength = format.getMinLength(element);
		int minRepeat = format.getMinRepeat(element);
		boolean limitToMax = format.limitToMax(element);

		// use runtime referenced delimiter
		String delimiter = this.getDelimiter(element);

		for (int i = 0; i < format.getMaxRepeat(element); i++) {
			// increment repeat of element
			format.incRepeat(element, 1);

			// ask tokenizer for value
			if (delimiter.length() > 0) {
				// if a delimiter was specified
				if (limitToMax) {
					value = this.tokenizer.getLooseValue(maxLength, delimiter, parentDelimiter, parentParentDelimiter);
					this.writeDebug("Getting loose value:" + value);
				} else {
					value = this.tokenizer.getValue(delimiter, parentDelimiter, parentParentDelimiter);
				}
				// if (!format.getEnableMissValue() || !this.form.isMissValue(value,
				// format.getEdiOptions(element), format.getXmlOptions(element))) {
				/*
				 * perform a length check on the data element length checking only makes sense
				 * when working with delimiters
				 */
				if ((value.length() < minLength) && (minRepeat > 0)) {
					/*
					 * throw exception if value is mandatory and value is too short
					 */
					this.fatalError(MessageFormat.format(Messages.DE_TOSHORT,
							new Object[] { minLength + "", value.length() + "" }), element);
				}
				if (value.length() > maxLength) {
					/*
					 * throw exception if value exceeds maximum length
					 */
					this.fatalError(MessageFormat.format(Messages.DE_TOLONG,
							new Object[] { maxLength + "", value.length() + "" }), element);
				}
				// }
			} else {
				if (limitToMax) {
					value = this.tokenizer.getLooseValue(maxLength, delimiter, parentDelimiter, parentParentDelimiter);
					this.writeDebug("Getting loose value:" + value);
				} else {
					// if no delimiter was specified
					value = this.tokenizer.getValue(minLength, delimiter, parentDelimiter, parentParentDelimiter);
				}
			}
			this.writeDebug("value = \"" + value + "\"");
			// check if a reference to this element exists. If so, update the
			// runtime delimiter hashmap with the found value to use this value
			// in the future
			String simplePath = null;

			if (this.hashMapDelimiters != null) {
				simplePath = format.getSimpleNodePath(element);
				// this.writeDebug("check if " + simplePath +" is delimiter");

				if (this.hashMapDelimiters.containsKey(simplePath)) {
					// update value in hashmap
					this.hashMapDelimiters.put(simplePath, value);
					this.writeDebug("Element " + simplePath + " is delimiter reference, value: " + value
							+ " added to delimiter map.");
				}
			}
			// do the same for the escape delimiters
			if (this.escapeReference != null) {
				if (simplePath == null) {
					simplePath = format.getSimpleNodePath(element);
				}
				// new runtime value for escape found: update this in the tokenizer
				if (simplePath.equals(this.escapeReference)) {
					this.tokenizer.setEscapeCharacter(value.charAt(0));
				}
			}

			// create data tree nodes
			boolean hideElement = format.getHideElement(element);

			// if (this.form.isMissValue(value, format.getEdiType(element))) {
			if (this.form.isMissValue(value, format.getEdiOptions(element), format.getXmlOptions(element))) {
				// if MISSVALUE was enabled, skip if value is indeed a missvalue
				// isMissValue migrated from ValueUtil to ValueFormatter
				// NCL 21-10-2002 is this always ok ??
				format.incRepeat(element, -1);
				if (format.getEnableMissValue()) {
					hideElement = true;
				}
			}
			// otherwise fire events
			if (!hideElement) {
				// if element is hidden skip
				// Add description as comment
				ediXMLOutput.outputComment(format.getDescription(element));
				// Add field element
				ediXMLOutput.startElement(format.getName(element), (minRepeat == 0));
				// Add field value below the new field
				try {
					value = form.convert(minLength, value, format.getEdiType(element), format.getEdiOptions(element),
							minLength, format.getXmlType(element), format.getXmlOptions(element));
				} catch (FormatException fe) {
					this.fatalError(fe.getLocalizedMessage(), element);
				}
				ediXMLOutput.outputValue(value);
				ediXMLOutput.endElement(format.getName(element));
			}
			// this loop can only be left if a parents parent delimiter is found
			// or loop reached last element
			if ((tokenizer.getLastDelimiter().equals(parentParentDelimiter) && !parentParentDelimiter.equals(delimiter))
					|| (tokenizer.getLastDelimiter().equals(parentDelimiter) && !parentDelimiter.equals(delimiter))
					|| (i >= format.getMaxRepeat(element) - 1)) {
				break;
			}
		}
		/*
		 * check if minRepeat was ok
		 */
		if (format.getRepeat(element) < format.getMinRepeat(element)) {
			this.fatalError(MessageFormat.format(Messages.MINREPEAT_NOT_REACHED,
					new Object[] { format.getMinRepeat(element) + "" }), element);
		}
	}

	/**
	 * Returns the first SEGMENT or SEGMENTGROUP node below the given node
	 *
	 * @param node    Node to start with
	 * @param descent allow to descent the tree
	 */
	protected Element getNextSegSg(Node node, boolean descent) throws SAXException {
		node = this.getNextElement(node, descent, false);
		try {
			while (!((Element) node).getTagName().equals(FormatDescription.SEG)
					&& !((Element) node).getTagName().equals(FormatDescription.SG)) {
				node = this.getNextElement(node, descent, true);
			}
		} catch (NullPointerException e) {
			// No parent exists: this is the document root
			return null;
		}
		return (Element) node;
	}

	/**
	 * Returns the next possible ELEMENT of the tree. The following structure is
	 * used by the DOM model: <element1>1</element1> <element2>2</element2>
	 *
	 * has the following structure:
	 *
	 * (Element) element1 | ----(Node type text) value = 1 (Element) element2 |
	 * ----(Node type text) value = 2
	 *
	 * If the descent flag is set to false, the actual data set will move to its
	 * parent if the rules node moves to its parent. Remember that this will not
	 * return the next sibling of the parent but always the parent of a node if an
	 * ascent is necessary and the flag parentSibling is set to false.
	 *
	 * @param node          node to start with
	 * @param parentSibling Indicates if the parent of a node or the next sibling of
	 *                      a parents node is returned if an ascent is necessary.
	 */
	protected Element getNextElement(Node node, boolean descent, boolean parentSibling) throws SAXException {
		if (descent && node.hasChildNodes()) {
			NodeList nodeList = node.getChildNodes();

			for (int i = 0; i < nodeList.getLength(); i++) {
				if (nodeList.item(i).getNodeType() == Node.ELEMENT_NODE) {
					return (Element) nodeList.item(i);
				}
			}
		}
		while (!(node.getParentNode().getLastChild()).equals(node)) {
			node = node.getNextSibling();

			if (node.getNodeType() == Node.ELEMENT_NODE) {
				return (Element) node;
			}
		}
		try {
			// no sibling: return its parent as element
			if (!parentSibling) {
				// move up to the right parent node, identify this by name
				if (node.getParentNode() != null) {
					// NCL 24-02-2003 added hideElement condition
					if (!format.getHideElement((Element) node.getParentNode())) {
						ediXMLOutput.endElement(format.getName((Element) node.getParentNode()));
					}
				}
				this.writeDebug("Moved to rules node " + format.getName((Element) node.getParentNode()));
				return (Element) node.getParentNode();
			}
			// ascent to parent
			while (node.getParentNode().getLastChild().equals(node)) {
				node = node.getParentNode();

				// NCL 21-10-2002 added nodetype check
				if ((node.getParentNode() != null) && (node.getNodeType() == Node.ELEMENT_NODE)) {
					// NCL 24-02-2003 added hideElement condition
					if (!format.getHideElement((Element) node)) {
						ediXMLOutput.endElement(format.getName((Element) node));
					}
				}
				// NCL 21-10-2002 added nodetype check
				if (node.getNodeType() == Node.ELEMENT_NODE) {
					this.writeDebug("Moved data node up to " + format.getName((Element) node)
							+ " because of parentSibling call");
				}
			}
		} catch (NullPointerException e) {
			return null;
		}

		node = node.getNextSibling();

		if (node.getNodeType() == Node.ELEMENT_NODE) {
			return (Element) node;
		} else {
			return this.getNextElement(node, descent, parentSibling);
		}
	}
	/*
	 * static public void main(String[] args) throws Exception {
	 * System.out.println(EDISAXParser.idMatches("^.................MID",
	 * "0727009010001 MIS0")); }
	 */
}