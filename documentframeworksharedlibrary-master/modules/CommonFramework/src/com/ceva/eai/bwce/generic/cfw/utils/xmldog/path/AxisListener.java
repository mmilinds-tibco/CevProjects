package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.LinkableEvaluation;


@SuppressWarnings("rawtypes")
public abstract class AxisListener<X extends Expression> extends LinkableEvaluation<X>{
    protected AxisListener(X expression, long order){
        super(expression, order);
    }

    public abstract void onHit(EventID eventID);
    public abstract void expired();


    public boolean manuallyExpired;

	public AxisListener nextAxisListener;
}
