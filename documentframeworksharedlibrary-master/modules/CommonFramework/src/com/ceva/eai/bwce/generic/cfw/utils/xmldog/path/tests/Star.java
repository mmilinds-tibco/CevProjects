package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.tests;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class Star extends Constraint{
    public static final Star INSTANCE = new Star();

    private Star(){
        super(ID_STAR);
    }

    @Override
    public boolean matches(Event event){
        int type = event.type();
        return type==NodeType.ELEMENT || type==NodeType.ATTRIBUTE || type==NodeType.NAMESPACE;
    }

    @Override
    public String toString(){
        return "*";
    }
}
