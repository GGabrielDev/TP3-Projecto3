package com.dfsanalyzer.controller;

import com.dfsanalyzer.model.Edge;
import com.dfsanalyzer.model.Graph;
import com.dfsanalyzer.model.Node;
import com.dfsanalyzer.model.dfs.DFSEvent;
import com.dfsanalyzer.view.GraphEdgeView;
import com.dfsanalyzer.view.GraphNodeView;
import com.dfsanalyzer.view.MainView;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.List;
import java.util.Map;

/**
 * Maneja la reproducción interactiva del algoritmo DFS.
 * Separa la lógica temporal de la vista de la lógica matemática del modelo.
 */
public class PlaybackController {

    private final MainView view;
    private final Map<Node, GraphNodeView> nodeViews;
    private final Map<Edge, GraphEdgeView> edgeViews;
    private Graph graph;
    
    private List<DFSEvent> events;
    private int currentEventIndex;
    private Timeline timeline;

    public PlaybackController(MainView view, Map<Node, GraphNodeView> nodeViews, Map<Edge, GraphEdgeView> edgeViews) {
        this.view = view;
        this.nodeViews = nodeViews;
        this.edgeViews = edgeViews;

        this.view.getBtnPrev().setOnAction(e -> stepBackward());
        this.view.getBtnNext().setOnAction(e -> {
            stopAutoPlay();
            stepForward();
        });
        this.view.getBtnAutoPlay().setOnAction(e -> resumeAutoPlay());
        this.view.getBtnReset().setOnAction(e -> resetPlayback());
    }

    /**
     * Inicializa una nueva secuencia de reproducción del análisis.
     * Inicia el temporizador de reproducción automática.
     */
    public void startPlayback(List<DFSEvent> eventSequence, Graph currentGraph) {
        this.events = eventSequence;
        this.graph = currentGraph;
        this.currentEventIndex = 0;
        
        // Reiniciar el estado visual y lógico del grafo para comenzar la animación desde cero.
        refreshEntireGraphStateUpToIndex(0);
        
        // Deshabilitar edición durante la reproducción
        view.getBtnAddNode().setDisable(true);
        view.getBtnAddEdge().setDisable(true);
        view.getBtnClear().setDisable(true);
        
        // Configurar línea de tiempo automática (1.5 segundos por paso)
        if (timeline != null) timeline.stop();
        
        timeline = new Timeline(new KeyFrame(Duration.millis(1500), e -> stepForward()));
        timeline.setCycleCount(events.size());
        timeline.play();
        
        log("> --- Ejecución DFS Iniciada ---");
    }

    public void resumeAutoPlay() {
        if (events == null || currentEventIndex >= events.size()) {
            log("> Análisis completado, nada que reproducir automáticamente.");
            return;
        }
        
        stopAutoPlay();
        timeline = new Timeline(new KeyFrame(Duration.millis(1500), e -> stepForward()));
        timeline.setCycleCount(events.size() - currentEventIndex);
        timeline.play();
        log("> --- Auto-Play Reanudado ---");
    }

    public void stopAutoPlay() {
        if (timeline != null) {
            timeline.stop();
        }
    }

    public void stepForward() {
        if (events == null || currentEventIndex >= events.size()) {
            log("> Ejecución terminada. No hay más pasos.");
            return;
        }

        DFSEvent currentEvent = events.get(currentEventIndex);
        
        // Aplicar el evento lógicamente al modelo ANTES de actualizar la vista
        applyEventToModel(currentEvent);
        
        log("Paso " + (currentEventIndex + 1) + ": " + currentEvent.getDescription());
        
        // Pedir explícitamente a las vistas que se repinten basados en los estados calculados.
        if (currentEvent.getRelatedNode() != null) {
            GraphNodeView nv = nodeViews.get(currentEvent.getRelatedNode());
            if (nv != null) nv.updateVisualState();
        }

        if (currentEvent.getRelatedEdge() != null) {
            GraphEdgeView ev = edgeViews.get(currentEvent.getRelatedEdge());
            if (ev != null) ev.updateVisualState();
        }

        currentEventIndex++;
    }

    public void stepBackward() {
        stopAutoPlay();
        if (currentEventIndex > 0) {
            currentEventIndex--;
            refreshEntireGraphStateUpToIndex(currentEventIndex);
            log("> Retrocediendo al Paso " + (currentEventIndex));
        } else {
            log("> Ya estás en el inicio del análisis.");
        }
    }

    public void resetPlayback() {
        stopAutoPlay();
        currentEventIndex = 0;
        refreshEntireGraphStateUpToIndex(0);
        
        view.getBtnAddNode().setDisable(false);
        view.getBtnAddEdge().setDisable(false);
        view.getBtnClear().setDisable(false);
        
        log("> --- Visualización DFS Reiniciada. Puede seguir editando el grafo. ---");
    }

    /**
     * Reconstruye el estado del grafo desde cero hasta el índice dado.
     */
    private void refreshEntireGraphStateUpToIndex(int targetIndex) {
        if (graph == null || events == null) return;
        
        // 1. Resetear matemáticamente el grafo
        graph.resetDFSState();
        
        // 2. Aplicar los eventos uno a uno hasta targetIndex (inclusive si fuera necesario, pero stepForward avanza y luego incrementa. currentEventIndex apunta al SIGUIENTE evento a ejecutar. Entonces recreamos hasta currentEventIndex - 1.
        // Espera, targetIndex es currentEventIndex (que fue decrementado). Así que queremos el estado DESPUÉS de ejecutar los eventos [0 ... targetIndex - 1].
        for (int i = 0; i < targetIndex; i++) {
            DFSEvent ev = events.get(i);
            applyEventToModel(ev);
        }
        
        // 3. Mandar repintar todas las vistas
        for (GraphNodeView nv : nodeViews.values()) {
            nv.updateVisualState();
        }
        for (GraphEdgeView ev : edgeViews.values()) {
            ev.updateVisualState();
        }
    }

    private void applyEventToModel(DFSEvent ev) {
        // Replicar la inmutabilidad que hizo DFS Engine en este evento.
        // Dado que DFS Engine altera el estado Y crea el evento, es mejor inferir el estado de NodeState y EdgeType a partir del tipo de Evento.
        switch (ev.getType()) {
            case VISIT_NODE:
                if (ev.getRelatedNode() != null) {
                    ev.getRelatedNode().setState(Node.NodeState.GRAY);
                    ev.getRelatedNode().setD(ev.getGlobalTimeSnapshot());
                }
                break;
            case FINISH_NODE:
                if (ev.getRelatedNode() != null) {
                    ev.getRelatedNode().setState(Node.NodeState.BLACK);
                    ev.getRelatedNode().setF(ev.getGlobalTimeSnapshot());
                }
                break;
            case CLASSIFY_EDGE_TREE:
                if (ev.getRelatedEdge() != null) ev.getRelatedEdge().setType(Edge.EdgeType.TREE);
                break;
            case CLASSIFY_EDGE_BACK:
                if (ev.getRelatedEdge() != null) ev.getRelatedEdge().setType(Edge.EdgeType.BACK);
                break;
            case CLASSIFY_EDGE_FORWARD:
                if (ev.getRelatedEdge() != null) ev.getRelatedEdge().setType(Edge.EdgeType.FORWARD);
                break;
            case CLASSIFY_EDGE_CROSS:
                if (ev.getRelatedEdge() != null) ev.getRelatedEdge().setType(Edge.EdgeType.CROSS);
                break;
            case EVALUATE_EDGE:
            case ALGORITHM_START:
            case ALGORITHM_END:
                // No model state change required for these in terms of Visual representations (Node/Edge Views depend on State/Type/D/F)
                break;
        }
    }

    private void log(String msg) {
        view.getLogArea().appendText(msg + "\n");
    }
}
