package com.dfsanalyzer.controller;

import com.dfsanalyzer.model.Edge;
import com.dfsanalyzer.model.Graph;
import com.dfsanalyzer.model.Node;
import com.dfsanalyzer.model.dfs.DFSEngine;
import com.dfsanalyzer.model.dfs.DFSEvent;
import com.dfsanalyzer.utils.GraphSerializer;
import com.dfsanalyzer.view.GraphEdgeView;
import com.dfsanalyzer.view.GraphNodeView;
import com.dfsanalyzer.view.MainView;

import javafx.event.ActionEvent;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador que vincula las operaciones del usuario con el Modelo Matemático, el Motor DFS y la Persistencia.
 */
public class MainController {

    private MainView view;
    private Graph graph;
    private DFSEngine dfsEngine;
    private PlaybackController playbackController;
    private CanvasController canvasController;
    
    // Metadatos de la Vista
    private Map<Node, GraphNodeView> nodeViews;
    private Map<Edge, GraphEdgeView> edgeViews;
    
    // Máquina de Estados UI
    public enum UIMode { IDLE, ADD_NODE, ADD_EDGE, DELETE_NODE, DELETE_EDGE }
    private UIMode currentMode = UIMode.IDLE;

    public MainController(MainView view) {
        this.view = view;
        this.graph = new Graph();
        this.dfsEngine = new DFSEngine();
        this.nodeViews = new HashMap<>();
        this.edgeViews = new HashMap<>();
        
        this.canvasController = new CanvasController(view, graph, this, nodeViews, edgeViews);
        this.playbackController = new PlaybackController(view, nodeViews, edgeViews);
        
        initializeEventHandlers();
    }

    private void initializeEventHandlers() {
        view.getBtnAddNode().setOnAction(this::handleAddNodeMode);
        view.getBtnAddEdge().setOnAction(this::handleAddEdgeMode);
        view.getBtnDeleteNode().setOnAction(this::handleDeleteNodeMode);
        view.getBtnDeleteEdge().setOnAction(this::handleDeleteEdgeMode);
        view.getBtnClear().setOnAction(this::handleClearGraph);
        view.getBtnAnalyze().setOnAction(this::handleAnalyze);
        
        view.getBtnLoad().setOnAction(this::handleLoadGraph);
        view.getBtnSave().setOnAction(this::handleSaveGraph);
    }

    // --- ACCIONES DE BOTONES ---

    private void handleAddNodeMode(ActionEvent event) {
        currentMode = UIMode.ADD_NODE;
        view.getLblCurrentAction().setText("• Clic Primario: Añadir Nodo");
        log("> Modo Activado: Añadir Nodo. Haga click en el lienzo vacío.");
    }

    private void handleAddEdgeMode(ActionEvent event) {
        currentMode = UIMode.ADD_EDGE;
        view.getLblCurrentAction().setText("• Clic Primario: Añadir Arista");
        log("> Modo Activado: Añadir Arista. Arrastre desde un Nodo hacia otro.");
    }
    
    private void handleDeleteNodeMode(ActionEvent event) {
        currentMode = UIMode.DELETE_NODE;
        view.getLblCurrentAction().setText("• Clic Primario: Eliminar Nodo");
        log("> Modo Activado: Eliminar Nodo. Haga click sobre el Nodo que desea borrar.");
    }

    private void handleDeleteEdgeMode(ActionEvent event) {
        currentMode = UIMode.DELETE_EDGE;
        view.getLblCurrentAction().setText("• Clic Primario: Eliminar Arista");
        log("> Modo Activado: Eliminar Arista. Haga click directo sobre la Arista que desea borrar.");
    }

    private void handleClearGraph(ActionEvent event) {
        graph.clear();
        view.getGraphCanvas().getChildren().clear();
        nodeViews.clear();
        edgeViews.clear();
        
        canvasController.resetIdentifier();
        currentMode = UIMode.IDLE;
        view.getLblCurrentAction().setText("• Clic Primario: Ninguno");
        playbackController.stopAutoPlay();
        
        log("> Grafo y lienzo borrados.");
    }

    private void handleAnalyze(ActionEvent event) {
        if (graph.getNodes().isEmpty()) {
            log("> Error: El grafo está vacío. Agregue nodos primero.");
            return;
        }
        
        // Seleccionamos el primer nodo como raíz por simplicidad de uso interactivo.
        Node root = graph.getNodes().get(0);
        log("> Iniciando Análisis DFS Computacional desde: " + root.getId() + "...");
        
        List<DFSEvent> timelineEvents = dfsEngine.analyze(graph, root);
        
        // Ceder la línea temporal al controlador para iterar la animación sobre la UI
        playbackController.startPlayback(timelineEvents, graph);
    }
    
    private void handleSaveGraph(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Grafo (Persistencia)");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("DFS Graph Files", "*.dfs"));
        File file = fileChooser.showSaveDialog(view.getScene().getWindow());

        if (file != null) {
            try {
                GraphSerializer.saveGraph(graph, file);
                log("> Grafo guardado exitosamente en " + file.getName());
            } catch (Exception e) {
                log("> Error al guardar: " + e.getMessage());
            }
        }
    }

    private void handleLoadGraph(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Cargar Grafo (Persistencia)");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("DFS Graph Files", "*.dfs"));
        File file = fileChooser.showOpenDialog(view.getScene().getWindow());

        if (file != null) {
            try {
                Graph loadedGraph = GraphSerializer.loadGraph(file);
                handleClearGraph(null); // Clean existing
                
                this.graph = loadedGraph;
                this.canvasController.setGraph(loadedGraph);
                
                // Reiniciar el estado matemático cargado a BLANCO para evitar mostrar un grafo estancado en estado avanzado.
                this.graph.resetDFSState(); 
                
                rebuildViewFromModel();
                
                log("> Grafo cargado exitosamente (" + graph.getNodes().size() + " Nodos).");
            } catch (Exception e) {
                log("> Error al cargar el archivo DFS: " + e.getMessage());
            }
        }
    }

    public UIMode getCurrentMode() {
        return currentMode;
    }

    private void rebuildViewFromModel() {
        canvasController.resetIdentifier();
        
        for(Node n : graph.getNodes()) {
            canvasController.buildNodeView(n);
        }
        
        canvasController.syncIdentifierFromModel();
        
        for(Edge e : graph.getAllEdges()) {
            canvasController.buildEdgeView(e, nodeViews.get(e.getSource()), nodeViews.get(e.getDestination()));
        }
    }

    private void log(String msg) {
        view.getLogArea().appendText(msg + "\n");
    }
}
