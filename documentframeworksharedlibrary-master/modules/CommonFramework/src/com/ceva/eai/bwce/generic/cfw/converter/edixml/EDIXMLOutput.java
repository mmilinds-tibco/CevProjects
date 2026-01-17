package com.ceva.eai.bwce.generic.cfw.converter.edixml;

/**
 * @author NCL
 * @version 1.0
 */
import java.util.Stack;
import org.xml.sax.ContentHandler;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.AttributesImpl;

public class EDIXMLOutput {

    // we have no attributes in our elements, but we need it for SAX events
    private AttributesImpl attr;
    private ContentHandler handler;
    private String nsURI = ""; //NameSpaceUri
    private String defaultNS = "";
    private Stack<String> tagStack = new Stack<String>();
    private Stack<String> optStack = new Stack<String>();
    private StringBuffer errors = new StringBuffer();

    public EDIXMLOutput() {
        this.attr = new AttributesImpl();
    }

    public EDIXMLOutput(ContentHandler handler) {
        this.handler = handler;
    }

    public void setHandler(ContentHandler handler) {
        this.handler = handler;
    }

    public ContentHandler getHandler() {
        return this.handler;
    }

    public void setDefaultNS(String ns) {
        this.defaultNS = ns;
    }

    public String getDefaultNS() {
        return this.defaultNS;
    }
    
    public boolean inOptionalElement() {
        return !optStack.empty();
    }

    public void addError(String error) {
        if (!optStack.empty()) {
            this.errors.append(error).append("\n");
        }
    }

    public void createDocument(String rootElement) throws SAXException {
        //System.err.println("starting document " + rootElement);
        this.handler.startDocument();
        tagStack.clear();
        AttributesImpl atts = new AttributesImpl();
        if (defaultNS != null && !"".equals(defaultNS)) {
            atts.addAttribute(null, "xmlns", "xmlns", "CDATA", defaultNS);
        }
        this.handler.startElement(this.defaultNS, rootElement, rootElement, atts);
        tagStack.push(rootElement);
    }

    private void startElement(String name) throws SAXException {
        if (name == null) {
            return;
        }
        //System.err.println("starting element " + name);
        this.handler.startElement(nsURI, name, name, attr);
        tagStack.push(name);
    }

    public void startElement(String name, boolean isOptional) throws SAXException {
        if (name == null) {
            return;
        }
        if (isOptional) {
            //System.out.println("Added optional " + name + " to stack");
            optStack.push(name);
        } else {
            writeOptionalTags();
            startElement(name);
        }
    }

    public void endElement(String name) throws SAXException {
        if (name == null) {
            return;
        }
        if (!optStack.empty()) {
            optStack.pop();
            if (optStack.empty()) {
                errors.setLength(0);
            }
            //System.out.println("Removed optional " + stk + " to stack, current:" + name);
        } else {
            //System.err.println("ending element " + name);
            this.handler.endElement(nsURI, name, name);
            this.handler.ignorableWhitespace("\n".toCharArray(), 0, 1);
            tagStack.pop();
        }
    }

    private void writeOptionalTags() throws SAXException {
        if (errors.length() > 0) {
            throw new SAXException(errors.toString());
        }
        if (!optStack.empty()) {
            for (int i = 0; i < optStack.size(); i++) {
                startElement(optStack.get(i));
            }
            optStack.clear();
            errors.setLength(0);
        }
    }

    public void outputValue(String value) throws SAXException {
        if (value != null && value.length() > 0) {
            //System.err.println("writing value " + value);
            writeOptionalTags();
            char[] valueArray = value.toCharArray();
            this.handler.characters(valueArray, 0, valueArray.length);
        }
    }

    public void endDocument() throws SAXException {
        //System.err.println("ending document ");
        while (!tagStack.empty()) {
            String tag = (String) tagStack.pop();
            this.handler.endElement(nsURI, tag, tag);
        }
        this.handler.endDocument();
    }

    public void outputComment(String comment) throws SAXException {
        //if ((comment == null) || (comment.trim().length() <= 0)) {
        //    return;
        //}
        //System.err.println("writing comment " + comment);
        // NCL 20070625
        //String tmpComment = "<!-- " + comment + " -->";
        //char[] commentArray = tmpComment.toCharArray();
        //this.startElement("");
        //this.handler.ignorableWhitespace(commentArray, 0, commentArray.length);
        //this.endElement("");
    }
}