package com.dfsanalyzer.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Representa un Grafo Dirigido mapeando un Nodo a sus Aristas salientes.
 */
public class Graph implements Serializable {
    private static final long serialVersionUID = 1L;

    // Lista de Adyacencia Ordenada: LinkedHashMap preserva el orden de inserción
    private final Map<Node, List<Edge>> adjacencyList;

    public Graph() {
        this.adjacencyList = new LinkedHashMap<>();
    }

    /**
     * Añade un nuevo nodo al grafo si no existe.
     * @param node Nodo a añadir
     * @return true si fue añadido, false si ya existía
     */
    public boolean addNode(Node node) {
        if (!adjacencyList.containsKey(node)) {
            adjacencyList.put(node, new ArrayList<>());
            return true;
        }
        return false;
    }

    /**
     * Añade una arista dirigida de origen a destino.
     * Crea los nodos implícitamente si no existen.
     * @param edge Arista a añadir
     */
    public void addEdge(Edge edge) {
        Node src = edge.getSource();
        Node dst = edge.getDestination();
        
        addNode(src);
        addNode(dst);
        
        // Prevenir aristas duplicadas
        if (!adjacencyList.get(src).contains(edge)) {
            adjacencyList.get(src).add(edge);
        }
    }

    /**
     * Elimina una arista del grafo.
     * @param edge Arista a eliminar
     * @return true si se eliminó con éxito
     */
    public boolean removeEdge(Edge edge) {
        if (edge == null) return false;
        List<Edge> edgesFromSrc = adjacencyList.get(edge.getSource());
        if (edgesFromSrc != null) {
            return edgesFromSrc.remove(edge);
        }
        return false;
    }

    /**
     * Elimina un nodo en su totalidad del Grafo.
     * Limpia la lista de adyacencia para prevenir aristas entrantes colgantes.
     * @param node Nodo a eliminar
     * @return true si el nodo fue encontrado y eliminado
     */
    public boolean removeNode(Node node) {
        if (node == null || !adjacencyList.containsKey(node)) {
            return false;
        }

        // 1. Eliminar el nodo y sus aristas salientes al instante
        adjacencyList.remove(node);

        // 2. Limpiar todas las aristas ENTRANTES que apuntaban a este nodo
        for (List<Edge> outEdges : adjacencyList.values()) {
            outEdges.removeIf(edge -> edge.getDestination().equals(node));
        }

        return true;
    }

    /**
     * Reinicia todos los nodos y aristas a su estado base, removiendo tiempos y clasificaciones.
     */
    public void resetDFSState() {
        for (Node node : adjacencyList.keySet()) {
            node.resetDFSState();
            for (Edge edge : adjacencyList.get(node)) {
                edge.resetDFSState();
            }
        }
    }

    /**
     * Recupera la lista inmodificable de todos los Nodos.
     */
    public List<Node> getNodes() {
        return new ArrayList<>(adjacencyList.keySet());
    }

    /**
     * Recupera la lista de aristas salientes de un nodo específico.
     */
    public List<Edge> getOutgoingEdges(Node node) {
        List<Edge> edges = adjacencyList.get(node);
        return edges != null ? Collections.unmodifiableList(edges) : Collections.emptyList();
    }

    /**
     * Retorna todas las aristas existentes en el grafo.
     */
    public List<Edge> getAllEdges() {
        List<Edge> allEdges = new ArrayList<>();
        for (List<Edge> edges : adjacencyList.values()) {
            allEdges.addAll(edges);
        }
        return allEdges;
    }

    /**
     * Retorna el mapa interno (útil para el motor DFS).
     */
    public Map<Node, List<Edge>> getAdjacencyList() {
        return Collections.unmodifiableMap(adjacencyList);
    }

    /**
     * Limpia completamente el grafo.
     */
    public void clear() {
        this.adjacencyList.clear();
    }
}
