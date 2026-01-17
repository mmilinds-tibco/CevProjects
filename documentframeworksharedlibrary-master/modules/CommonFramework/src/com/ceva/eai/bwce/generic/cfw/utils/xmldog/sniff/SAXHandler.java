package com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.xml.MyNamespaceSupport;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.xml.Namespaces;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.ext.DefaultHandler2;

public final class SAXHandler extends DefaultHandler2{
    final Event event;
    final boolean langInterested;

    public SAXHandler(Event event, boolean langInterested){
        this.event = event;
        this.langInterested = langInterested;
    }

    public void startDocument() throws SAXException{
        nsSupport.startDocument();
        event.onStartDocument();
    }

    private final MyNamespaceSupport nsSupport = new MyNamespaceSupport();

    @Override
    public void startPrefixMapping(String prefix, String uri) throws SAXException{
        nsSupport.startPrefixMapping(prefix, uri);
    }

    @Override
    public void startElement(String uri, String localName, String qName, Attributes attrs) throws SAXException{
        nsSupport.startElement();

        Event event = this.event;
        event.onText();
        event.onStartElement(uri, localName, qName, langInterested ? attrs.getValue(Namespaces.URI_XML, "lang") : null);
        event.onNamespaces(nsSupport);
        event.onAttributes(attrs);
    }

    @Override
    public void characters(char[] ch, int start, int length) throws SAXException{
        event.appendText(ch, start, length);
    }

    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException{
        nsSupport.endElement();

        event.onText();
        event.onEndElement();
    }

    @Override
    public void endDocument() throws SAXException{
        event.onEndDocument();
    }

    @Override
    public void processingInstruction(String target, String data) throws SAXException{
        event.onText();
        event.onPI(target, data);
    }

    @Override
    public void comment(char[] ch, int start, int length) throws SAXException{
        event.onText();
        event.onComment(ch, start, length);
    }
}
