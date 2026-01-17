package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.NodeItem;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset.PathExpression;
import java.util.List;

@SuppressWarnings({"rawtypes", "unchecked"})
public abstract class InstantEvaluationListener extends EvaluationListener{
    public abstract void onNodeHit(Expression expression, NodeItem nodeItem);

    public abstract void finishedNodeSet(Expression expression);
    public abstract void onResult(Expression expression, Object result);

    @Override
    public final void finished(Evaluation evaluation){
        Expression expression = evaluation.expression;
        if(expression.getXPath()==null)
            return;

        Object result = evaluation.getResult();
        boolean isNodeSet;
        if(expression.resultType==DataType.NODESET){
            if(expression instanceof PathExpression)
                isNodeSet = !((PathExpression)expression).forEach;
            else
                isNodeSet = true;
        }else
            isNodeSet = false;

        if(result==null){
            finishedNodeSet(expression);
        }else{
            if(isNodeSet){
                for(NodeItem nodeItem: (List<NodeItem>)result)
                    onNodeHit(expression, nodeItem);
                finishedNodeSet(expression);
            }else
                onResult(expression, result);
        }
    }
}
