package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.tests;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class PI extends Constraint{
    public static final PI INSTANCE = new PI();

    private PI(){
        super(ID_PI);
    }

    @Override
    public boolean matches(Event event){
        return event.type()==NodeType.PI;
    }

    @Override
    public String toString(){
        return "processing-instruction()";
    }
}