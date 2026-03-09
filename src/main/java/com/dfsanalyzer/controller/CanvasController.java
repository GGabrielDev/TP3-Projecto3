package com.dfsanalyzer.controller;

import com.dfsanalyzer.model.Edge;
import com.dfsanalyzer.model.Graph;
import com.dfsanalyzer.model.Node;
import com.dfsanalyzer.view.GraphEdgeView;
import com.dfsanalyzer.view.GraphNodeView;
import com.dfsanalyzer.view.MainView;

import javafx.scene.input.MouseEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.shape.Line;
import javafx.scene.paint.Color;

import java.util.Map;

/**
 * Maneja exclusivamente los eventos de ratón interactivos sobre el componente Canvas.
 * Delega los cambios lógicos de alto nivel al MainController y encapsula la complejidad del dibujo.
 */
public class CanvasController {

    private final MainView view;
    private Graph graph;
    private final MainController mainController;
    
    // Referencias compartidas de los metadatos visuales
    private final Map<Node, GraphNodeView> nodeViews;
    private final Map<Edge, GraphEdgeView> edgeViews;
    
    private int identifierCounter = 1;
    private GraphNodeView dragStartNodeView = null;
    private Line tempDragLine = null;

    public CanvasController(MainView view, Graph graph, MainController mainController, 
                            Map<Node, GraphNodeView> nodeViews, Map<Edge, GraphEdgeView> edgeViews) {
        this.view = view;
        this.graph = graph;
        this.mainController = mainController;
        this.nodeViews = nodeViews;
        this.edgeViews = edgeViews;
        
        initializeCanvasInteractions();
    }

    private void initializeCanvasInteractions() {
        view.getGraphCanvas().setOnMouseClicked(this::onCanvasClicked);
        view.getGraphCanvas().setOnMouseDragged(this::onCanvasDragged);
        view.getGraphCanvas().setOnMouseReleased(this::onCanvasReleased);
    }
    
    public void resetIdentifier() {
        this.identifierCounter = 1;
    }
    
    public void syncIdentifierFromModel() {
        for(Node n : graph.getNodes()) {
            try {
                int n_id = Integer.parseInt(n.getId());
                if (n_id >= identifierCounter) identifierCounter = n_id + 1;
            } catch (Exception ignore){}
        }
    }

    public void setGraph(Graph graph) {
        this.graph = graph;
    }

    // --- ACCIONES DEL LIENZO ---

    private void onCanvasClicked(MouseEvent e) {
        if (e.getButton() != MouseButton.PRIMARY) return;
        MainController.UIMode currentMode = mainController.getCurrentMode();
        
        if (currentMode == MainController.UIMode.ADD_NODE && e.isStillSincePress()) {
            String id = String.valueOf(identifierCounter++);
            Node newNode = new Node(id, e.getX(), e.getY());
            graph.addNode(newNode);
            
            buildNodeView(newNode);
            log("> Nodo " + id + " creado.");
            
        } else if (currentMode == MainController.UIMode.DELETE_NODE && e.isStillSincePress()) {
            javafx.scene.Node intersectedNode = e.getPickResult().getIntersectedNode();
            GraphNodeView nv = getGraphNodeViewParent(intersectedNode);
            
            if (nv != null) {
                Node modelNode = nv.getModelNode();
                
                // Borrar matemáticamente el nodo y sus adyacencias
                boolean removed = graph.removeNode(modelNode);
                
                if (removed) {
                    nodeViews.remove(modelNode);
                    view.getGraphCanvas().getChildren().remove(nv);
                    
                    // Como borrar un nodo elimina sus aristas internamente ligadas, 
                    // destruimos de la pantalla todas sus vistas gráficas asociadas a ellas.
                    edgeViews.entrySet().removeIf(entry -> {
                        Edge edgeModel = entry.getKey();
                        GraphEdgeView edgeView = entry.getValue();
                        
                        if (edgeModel.getSource().equals(modelNode) || edgeModel.getDestination().equals(modelNode)) {
                            view.getGraphCanvas().getChildren().remove(edgeView);
                            return true;
                        }
                        return false;
                    });
                    
                    log("> Nodo " + modelNode.getId() + " y sus adyacencias vinculadas fueron eliminados.");
                }
            }
            
        } else if (currentMode == MainController.UIMode.DELETE_EDGE && e.isStillSincePress()) {
            javafx.scene.Node intersectedNode = e.getPickResult().getIntersectedNode();
            GraphEdgeView ev = getGraphEdgeViewParent(intersectedNode);
            
            if (ev != null) {
                Edge modelEdge = ev.getModelEdge();
                boolean removed = graph.removeEdge(modelEdge);
                
                if (removed) {
                    edgeViews.remove(modelEdge);
                    view.getGraphCanvas().getChildren().remove(ev);
                    log("> Arista " + modelEdge.getSource().getId() + " -> " + modelEdge.getDestination().getId() + " fue eliminada.");
                }
            }
        }
    }

    public void onNodePressed(MouseEvent e, GraphNodeView sourceNodeView) {
        if (e.getButton() != MouseButton.PRIMARY) return;
        if (mainController.getCurrentMode() == MainController.UIMode.ADD_EDGE) {
            dragStartNodeView = sourceNodeView;
            tempDragLine = new Line(e.getSceneX(), e.getSceneY(), e.getSceneX(), e.getSceneY());
            tempDragLine.setStroke(Color.web("#9E9E9E"));
            tempDragLine.getStrokeDashArray().addAll(10d, 5d);
            tempDragLine.setMouseTransparent(true);
            
            tempDragLine.setStartX(sourceNodeView.getModelNode().getX());
            tempDragLine.setStartY(sourceNodeView.getModelNode().getY());
            tempDragLine.setEndX(sourceNodeView.getModelNode().getX());
            tempDragLine.setEndY(sourceNodeView.getModelNode().getY());
            
            view.getGraphCanvas().getChildren().add(tempDragLine);
        }
    }

    public void onNodeDragged(MouseEvent e) {
        if (mainController.getCurrentMode() == MainController.UIMode.ADD_EDGE && tempDragLine != null) {
            // Transformar el evento del ratón desde el nodo hacia las coordenadas del lienzo global
            tempDragLine.setEndX(e.getSceneX() - view.getGraphCanvas().getLocalToSceneTransform().getTx());
            tempDragLine.setEndY(e.getSceneY() - view.getGraphCanvas().getLocalToSceneTransform().getTy());
        }
    }

    public void onNodeReleased(MouseEvent e, GraphNodeView destNodeView) {
        // Obsoleto, lógica movida al release del canvas general vía PickResult
    }

    private void onCanvasDragged(MouseEvent e) {
        if (mainController.getCurrentMode() == MainController.UIMode.ADD_EDGE && tempDragLine != null) {
            tempDragLine.setEndX(e.getX());
            tempDragLine.setEndY(e.getY());
        }
    }

    private void onCanvasReleased(MouseEvent e) {
        if (mainController.getCurrentMode() == MainController.UIMode.ADD_EDGE && tempDragLine != null && dragStartNodeView != null) {
            view.getGraphCanvas().getChildren().remove(tempDragLine);
            tempDragLine = null;

            // Comprobar la figura interceptada bajo el ratón mediante PickResult
            javafx.scene.Node intersectedNode = e.getPickResult().getIntersectedNode();
            GraphNodeView destNodeView = getGraphNodeViewParent(intersectedNode);

            if (destNodeView != null && dragStartNodeView != destNodeView) {
                Node src = dragStartNodeView.getModelNode();
                Node dst = destNodeView.getModelNode();
                
                Edge newEdge = new Edge(src, dst);
                graph.addEdge(newEdge);
                
                buildEdgeView(newEdge, dragStartNodeView, destNodeView);
                log("> Arista añadida: " + src.getId() + " -> " + dst.getId());
            }
            dragStartNodeView = null;
        }
    }

    /**
     * Sube por el árbol visual para verificar si la figura golpeada pertenece a un GraphNodeView.
     */
    private GraphNodeView getGraphNodeViewParent(javafx.scene.Node node) {
        while (node != null) {
            if (node instanceof GraphNodeView) {
                return (GraphNodeView) node;
            }
            node = node.getParent();
        }
        return null;
    }

    /**
     * Sube por el árbol visual para verificar si la figura golpeada pertenece a un GraphEdgeView.
     */
    private GraphEdgeView getGraphEdgeViewParent(javafx.scene.Node node) {
        while (node != null) {
            if (node instanceof GraphEdgeView) {
                return (GraphEdgeView) node;
            }
            node = node.getParent();
        }
        return null;
    }

    // --- UTILIDADES DE VISTA ---
    
    public void buildNodeView(Node n) {
        GraphNodeView nv = new GraphNodeView(n);
        nodeViews.put(n, nv);
        nv.setOnMousePressed(me -> onNodePressed(me, nv));
        nv.setOnMouseDragged(me -> onNodeDragged(me));
        nv.setOnMouseReleased(me -> onNodeReleased(me, nv));
        view.getGraphCanvas().getChildren().add(nv);
    }
    
    public void buildEdgeView(Edge e, GraphNodeView src, GraphNodeView dst) {
        GraphEdgeView ev = new GraphEdgeView(e, src, dst);
        edgeViews.put(e, ev);
        view.getGraphCanvas().getChildren().add(0, ev);
    }

    private void log(String msg) {
        view.getLogArea().appendText(msg + "\n");
    }
}
