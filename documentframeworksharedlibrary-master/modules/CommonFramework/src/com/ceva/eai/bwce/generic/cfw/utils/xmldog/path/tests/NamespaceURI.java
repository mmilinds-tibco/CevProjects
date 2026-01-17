package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.tests;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class NamespaceURI extends Constraint{
    public final String namespaceURI;

    public NamespaceURI(int id, String namespaceURI){
        super(id);
        this.namespaceURI = namespaceURI;
    }

    @Override
    public boolean matches(Event event){
        switch(event.type()){
            case NodeType.ELEMENT:
            case NodeType.ATTRIBUTE:
                return namespaceURI.equals(event.namespaceURI());
            default:
                return false;
        }
    }

    @Override
    public String toString(){
        return String.format("{%s}*", namespaceURI);
    }
}