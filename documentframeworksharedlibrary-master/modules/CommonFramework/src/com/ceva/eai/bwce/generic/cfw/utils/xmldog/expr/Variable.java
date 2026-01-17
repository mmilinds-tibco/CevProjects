package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.Scope;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang.ImpossibleException;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;
import javax.xml.namespace.QName;
import javax.xml.xpath.XPathVariableResolver;

public final class Variable extends Expression{
    public final XPathVariableResolver variableResolver;
    public final QName qname;

    public Variable(XPathVariableResolver variableResolver, QName qname){
        super(Scope.DOCUMENT, DataType.PRIMITIVE);
        this.variableResolver = variableResolver;
        this.qname = qname;
    }

    @Override
    public Object getResult(){
        throw new ImpossibleException();
    }

    @Override
    public Object getResult(Event event){
        return variableResolver.resolveVariable(qname);
    }

    @Override
    public String toString(){
        return '$'+ qname.toString();
    }
}
