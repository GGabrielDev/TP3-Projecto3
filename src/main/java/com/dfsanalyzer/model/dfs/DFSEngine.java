package com.dfsanalyzer.model.dfs;

import com.dfsanalyzer.model.Edge;
import com.dfsanalyzer.model.Graph;
import com.dfsanalyzer.model.Node;

import java.util.ArrayList;
import java.util.List;

/**
 * Motor de ejecución que corre el algoritmo matemático DFS sobre el Grafo.
 * No pinta nada en pantalla; compila una serie ordenada de DFSEvents
 * que representan el paso a paso interactivo de la búsqueda.
 */
public class DFSEngine {

    private int time;
    private final List<DFSEvent> events;

    public DFSEngine() {
        this.events = new ArrayList<>();
    }

    /**
     * Ejecuta DFS iniciando desde un nodo raíz.
     * @param graph El grafo a recorrer
     * @param root Nodo inicial
     * @return Línea de tiempo representada por Secuencia de DFSEvents
     */
    public List<DFSEvent> analyze(Graph graph, Node root) {
        // Reiniciar estado
        events.clear();
        time = 0;
        graph.resetDFSState();

        events.add(new DFSEvent(DFSEvent.EventType.ALGORITHM_START, "Se inicia Análisis DFS desde: " + root.getId(), time));

        // Iniciar recursión explorando la raíz
        if(root != null && graph.getNodes().contains(root)) {
             dfsVisit(graph, root);
        }

        // Para asegurar que todo el grafo sea explorado (manejo de componentes desconectados)
        // Es vital para el análisis recorrer eventualmente todos los nodos.
        for (Node u : graph.getNodes()) {
            if (u.getState() == Node.NodeState.WHITE) {
                events.add(new DFSEvent(DFSEvent.EventType.ALGORITHM_START, "Descubriendo componente desconectado por Node: " + u.getId(), time));
                dfsVisit(graph, u);
            }
        }

        events.add(new DFSEvent(DFSEvent.EventType.ALGORITHM_END, "Análisis DFS completado con tiempo = " + time, time));
        return new ArrayList<>(events);
    }

    private void dfsVisit(Graph graph, Node u) {

        time++;
        u.setD(time);
        u.setState(Node.NodeState.GRAY);
        events.add(new DFSEvent(
                DFSEvent.EventType.VISIT_NODE, 
                u, 
                "Nodo descubierto [" + u.getId() + "] (d = " + time + "). Cambia a GRIS.", 
                time
        ));


        for (Edge edge : graph.getOutgoingEdges(u)) {
            Node v = edge.getDestination();
            events.add(new DFSEvent(
                    DFSEvent.EventType.EVALUATE_EDGE, 
                    edge, 
                    "Evaluando adyacencia: " + u.getId() + " -> " + v.getId(), 
                    time
            ));

            if (v.getState() == Node.NodeState.WHITE) {

                edge.setType(Edge.EdgeType.TREE);
                events.add(new DFSEvent(
                        DFSEvent.EventType.CLASSIFY_EDGE_TREE, 
                        edge, 
                        "Arista de un Nodo inexplorado (Blanco) = ARISTA DE ÁRBOL.", 
                        time
                ));
                dfsVisit(graph, v);
            } else if (v.getState() == Node.NodeState.GRAY) {

                edge.setType(Edge.EdgeType.BACK);
                events.add(new DFSEvent(
                        DFSEvent.EventType.CLASSIFY_EDGE_BACK, 
                        edge, 
                        "El destino es un Nodo en proceso (Gris). Esto es una ARISTA DE RETROCESO y denota un Ciclo.", 
                        time
                ));
            } else if (v.getState() == Node.NodeState.BLACK) {
                // Diferenciar entre Arista de Avance (Forward) o Cruzada (Cross)
                if (u.getD() < v.getD()) {
                    edge.setType(Edge.EdgeType.FORWARD);
                    events.add(new DFSEvent(
                            DFSEvent.EventType.CLASSIFY_EDGE_FORWARD, 
                            edge, 
                            "Origen fue descubierto antes que su pariente lejano destino. ARISTA DE AVANCE.", 
                            time
                    ));
                } else {
                    edge.setType(Edge.EdgeType.CROSS);
                    events.add(new DFSEvent(
                            DFSEvent.EventType.CLASSIFY_EDGE_CROSS, 
                            edge, 
                            "Origen descubierto después. Este nodo pertenece a otra rama. ARISTA CRUZADA.", 
                            time
                    ));
                }
            }
        }


        time++;
        u.setF(time);
        u.setState(Node.NodeState.BLACK);
        events.add(new DFSEvent(
                DFSEvent.EventType.FINISH_NODE, 
                u, 
                "Nodo completado [" + u.getId() + "] (f = " + time + "). Cambia a NEGRO.", 
                time
        ));
    }
}
