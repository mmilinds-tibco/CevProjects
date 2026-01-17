package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang.LongTreeMap;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.LocationPath;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;
import java.util.ArrayList;

@SuppressWarnings("rawtypes")
public abstract class LocationExpression extends Expression{
    public boolean rawResult;
    public final LocationPath locationPath;
    public final boolean many;
    public final boolean first;

    public LocationExpression(LocationPath locationPath, DataType resultType, boolean many, boolean first){
        this(locationPath.scope, locationPath, resultType, many, first);
    }

    public LocationExpression(int scope, LocationPath locationPath, DataType resultType, boolean many, boolean first){
        super(scope, resultType);
        this.locationPath = locationPath;
        this.many = many;
        this.first = first;
    }

    @Override
    public Object getResult(Event event){
        if(locationPath.steps.length==0)
            return getResultItem(event);
        else
            return new LocationEvaluation(this, 0, event, event.getID());
    }

    protected abstract Object getResultItem(Event event);

    protected Object getResult(LongTreeMap<Object> result){
        if(rawResult)
            return result;
        
        switch(resultType){
            case NODESET:
            case STRINGS:
            case NUMBERS:
                if(xpath==null)
                    return result.values();
                else
                    return new ArrayList<Object>(result.values());
            case NUMBER:
                double d = 0;
                for(LongTreeMap.Entry entry=result.firstEntry(); entry!=null; entry=entry.next())
                    d += (Double)entry.value;
                return d;
            case BOOLEAN:
                return !result.isEmpty();
            default:
                if(result.isEmpty())
                    return resultType.defaultValue;
                else
                    return result.firstEntry().value;
        }
    }

    protected abstract String getName();

    @Override
    public final String toString(){
        return String.format("%s(%s)", getName(), locationPath);
    }
}
