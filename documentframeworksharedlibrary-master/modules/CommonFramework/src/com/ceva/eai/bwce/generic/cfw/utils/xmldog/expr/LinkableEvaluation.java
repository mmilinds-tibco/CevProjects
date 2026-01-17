package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr;

@SuppressWarnings("rawtypes")
public abstract class LinkableEvaluation<X extends Expression> extends Evaluation<X>{
    public LinkableEvaluation previous, next;
    
    public LinkableEvaluation(X expression, long order){
        super(expression, order);
    }
}
