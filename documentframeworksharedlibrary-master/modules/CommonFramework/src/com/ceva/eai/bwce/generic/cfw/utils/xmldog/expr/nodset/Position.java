package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class Position extends Positional{
    public Position(){
        super(true);
    }

    @Override
    public Object getResult(Event event){
        if(predicate==null)
            return (double)event.positionTrackerStack.peekFirst().position;
        else
            return super.getResult(event);
    }

    @Override
    public String toString(){
        return "position()";
    }
}