
package com.ceva.eai.bwce.generic.cfw.utils.xmldog.expr.nodset;

public interface NodeSetListener{
    public void mayHit();
    public void discard(long order);
    public void finished();

    public interface Support{
        public void setNodeSetListener(NodeSetListener nodeSetListener);
    }
}
