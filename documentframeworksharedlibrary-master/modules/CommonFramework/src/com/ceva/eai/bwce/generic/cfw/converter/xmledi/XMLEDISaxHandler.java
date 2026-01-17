package com.ceva.eai.bwce.generic.cfw.converter.xmledi;

import java.io.IOException;
import java.io.PrintStream;
import java.io.Writer;
import java.text.MessageFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Stack;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.*;
import org.xml.sax.helpers.DefaultHandler;

import com.ceva.eai.bwce.generic.cfw.converter.format.FormatDescription;
import com.ceva.eai.bwce.generic.cfw.converter.format.FormatException;
import com.ceva.eai.bwce.generic.cfw.converter.format.ValueFormatter;
import com.ceva.eai.bwce.generic.cfw.converter.utils.Messages;

import java.util.Map;
import java.util.HashMap;
import java.util.List;

public class XMLEDISaxHandler extends DefaultHandler {

    private static int LAST_EVENT_NONE = 0;
    private static int LAST_EVENT_START = 1;
    private static int LAST_EVENT_END = 2;
    private int lastEvent = LAST_EVENT_NONE;
    protected FormatDescription format;
    protected Writer output;
    protected StringBuilder value = new StringBuilder(""); //NCL 16-12-2002 added, see characters method
    protected boolean valueWritten = false;
    protected boolean debug = false;
    protected PrintStream debugStream = null;
    protected int warningCounter = 0;
    protected Element actualNode = null;
    protected Locator docLocator = null;
    protected StringBuilder scheduledDelimiter = null;
    protected String escChar = null;
    protected Map<String, String> escReferences = null;
    protected List<String> escList = null;
    protected ErrorHandler customErrorHandler = null;
    protected Stack<StringBuilder> stack = new Stack<>();
    //NCL 27082004 added element overrunStack to garantee sequence
    protected Stack<String> elementStack = new Stack<>();
    protected boolean aborted = false;
    protected Map<String,String> hashMapDelimiters = null;
    /**
     * Value formatter to format field from edi to xml
     */
    protected ValueFormatter form = new ValueFormatter();
    protected StringBuffer locationStringBuffer = new StringBuffer(""); // NCL 16-12-2002, added to minimize creation of new buffers

    public XMLEDISaxHandler(FormatDescription format, Writer output) throws Exception {
        this.format = format;
        this.output = output;
        this.debugStream = System.err;
    }

    public void createEscapeReferences() throws Exception {
        this.escReferences = new HashMap<>();
        //escape character is NOT a reference
        if (!format.hasEscapeReference()) {
            this.escChar = FormatDescription.decodeDelimiter(format.getEscape());
            this.escReferences.put("$ESCAPE", this.escChar);
        } else {
            //found a reference: insert the reference!
            String path = format.getEscapeReference();
            this.escChar = FormatDescription.decodeDelimiter(format.getDefaultReferenceValue(path, format.getDocument().getDocumentElement()));
            this.escReferences.put(path, escChar);
        }
        if (format.getDEGSeparator().length() > 0) {
            if (!format.hasDEGReference()) {
                this.escReferences.put("$DEG", FormatDescription.decodeDelimiter(format.getDEGSeparator()));
            } else {
                //found a reference: insert the reference!
                String path = format.getDEGReference();
                this.escReferences.put(path, FormatDescription.decodeDelimiter(format.getDefaultReferenceValue(path, format.getDocument().getDocumentElement())));
            }
        }
        if (format.getSEGSeparator().length() > 0) {
            if (!format.hasSEGReference()) {
                this.escReferences.put("$SEG", FormatDescription.decodeDelimiter(format.getSEGSeparator()));
            } else {
                //found a reference: insert the reference!
                String path = format.getSEGReference();
                this.escReferences.put(path, FormatDescription.decodeDelimiter(format.getDefaultReferenceValue(path, format.getDocument().getDocumentElement())));
            }
        }
        if (format.getDESeparator().length() > 0) {
            if (!format.hasDEReference()) {
                this.escReferences.put("$DE", FormatDescription.decodeDelimiter(format.getDESeparator()));
            } else {
                //found a reference: insert the reference!
                String path = format.getDEReference();
                this.escReferences.put(path, FormatDescription.decodeDelimiter(format.getDefaultReferenceValue(path, format.getDocument().getDocumentElement())));
            }
        }
        writeDebug("Escape character set to :" + this.escChar);
        writeDebug("Escaped character list:" + this.escReferences);
    }

    // NCL 27082004 added posibility to abort the transformer externally
    public void abort() {
        if (!aborted) {
            this.writeDebug("ABORTED SET");
            this.aborted = true;
        }
    }

    public void closeOutput() throws SAXException {
        if (this.output == null) {
            return;
        }
        try {
            this.endDocument();
            this.output.flush();
            this.output.close();
        } catch (IOException ioe) {
            // ignore IO exceptions
        }
    }

    public void setDebug(boolean value) {
        this.debug = value;
    }

    public boolean getDebug() {
        return this.debug;
    }

    public PrintStream getDebugStream() {
        return this.debugStream;
    }

    public void setDebugStream(PrintStream debugs) {
        if (debugs != null) {
            this.debugStream = debugs;
        }
    }

    public void setErrorHandler(ErrorHandler handler) {
        if (handler != null) {
            this.customErrorHandler = handler;
        }
    }

    public ErrorHandler getErrorHandler() {
        return this.customErrorHandler;
    }

    /* custom methods */
    protected void writeDebug(String msg) {
        if (this.debug && (this.debugStream != null)) {
            this.debugStream.println(msg);
        }
    }

    ////////////////////////////////////////////////////////////////////
    // Default implementation of ContentHandler interface.
    ////////////////////////////////////////////////////////////////////
    @Override
    public void setDocumentLocator(Locator locator) {
        this.docLocator = locator;
    }

    @Override
    public void startDocument() throws SAXException {
        if (aborted) {
            return;
        }
        actualNode = format.getDocument().getDocumentElement();
        this.writeDebug("Document started: " + actualNode.getTagName());
    }

    @Override
    public void endDocument() throws SAXException {
        if (aborted) {
            return;
        }
        writeDebug("endDocument");
        this.writeScheduledDelimiter();
        if (this.actualNode != null) {
            this.writeDebug("Checking for Mandatory elements.");
            checkForMissingMandatoryElementOnSameLevel();
            if (format.getRepeat(this.actualNode) < format.getMinRepeat(this.actualNode)) {
                throw new SAXException(format.getNodePath(this.actualNode) + " has to be repeated " + format.getMinRepeat(this.actualNode) + " times, found was " + format.getRepeat(this.actualNode));
            }
        } else {
            throw new SAXException("Document ended premuturely.");
        }
        this.writeDebug("Document ended.");
    }

    private void checkDelimiterOverrides(Attributes attributes) {
        boolean clearCache = false;
        if (attributes.getIndex(FormatDescription.DEG_SEPARATOR) >= 0) {
            String sep = FormatDescription.decodeDelimiter(attributes.getValue(FormatDescription.DEG_SEPARATOR));
            this.escReferences.put("$DEG", sep);
            this.format.setDEGSeparator(sep);
            clearCache = true;
        }
        if (attributes.getIndex(FormatDescription.DE_SEPARATOR) >= 0) {
            String sep = FormatDescription.decodeDelimiter(attributes.getValue(FormatDescription.DE_SEPARATOR));
            this.escReferences.put("$DE", sep);
            this.format.setDESeparator(sep);
            clearCache = true;
        }
        if (attributes.getIndex(FormatDescription.SEG_SEPARATOR) >= 0) {
            String sep = FormatDescription.decodeDelimiter(attributes.getValue(FormatDescription.SEG_SEPARATOR));
            this.escReferences.put("$SEG", sep);
            this.format.setSEGSeparator(sep);
            clearCache = true;
        }
        if (attributes.getIndex(FormatDescription.ESCAPE) >= 0) {
            String esc = FormatDescription.decodeDelimiter(attributes.getValue(FormatDescription.ESCAPE));
            this.escReferences.put("$ESCAPE", esc);
            this.escChar = esc;
            this.format.setEscape(esc);
            clearCache = true;
        }
        if (clearCache) {
            this.hashMapDelimiters.clear();
        }
    }

    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        if (aborted) {
            return;
        }
        writeDebug("StartElement " + localName);

        checkDelimiterOverrides(attributes);

        if ((localName == null) || (localName.length() == 0)) {
            localName = qName;
        }
        //NCL 27082004 added element overrunStack to garantee sequence
        elementStack.push(localName);

        if (this.lastEvent == LAST_EVENT_START) {
            // last event was a start event, descent to lower node in formatdescription
            // otherwise new element is on same level
            actualNode = format.getFirstElementChild(actualNode);
            this.writeDebug("Descent to " + actualNode.getTagName() + " "
                    + format.getName(actualNode));
        }
        this.writeDebug("LOOKING FOR NODE " + localName);

        // find matching node in formatdescription
        actualNode = getMatchingRulesNode(actualNode, localName, false);

        if (actualNode != null) {
            this.writeDebug("----> NODE FOUND: " + localName);
            this.doStartElement(actualNode, false);
        } else {
            this.fatalError(new SAXParseException("Datanode " + localName + " was not found in formatdescription.", this.docLocator));
        }

        this.lastEvent = LAST_EVENT_START;
        valueWritten = false;

        //value = ""; //NCL 16-12
        value.setLength(0);
    }

    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        if (aborted) {
            return;
        }
        if ((localName == null) || (localName.length() == 0)) {
            localName = qName;
        }
        writeDebug("endElement " + localName);
        //NCL 27082004 added element overrunStack to garantee sequence
        String lastElement = (String) elementStack.pop();
        if (lastElement == null || !lastElement.equals(localName)) {
            abort();
            return;
            //this._fatalError("Excepted end of " + lastElement + ", got" + localName);
        }

        if (this.lastEvent == LAST_EVENT_END) {
            // last event was a end event, so ascent to parent in formatdescription...
            // but first check if we haven't missed any mandatory elements
            checkForMissingMandatoryElementOnSameLevel();
            actualNode = (Element) actualNode.getParentNode();
            this.writeDebug("Ascent to " + actualNode.getTagName() + " " + format.getName(actualNode));
            if (format.getEnsureDelimiters()) {
                writeScheduledDelimiter();
            }
        } else { // last event was a start..
            if (actualNode.getNodeName().equals(FormatDescription.DE)) {
                if ((value == null || value.length() == 0) && (format.getMinRepeat(actualNode) > 0)) {
                    this._fatalError("Mandatory violation " + format.getNodePath(actualNode));
                }
                // a data element was ended, write its value...
                this.writeValue(value.toString()); //NCL 16-12
            } else {
                // ended element was an empty segment, dataelementgroup or segmentgroup
                // decrement the repeat
                format.incRepeat(actualNode, -1);
            }
            // reset the value
            valueWritten = true;
        }
        if (!valueWritten) {
            this.writeDebug("Found empty tag!");
            if (actualNode.getNodeName().equals(FormatDescription.DE)) {
                if ((value == null || value.length() == 0) && (format.getMinRepeat(actualNode) > 0)) {
                    this._fatalError("Mandatory violation " + format.getNodePath(actualNode));
                }
                this.writeValue(value.toString()); //NCL 16-12 moved behind mandatory check...
            } else {
                format.incRepeat(actualNode, -1);
            }
        }
        valueWritten = true;

        // find matching formatdescription element, but do not check repeat
        actualNode = getMatchingRulesNode(actualNode, localName, true);
        this.doEndElement(true, false);
        this.lastEvent = LAST_EVENT_END;
    }

    @Override
    public void characters(char[] ch, int start, int length) throws SAXException {
        if (aborted) {
            return;
        }
        // NCL 16-12, do not added whitespace or space ch
        if ((this.lastEvent == LAST_EVENT_START) && (value.length() > 0)) {
            for (int i = start; i < (start + length); i++) {
                if (!Character.isWhitespace(ch[i]) || (Character.getType(ch[i]) == Character.SPACE_SEPARATOR)) {
                    value.append(ch[i]);
                }
            }

            //value.append(ch,start,length);
        } else {
            value.setLength(0);

            for (int i = start; i < (start + length); i++) {
                if (!Character.isWhitespace(ch[i]) || (Character.getType(ch[i]) == Character.SPACE_SEPARATOR)) {
                    value.append(ch[i]);
                }
            }
            // value.append(ch,start,length);
        }
        /* if (this.lastEvent == this.LAST_EVENT_START && value.length() > 0)
         value += new String(ch, start, length);
         else
         value = new String(ch, start, length);*/

        //this.writeDebug("Character:" + value.toString());
    }

    @Override
    public void ignorableWhitespace(char[] ch, int start, int length) throws SAXException {
    }

    ////////////////////////////////////////////////////////////////////
    // Implementation of the ErrorHandler interface.
    ////////////////////////////////////////////////////////////////////
    @Override
    public void warning(SAXParseException e) throws SAXException {
        this.writeDebug("[Warning] " + e.getLocalizedMessage() + " at " + getLocationString(e));
        if (this.customErrorHandler != null) {
            this.customErrorHandler.warning(e);
        }
        super.warning(e);// NCL 27082004 call super
    }

    @Override
    public void error(SAXParseException e) throws SAXException {
        this.writeDebug("[Error] " + e.getLocalizedMessage() + " at " + getLocationString(e));
        if (this.customErrorHandler != null) {
            this.customErrorHandler.error(e);
        }
        super.error(e);// NCL 27082004 call super
    }

    @Override
    public void fatalError(SAXParseException e) throws SAXException {
        this.aborted = true;
        this.writeDebug("[Fatal] " + e.getLocalizedMessage() + " at " + getLocationString(e));
        if (this.customErrorHandler != null) {
            this.customErrorHandler.fatalError(e);
        }
        super.fatalError(e);// // NCL 27082004 call super
    }

    private String getLocationString(SAXParseException spe) {
        this.locationStringBuffer.setLength(0); //NCL 16-12-2002

        //StringBuffer buffer = new StringBuffer();
        String sysId = spe.getSystemId();

        if (sysId != null) {
            int pathidx = sysId.lastIndexOf('/');

            if (pathidx != -1) {
                locationStringBuffer.append(sysId.substring(pathidx + 1));
            }
        }

        locationStringBuffer.append(" line ");
        locationStringBuffer.append(spe.getLineNumber());
        locationStringBuffer.append(" col ");
        locationStringBuffer.append(spe.getColumnNumber());

        return locationStringBuffer.toString();
    }

    protected void _warning(String warn) throws SAXException {
        SAXParseException spe = new SAXParseException(warn, this.docLocator);
        this.warning(spe);
    }

    protected void _error(String error) throws SAXException {
        SAXParseException spe = new SAXParseException(error, this.docLocator);
        this.error(spe);
    }

    protected void _fatalError(String fatal) throws SAXException {
        SAXParseException spe = new SAXParseException(fatal, this.docLocator);
        this.fatalError(spe);
    }

    ////////////////////////////////////////////////////////////////////
    // Actual implementation
    ////////////////////////////////////////////////////////////////////
    protected void doStartElement(Element element, boolean overRun) {
        this.writeDebug("New element start signalled: " + format.getName(element) + ", overRun=" + overRun);

        if (this.lastEvent == LAST_EVENT_START) {
            // last event was also a start, push this current scheduled delimiter
            // to the overrunStack...
            if (this.scheduledDelimiter != null) {
                this.writeDebug("Pushing scheduled delimiters #" + FormatDescription.encodeDelimiter(scheduledDelimiter) + "# to stack.");
                stack.push(this.scheduledDelimiter);
                scheduledDelimiter = null;
            }
        }

        actualNode = element;
        String startDelimiter = format.getStartDelimiter(actualNode);
        if (!overRun && startDelimiter != null && startDelimiter.length() > 0) {
            try {
                writeScheduledDelimiter();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            this.writeDebug("Pushing start delimiters #" + FormatDescription.encodeDelimiter(startDelimiter) + "# to stack.");
            stack.push(new StringBuilder(startDelimiter));
        }
        this.lastEvent = LAST_EVENT_START;
    }

    protected String getDelimiter(Element element) throws SAXException {
        String delimiter = format.getDelimiter(element);

        // see if element has a reference to a delimiter...
        if (format.hasDelimiterReference(element)) {
            //use runtime referenced delimiter...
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
                    this._fatalError(e.toString());
                }
            }
        }
        return delimiter;
    }

    protected void doEndElement(boolean ignoreDelimiter, boolean overRun) throws SAXException {
        this.writeDebug("End of " + format.getName(actualNode) + " signalled, ignoreDelimiter = " + ignoreDelimiter + ", overRun=" + overRun);
        this.writeDebug("Scheduled delimiters are #" + FormatDescription.encodeDelimiter(scheduledDelimiter) + "#");

        if (this.lastEvent == LAST_EVENT_END) {
            // pull last element from the overrunStack
            if (!stack.isEmpty()) {
                this.scheduledDelimiter = stack.pop();
            }
            if (actualNode.getTagName().equals(FormatDescription.SEG)) {
                this.scheduledDelimiter = new StringBuilder(getDelimiter(actualNode));
                this.writeScheduledDelimiter();
            } else if (!ignoreDelimiter) {
                this.scheduledDelimiter = new StringBuilder(getDelimiter(actualNode));
            } else {
                if (format.getEnsureDelimiters()) {
                    stack.push(new StringBuilder(getDelimiter(actualNode)));
                }
            }
        } else { // last event was a start...
            if (!ignoreDelimiter) {
                if (this.scheduledDelimiter == null) {
                    this.scheduledDelimiter = new StringBuilder(getDelimiter(actualNode));
                } else {
                    this.scheduledDelimiter.append(getDelimiter(actualNode));
                }
            } else {
                if (format.getEnsureDelimiters()) {
                    stack.push(new StringBuilder(getDelimiter(actualNode)));
                }
            }
        }
        this.writeDebug("Scheduled delimiters are #" + FormatDescription.encodeDelimiter(scheduledDelimiter) + "#");
        this.lastEvent = LAST_EVENT_END;
    }

    protected void writeScheduledDelimiter() throws SAXException {
        if ((scheduledDelimiter != null) && (scheduledDelimiter.length() > 0)) {
            try {
                this.writeDebug("Writing scheduled delimiter:#" + FormatDescription.encodeDelimiter(scheduledDelimiter) + "#");
                this.output.write(scheduledDelimiter.toString());
                this.scheduledDelimiter = null;
            } catch (IOException ioe) {
                this._fatalError(ioe.toString());
            }
        }
    }

    // NCL 20040712 Use StringBuffer instead of String concatenation
    private String matchValuesFieldLength(Element element, final String value) throws SAXException {
        int minLength = format.getMinLength(element);
        int maxLength = format.getMaxLength(element);
        String valueType = format.getEdiType(element);
        StringBuffer valueBuffer;
        if (value != null) {
            valueBuffer = new StringBuffer(value);
        } else {
            valueBuffer = new StringBuffer();
        }

        if (valueBuffer.length() < minLength) {
            String oldValue = valueBuffer.toString();

            while (valueBuffer.length() < minLength) {
                if (valueType.equals("A") || valueType.equals("D")) {
                    valueBuffer.append(" ");
                } else {
                    valueBuffer.insert(0, "0");
                }
            }
            this._warning(MessageFormat.format(Messages.FIELD_EXPAND,
                    new Object[]{
                        format.getNodePath(element), oldValue, valueBuffer.toString()
                    }));
        }

        if (valueBuffer.length() > maxLength) {
            String oldValue = valueBuffer.toString();
            valueBuffer.setLength(maxLength);
            this._warning(MessageFormat.format(Messages.FIELD_CUT,
                    new Object[]{
                        format.getNodePath(element), oldValue, valueBuffer.toString()
                    }));
        }
        return valueBuffer.toString();
    }

    protected void writeValue(String value) throws SAXException {
        // return if actual node was not a Data Element, or value is null
        if ((value == null) || !actualNode.getTagName().equals(FormatDescription.DE)) {
            return;
        }

        // write delimiters if value is filled or has minimum length
        if ((value.length() > 0) || (format.getMinLength(actualNode) > 0)) {
            for (int i = 0; i < stack.size(); i++) {
                // write out the delimiters that were already on the overrunStack
                Object delimiters = stack.get(i);
                if ((delimiters != null) && (delimiters instanceof StringBuffer)) {
                    try {
                        this.writeDebug("Writing scheduled delimiter from stack:#" + FormatDescription.encodeDelimiter(delimiters.toString()) + "#");
                        this.output.write(delimiters.toString());
                        stack.set(i, null);
                    } catch (IOException ioe) {
                        this._fatalError(ioe.toString());
                    }
                }
            }
            // clear overrunStack
            if (format.getEnsureDelimiters()) {
                stack.clear();
            }
            // write out the delimiter that was scheduled
            writeScheduledDelimiter();
        }

        // if lastevent was an end return...
        if (this.lastEvent == LAST_EVENT_END) {
            return;
        }

        // if lastevent was a start, try to write out value
        try {
            int minLength = format.getMinLength(actualNode);
            int maxLength = format.getMaxLength(actualNode);

            try {
                int dstLength = minLength;

                boolean fillToMax = format.fillToMax(actualNode);
                if (fillToMax && value.length() > 0) {
                    dstLength = maxLength;
                }

                value = form.convert(minLength, value, format.getXmlType(actualNode),
                        format.getXmlOptions(actualNode), dstLength,
                        format.getEdiType(actualNode),
                        format.getEdiOptions(actualNode));
            } catch (FormatException fe) {
                this._error("FormatException " + format.getNodePath(actualNode) + " " + fe.toString());
            }

            value = this.matchValuesFieldLength(actualNode, value);

            if (this.escChar != null && this.escReferences != null && !format.getNoEscape(actualNode)) {
                if (escList == null) {
                    escList = new ArrayList<>();
                    escList.addAll(escReferences.values());
                }
                value = ValueFormatter.escape(value, escChar, escList);
            }
            this.output.write(value);
            this.writeDebug("Writing data: #" + value + "#");
        } catch (IOException ioe) {
            this._fatalError(ioe.toString());
        }
    }

    /* **************************************************************************/
 /* navigating through the FormatDescription */
 /* **************************************************************************/
    /**
     * checkForMissingMandatoryElementOnSameLevel check for mandatory elements on the same level and tries to overrun them
     */
    private void checkForMissingMandatoryElementOnSameLevel() throws SAXException {
        if (actualNode != null) {
            Node node = actualNode;
            do {
                node = node.getNextSibling();

                if ((node != null) && (node.getNodeType() == Node.ELEMENT_NODE)) {
                    Element element = (Element) node;
                    overrunStructure(element, 0);
                }
            } while (node != null);
        }
    }

    /**
     * getMatchingRulesNode Searches for a matching element in FormatDescription on the same level
     */
    private Element getMatchingRulesNode(Element element, String match, boolean end) throws SAXException {
        // if this element was in repeat do not get a new one...
        if (matchingInRepeat(element, match, end)) {
            return element;
        }
        // element does not match...see if it can be overrun...
        overrunStructure(element, 0);
        // see if siblings of this element match...
        Node node = (Node) element;
        while (!node.getParentNode().getLastChild().equals(node)) {
            node = node.getNextSibling();
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                // if it matches return this element
                if (matchingInRepeat((Element) node, match, end)) {
                    return (Element) node;
                }
                // if it doesn't, try to overrun it...
                overrunStructure((Element) node, 0);
            }
        }
        return null;
    }

    /**
     * matchingInRepeat Checks if element matches, and increments the elementrepeat
     */
    private boolean matchingInRepeat(Element element, String match, boolean end) throws SAXException {
        // do not check repeats if element was encountered on the way back..
        if (end) {
            return format.getName(element).equals(match);
        }

        // return false if name of elements does not match
        if (!format.getName(element).equals(match)) {
            return false;
        }

        // throw error if maxRepeat was reached
        if ((format.getRepeat(element) >= format.getMaxRepeat(element))) {
            this._fatalError("Element " + format.getNodePath(element) + " exceeds maxRepeat of " + format.getMaxRepeat(element));
        }

        // increment the repeat level of the element
        format.incRepeat(element, 1);

        // reinitialize repeat levels of childelements
        format.initRepeatRecursive(element.getChildNodes());

        return true;
    }

    /**
     * overrunStructure Tries to overrun an element in the FormatDescription that wasn't included in the document
     * exclude from hotspot compiler using directive : exclude com/tntlb/converter/xmledi/XMLEDISaxHandler overrunStructure
     * -XX:CompileCommandFile=/local/tibco/toolsx/jvmconfig/hotstpot_compiler
     */
    private void overrunStructure(final Element element, int level) throws SAXException {
        Element saveElement = element;
        this.writeDebug("Try to ignore " + saveElement.getTagName() + " " + format.getName(saveElement) + " level:" + level + " repeat:" + format.getRepeat(saveElement) + " minrepeat:" + format.getMinRepeat(saveElement));

        if (format.getRepeat(saveElement) < format.getMinRepeat(saveElement)) {
            // if minRepeat was not reached, element can not be ignored
            while (format.getRepeat(saveElement) < format.getMinRepeat(saveElement)) {
                // increment repeatlevel and reset all childrepeats
                format.incRepeat(saveElement, 1);
                format.initRepeatRecursive(saveElement.getChildNodes());
                this.writeDebug("..No ignore possible.level:" + level + " default:" + format.getDefault(saveElement));

                // if element is a dataelement...write element with default value
                // if element was mandatory on 1st level and there was no default specified
                // raise a fatal error
                if ((level == 0) && (format.getDefault(saveElement).length() == 0) /* && (saveElement.getTagName().equals(FormatDescription.DE))*/) {
                    this._fatalError("Mandatory Violation " + format.getNodePath(saveElement));
                }

                // else write out the element with default value
                if (saveElement.getTagName().equals(FormatDescription.DE)) {
                    this.doStartElement(saveElement, true);
                    this.writeValue(format.getDefault(saveElement));
                    this.doEndElement(false, true);
                } else {
                    // otherwise it's a segment, dataelementgroup of segmentgroup.. try to overrun their childs
                    this.doStartElement(saveElement, true);
                    overrunChildStructure(saveElement, level++);
                    this.doEndElement(false, true);
                }
            }
            // minRepeat was reached for this element, so this can be ignored
        } else if (saveElement.getTagName().equals(FormatDescription.DE) || saveElement.getTagName().equals(FormatDescription.DEG)) {
            this.writeDebug("..Ignore possible, repeat (" + format.getRepeat(saveElement) + ") >= minRepeat (" + format.getMinRepeat(saveElement) + ")");
            /* if (scheduledDelimiter != null || !overrunStack.isEmpty()) {
             this.writeDebug("Dumping delimiters anyway #" + format.encodeDelimiter(scheduledDelimiter) + "#");
             //writeScheduledDelimiter();
             }*/

            if (format.getEnsureDelimiters() && !stack.isEmpty()) {
                stack.pop();
            }
            this.doStartElement(saveElement, true);
            // if no delimiters are used... do output the defaults to ensure recordlength
            if (saveElement.getTagName().equals(FormatDescription.DE)
                    && (getDelimiter(saveElement).length() == 0)
                    && (format.getRepeat(saveElement) == 0)) {
                this.writeValue(format.getDefault(saveElement));
                format.incRepeat(saveElement, 1);
            }
            this.doEndElement(false, true);
        } else {
            this.writeDebug("Ignore possible.");
        }
    }

    private void overrunChildStructure(Element saveElement, int level) throws SAXException {
        NodeList nodelist = saveElement.getChildNodes();
        if (nodelist != null) {
            for (int i = 0; i < nodelist.getLength(); i++) {
                if (nodelist.item(i).getNodeType() == Node.ELEMENT_NODE) {
                    overrunStructure((Element) nodelist.item(i), level);
                }
            }
        }
    }

    /*** Alternative overrun ***/
    private static class ElementWithLevel {

        final Element element;
        final int level;

        ElementWithLevel(Element element, int level) {
            this.element = element;
            this.level = level;
        }
    }

    private boolean isDataElement(Element element) {
        return FormatDescription.DE.equals(element.getTagName());
    }

    private boolean isDataOrGroupElement(Element element) {
        String tag = element.getTagName();
        return FormatDescription.DE.equals(tag) || FormatDescription.DEG.equals(tag);
    }

    private boolean isFatalMandatoryViolation(Element element, int level) {
        return level == 0 && format.getDefault(element).isEmpty();
    }

    protected void processOverrunStructureIterative(Element root, int startLevel) throws SAXException {
        Deque<ElementWithLevel> overrunStack = new ArrayDeque<>();
        overrunStack.push(new ElementWithLevel(root, startLevel));

        while (!overrunStack.isEmpty()) {
            ElementWithLevel current = overrunStack.pop();
            Element saveElement = current.element;
            int level = current.level;

            this.writeDebug("Try to ignore " + saveElement.getTagName() + " "
                    + format.getName(saveElement)
                    + " level:" + level
                    + " repeat:" + format.getRepeat(saveElement)
                    + " minrepeat:" + format.getMinRepeat(saveElement));

            if (format.getRepeat(saveElement) < format.getMinRepeat(saveElement)) {
                while (format.getRepeat(saveElement) < format.getMinRepeat(saveElement)) {
                    format.incRepeat(saveElement, 1);
                    format.initRepeatRecursive(saveElement.getChildNodes());

                    this.writeDebug("..No ignore possible.level:" + level
                            + " default:" + format.getDefault(saveElement));

                    if (isFatalMandatoryViolation(saveElement, level)) {
                        this._fatalError("Mandatory Violation " + format.getNodePath(saveElement));
                    }

                    this.doStartElement(saveElement, true);

                    if (isDataElement(saveElement)) {
                        this.writeValue(format.getDefault(saveElement));
                    } else {
                        // Push children in reverse order to maintain left-to-right processing
                        NodeList children = saveElement.getChildNodes();
                        for (int i = children.getLength() - 1; i >= 0; i--) {
                            Node node = children.item(i);
                            if (node.getNodeType() == Node.ELEMENT_NODE) {
                                overrunStack.push(new ElementWithLevel((Element) node, level + 1));
                            }
                        }
                    }

                    this.doEndElement(false, true);
                }
            } else if (isDataOrGroupElement(saveElement)) {
                this.writeDebug("..Ignore possible, repeat (" + format.getRepeat(saveElement)
                        + ") >= minRepeat (" + format.getMinRepeat(saveElement) + ")");

                if (format.getEnsureDelimiters() && !overrunStack.isEmpty()) {
                    overrunStack.pop(); // May need to reconsider logic here if overrunStack use differs
                }

                this.doStartElement(saveElement, true);

                if (isDataElement(saveElement)
                        && getDelimiter(saveElement).isEmpty()
                        && format.getRepeat(saveElement) == 0) {
                    this.writeValue(format.getDefault(saveElement));
                    format.incRepeat(saveElement, 1);
                }

                this.doEndElement(false, true);
            } else {
                this.writeDebug("Ignore possible.");
            }
        }
    }

}
