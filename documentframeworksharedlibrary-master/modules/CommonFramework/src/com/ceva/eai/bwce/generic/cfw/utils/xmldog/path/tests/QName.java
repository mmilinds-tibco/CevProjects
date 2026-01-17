package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.tests;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.xml.ClarkName;

public final class QName extends Constraint{
    public final String namespaceURI;
    public final String localName;

    public QName(int id, String namespaceURI, String localName){
        super(id);
        this.namespaceURI = namespaceURI;
        this.localName = localName;
    }

    @Override
    public boolean matches(Event event){
        switch(event.type()){
            case NodeType.ELEMENT:
            case NodeType.ATTRIBUTE:
                return namespaceURI.equals(event.namespaceURI()) && this.localName.equals(event.localName());
            case NodeType.NAMESPACE:
                return this.localName.equals(event.localName());
            default:
                return false;
        }
    }

    @Override
    public String toString(){
        return ClarkName.valueOf(namespaceURI, localName);
    }
}