package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.Scope;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Literal;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang.LongTreeMap;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.LocationPath;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class Count extends LocationExpression{
    public Count(LocationPath locationPath){
        super(locationPath, DataType.NUMBER, true, true);
    }

    @Override
    public Object getResult(){
        return locationPath==LocationPath.IMPOSSIBLE ? DataType.ZERO : DataType.ONE;
    }

    @Override
    protected Object getResultItem(Event event){
        return DataType.ONE;
    }

    @Override
    protected Object getResult(LongTreeMap<Object> result){
        if(rawResult)
            return result;
        else
            return Double.valueOf(result.size());
    }

    @Override
    protected String getName(){
        return "count";
    }

    @Override
    public Expression simplify(){
        if(locationPath.scope==Scope.LOCAL && locationPath.steps.length==0) // count(.) is always 1
            return new Literal(DataType.ONE, DataType.NUMBER);
        else
            return super.simplify();
    }
}