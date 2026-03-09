package com.dfsanalyzer.model.dfs;

import com.dfsanalyzer.model.Edge;
import com.dfsanalyzer.model.Node;

/**
 * Encapsula un momento o transición en el algoritmo DFS.
 * Permite al Controlador iterar por el algoritmo visualmente sin bloquear el hilo.
 */
public class DFSEvent {

    public enum EventType {
        ALGORITHM_START,
        VISIT_NODE,            // El nodo se vuelve GRIS y obtiene su tiempo 'd'
        EVALUATE_EDGE,         // Evaluando una arista
        CLASSIFY_EDGE_TREE,    // Clasificada como ÁRBOL
        CLASSIFY_EDGE_BACK,    // Clasificada como RETROCESO
        CLASSIFY_EDGE_FORWARD, // Clasificada como AVANCE
        CLASSIFY_EDGE_CROSS,   // Clasificada como CRUZADA
        FINISH_NODE,           // El nodo se vuelve NEGRO y obtiene su tiempo 'f'
        ALGORITHM_END
    }

    private final EventType type;
    
    private final Node relatedNode;
    private final Edge relatedEdge;
    private final String description;
    private final int globalTimeSnapshot;

    public DFSEvent(EventType type, String description, int timeSnapshot) {
        this(type, null, null, description, timeSnapshot);
    }

    public DFSEvent(EventType type, Node node, String description, int timeSnapshot) {
        this(type, node, null, description, timeSnapshot);
    }
    
    public DFSEvent(EventType type, Edge edge, String description, int timeSnapshot) {
        this(type, null, edge, description, timeSnapshot);
    }
    
    public DFSEvent(EventType type, Node node, Edge edge, String description, int timeSnapshot) {
        this.type = type;
        this.relatedNode = node;
        this.relatedEdge = edge;
        this.description = description;
        this.globalTimeSnapshot = timeSnapshot;
    }

    public EventType getType() { return type; }
    public Node getRelatedNode() { return relatedNode; }
    public Edge getRelatedEdge() { return relatedEdge; }
    public String getDescription() { return description; }
    public int getGlobalTimeSnapshot() { return globalTimeSnapshot; }

    @Override
    public String toString() {
        return "[" + globalTimeSnapshot + "] " + description;
    }
}
