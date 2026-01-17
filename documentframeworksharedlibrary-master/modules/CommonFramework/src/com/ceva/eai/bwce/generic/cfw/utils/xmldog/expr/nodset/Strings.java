package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Evaluation;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Literal;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang.ImpossibleException;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.LocationPath;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class Strings extends LocationExpression{
    public Strings(LocationPath locationPath, DataType resultType, boolean many, boolean first){
        super(locationPath, resultType, many, first);
    }

    @Override
    public final Object getResult(){
        return resultType.defaultValue;
    }

    @Override
    protected final Object getResultItem(Event event){
        switch(event.type()){
            case NodeType.DOCUMENT:
            case NodeType.ELEMENT:
                StringEvaluation stringEvaluation = event.stringEvaluation;
                if(stringEvaluation==null || stringEvaluation.order!=event.order())
                    return event.stringEvaluation = new StringEvaluation(this, event);
                else
                    return new DelegatingEvaluation(this, event.order(), stringEvaluation);
            default:
                if(resultType==DataType.NUMBER || resultType==DataType.NUMBERS){
                    try{
                        return Double.parseDouble(event.value());
                    }catch(NumberFormatException ex){
                        return Double.NaN;
                    }
                }else
                    return event.value();
        }
    }

    @Override
    protected String getName(){
        switch(resultType){
            case STRING:
                return "string";
            case STRINGS:
                return "strings";
            case NUMBER:
                return many ? "sum" : "number";
            case NUMBERS:
                return "numbers";
            default:
                throw new ImpossibleException();
        }
    }

    @Override
    public final Expression simplify(){
        if(locationPath==LocationPath.IMPOSSIBLE)
            return new Literal(resultType.defaultValue, resultType);
        else
            return this;
    }
}

@SuppressWarnings("rawtypes")
final class DelegatingEvaluation extends Evaluation<Strings>{
    private StringEvaluation delegate;
    protected DelegatingEvaluation(Strings expression, long order, StringEvaluation delegate){
        super(expression, order);
        this.delegate = delegate;
        delegate.addListener(expression, this);
    }

    @Override
    public void start(){}

    private Object result;

    @Override
    public Object getResult(){
        return result;
    }

    @Override
    public void finished(Evaluation evaluation){
        result = evaluation.getResult();
        fireFinished();
    }

    @Override
    protected void dispose(){
        delegate.removeListener(expression, this);
    }
}