package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Literal;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.LocationPath;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class QualifiedName extends FirstEventData{
    public QualifiedName(LocationPath locationPath){
        super(locationPath);
    }

    @Override
    protected Object getResultItem(Event event){
        return event.qualifiedName();
    }

    @Override
    protected String getName(){
        return "name";
    }

    @Override
    public Expression simplify(){
        if(locationPath.steps.length>0){
            // for ::text(), name() is empty
            if(locationPath.steps[locationPath.steps.length-1].constraint.id==Constraint.ID_TEXT)
                return new Literal("", DataType.STRING);
        }
        return super.simplify();
    }
}