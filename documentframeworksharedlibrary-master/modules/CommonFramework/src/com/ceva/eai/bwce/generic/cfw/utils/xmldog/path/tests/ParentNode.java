package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.tests;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class ParentNode extends Constraint{
    public static final ParentNode INSTANCE = new ParentNode();

    private ParentNode(){
        super(ID_PARENTNODE);
    }

    @Override
    public boolean matches(Event event){
        switch(event.type()){
            case NodeType.DOCUMENT:
            case NodeType.ELEMENT:
                return true;
            default:
                return false;
        }
    }

    @Override
    public String toString(){
        return "pnode()";
    }
}