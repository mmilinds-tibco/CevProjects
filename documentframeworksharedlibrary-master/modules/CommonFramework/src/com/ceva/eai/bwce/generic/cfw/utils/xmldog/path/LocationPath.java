
package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.Scope;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset.Bool;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset.Count;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset.LocalName;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset.LocationExpression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset.NamespaceURI;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset.NodeSet;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset.PathExpression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset.QualifiedName;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset.Strings;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang.ImpossibleException;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang.Util;
import java.util.ArrayList;
import java.util.List;

public final class LocationPath extends Predicated{
    public static final LocationPath LOCAL_CONTEXT = new LocationPath(Scope.LOCAL, 0);
    public static final LocationPath DOCUMENT_CONTEXT = new LocationPath(Scope.DOCUMENT, 0);
    public static final LocationPath IMPOSSIBLE = new LocationPath(Scope.GLOBAL, 0);

    public final int scope;
    public final Step steps[];
    public boolean pathExpression;

    public LocationPath(int scope, int noOfSteps){
        this.scope = scope;
        steps = new Step[noOfSteps];
    }

    public final List<LocationPath> contexts = new ArrayList<LocationPath>();
    
    public void addToContext(LocationPath path){
        if(!path.pathExpression && path.contexts.size()>0)
            contexts.addAll(path.contexts);
        else
            contexts.add(path);
        if(!path.pathExpression && path.predicateSet.predicate!=null){
            assert predicateSet.predicate==null;
            predicateSet = path.predicateSet;
            path.predicateSet = new PredicateSet();
            
            assert hitExpression==null;
            hitExpression = path.hitExpression;
            path.hitExpression = null;
        }
    }

    public PathExpression.HitExpression hitExpression;
    
    @Override
    public void addPredicate(Expression predicate){
        if(hitExpression==null && !predicateSet.hasPosition){
            boolean hasPosition = predicateSet.hasPosition(predicate);
            if(hasPosition){
                hitExpression = new PathExpression.HitExpression();
                super.addPredicate(hitExpression);
            }
        }
        super.addPredicate(predicate);
    }

    public Expression typeCast(DataType dataType){
        LocationExpression expr = _typeCast(dataType);
        if(contexts.size()>0)
            return new PathExpression(this, expr, false);
        else
            return expr;
    }
    
    private LocationExpression _typeCast(DataType dataType){
        switch(dataType){
            case NODESET:
                return new NodeSet(this);
            case BOOLEAN:
                return new Bool(this);
            case STRINGS:
                return new Strings(this, DataType.STRINGS, true, false);
            case STRING:
                return new Strings(this, DataType.STRING, false, true);
            case NUMBER:
                return new Strings(this, DataType.NUMBER, false, true);
            case NUMBERS:
                return new Strings(this, DataType.NUMBERS, true, false);
            default:
                throw new ImpossibleException("can't type cast locationPath to "+dataType.name());
        }
    }

    public Expression apply(String function){
        LocationExpression expr = _apply(function);
        if(contexts.size()>0)
            return new PathExpression(this, expr, false);
        else
            return expr;
    }
    
    private LocationExpression _apply(String function){
        switch(function.length()){
            case 3:
                if(function.equals("sum"))
                    return new Strings(this, DataType.NUMBER, true, false);
                return null;
            case 4:
                if(function.equals("name"))
                    return new QualifiedName(this);
                return null;
            case 5:
                if(function.equals("count"))
                    return new Count(this);
                return null;
            case 6:
                if(function.equals("string"))
                    return new Strings(this, DataType.STRING, false, true);
                else if(function.equals("number"))
                    return new Strings(this, DataType.NUMBER, false, true);
                return null;
            case 7:
                if(function.equals("boolean"))
                    return new Bool(this);
                else if(function.equals("strings"))
                    return new Strings(this, DataType.STRINGS, true, false);
                return null;
            case 10:
                if(function.equals("local-name"))
                    return new LocalName(this);
                return null;
            case 13:
                if(function.equals("namespace-uri"))
                    return new NamespaceURI(this);
                return null;
            default:
                assert !Util.contains(new String[]{
                        "sum", "name", "count", "string", "number", 
                        "boolean", "strings", "local-name", "namespace-uri"
                        }, function);
                return null;
        }
    }

    @Override
    public String toString(){
        if(steps.length==0)
            return scope==Scope.DOCUMENT ? "/" : "";
        else{
            StringBuilder buff = new StringBuilder();
            for(Step step: steps)
                buff.append('/').append(step);
            return buff.substring(scope==Scope.DOCUMENT ? 0 : 1);
        }
    }
}
