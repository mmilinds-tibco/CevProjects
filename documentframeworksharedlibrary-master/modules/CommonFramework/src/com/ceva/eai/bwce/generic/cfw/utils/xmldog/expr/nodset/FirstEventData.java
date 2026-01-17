package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Literal;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.LocationPath;

public abstract class FirstEventData extends LocationExpression{
    public FirstEventData(LocationPath locationPath){
        super(locationPath.scope, locationPath, DataType.STRING, false, true);
    }

    @Override
    public final Object getResult(){
        return "";
    }

    @Override
    public Expression simplify(){
        Expression expr = super.simplify();
        if(expr!=this)
            return expr;

        if(locationPath.steps.length>0){
            // for text() and comment(), namespace-uri(), local-name(), name() is empty
            int id = locationPath.steps[locationPath.steps.length-1].constraint.id;
            if(id==Constraint.ID_TEXT || id==Constraint.ID_COMMENT)
                return new Literal("", DataType.STRING);
        }
        return this;
    }
}