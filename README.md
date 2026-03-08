# DFS Analyzer

DFS Analyzer es una aplicación interactiva construida en Java y JavaFX diseñada para visualizar y analizar paso a paso el algoritmo de Búsqueda en Profundidad (**DFS - Depth First Search**) sobre grafos dirigidos.

El objetivo principal de esta herramienta es servir como apoyo educativo y de depuración, permitiendo a los usuarios construir grafos de manera gráfica (añadiendo nodos y aristas), y luego observar en tiempo real cómo el algoritmo DFS recorre la estructura, clasifica los tipos de aristas (Árbol, Retroceso, Avance, Cruzada) y asigna los tiempos de descubrimiento (`d`) y finalización (`f`).

## Características Principales

- **Lienzo Interactivo:** Área de dibujo amplia (con pan y zoom) para construir grafos dirigidos personalizados.
- **Herramientas de Edición:** Permite la creación y eliminación selectiva de Nodos y Aristas.
- **Visualización Matemática:** Colorea los nodos dinámicamente según su estado en el DFS (Blanco = No descubierto, Gris = En proceso, Negro = Finalizado).
- **Control de Reproducción (Playback):** 
  - Ejecuta el algoritmo paso a paso manual (Adelante / Atrás).
  - Ejecución interactiva automática (Auto-Play).
  - Reinicio del estado para modificar el grafo o repetir el análisis.
- **Persistencia de Datos:** Posibilidad de guardar y cargar grafos construidos en archivos serializados customizados (`.dfs`).

## Requerimientos del Sistema

Para compilar y ejecutar este proyecto correctamente, tu entorno debe contar con:

- **Java Development Kit (JDK):** Versión 17 o superior.
- **Apache Maven:** Herramienta de gestión de dependencias y *build* (versión 3.8+ recomendada).
- **Sistema Operativo:** Compatible con Linux, Windows, o macOS.

## Cómo Compilar y Ejecutar

El proyecto utiliza Maven para la resolución de dependencias (fundamentalmente la librería de JavaFX). 

Para limpiar y compilar el proyecto, abre una terminal en la raíz del proyecto (donde se ubica el archivo `pom.xml`) y ejecuta:

```bash
mvn clean compile
```

Si deseas compilar y ejecutar directamente la aplicación en un solo paso, utiliza el plugin de JavaFX incluido con el comando:

```bash
mvn javafx:run
```

## Pruebas (Testing)

El proyecto incluye pruebas automatizadas (Unit Tests) utilizando **JUnit 5** para asegurar la integridad de la lógica matemática del modelo (específicamente garantizando que los recorridos de grafos y las clasificaciones del algoritmo DFS funcionen correctamente de forma aislada a la vista).

Para ejecutar todas las pruebas, utiliza el siguiente comando:

```bash
mvn test
```

## Estructura Resumida del Proyecto

El sistema está diseñado bajo el patrón Arquitectónico **MVC (Model-View-Controller)** adaptado para interfaces interactivas:

- **Modelo (`com.dfsanalyzer.model`):** Contiene la representación matemática abstracta del Grafo, los Nodos, y las Aristas. También incluye el Submotor (`DFSEngine`) que procesa matemáticamente el algoritmo sin conocer sobre la interfaz.
- **Vista (`com.dfsanalyzer.view`):** Aloja los componentes y nodos visuales de JavaFX (`MainView`, `GraphNodeView`, `GraphEdgeView`).
- **Controlador (`com.dfsanalyzer.controller`):** Intermedia las interacciones entre Vista y Modelo. Distribuido por responsabilidades (ej. `MainController` para la UI general, `CanvasController` para los clics en el lienzo, `PlaybackController` para el reproductor temporal).
