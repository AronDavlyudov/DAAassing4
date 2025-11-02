package com.smartcity;

import com.smartcity.model.Graph;
import com.smartcity.model.GraphData;
import com.smartcity.model.Edge;
import com.smartcity.scc.TarjanSCC;
import com.smartcity.scc.SCCResult;
import com.smartcity.topo.TopologicalSort;
import com.smartcity.dagsp.DAGShortestPath;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

class GraphAlgorithmsTest {

    @Test
    void testSCCOnGivenGraph() {
        Graph graph = new Graph(8, true);
        graph.addEdge(0, 1, 3);
        graph.addEdge(1, 2, 2);
        graph.addEdge(2, 3, 4);
        graph.addEdge(3, 1, 1);
        graph.addEdge(4, 5, 2);
        graph.addEdge(5, 6, 5);
        graph.addEdge(6, 7, 1);

        TarjanSCC tarjan = new TarjanSCC();
        SCCResult result = tarjan.findSCC(graph);

        assertEquals(6, result.getComponents().size());

        int comp1 = result.getComponentMap().get(1);
        int comp2 = result.getComponentMap().get(2);
        int comp3 = result.getComponentMap().get(3);
        assertEquals(comp1, comp2);
        assertEquals(comp2, comp3);
    }

    @Test
    void testTopologicalSortOnDAG() {
        Graph graph = new Graph(4, true);
        graph.addEdge(0, 1, 1);
        graph.addEdge(1, 2, 1);
        graph.addEdge(0, 3, 1);

        TopologicalSort topo = new TopologicalSort();
        List<Integer> order = topo.topologicalSort(graph);

        assertTrue(order.indexOf(0) < order.indexOf(1));
        assertTrue(order.indexOf(1) < order.indexOf(2));
        assertTrue(order.indexOf(0) < order.indexOf(3));
    }
}