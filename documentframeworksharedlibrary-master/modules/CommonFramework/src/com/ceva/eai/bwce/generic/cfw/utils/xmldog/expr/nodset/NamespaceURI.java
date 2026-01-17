package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Literal;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Axis;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.LocationPath;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Step;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.tests.PITarget;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class NamespaceURI extends FirstEventData{
    public NamespaceURI(LocationPath locationPath){
        super(locationPath);
    }

    @Override
    protected Object getResultItem(Event event){
        return event.namespaceURI();
    }

    @Override
    protected String getName(){
        return "namespace-uri";
    }

    @Override
    public Expression simplify(){
        if(locationPath.steps.length>0){
            Step lastStep = locationPath.steps[locationPath.steps.length-1];
            // for ::text(), ::processing-instruction() and namespace::, namespace-uri() is empty
            int id = lastStep.constraint.id;
            if(id==Constraint.ID_TEXT || id==Constraint.ID_PI || lastStep.constraint instanceof PITarget
                    || lastStep.axis==Axis.NAMESPACE)
                return new Literal("", DataType.STRING);
        }
        return super.simplify();
    }
}