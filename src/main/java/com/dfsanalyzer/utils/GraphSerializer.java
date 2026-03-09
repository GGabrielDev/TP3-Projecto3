package com.dfsanalyzer.utils;

import com.dfsanalyzer.model.Graph;

import java.io.*;

/**
 * Maneja la persistencia del grafo DFS.
 * Cumple con el requerimiento de diseño orientado a objetos encapsulando operaciones I/O.
 */
public class GraphSerializer {
    
    /**
     * Guarda el objeto Graph a un archivo en disco.
     * @param graph Instancia del grafo a serializar
     * @param file Archivo destino
     * @throws IOException Si la escritura falla
     */
    public static void saveGraph(Graph graph, File file) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(graph);
        }
    }

    /**
     * Carga el objeto Graph desde un archivo.
     * @param file Archivo fuente
     * @return La instancia Graph deserializada
     * @throws IOException Si la lectura falla
     * @throws ClassNotFoundException Si la definición de la clase cambió
     */
    public static Graph loadGraph(File file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (Graph) ois.readObject();
        }
    }
}
