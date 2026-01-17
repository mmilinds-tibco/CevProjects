package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.func;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.DataType;

/**
 * PeekingFunction is a function which can evaluate its results before all its arguments are known.
 * Note that such prediction might be possible only in some cases.
 * For example:
 *      Any arthimetic operation whose one operand is infinity always returns infinity
 *
 */
public abstract class PeekingFunction extends Function{
    protected PeekingFunction(String name, DataType resultType, boolean varArgs, DataType... memberTypes){
        super(name, resultType, varArgs, memberTypes);
    }

    protected PeekingFunction(String name, DataType resultType, boolean varArgs, int mandatory, DataType... memberTypes){
        super("", name, resultType, varArgs, mandatory, memberTypes);
    }

    /**
     * After each member result is evaluated, this method is called.
     * Returns result(non-null), if the function can be evaluated.
     */
    protected abstract Object onMemberResult(int index, Object result);
}
