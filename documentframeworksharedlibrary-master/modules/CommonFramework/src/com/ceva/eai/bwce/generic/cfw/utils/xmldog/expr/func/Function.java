package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.func;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.lang.Util;

public abstract class Function{
    public final String namespace;
    public final String name;
    public final DataType resultType;
    public final DataType memberTypes[];
    public final boolean varArgs;

    /**
     * tells how many arguments from beginning are mandatory.
     * in case varArgs is :
     *      o false: varArgs==membterTypes.lenth
     *      o true: varArgs==memberTypes.length or varArgs==memberTypes.length-1 
     */
    public final int mandatory;

    protected Function(String name, DataType resultType, boolean varArgs, DataType... memberTypes){
        this("", name, resultType, varArgs, memberTypes.length, memberTypes);
    }

    protected Function(String namespace, String name, DataType resultType, boolean varArgs, DataType... memberTypes){
        this(namespace, name, resultType, varArgs, memberTypes.length, memberTypes);
    }

    protected Function(String namespace, String name, DataType resultType, boolean varArgs, int mandatory, DataType... memberTypes){
        this.namespace = namespace;
        this.name = name;
        this.resultType = resultType;
        this.memberTypes = memberTypes;
        this.varArgs = varArgs;
        this.mandatory = mandatory;
    }

    public final boolean canAccept(int noOfMembers){
        return noOfMembers>=mandatory && (varArgs || noOfMembers<=memberTypes.length);
    }

    public final DataType memberType(int i){
        return i<memberTypes.length ? memberTypes[i] : memberTypes[memberTypes.length-1];
    }

    public abstract Object evaluate(Object... args);

    private static final String operators[] = { "+", "-", "*", "div", "mod", "and", "or", "|", "=", "!=", ">", ">=", "<", "<=" };
    public final boolean isOperator(){
        return Util.indexOf(operators, name)!=-1;
    }
}
