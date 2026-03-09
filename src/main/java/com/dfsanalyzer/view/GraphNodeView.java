package com.dfsanalyzer.view;

import com.dfsanalyzer.model.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;

/**
 * Visual representation of a Graph Node.
 * Extends StackPane to layer a Circle and Text centered easily.
 */
public class GraphNodeView extends StackPane {

    private final Node modelNode;
    private final Circle circle;
    private final Text label;
    private final Text timeLabel;

    public GraphNodeView(Node modelNode) {
        this.modelNode = modelNode;
        
        // Material Design initial style (White state)
        this.circle = new Circle(20);
        this.circle.setStroke(Color.web("#BDBDBD"));
        this.circle.setStrokeWidth(2);
        this.circle.setFill(Color.web("#FFFFFF"));
        
        // Base Elevation shadow (Simulated using CSS effect from Material)
        this.circle.getStyleClass().add("surface-card");
        
        this.label = new Text(modelNode.getId());
        this.label.setStyle("-fx-font-weight: bold; -fx-fill: #212121;");
        
        // Time Label shown above or below the node
        this.timeLabel = new Text("");
        this.timeLabel.setStyle("-fx-font-size: 11px; -fx-fill: #757575;");
        this.timeLabel.setTranslateY(-30); // Offset it to the top

        this.getChildren().addAll(circle, label, timeLabel);
        
        // Position on Canvas based on logical model coordinates
        this.setLayoutX(modelNode.getX() - 20); // Center the StackPane exactly on X
        this.setLayoutY(modelNode.getY() - 20);

        updateVisualState();
    }

    /**
     * Re-reads properties from the Model Node and updates colors and text.
     */
    public void updateVisualState() {
        // Update Time Label: [ d / f ]
        String dStr = modelNode.getD() > 0 ? String.valueOf(modelNode.getD()) : "-";
        String fStr = modelNode.getF() > 0 ? String.valueOf(modelNode.getF()) : "-";
        
        if (modelNode.getD() == 0 && modelNode.getF() == 0) {
            timeLabel.setText("");
        } else {
            timeLabel.setText("[ " + dStr + " / " + fStr + " ]");
        }

        // Update Colors based on State
        switch(modelNode.getState()) {
            case WHITE:
                circle.setFill(Color.web("#FFFFFF"));
                label.setStyle("-fx-font-weight: bold; -fx-fill: #212121;");
                break;
            case GRAY:
                circle.setFill(Color.web("#BDBDBD")); // Material Grey 400
                label.setStyle("-fx-font-weight: bold; -fx-fill: #FFFFFF;");
                break;
            case BLACK:
                circle.setFill(Color.web("#424242")); // Material Grey 800
                label.setStyle("-fx-font-weight: bold; -fx-fill: #FFFFFF;");
                break;
        }
    }

    public Node getModelNode() {
        return modelNode;
    }
}
