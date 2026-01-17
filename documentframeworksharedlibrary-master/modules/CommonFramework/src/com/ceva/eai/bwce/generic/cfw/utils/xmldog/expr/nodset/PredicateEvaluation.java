package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.Scope;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Evaluation;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.LinkableEvaluation;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

@SuppressWarnings({"rawtypes"})
public final class PredicateEvaluation extends LinkableEvaluation<Expression>{
    private final Event event;
    private Object resultItem;
    private final Expression predicate;
    private final Evaluation booleanEvaluation;

    public PredicateEvaluation(Expression expression, long order, Object resultItem, Event event, Expression predicate, Evaluation booleanEvaluation){
        super(expression, order);
        this.resultItem = resultItem;
        this.event = event;
        this.predicate = predicate;
        this.booleanEvaluation = booleanEvaluation;
    }

    @Override
    public void start(){
        if(resultItem instanceof Evaluation){
            Evaluation eval = (Evaluation)resultItem;
            eval.addListener(this);
            eval.start();
        }

        if(booleanEvaluation==null)
            event.addListener(predicate, this);
        else{
            booleanEvaluation.addListener(this);
            booleanEvaluation.start();
        }
    }

    protected Object result;

    @Override
    public void finished(Evaluation evaluation){
        if(evaluation==resultItem)
            resultItem = evaluation.getResult();
        else{
            if(evaluation.getResult()==Boolean.TRUE)
                result = resultItem;
            fireFinished();
        }
    }

    @Override
    protected void fireFinished(){
        super.fireFinished();
        if(resultItem instanceof Evaluation)
            ((Evaluation)resultItem).removeListener(this);
    }

    @Override
    protected void dispose(){
        if(resultItem instanceof Evaluation)
            ((Evaluation)resultItem).removeListener(this);
        else if(nodeSetListener !=null)
            nodeSetListener.discard(order);

        if(booleanEvaluation==null){
            if(predicate.scope()==Scope.DOCUMENT)
                event.removeListener(predicate, this);
        }else
            booleanEvaluation.removeListener(this);
    }

    @Override
    public Object getResult(){
        throw new UnsupportedOperationException();
    }

    public NodeSetListener nodeSetListener;
}
