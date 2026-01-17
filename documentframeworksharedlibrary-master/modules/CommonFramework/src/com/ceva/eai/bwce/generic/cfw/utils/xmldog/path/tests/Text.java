package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.tests;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

/**
 */
public final class Text extends Constraint{
    public static final Text INSTANCE = new Text();

    private Text(){
        super(ID_TEXT);
    }

    @Override
    public boolean matches(Event event){
        return event.type()==NodeType.TEXT;
    }

    @Override
    public String toString(){
        return "text()";
    }
}