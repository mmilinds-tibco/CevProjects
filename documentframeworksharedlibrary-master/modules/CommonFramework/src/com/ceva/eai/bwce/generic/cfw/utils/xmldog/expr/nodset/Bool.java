package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.Scope;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Literal;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.LocationPath;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class Bool extends LocationExpression{
    public Bool(LocationPath locationPath){
        super(locationPath.scope, locationPath, DataType.BOOLEAN, false, false);
    }

    @Override
    public Object getResult(){
        return locationPath==LocationPath.IMPOSSIBLE ? Boolean.FALSE : Boolean.TRUE;
    }

    @Override
    protected Object getResultItem(Event event){
        return Boolean.TRUE;
    }

    @Override
    protected String getName(){
        return "boolean";
    }

    @Override
    public Expression simplify(){
        if(locationPath.scope==Scope.LOCAL && locationPath.steps.length==0)
            return new Literal(Boolean.TRUE, DataType.BOOLEAN);
        else
            return super.simplify();
    }
}