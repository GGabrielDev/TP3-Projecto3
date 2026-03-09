package com.dfsanalyzer.model;

import com.dfsanalyzer.model.dfs.DFSEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GraphDFSTest {

    private Graph graph;
    private DFSEngine engine;
    private Node nA, nB, nC, nD;

    @BeforeEach
    public void setup() {
        graph = new Graph();
        engine = new DFSEngine();
        
        nA = new Node("A", 0, 0);
        nB = new Node("B", 0, 0);
        nC = new Node("C", 0, 0);
        nD = new Node("D", 0, 0);
        
        graph.addNode(nA);
        graph.addNode(nB);
        graph.addNode(nC);
        graph.addNode(nD);
    }

    @Test
    public void testLinearTreeEdges() {
        // A -> B -> C -> D
        Edge eAB = new Edge(nA, nB);
        Edge eBC = new Edge(nB, nC);
        Edge eCD = new Edge(nC, nD);
        
        graph.addEdge(eAB);
        graph.addEdge(eBC);
        graph.addEdge(eCD);
        
        engine.analyze(graph, nA);

        assertEquals(Edge.EdgeType.TREE, eAB.getType());
        assertEquals(Edge.EdgeType.TREE, eBC.getType());
        assertEquals(Edge.EdgeType.TREE, eCD.getType());
    }

    @Test
    public void testCyclicBackEdge() {
        // A -> B -> C -> A
        Edge eAB = new Edge(nA, nB);
        Edge eBC = new Edge(nB, nC);
        Edge eCA = new Edge(nC, nA); // Cycles back
        
        graph.addEdge(eAB);
        graph.addEdge(eBC);
        graph.addEdge(eCA);
        
        engine.analyze(graph, nA);

        assertEquals(Edge.EdgeType.TREE, eAB.getType());
        assertEquals(Edge.EdgeType.TREE, eBC.getType());
        assertEquals(Edge.EdgeType.BACK, eCA.getType(), "Edge pointing to a GRAY ancestor should be BACK");
    }

    @Test
    public void testForwardEdgeClassification() {
        // A -> B -> C
        // A ------> C (Forward)
        Edge eAB = new Edge(nA, nB);
        Edge eBC = new Edge(nB, nC);
        Edge eAC = new Edge(nA, nC); 
        
        graph.addEdge(eAB);
        graph.addEdge(eBC);
        graph.addEdge(eAC);
        
        // El motor evalúa en orden de inserción debido al ArrayList de Adyacencias.
        // A evalúa A->B primero. B evalúa B->C. C se vuelve negro.
        // A luego evalúa A->C. Encuentra C de color NEGRO.
        // d[A] es 1, d[C] es 3. d[A] < d[C]. Por ende A->C debe ser FORWARD.
        
        engine.analyze(graph, nA);

        assertEquals(Edge.EdgeType.TREE, eAB.getType());
        assertEquals(Edge.EdgeType.TREE, eBC.getType());
        assertEquals(Edge.EdgeType.FORWARD, eAC.getType(), "A->C points to a descendant already evaluated, must be FORWARD");
    }

    @Test
    public void testNodeRemovalClearsEdges() {
        // A -> B -> C
        // A ------> C
        Edge eAB = new Edge(nA, nB);
        Edge eBC = new Edge(nB, nC);
        Edge eAC = new Edge(nA, nC); 
        
        graph.addEdge(eAB);
        graph.addEdge(eBC);
        graph.addEdge(eAC);

        // Verify initial state
        assertEquals(4, graph.getNodes().size());
        assertEquals(3, graph.getAllEdges().size());

        // Action: Remove B
        // Expected inner effect: eAB (incoming to B) is deleted. eBC (outgoing from B) is deleted. 
        // Only eAC (A->C) and Nodes A, C, D should remain.
        boolean removed = graph.removeNode(nB);
        
        assertEquals(true, removed);
        assertEquals(3, graph.getNodes().size(), "Node B should be removed");
        assertEquals(1, graph.getAllEdges().size(), "Only 1 edge should remain (A->C)");
        
        // Assert specific edge survived
        assertEquals(eAC, graph.getAllEdges().get(0));
    }
}
