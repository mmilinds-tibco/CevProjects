package com.ceva.eai.bwce.generic.cfw.utils.xmldog.stax;

import javax.xml.stream.XMLStreamReader;
import org.xml.sax.ext.Locator2;

/**
 * SAX {@link Locator2} implementation for {@link XMLStreamReader}.
 * 
 */
public class STAXLocator implements Locator2{
    private XMLStreamReader reader;

    public STAXLocator(XMLStreamReader reader){
        this.reader = reader;
    }

    @Override
    public String getPublicId(){
        return reader.getLocation().getPublicId();
    }

    @Override
    public String getSystemId(){
        return reader.getLocation().getSystemId();
    }

    @Override
    public int getLineNumber(){
        return reader.getLocation().getLineNumber();
    }

    @Override
    public int getColumnNumber(){
        return reader.getLocation().getColumnNumber();
    }

    @Override
    public String getXMLVersion() {
        return reader.getVersion();
    }

    @Override
    public String getEncoding() {
        return reader.getEncoding();
    }
}
