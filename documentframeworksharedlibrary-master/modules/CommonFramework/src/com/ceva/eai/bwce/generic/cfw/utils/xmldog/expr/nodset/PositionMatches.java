package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Evaluation;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.EvaluationListener;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang.LongTreeMap;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.PositionalPredicate;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

@SuppressWarnings("rawtypes")
public final class PositionMatches extends EvaluationListener{
    final Expression predicate;
    final int positionListenerCount;
    final LongTreeMap<PositionalListeners> map = new LongTreeMap<PositionalListeners>();
    PositionMatches next;

    PositionalEvaluation lastListenerHead, lastListenerTail;

    PositionMatches(PositionalPredicate positionalPredicate){
        predicate = positionalPredicate.predicate;
        positionListenerCount = positionalPredicate.position;
    }

    PositionalListeners listeners;
    public void addEvaluation(Event event){
        Object result = event.evaluate(predicate);
        if(result!=null)
            listeners = new PositionalListeners(event.order(), (Boolean)result, positionListenerCount);
        else{
            listeners = new PositionalListeners(event.evaluation, positionListenerCount);
            event.evaluation.addListener(this);
        }

        map.put(event.order(), listeners);
    }

    public void startEvaluation(){
        if(listeners.evaluation!=null)
            listeners.evaluation.start();
        else
            finished(listeners.order, listeners.result);
    }

    private int position = 0;
    private boolean expired;

    public void expired(){
        expired = true;
        if(lastListenerHead!=null)
            checkLast();
    }

    private void checkLast(){
        if(expired && map.isEmpty()){
            Double last = (double)position;
            for(PositionalEvaluation eval=lastListenerHead; eval!=null; eval=eval.next)
                eval.setResult(last);
            lastListenerHead = lastListenerTail = null;
        }
    }

    @Override
    public void finished(Evaluation evaluation){
        finished(evaluation.order, (Boolean)evaluation.getResult());
    }

    private void finished(long order, boolean accept){
        if(accept)
            map.get(order).result = Boolean.TRUE;
        else
            map.remove(order).setPosition(Double.NaN);

        while(!map.isEmpty()){
            LongTreeMap.Entry<PositionalListeners> entry = map.firstEntry();
            if(entry.value.result==Boolean.TRUE){
                position++;
                map.deleteEntry(entry);
                entry.value.setPosition((double)position);
            }else
                return;
        }
        if(lastListenerHead!=null)
            checkLast();
    }

    public void dispose(){
        for(LongTreeMap.Entry<PositionalListeners> entry=map.firstEntry(); entry!=null; entry=entry.next())
            entry.value.evaluation.removeListener(this);
        map.clear();
    }
}

@SuppressWarnings("rawtypes")
final class PositionalListeners{
    Evaluation evaluation;
    public long order;
    public Boolean result;

    private final PositionalEvaluation posListeners[];
    private int listenerCount;

    PositionalListeners(Evaluation evaluation, int listenerCount){
        posListeners = new PositionalEvaluation[listenerCount];
        order = evaluation.order;
        this.evaluation = evaluation;
    }

    PositionalListeners(long order, Boolean result, int listenerCount){
        posListeners = new PositionalEvaluation[listenerCount];
        this.order = order;
        this.result = result;
    }

    public void addListener(PositionalEvaluation listener){
        posListeners[listenerCount++] = listener;
    }

    public void removeListener(PositionalEvaluation listener){
        for(int i=0, len=listenerCount; i<len; i++){
            if(posListeners[i]==listener){
                posListeners[i] = null;
                return;
            }
        }
    }

    public void setPosition(Double position){
        for(int i=0; i<listenerCount; i++){
            PositionalEvaluation peval = posListeners[i];
            if(peval!=null && !peval.disposed)
                peval.setResult(position);
        }
    }
}