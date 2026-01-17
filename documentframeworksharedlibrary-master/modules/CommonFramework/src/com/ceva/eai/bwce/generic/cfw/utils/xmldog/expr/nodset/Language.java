
package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.LocationPath;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class Language extends FirstEventData{
    public Language(){
        super(LocationPath.LOCAL_CONTEXT);
    }

    @Override
    protected Object getResultItem(Event event){
        return event.type()==NodeType.ELEMENT ? event.language() : "";
    }

    @Override
    public String getName(){
        return "language";
    }
}
