package com.ceva.eai.bwce.generic.cfw.converter.format;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class EntityCleaner {
    /**
     * @param document document to clean
     */
    public Document clean(Document document) {
        Node node = this.getNextNode(document);
        
        while (node != null) {
            if (node.getNodeType() == Node.ENTITY_REFERENCE_NODE) {
                this.copyReferenceNodes(node);
            }
            
            node = this.getNextNode(node);
        }
        
        return document;
    }
    
    /**Inserts the given Node behind the reference Node
     * @param newChild New Child to insert
     * @param refChild Reference Nosde to insert new Node behind
     */
    protected void insertBehind(Node newChild, Node refChild) {
        //reference node is last node
        if (refChild.getParentNode().getLastChild().equals(refChild)) {
            refChild.getParentNode().appendChild(newChild);
        } else {
            refChild.getParentNode()
            .insertBefore(newChild, refChild.getNextSibling());
        }
    }
    
    /**Copies the clones below the reference nodes BEHIND the reference
     * @param referenceNode Node that is a entity reference node
     */
    protected void copyReferenceNodes(Node referenceNode) {
        Node lastNode = referenceNode;
        
        NodeList nodeList = referenceNode.getChildNodes();
        
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node newNode = nodeList.item(i).cloneNode(true);
            this.insertBehind(newNode, lastNode);
            lastNode = newNode;
        }
    }
    
    /**Returns the next node behind the given node.
     * @param node Node to start the search
     * @return null, if the document node is reached
     */
    protected Node getNextNode(Node node) {
        if (node.hasChildNodes() &&
        (node.getNodeType() != Node.ENTITY_REFERENCE_NODE)) {
            return (node.getFirstChild());
        }
        
        while (node.getParentNode().getLastChild().equals(node)) {
            if (node.getParentNode().getNodeType() == Node.DOCUMENT_NODE) {
                return null;
            }
            
            node = node.getParentNode();
        }
        
        return (node.getNextSibling());
    }
}