package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class ExactPosition extends Positional{
    public final int pos;

    public ExactPosition(int pos){
        super(DataType.BOOLEAN, true);
        this.pos = pos;
    }

    @Override
    public Object getResult(Event event){
        if(predicate==null)
            return event.positionTrackerStack.peekFirst().position==pos;
        else
            return super.getResult(event);
    }

    @Override
    protected Object translate(Double result){
        return result.intValue()==pos;
    }

    @Override
    public String toString(){
        return String.format("exact-position(%d)", pos);
    }
}
