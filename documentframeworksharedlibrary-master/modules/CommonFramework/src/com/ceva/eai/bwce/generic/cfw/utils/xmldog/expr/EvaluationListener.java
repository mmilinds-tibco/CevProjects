package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr;

@SuppressWarnings("rawtypes")
public abstract class EvaluationListener{
    public boolean disposed;
    public abstract void finished(Evaluation evaluation);
}
