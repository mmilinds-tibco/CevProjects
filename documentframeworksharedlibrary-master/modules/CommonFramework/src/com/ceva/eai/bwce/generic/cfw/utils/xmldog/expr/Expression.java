package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.Scope;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public abstract class Expression{
    /**
     * Only doc scope expression have this filed set.
     * All doc level expression in a xmldog instance are
     * assigned unique number sequentially.
     *
     * @see jlibs.xml.sax.dog.XMLDog#addXPath(String)
     * assigns unique sequential id.
     *
     * this id used by:
     *
     * @see jlibs.xml.sax.dog.sniff.Event#listeners
     * array to manage listeners for expression
     *
     * @see jlibs.xml.sax.dog.sniff.Event#results
     * array to manage result for expression
     *
     * @performance
     *      this is introduced to use list instead of map to
     * manage listeners and results by Event for doc scope
     * expressions
     */
    public int id;
    public final DataType resultType;
    protected int scope;

    /**
     * tells whether Event should store the result of this expression
     * Note: this is used only for doc scope expression
     */
    public boolean storeResult;

    public Expression(int scope, DataType resultType){
        this.scope = scope;
        this.resultType = resultType;
    }

    /** @see com.ceva.eai.bwce.generic.cfw.utils.xmldog.Scope */
    public final int scope(){
        return scope;
    }

    /*-------------------------------------------------[ Result ]---------------------------------------------------*/

    /** This method is called only glocal scope expression */
    public abstract Object getResult();

    /**
     * This method is called only non-glocal scope expression.
     * it can return the result if it is possible, otherwize
     * returns Evaluation object.
     */
    public abstract Object getResult(Event event);

    /*-------------------------------------------------[ Simplification ]---------------------------------------------------*/

    /**
     * returns simplified expression which peforms better.
     * if no simpliciation possible it simply returns current expression.
     *
     * default implementation promotes global-scoped expressions to literal
     */
    public Expression simplify(){
        return scope==Scope.GLOBAL ? new Literal(getResult(), resultType) : this;
    }

    /*-------------------------------------------------[ XPath ]---------------------------------------------------*/

    /**
     * only user given have xpath set.
     */
    protected String xpath;

    public final void setXPath(String xpath){
        this.xpath = xpath;
    }

    public final String getXPath(){
        return xpath;
    }
}
