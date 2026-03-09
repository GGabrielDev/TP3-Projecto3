package com.dfsanalyzer.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Representa una arista dirigida en el grafo.
 */
public class Edge implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum EdgeType {
        UNCLASSIFIED, // Estado inicial por defecto
        TREE,         // Descubre un nuevo nodo BLANCO
        BACK,         // Lleva a un nodo ancestro GRIS
        FORWARD,      // Lleva a un nodo descendiente NEGRO
        CROSS         // Lleva a un nodo cruzado NEGRO
    }

    private final Node source;
    private final Node destination;
    private EdgeType type;

    public Edge(Node source, Node destination) {
        if (source == null || destination == null) {
            throw new IllegalArgumentException("Source and Destination cannot be null");
        }
        this.source = source;
        this.destination = destination;
        this.type = EdgeType.UNCLASSIFIED;
    }

    public void resetDFSState() {
        this.type = EdgeType.UNCLASSIFIED;
    }
    public Node getSource() { return source; }
    public Node getDestination() { return destination; }
    
    public EdgeType getType() { return type; }
    public void setType(EdgeType type) { this.type = type; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Edge edge = (Edge) o;
        return source.equals(edge.source) && destination.equals(edge.destination);
    }

    @Override
    public int hashCode() {
        return Objects.hash(source, destination);
    }
    
    @Override
    public String toString() {
        return source.getId() + " -> " + destination.getId() + " (" + type + ")";
    }
}
