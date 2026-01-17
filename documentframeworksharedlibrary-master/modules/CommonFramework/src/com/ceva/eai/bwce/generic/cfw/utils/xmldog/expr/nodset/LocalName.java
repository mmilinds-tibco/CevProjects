package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.LocationPath;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class LocalName extends FirstEventData{
    public LocalName(LocationPath locationPath){
        super(locationPath);
    }

    @Override
    protected Object getResultItem(Event event){
        return event.localName();
    }

    @Override
    protected String getName(){
        return "local-name";
    }
}