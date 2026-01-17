package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.Scope;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang.ImpossibleException;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang.LongTreeMap;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;
import java.util.List;

/**
 * Literal Expression knows its result statically.
 * Note the result of any type is supported.
 *
 * All non-literal global expressions are simplified
 * to literal expressions
 *
 */
public final class Literal extends Expression{
    private Object literal;

    public Literal(Object literal, DataType dataType){
        super(Scope.GLOBAL, dataType);
        assert DataType.valueOf(literal)==dataType;
        this.literal = literal;
    }

    @SuppressWarnings({"rawtypes"})
    public void rawResultRequired(){
        if(resultType==DataType.NODESET && literal instanceof List){
            assert ((List)literal).isEmpty();
            literal = new LongTreeMap();
        }
    }
    
    @Override
    public Object getResult(){
        return literal;
    }

    @Override
    public Object getResult(Event event){
        throw new ImpossibleException();
    }

    @Override
    public Expression simplify(){
        return this;
    }

    @Override
    public String toString(){
        if(resultType==DataType.STRING)
            return String.format("'%s'", literal);
        else
            return literal.toString();
    }
}
