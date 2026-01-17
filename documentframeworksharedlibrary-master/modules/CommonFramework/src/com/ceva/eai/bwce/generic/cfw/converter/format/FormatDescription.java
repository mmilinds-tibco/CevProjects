package com.ceva.eai.bwce.generic.cfw.converter.format;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.StringTokenizer;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class FormatDescription {

    /**Rules tags for Data Element*/
    public static final String DE = "DataElement";
    /**Rules tags for Segment*/
    public static final String SEG = "Segment";
    /**Rules tags for Segment Group*/
    public static final String SG = "SegmentGroup";
    /**Rules tags for the data element group*/
    public static final String DEG = "DataElementGroup";
    /**Rules tags for the message*/
    public static final String MSG = "Message";
    /**Rules Attribute IS_LOOSE*/
    public static final String LIMIT_TO_MAX = "limitToMax";
    public static final String FILL_TO_MAX = "fillToMax";    
    /**Rules Attribute MINREPEAT*/
    public static final String MINREPEAT = "minRepeat";
    /**Rules Attribute MAXREPEAT*/
    public static final String MAXREPEAT = "maxRepeat";
    /**Rules Attribute MINLENGTH*/
    public static final String MINLENGTH = "minLength";
    /**Rules Attribute MAXLENGTH*/
    public static final String MAXLENGTH = "maxLength";
    /**Internal Attribute to store the field delimiter*/
    public static final String DELIMITER = "delimiter";
    public static final String START_DELIMITER = "startDelimiter";
    /**Attribute to store the element match ID*/
    public static final String ID = "id";
    /**Attribute to store outgoing default*/
    public static final String DEFAULT = "default";
    /**Attribute to store the field type*/
    //public final static String TYPE = "type";
    /**Attribute to store the actual structure repeat*/
    public static final String REPEAT = "actualRepeat";
    /**Attribute to store the node name*/
    public static final String NAME = "name";
    /**Attribute to store the node description*/
    public static final String DESCRIPTION = "description";
    /**Attribute to hide the XML tag*/
    public static final String HIDE_ELEMENT = "hideElement";
    /**Attribute to disable special char escaping*/
    public static final String NO_ESCAPE = "noEscape";
    /**Attribute for the message to enable the missvalues mechnism:
     * blank fields for type AN are ignored,
     * 0-filled fields for type N are ignored
     */
    public static final String ENABLE_MISSVALUE = "enableMissValue";
    public static final String ENSURE_DELIMITERS = "ensureDelimiters";
    public static final String DISABLE_DEFAULTING_DELIMITERS = "disableDefaultingDelimiters";
    /**Attribute for the message to set default namespace
     */
    public static final String DEFAULT_OUTPUT_NS = "defaultOutputNS";
    /**Message only attribute to set statically the max id length, usefull when
     * using regular expressions
     */
    public static final String MAX_ID_LENGTH = "maxIdentifierLength";
    /**Message only attribute to set the escape character, for example ? for
     * EDIFACT.
     */
    public static final String ESCAPE = "escape";
    /**Message only attribute to set the segment separator, for example ' for
     * EDIFACT.
     */
    public static final String SEG_SEPARATOR = "seg_sep";
    /**Message only attribute to set the data element separator, for example : for
     * EDIFACT.
     */
    public static final String DE_SEPARATOR = "de_sep";
    /**Message only attribute to set the data element group separator, for example + for
     * EDIFACT.
     */
    public static final String DEG_SEPARATOR = "deg_sep";
    /** Attribute for dataelements to store edi fieldtype */
    public static final String EDITYPE = "ediType";
    /** Attribute for dataelements to store edi fieldoptions */
    public static final String EDIOPTIONS = "ediOptions";
    /** Attribute for dataelements to store xml fieldtype */
    public static final String XMLTYPE = "xmlType";
    /** Attribute for dataelements to store edi fieldoptions */
    public static final String XMLOPTIONS = "xmlOptions";
    /** Contains the actual rulestree*/
    protected Document rulesTree = null;

    /** Constructor for creating instances of FormatDescription */
    public FormatDescription(Document doc) {
        this.rulesTree = doc;
    }

    /** Return the actual rules tree */
    public Document getDocument() {
        return this.rulesTree;
    }

    /** return document root name for output reasons
     */
    public String getDocumentName() {
        return this.getName(this.getDocument().getDocumentElement());
    }

    /**Returns the maximal repeat of the given element
     * @param element Element to read the repeat from
     * @return the value of the maxRepeat attribute
     */
    public int getMaxRepeat(Element element) {
        if (element.getAttribute(MAXREPEAT).length() == 0) {
            return 0;
        }

        return Integer.parseInt(element.getAttribute(MAXREPEAT));
    }

    /**Returns the minimal repeat of the given element
     * @param element Element to read the repeat from
     * @return the value of the minRepeat attribute
     */
    public int getMinRepeat(Element element) {
        if (element.getAttribute(MINREPEAT).length() == 0) {
            return 0;
        }

        return Integer.parseInt(element.getAttribute(MINREPEAT));
    }

    /**Returns whether parsing should be loose for the given element
     * @param element Element to read the repeat from
     * @return the value of the isLoose attribute
     */
    public boolean limitToMax(Element element) {
        return "true".equalsIgnoreCase(element.getAttribute(LIMIT_TO_MAX));
    }

    public boolean fillToMax(Element element) {
        return "true".equalsIgnoreCase(element.getAttribute(FILL_TO_MAX));
    }
    
    /**Returns the Identifier of a given element
     * @param element Element to get the identifier of
     * @return String with length of 0, if the attribute is not defined
     */
    public String getId(Element element) {
        if (element.getAttribute(ID).length() == 0) {
            return "";
        }

        return element.getAttribute(ID);
    }

    /**Returns the description of the given element
     * @param element Element to get the description of
     * @return String with length of 0, if the attribute is not defined
     */
    public String getDescription(Element element) {
        if (element.getAttribute(DESCRIPTION).length() == 0) {
            return "";
        }

        return element.getAttribute(DESCRIPTION);
    }

    /**Returns the default value of the given element
     * @param element Element to get the description of
     * @return String with length of 0, if the attribute is not defined
     */
    public String getDefault(Element element) {
        if (element.getAttribute(DEFAULT).length() == 0) {
            return "";
        }

        return element.getAttribute(DEFAULT);
    }

    /**Returns the editype of a given element
     * @param element Element to get the type of
     * @return A or N or D, if nothing is defined, A will be returned
     */
    public String getEdiType(Element element) {
        if (element.getAttribute(EDITYPE).length() == 0) {
            return ValueFormatter.ALPHA + "";
        }

        return element.getAttribute(EDITYPE);
    }

    /**Returns the edioptions of a given element
     * @param element Element to get the type of
     * @return edioptions as a string
     */
    public String getEdiOptions(Element element) {
        if (element.getAttribute(EDIOPTIONS).length() == 0) {
            return "";
        }

        return element.getAttribute(EDIOPTIONS);
    }

    /**Returns the xmltype of a given element
     * @param element Element to get the type of
     * @return A or N or D, if nothing is defined, A will be returned
     */
    public String getXmlType(Element element) {
        if (element.getAttribute(XMLTYPE).length() == 0) {
            return ValueFormatter.ALPHA + "";
        }

        return element.getAttribute(XMLTYPE);
    }

    /**Returns the xmloptions of a given element
     * @param element Element to get the type of
     * @return xmloptions as a string
     */
    public String getXmlOptions(Element element) {
        if (element.getAttribute(XMLOPTIONS).length() == 0) {
            return "T";
        }

        return element.getAttribute(XMLOPTIONS);
    }

    /**Returns the NAME tag of a given element
     * @param element Element to get the name of
     * @return String with length of 0, if the attribute is not defined
     */
    public String getName(Element element) {
        if (element.getAttribute(NAME).length() == 0) {
            return "";
        }

        return element.getAttribute(NAME);
    }

    /**Returns the maximal length of the given element
     * @param element Element to read the maxlength from
     * @return the value of the maxLength attribute
     */
    public int getMaxLength(Element element) {
        if (element.getAttribute(MAXLENGTH).length() == 0) {
            return 0;
        }

        return Integer.parseInt(element.getAttribute(MAXLENGTH));
    }

    /**Returns the minimal length of the given element or 0 if the attribute is NOT defined
     * @param element Element to read the repeat from
     * @return the value of the minRepeat attribute
     */
    public int getMinLength(Element element) {
        if (element.getAttribute(MINLENGTH).length() == 0) {
            return 0;
        }

        return Integer.parseInt(element.getAttribute(MINLENGTH));
    }

    /**Returns if a delimiter of a given element references an other nodes value
     * @param element Element element node to check
     */
    public boolean hasDelimiterReference(Element element) {
        return this.getDelimiter(element).startsWith("$REF=");
    }

    /**Returns the path of the referenced data element. Warning: use hasDelimiterReference
     * before using this !
     * @param element Element element node to check
     */
    public String getDelimiterReference(Element element) {
        //cut the $DATA_ begin of the delimiter
        return this.getDelimiter(element).substring(5);
    }

    /**Returns the defined decoded delimiter of the given Element
     * @param element Node to get the Delimiter from
     * @return if no delimiter was defined, a String with the length 0 will returned
     */
    public String getDelimiter(Element element) {
        String delimiter = element.getAttribute(DELIMITER);

        if ((delimiter == null) || (delimiter.length() == 0)) {
            return "";
        }

        return decodeDelimiter(delimiter);
    }

    public String getStartDelimiter(Element element) {
        String delimiter = element.getAttribute(START_DELIMITER);

        if ((delimiter == null) || (delimiter.length() == 0)) {
            return "";
        }

        return decodeDelimiter(delimiter);
    }

    /**Decodes the used delimiters. If more than one delimiter character is used,
     * write a blank between them.
     * example: 0377 --> octal
     *          0x0d --> hexadecimal
     *          255 --> decimal
     *          else --> use characters
     * 0x0d 0x0a means two characters used as delimiter
     */
    static public String decodeDelimiter(String delimiter) {
        StringBuilder returnValue = new StringBuilder();
        StringTokenizer tokenizer = new StringTokenizer(delimiter, " ");
        while (tokenizer.hasMoreTokens()) {
            String token = tokenizer.nextToken();
            if (Character.isDigit(token.charAt(0))) {
                returnValue.append((char) Byte.decode(token).byteValue());
            } else {
                returnValue.append(token);
            }
        }
        return returnValue.toString();
    }

    static public String encodeDelimiter(String delimiter) {
        StringBuilder returnValue = new StringBuilder();
        if (delimiter != null) {
            for (int i = 0; i < delimiter.length(); i++) {
                int c = (int) delimiter.charAt(i);
                returnValue.append("0x").append(Integer.toHexString(c)).append(" ");
            }
        }
        return returnValue.toString();
    }

    static public String encodeDelimiter(StringBuilder delimiter) {
        StringBuilder returnValue = new StringBuilder();
        if (delimiter != null) {
            for (int i = 0; i < delimiter.length(); i++) {
                int c = (int) delimiter.charAt(i);
                returnValue.append("0x").append(Integer.toHexString(c));
                if (i < delimiter.length() - 1) {
                    returnValue.append(" ");
                }
            }
        }
        return returnValue.toString();
    }

    /**Removes all ACTUAL repeat attributes below the given nodeList
     */
    public void initRepeatRecursive(NodeList nodeList) {
        for (int i = 0; i < nodeList.getLength(); i++) {
            if (nodeList.item(i).getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) nodeList.item(i);


                // NCL: recursive init shouldn't be needed. Non recurse improves performance with 50% !!
                //if( element.hasChildNodes() )
                //this.initRepeatRecursive( element.getChildNodes() );
                element.setAttribute(REPEAT, "0");
            }
        }
    }

    /**Returns the actual repeat of the given element
     * @param element Element to read the repeat from
     * @return 0 if the attribute doesnt exist, else the actual repeat of the element
     */
    public int getRepeat(Element element) {
        try {
            return Integer.parseInt(element.getAttribute(REPEAT));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**Returns the actual repeat of the given element
     * @param element Element to read the repeat from
     * @return "" if the attribute doesnt exist, else the actual repeat of the element as String
     */
    public String getRepeatStr(Element element) {
        return element.getAttribute(REPEAT);
    }

    /**Adds the given value to the actual repeat attribute of the node.
     * If the attribute doesnt exist, it will be set to the value inc.
     * @param element element to set attribute
     */
    public void incRepeat(Element element, int inc) {
        element.setAttribute(REPEAT, this.getRepeat(element) + inc + "");
    }

    /**Returns the hide tag attribute of the given element
     * @param element Element to get the hide tag value of
     */
    public boolean getHideElement(Element element) {
        return "true".equalsIgnoreCase(element.getAttribute(HIDE_ELEMENT));
    }

    /**Returns the hide tag attribute of the given element
     * @param element Element to get the hide tag value of
     */
    public String getHideElementAsString(Element element) {
        return element.getAttribute(HIDE_ELEMENT);
    }

    /**Returns the hide tag attribute of the given element
     * @param element to disable escaping
     */
    public boolean getNoEscape(Element element) {
        return "true".equalsIgnoreCase(element.getAttribute(NO_ESCAPE));
    }

    /**Returns the hide tag attribute of the given element
     * @param element to disable output escaping
     */
    public String getNoEscapeAsString(Element element) {
        return element.getAttribute(NO_ESCAPE);
    }

    /**Returns the hide tag attribute of the formatdescription
     */
    public boolean getEnableMissValue() {
        return "true".equalsIgnoreCase(this.getDocument().getDocumentElement().getAttribute(ENABLE_MISSVALUE));
    }

    public boolean getEnsureDelimiters() {
        return "true".equalsIgnoreCase(this.getDocument().getDocumentElement().getAttribute(ENSURE_DELIMITERS));
    }

    public boolean getDisableDefaultingDelimiters() {
        return "true".equalsIgnoreCase(this.getDocument().getDocumentElement().getAttribute(DISABLE_DEFAULTING_DELIMITERS));
    }

    /**Returns the defaultOutputNS attribute of the formatdescription
     */
    public String getDefaultOutputNamespace() {
        String ns = this.getDocument().getDocumentElement().getAttribute(DEFAULT_OUTPUT_NS);
        if (ns == null) {
            ns = "";
        }
        return ns;
    }

    /**Returns the internal type of the given element*/
    public String getElementType(Element element) {
        return element.getNodeName();
    }

    /**Checks if the message attribute "de_sep" contains a reference to an
     * other value used in the message definition
     */
    public boolean hasDEReference() {
        return this.getDESeparator().startsWith("$REF=");
    }

    /**Returns the reference used for the seg definition. Be sure to use
     * hasDEReference before using this!
     */
    public String getDEReference() {
        return this.getDESeparator().substring(5);
    }

    /** Return Data Element separator (MESSAGE ONLY)
     */
    public String getDESeparator() {
        return this.getDocument().getDocumentElement().getAttribute(DE_SEPARATOR);
    }

    /** set the Data element separator (MESSAGE ONLY)
     * 
     * @param separator 
     */
    public void setDESeparator(String separator) {
        this.getDocument().getDocumentElement().setAttribute(DE_SEPARATOR, separator);
    }
    
    /**Checks if the message attribute "deg_sep" contains a reference to an
     * other value used in the message definition
     */
    public boolean hasDEGReference() {
        return this.getDEGSeparator().startsWith("$REF=");
    }

    /**Returns the reference used for the seg definition. Be sure to use
     * hasDEGReference before using this!
     */
    public String getDEGReference() {
        return this.getDEGSeparator().substring(5);
    }

    /** Return Data Element Group separator (MESSAGE ONLY)
     */
    public String getDEGSeparator() {
        return this.getDocument().getDocumentElement().getAttribute(DEG_SEPARATOR);
    }

    /** set the Data element Group separator (MESSAGE ONLY)
     * 
     * @param separator 
     */
    public void setDEGSeparator(String separator) {
        this.getDocument().getDocumentElement().setAttribute(DEG_SEPARATOR, separator);
    }  
    
    /**Checks if the message attribute "seg_sep" contains a reference to an
     * other value used in the message definition
     */
    public boolean hasSEGReference() {
        return this.getSEGSeparator().startsWith("$REF=");
    }

    /**Returns the reference used for the seg definition. Be sure to use
     * hasSEGReference before using this!
     */
    public String getSEGReference() {
        return this.getSEGSeparator().substring(5);
    }

    /** Return Segment separator (MESSAGE ONLY)
     */
    public String getSEGSeparator() {
        return this.getDocument().getDocumentElement().getAttribute(SEG_SEPARATOR);
    }

    /** set the segment separator (MESSAGE ONLY)
     * 
     * @param separator 
     */
    public void setSEGSeparator(String separator) {
        this.getDocument().getDocumentElement().setAttribute(SEG_SEPARATOR, separator);
    }    
    
    /**Checks if the message attribute "escape" contains a reference to an
     * other value used in the message definition
     */
    public boolean hasEscapeReference() {
        return this.getEscape().startsWith("$REF=");
    }

    /**Returns the reference used for the escape definition. Be sure to use
     * hasEscapeReference before using this!
     */
    public String getEscapeReference() {
        return this.getEscape().substring(5);
    }

    /**Returns the escape character (MESSAGE ONLY)
     */
    public String getEscape() {        
        String esc = this.getDocument().getDocumentElement().getAttribute(ESCAPE);
        if ((esc == null) || (esc.length() == 0)) {
            return Character.toString('\0');
        }
        return decodeDelimiter(esc);        
    }

    /** set the Data element separator (MESSAGE ONLY)
     * 
     * @param separator 
     */
    public void setEscape(String escChar) {
        this.getDocument().getDocumentElement().setAttribute(ESCAPE, escChar);
    }
    
    /** Return Segment separator (MESSAGE ONLY)
     */
    public int getDocumentMaxIdentifierLength() {
        int maxlen = -1;
        String len = this.getDocument().getDocumentElement().getAttribute(MAX_ID_LENGTH);
        if (len != null && len.length() > 0) {
            try {
                maxlen = Integer.parseInt(len);
            } catch (NumberFormatException nfe) {
                maxlen = -1;
            }
        }
        return maxlen;
    }

    /**Returns the max length of the used identifiers in the rules tree. This is necessary
     * to tell the tokenizer the used max identifier length
     * @param idLength internal var used to transmit the omitted length
     */
    public int getMaxIdentifierLength(int idLength) {
        return this.getMaxIdentifierLength(rulesTree, idLength);
    }

    /**Returns the max length of the used identifiers in the rules tree. This is necessary
     * to tell the tokenizer the used max identifier length
     * @param element Element to start recursive with
     * @param idLength internal var used to transmit the omitted length
     */
    public int getMaxIdentifierLength(Node node, int idLength) {
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            idLength = Math.max(idLength, this.getId((Element) node).length());
        }

        if (node.hasChildNodes()) {
            NodeList nodeList = node.getChildNodes();

            for (int i = 0; i < nodeList.getLength(); i++) {
                idLength = Math.max(idLength, this.getMaxIdentifierLength(nodeList.item(i), idLength));
            }
        }

        return idLength;
    }

    /**Returns the next mandatory node in the same hierarchy level
     * as the given node or null, if no mandatory node exists behind
     * @param node Startnode to look BEHIND
     * @return null if no mandatory node follows
     */
    public Element getNextMandatoryElement(Node node) {
        while (!node.getParentNode().getLastChild().equals(node)) {
            node = node.getNextSibling();
            if ((node.getNodeType() == Node.ELEMENT_NODE) && (this.getMinRepeat((Element) node) > 0)) {
                return (Element) node;
            }
        }
        return null;
    }

    /**
     * getLastElementChild
     * get last node that is of type element and a sibling of the specified node
     */
    public Element getLastElementChild(Node node) {
        Node element = node.getLastChild();

        while ((element != null) && (element.getNodeType() != Node.ELEMENT_NODE)) {
            element = element.getPreviousSibling();
        }

        if (element != null) {
            return (Element) element;
        } else {
            return null;
        }
    }

    /**
     * getFirstElementChild
     * get first node that is of type element and a sibling of the specified node
     */
    public Element getFirstElementChild(Node node) {
        Node element = node.getFirstChild();

        while ((element != null) && (element.getNodeType() != Node.ELEMENT_NODE)) {
            element = element.getNextSibling();
        }

        if (element != null) {
            return (Element) element;
        } else {
            return null;
        }
    }

    /** Get a reference value
     * @param path String that references a node
     * @param referencingNode node that contains the reference
     *
     */
    public Element getReferenceElement(String referencePath, Element referencingNode) throws Exception {
        //descent to node, eat up first character which is "/"
        StringTokenizer tokenizer = new StringTokenizer(referencePath.substring(1), "/");
        Node actualNode = this.rulesTree;

        while (tokenizer.hasMoreTokens()) {
            String searchNodeName = tokenizer.nextToken();

            //Node is document: check first node
            if (actualNode.getNodeType() == Node.DOCUMENT_NODE) {
                if (!this.getName(this.rulesTree.getDocumentElement()).equals(searchNodeName)) {
                    throw new Exception(MessageFormat.format("The reference {0} is invalid. " + "The reference is defined in the element {1}.", new Object[]{referencePath, this.getNodePath(referencingNode)}));
                } else {
                    actualNode = this.rulesTree.getDocumentElement();
                }
            } else {
                //search the whole node list
                NodeList nodeList = ((Element) actualNode).getChildNodes();
                boolean found = false;

                for (int i = 0; i < nodeList.getLength(); i++) {
                    if (nodeList.item(i).getNodeType() == Node.ELEMENT_NODE) {
                        Element element = (Element) nodeList.item(i);

                        if (this.getName(element).equals(searchNodeName)) {
                            found = true;
                            actualNode = element;

                            break;
                        }
                    }
                }

                if (!found) {
                    throw new Exception(MessageFormat.format("The reference {0} is invalid. " + "The reference is defined in the element {1}.", new Object[]{referencePath, this.getNodePath(referencingNode)}));
                }
            }
        }

        return (Element) actualNode;
    }

    /**Returns the default value of the referenced node
     * @param path String that references a node, e.g. "ORDERS/UNA/DE_SEP"
     * @param referencingNode Node that contains the reference
     */
    public String getDefaultReferenceValue(String referencePath, Element referencingNode) throws Exception {
        return this.getDefault(this.getReferenceElement(referencePath, referencingNode));
    }

    public void resolveReferencedDelimiters() throws Exception {
        this.resolveReferencedDelimiters(this.rulesTree.getDocumentElement().getChildNodes());
    }

    public void resolveReferencedDelimiters(NodeList nodeList) throws Exception {
        for (int i = 0; i < nodeList.getLength(); i++) {
            if (nodeList.item(i).getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) nodeList.item(i);
                if (this.hasDelimiterReference(element)) {
                    String defaultValue = this.getDefaultReferenceValue(this.getDelimiterReference(element), element);
                    //replace reference delimiter attribute of the node
                    element.setAttribute(DELIMITER, defaultValue);
                }
                this.resolveReferencedDelimiters(element.getChildNodes());
            }
        }
    }

    public Map<String,String> getDelimiterReferenceMap() throws Exception {
        Map<String,String> map = new HashMap<>();
        this.getDelimiterReferenceMap(this.rulesTree.getDocumentElement().getChildNodes(),map);
        return map;
    }

    public void getDelimiterReferenceMap(NodeList nodeList, Map<String,String> map) throws Exception {
        for (int i = 0; i < nodeList.getLength(); i++) {
            if (nodeList.item(i).getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) nodeList.item(i);
                if (this.hasDelimiterReference(element)) {
                    String delimiterRef = this.getDelimiterReference(element);
                    if (!map.containsKey(delimiterRef)) {
                        String defaultValue = this.getDefaultReferenceValue(delimiterRef, element);
                        map.put(delimiterRef, defaultValue);
                    }
                }
                this.getDelimiterReferenceMap(element.getChildNodes(), map);
            }
        }
    }

    /**Returns the absolute path of a node in the format /NODE/NODE/NODE
     * @param node startnode
     */
    public String getSimpleNodePath(Node node) {
        StringBuilder path = new StringBuilder();

        while (node.getNodeType() != Node.DOCUMENT_NODE) {
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                if (this.getName((Element) node).length() > 0) {
                    path.insert(0, "/" + this.getName((Element) node));
                }
            }

            node = node.getParentNode();
        }

        return path.toString();
    }

    /**Returns the path from the document node to the given node. If the attribute
     * REPEAT exists, its given in braces
     * @param node Node to get the path from
     */
    public String getNodePath(Node node) {
        ArrayList<String> arrayList = new ArrayList<>();
        StringBuilder nodeName = new StringBuilder();
        while (node.getNodeType() != Node.DOCUMENT_NODE) {
            nodeName.setLength(0);

            if (node.getNodeType() == Node.ELEMENT_NODE) {
                if (this.getName((Element) node).length() > 0) {
                    nodeName.setLength(0);
                    nodeName.append(getName((Element) node));
                }
            }

            /* if (nodeName == null) {
            nodeName.setLength(0);
            nodeName.append(node.getNodeName());
            }*/

            if ((node.getNodeType() == Node.ELEMENT_NODE) && (this.getRepeatStr((Element) node).length() > 0)) {
                nodeName.append("[").append(this.getRepeatStr((Element) node)).append("]");
            }

            if (node.getNodeType() != Node.DOCUMENT_NODE) {
                arrayList.add(nodeName.toString());
            }

            node = node.getParentNode();
        }

        StringBuilder returnValue = new StringBuilder();
        for (int i = arrayList.size() - 1; i >= 0; i--) {
            returnValue.append(arrayList.get(i));
            if (i != 0) {
                returnValue.append("-");
            }
        }
        return returnValue.toString();
    }    
}
