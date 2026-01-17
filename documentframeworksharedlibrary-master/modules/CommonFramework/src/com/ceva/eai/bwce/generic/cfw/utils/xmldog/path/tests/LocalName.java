package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.tests;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public class LocalName extends Constraint{
    public final String localName;

    public LocalName(int id, String localName){
        super(id);
        this.localName = localName;
    }

    @Override
    public boolean matches(Event event){
        switch(event.type()){
            case NodeType.ELEMENT:
            case NodeType.ATTRIBUTE:
                return localName.equals(event.localName());
            default:
                return false;
        }
    }

    @Override
    public String toString(){
        return String.format("{*}%s", localName);
    }
}