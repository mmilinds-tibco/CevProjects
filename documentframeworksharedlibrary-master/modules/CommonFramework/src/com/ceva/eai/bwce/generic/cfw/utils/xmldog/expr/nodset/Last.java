package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

public final class Last extends Positional{
    public Last(){
        super(false);
    }

    @Override
    public String toString(){
        return "last()";
    }
}
