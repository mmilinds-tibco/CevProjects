package com.ceva.eai.bwce.generic.cfw.utils.xmldog.sax;

import static com.ceva.eai.bwce.generic.cfw.utils.xmldog.sax.SAXFeatures.NAMESPACES;
import static com.ceva.eai.bwce.generic.cfw.utils.xmldog.sax.SAXFeatures.NAMESPACE_PREFIXES;
import java.util.HashSet;
import java.util.Set;
import org.xml.sax.SAXNotRecognizedException;
import org.xml.sax.SAXNotSupportedException;

/**
 * Base class for XMLReader implementation
 *
 */
public abstract class AbstractXMLReader extends BaseXMLReader{
    protected AbstractXMLReader(){
        supportedFeatures.add(SAXFeatures.NAMESPACES);
    }

    /*-------------------------------------------------[ Features ]---------------------------------------------------*/

    protected final Set<String> supportedFeatures = new HashSet<String>();
    private final Set<String> features = new HashSet<String>();

    protected boolean nsFeature;
    protected boolean nsPrefixesFeature;

    @Override
    public void setFeature(String name, boolean value) throws SAXNotRecognizedException{
        if(supportedFeatures.contains(name)){
            if(value)
                features.add(name);
            else
                features.remove(name);

            if(NAMESPACES.equals(name))
                nsFeature = value;
            else if(NAMESPACE_PREFIXES.equals(name))
                nsPrefixesFeature = value;
        }else
            throw new SAXNotRecognizedException(name);
    }

    @Override
    public boolean getFeature(String name) throws SAXNotRecognizedException{
        if(supportedFeatures.contains(name))
            return features.contains(name);
        else
            throw new SAXNotRecognizedException(name);
    }

    /*-------------------------------------------------[ Properties ]---------------------------------------------------*/

    @Override
    public void setProperty(String name, Object value) throws SAXNotRecognizedException, SAXNotSupportedException{
        if(!_setProperty(name, value))
            throw new SAXNotRecognizedException(name);
    }

    @Override
    public Object getProperty(String name) throws SAXNotRecognizedException{
        Object value = _getProperty(name);
        if(value!=null)
            return value;
        else
            throw new SAXNotRecognizedException(name);
    }
}
