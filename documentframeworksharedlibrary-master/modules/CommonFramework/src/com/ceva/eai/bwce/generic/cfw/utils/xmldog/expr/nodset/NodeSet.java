package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeItem;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang.LongTreeMap;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.LocationPath;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;
import java.util.Collections;

@SuppressWarnings("rawtypes")
public final class NodeSet extends LocationExpression{
    public NodeSet(LocationPath locationPath){
        super(locationPath.scope, locationPath, DataType.NODESET, true, false);
    }

    @Override
    public Object getResult(){
        assert locationPath==LocationPath.IMPOSSIBLE;
        return rawResult ? new LongTreeMap() : Collections.EMPTY_LIST;
    }

    @Override
    protected Object getResultItem(Event event){
        return event.nodeItem();
    }

    @Override
    public Object getResult(Event event){
        if(locationPath.steps.length==0){
            NodeItem nodeItem = event.nodeItem();
            if(rawResult){
                LongTreeMap<NodeItem> result = new LongTreeMap<NodeItem>();
                result.put(nodeItem.order, nodeItem);
                return result;
            }else
                return Collections.singletonList(nodeItem);
        }else
            return super.getResult(event);
    }

    @Override
    protected String getName(){
        return "nodeset";
    }
}
