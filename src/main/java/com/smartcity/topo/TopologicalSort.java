package com.smartcity.topo;

import com.smartcity.model.Graph;
import java.util.*;

public class TopologicalSort {

    public List<Integer> topologicalSort(Graph graph) {
        int n = graph.getNodeCount();
        List<Integer> result = new ArrayList<>();
        boolean[] visited = new boolean[n];
        boolean[] tempMark = new boolean[n];

        for (int node = 0; node < n; node++) {
            if (!visited[node]) {
                visit(node, graph, visited, tempMark, result);
            }
        }

        Collections.reverse(result);
        return result;
    }

    private void visit(int node, Graph graph, boolean[] visited,
                       boolean[] tempMark, List<Integer> result) {
        if (tempMark[node]) {
            throw new IllegalArgumentException("Graph has cycles - cannot perform topological sort");
        }

        if (!visited[node]) {
            tempMark[node] = true;

            for (int neighbor : graph.getNeighbors(node)) {
                visit(neighbor, graph, visited, tempMark, result);
            }

            tempMark[node] = false;
            visited[node] = true;
            result.add(node);
        }
    }

    public void printTopologicalOrder(List<Integer> order) {
        System.out.println("Topological Order: " + order);
    }
}