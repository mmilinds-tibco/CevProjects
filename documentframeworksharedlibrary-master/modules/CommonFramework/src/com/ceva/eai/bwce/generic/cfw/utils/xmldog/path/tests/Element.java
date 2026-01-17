package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.tests;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class Element extends Constraint{
    public static final Element INSTANCE = new Element();

    private Element(){
        super(ID_ELEMENT);
    }

    @Override
    public boolean matches(Event event){
        return event.type()==NodeType.ELEMENT;
    }

    @Override
    public String toString(){
        return "element()";
    }
}