package com.dfsanalyzer;

import com.dfsanalyzer.view.MainView;
import com.dfsanalyzer.controller.MainController;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase principal de la aplicación que actúa como punto de entrada.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        // Instanciar la Vista principal
        MainView root = new MainView();
        
        // Vincular la Vista al Controlador (no es necesario guardarlo en variable aquí)
        new MainController(root);

        // Configurar la Escena con el estilo Material Design
        Scene scene = new Scene(root, 1024, 768);
        scene.getStylesheets().add(getClass().getResource("/css/material-theme.css").toExternalForm());

        stage.setTitle("Analizador DFS Orientado a Objetos - Material Design");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
