package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;

public class PositionalPredicate{
    public final Expression predicate;
    public final int position;
    public final int last;

    public PositionalPredicate next;

    public PositionalPredicate(Expression predicate, int position, int last){
        this.predicate = predicate;
        this.position = position;
        this.last = last;
    }
}
