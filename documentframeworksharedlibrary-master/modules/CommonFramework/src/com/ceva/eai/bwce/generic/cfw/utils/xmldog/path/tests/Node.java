package com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.tests;

import com.ceva.eai.bwce.generic.cfw.utils.xmldog.path.Constraint;
import com.ceva.eai.bwce.generic.cfw.utils.xmldog.sniff.Event;

public final class Node extends Constraint{
    public static final Node INSTANCE = new Node();

    private Node(){
        super(ID_NODE);
    }

    @Override
    public boolean matches(Event event){
        return true;
    }

    @Override
    public String toString(){
        return "node()";
    }
}