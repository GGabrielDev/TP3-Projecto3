package com.dfsanalyzer.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;

public class MainView extends BorderPane {

    private ScrollPane canvasScrollPane;
    private Pane graphCanvas;
    private Group canvasGroup;
    
    private Button btnAddNode;
    private Button btnAddEdge;
    private Button btnDeleteNode;
    private Button btnDeleteEdge;
    private Button btnClear;
    
    private Button btnAnalyze;
    private Button btnLoad;
    private Button btnSave;
    
    private Button btnPrev;
    private Button btnNext;
    private Button btnAutoPlay;
    private Button btnReset;
    
    private Label lblCurrentAction;
    private Label lblPanningAction;
    
    private TextArea logArea;

    public MainView() {
        super();
        this.getStyleClass().add("root-bg");
        initializeComponents();
        layoutComponents();
    }

    private void initializeComponents() {
        graphCanvas = new Pane();
        graphCanvas.getStyleClass().add("surface-card");
        graphCanvas.setPrefSize(2000, 2000); // Give it a large virtual size for panning

        canvasGroup = new Group(graphCanvas);
        
        canvasScrollPane = new ScrollPane(canvasGroup);
        canvasScrollPane.setPannable(false); // Paneo por defecto desactivado para usar click secundario
        canvasScrollPane.setFitToWidth(true);
        canvasScrollPane.setFitToHeight(true);
        canvasScrollPane.getStyleClass().add("edge-to-edge");
        
        // Al usar un Virtual Canvas grande, lo centramos (porcentaje de 0.0 a 1.0)
        canvasScrollPane.setHvalue(0.5);
        canvasScrollPane.setVvalue(0.5);

        // Panning manual con click derecho (Secundario)
        final double[] lastMouseCoords = new double[2];
        canvasGroup.setOnMousePressed(event -> {
            if (event.isSecondaryButtonDown()) {
                lastMouseCoords[0] = event.getSceneX();
                lastMouseCoords[1] = event.getSceneY();
            }
        });
        
        canvasGroup.setOnMouseDragged(event -> {
            if (event.isSecondaryButtonDown()) {
                double deltaX = event.getSceneX() - lastMouseCoords[0];
                double deltaY = event.getSceneY() - lastMouseCoords[1];
                
                double width = canvasScrollPane.getContent().getBoundsInLocal().getWidth();
                double height = canvasScrollPane.getContent().getBoundsInLocal().getHeight();
                
                // Las barras de desplazamiento van de 0 a 1
                canvasScrollPane.setHvalue(canvasScrollPane.getHvalue() - deltaX / width);
                canvasScrollPane.setVvalue(canvasScrollPane.getVvalue() - deltaY / height);
                
                lastMouseCoords[0] = event.getSceneX();
                lastMouseCoords[1] = event.getSceneY();
            }
        });
        canvasScrollPane.setHvalue(0.5);
        canvasScrollPane.setVvalue(0.5);

        // Zooming logic
        canvasGroup.setOnScroll(event -> {
            if (event.isControlDown()) {
                event.consume();
                double zoomFactor = 1.05;
                double deltaY = event.getDeltaY();

                if (deltaY < 0) {
                    zoomFactor = 1 / zoomFactor; // Zoom out
                }

                double oldScale = graphCanvas.getScaleX();
                double newScale = oldScale * zoomFactor;

                // Clamp scale to a reasonable range
                if (newScale < 0.2) newScale = 0.2;
                if (newScale > 5.0) newScale = 5.0;

                graphCanvas.setScaleX(newScale);
                graphCanvas.setScaleY(newScale);
            }
        });
        
        btnAddNode = new Button("Añadir Nodo");
        btnAddNode.getStyleClass().addAll("button", "button-primary");
        btnAddNode.setMaxWidth(Double.MAX_VALUE);
        
        btnAddEdge = new Button("Añadir Arista");
        btnAddEdge.getStyleClass().addAll("button", "button-primary");
        btnAddEdge.setMaxWidth(Double.MAX_VALUE);
        
        btnDeleteNode = new Button("Eliminar Nodo");
        btnDeleteNode.getStyleClass().addAll("button");
        btnDeleteNode.setMaxWidth(Double.MAX_VALUE);
        
        btnDeleteEdge = new Button("Eliminar Arista");
        btnDeleteEdge.getStyleClass().addAll("button");
        btnDeleteEdge.setMaxWidth(Double.MAX_VALUE);
        
        btnClear = new Button("Limpiar Grafo");
        btnClear.getStyleClass().addAll("button");
        btnClear.setMaxWidth(Double.MAX_VALUE);
        
        btnAnalyze = new Button("Ejecutar DFS");
        btnAnalyze.getStyleClass().addAll("button", "button-accent");
        btnAnalyze.setMaxWidth(Double.MAX_VALUE);

        btnLoad = new Button("Cargar Grafo");
        btnLoad.getStyleClass().addAll("button");
        btnLoad.setMaxWidth(Double.MAX_VALUE);
        
        btnSave = new Button("Guardar Grafo");
        btnSave.getStyleClass().addAll("button");
        btnSave.setMaxWidth(Double.MAX_VALUE);

        btnPrev = new Button("<< Anterior");
        btnPrev.getStyleClass().addAll("button");
        
        btnNext = new Button("Siguiente >>");
        btnNext.getStyleClass().addAll("button", "button-primary");
        
        btnAutoPlay = new Button("Auto-Play");
        btnAutoPlay.getStyleClass().add("button");
        
        btnReset = new Button("Reiniciar Análisis");
        btnReset.getStyleClass().add("button");

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefRowCount(4);
        logArea.setWrapText(true);
    }

    private void layoutComponents() {
        BorderPane canvasContainer = new BorderPane();
        canvasContainer.setPadding(new Insets(16));
        canvasContainer.setCenter(canvasScrollPane);
        this.setCenter(canvasContainer);

        VBox leftPanel = new VBox(20);
        leftPanel.setPadding(new Insets(16));
        leftPanel.setPrefWidth(280);
        leftPanel.getStyleClass().add("surface-card-high");
        
        Label lblTools = new Label("Herramientas");
        lblTools.getStyleClass().add("headline-6");
        VBox toolButtons = new VBox(10, btnAddNode, btnAddEdge, btnDeleteNode, btnDeleteEdge, btnClear);
        
        Label lblActions = new Label("Acciones");
        lblActions.getStyleClass().add("headline-6");
        VBox actionButtons = new VBox(10, btnLoad, btnSave, btnAnalyze);
        
        Label lblMouseLegend = new Label("Uso del Ratón");
        lblMouseLegend.getStyleClass().add("headline-6");
        
        lblPanningAction = new Label("• Clic Secundario: Mover Lienzo");
        lblCurrentAction = new Label("• Clic Primario: Ninguno");
        lblCurrentAction.setStyle("-fx-font-weight: bold; -fx-text-fill: #1976D2;");
        VBox legendBox = new VBox(5, lblPanningAction, lblCurrentAction);
        
        leftPanel.getChildren().addAll(lblTools, toolButtons, lblActions, actionButtons, lblMouseLegend, legendBox);
        
        BorderPane leftContainer = new BorderPane();
        leftContainer.setPadding(new Insets(16, 0, 16, 16));
        leftContainer.setCenter(leftPanel);
        this.setLeft(leftContainer);

        BorderPane bottomPanel = new BorderPane();
        bottomPanel.getStyleClass().add("surface-card");
        bottomPanel.setPadding(new Insets(16));
        
        HBox playbackControls = new HBox(16, btnReset, btnPrev, btnAutoPlay, btnNext);
        playbackControls.setAlignment(Pos.CENTER);
        
        VBox bottomVbox = new VBox(16, playbackControls, logArea);
        bottomPanel.setCenter(bottomVbox);
        
        BorderPane bottomContainer = new BorderPane();
        bottomContainer.setPadding(new Insets(0, 16, 16, 16));
        bottomContainer.setCenter(bottomPanel);
        this.setBottom(bottomContainer);
    }

    public Pane getGraphCanvas() { return graphCanvas; }
    public Button getBtnAddNode() { return btnAddNode; }
    public Button getBtnAddEdge() { return btnAddEdge; }
    public Button getBtnDeleteNode() { return btnDeleteNode; }
    public Button getBtnDeleteEdge() { return btnDeleteEdge; }
    public Button getBtnClear() { return btnClear; }
    public Button getBtnAnalyze() { return btnAnalyze; }
    public Button getBtnLoad() { return btnLoad; }
    public Button getBtnSave() { return btnSave; }
    public Button getBtnPrev() { return btnPrev; }
    public Button getBtnNext() { return btnNext; }
    public Button getBtnAutoPlay() { return btnAutoPlay; }
    public Button getBtnReset() { return btnReset; }
    public Label getLblCurrentAction() { return lblCurrentAction; }
    public TextArea getLogArea() { return logArea; }
}
