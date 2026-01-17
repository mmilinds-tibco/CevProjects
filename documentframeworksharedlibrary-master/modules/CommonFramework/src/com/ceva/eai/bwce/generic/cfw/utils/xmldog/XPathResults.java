package com.ceva.eai.bwce.generic.cfw.utils.xmldog;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Evaluation;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.EvaluationListener;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.Expression;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;
import java.io.PrintStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import javax.xml.namespace.NamespaceContext;

@SuppressWarnings("rawtypes")
public class XPathResults extends EvaluationListener{
    private Event event;
    private Map<Expression, Object> results = new HashMap<Expression, Object>();

    public XPathResults(Event event){
        this.event = event;
    }

    @Override
    public void finished(Evaluation evaluation){
        results.put(evaluation.expression, evaluation.getResult());
    }

    public NamespaceContext getNamespaceContext(){
        return event.getNamespaceContext();
    }

    public Object getResult(Expression expr){
        return results.get(expr);
    }

    /*-------------------------------------------------[ Printing ]---------------------------------------------------*/

    public static void print(PrintStream out, String xpath, Object result){
        out.printf("XPath: %s%n", xpath);
        print(out, result, 2);
    }

    private static void printIndent(PrintStream out, int indent){
        for(int i=0; i<indent; i++)
            out.print(" ");
    }
    
    private static void print(PrintStream out, Object result, int indent){
        if(result instanceof Collection){
            int i = 0;
            Collection c = (Collection)result;

            String format = "%0"+String.valueOf(c.size()).length()+"d: %s%n";
            for(Object item: c){
                if(item instanceof Collection){
                    printIndent(out, indent);
                    out.println("[");
                    print(out, item, indent+2);
                    printIndent(out, indent);
                    out.println("]");
                }else{
                    printIndent(out, indent);
                    out.printf(format, ++i, item);
                }
            }
        }else{
            printIndent(out, indent);
            if(result instanceof NodeItem)
                ((NodeItem)result).printTo(out);
            else
                out.print(result);
            out.println();
        }
    }

    public void printResult(PrintStream out, Expression expr){
        print(out, expr.getXPath(), getResult(expr));
    }

    public void print(Iterable<Expression> expressions, PrintStream out){
        for(Expression expr: expressions){
            print(out, expr.getXPath(), getResult(expr));
            out.println();
        }
    }
}
