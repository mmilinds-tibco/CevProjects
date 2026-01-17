package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path;

public class Step extends Predicated{
    public final int axis;
    public final Constraint constraint;

    public Step(int axis, Constraint constraint){
        this.axis = axis;
        this.constraint = constraint;
    }

    @Override
    public String toString(){
        if(predicateSet.predicate==null)
            return String.format("%s::%s", Axis.names[axis], constraint);
        else{
            StringBuilder buff = new StringBuilder();
            for(PositionalPredicate positionPredicate=predicateSet.headPositionalPredicate; positionPredicate!=null; positionPredicate=positionPredicate.next)
                buff.append('[').append(positionPredicate.predicate).append(']');
            return String.format("%s::%s%s[%s]", Axis.names[axis], constraint, buff, predicateSet.predicate);
        }
    }
}
