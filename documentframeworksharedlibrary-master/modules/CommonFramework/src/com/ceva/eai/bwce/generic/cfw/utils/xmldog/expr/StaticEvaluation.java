package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr;

@SuppressWarnings("rawtypes")
public class StaticEvaluation<X extends Expression> extends Evaluation<X>{
    public StaticEvaluation(X expression, long order, Object result){
        super(expression, order);
        this.result = result;
    }

    @Override
    public void start(){
        fireFinished();
    }

    private Object result;
    @Override
    public Object getResult(){
        return result;
    }

    @Override
    public void finished(Evaluation evaluation){}
}
