package com.dfsanalyzer.view;

import com.dfsanalyzer.model.Edge;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;

/**
 * Representación visual de una Arista (Línea dirigida con flecha).
 * Conecta dos nodos visuales y recalcula su geometría dinámicamente.
 */
public class GraphEdgeView extends Pane {

    private final Edge modelEdge;
    private final Line line;
    private final Polygon arrowhead;
    
    // Radio constante del nodo para evitar que la línea se solape sobre él
    private final double NODE_RADIUS = 20.0;

    public GraphEdgeView(Edge modelEdge, GraphNodeView sourceView, GraphNodeView destView) {
        this.modelEdge = modelEdge;
        
        line = new Line();
        line.setStrokeWidth(2.5);
        
        // Poligono para la flecha
        arrowhead = new Polygon();
        
        this.getChildren().addAll(line, arrowhead);
        
        updateCoordinates(sourceView.getModelNode().getX(), sourceView.getModelNode().getY(),
                          destView.getModelNode().getX(), destView.getModelNode().getY());
                          
        updateVisualState();
    }

    /**
     * Calcula los puntos para la Línea y Flecha para que se detengan en el borde del nodo destino.
     */
    public void updateCoordinates(double startX, double startY, double endX, double endY) {
        double angle = Math.atan2(endY - startY, endX - startX);
        
        double targetX = endX - (NODE_RADIUS + 2) * Math.cos(angle);
        double targetY = endY - (NODE_RADIUS + 2) * Math.sin(angle);
        
        double originX = startX + NODE_RADIUS * Math.cos(angle);
        double originY = startY + NODE_RADIUS * Math.sin(angle);
        
        line.setStartX(originX);
        line.setStartY(originY);
        line.setEndX(targetX);
        line.setEndY(targetY);
        
        double arrowLength = 10;
        
        double x1 = targetX - arrowLength * Math.cos(angle - Math.PI / 6);
        double y1 = targetY - arrowLength * Math.sin(angle - Math.PI / 6);
        
        double x2 = targetX - arrowLength * Math.cos(angle + Math.PI / 6);
        double y2 = targetY - arrowLength * Math.sin(angle + Math.PI / 6);
        
        arrowhead.getPoints().clear();
        arrowhead.getPoints().addAll(targetX, targetY, x1, y1, x2, y2);
    }

    /**
     * Actualiza el color y estilo acorde a la clasificación DFS de la arista.
     */
    public void updateVisualState() {
        Color strokeColor = Color.web("#9E9E9E");
        line.getStrokeDashArray().clear();
        
        switch (modelEdge.getType()) {
            case TREE:
                strokeColor = Color.web("#4CAF50");
                line.setStrokeWidth(4.0);
                break;
            case BACK:
                strokeColor = Color.web("#F44336");
                line.getStrokeDashArray().addAll(5d, 5d);
                break;
            case FORWARD:
                strokeColor = Color.web("#2196F3");
                break;
            case CROSS:
                strokeColor = Color.web("#FF9800");
                break;
            case UNCLASSIFIED:
            default:
                line.setStrokeWidth(2.5);
                break;
        }

        line.setStroke(strokeColor);
        arrowhead.setFill(strokeColor);
    }

    public Edge getModelEdge() {
        return modelEdge;
    }
}
