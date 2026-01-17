package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.tests;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class Comment extends Constraint{
    public static final Comment INSTANCE = new Comment();

    private Comment(){
        super(ID_COMMENT);
    }

    @Override
    public boolean matches(Event event){
        return event.type()==NodeType.COMMENT;
    }

    @Override
    public String toString(){
        return "comment()";
    }
}
