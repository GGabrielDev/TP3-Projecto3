package com.dfsanalyzer.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Representa un vértice/nodo en el grafo.
 */
public class Node implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum NodeState {
        WHITE,
        GRAY,
        BLACK
    }

    private final String id;
    private NodeState state;
    
    // Tiempos del DFS
    private int d; // Tiempo de descubrimiento
    private int f; // Tiempo de finalización

    // Coordenadas lógicas para la vista UI
    private double x;
    private double y;

    public Node(String id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
        resetDFSState();
    }

    /**
     * Reinicia las propiedades del DFS conservando la identidad y posición.
     */
    public void resetDFSState() {
        this.state = NodeState.WHITE;
        this.d = 0;
        this.f = 0;
    }

    public String getId() { return id; }
    public NodeState getState() { return state; }
    public void setState(NodeState state) { this.state = state; }
    public int getD() { return d; }
    public void setD(int d) { this.d = d; }
    public int getF() { return f; }
    public void setF(int f) { this.f = f; }
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Node node = (Node) o;
        return id.equals(node.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Node(" + id + ")";
    }
}
