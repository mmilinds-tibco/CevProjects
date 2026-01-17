package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.tests;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class PITarget extends Constraint{
    public final String target;

    public PITarget(int id, String target){
        super(id);
        this.target = target;
    }

    @Override
    public boolean matches(Event event){
        return event.type()==NodeType.PI && target.equals(event.localName());
    }

    @Override
    public String toString(){
        return String.format("processing-instruction('%s')", target);
    }
}
