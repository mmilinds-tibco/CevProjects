package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;

public class Predicated{
    public PredicateSet predicateSet = new PredicateSet();

    public void setPredicate(Predicated predicated){
        this.predicateSet = predicated.predicateSet;
    }

    public void addPredicate(Expression predicate){
        predicateSet.setPredicate(predicate);
    }
}
