package com.smartcity.scc;

import com.smartcity.model.Graph;
import java.util.*;

public class TarjanSCC {
    private int index;
    private int[] indices;
    private int[] lowLinks;
    private boolean[] onStack;
    private Stack<Integer> stack;
    private List<List<Integer>> components;
    private Graph graph;

    public SCCResult findSCC(Graph graph) {
        this.graph = graph;
        int n = graph.getNodeCount();
        indices = new int[n];
        lowLinks = new int[n];
        onStack = new boolean[n];
        stack = new Stack<>();
        components = new ArrayList<>();

        Arrays.fill(indices, -1);
        index = 0;

        for (int node = 0; node < n; node++) {
            if (indices[node] == -1) {
                strongConnect(node);
            }
        }

        Graph condensationGraph = buildCondensationGraph();

        return new SCCResult(components, buildComponentMap(), condensationGraph);
    }

    private void strongConnect(int node) {
        indices[node] = index;
        lowLinks[node] = index;
        index++;
        stack.push(node);
        onStack[node] = true;

        for (int neighbor : graph.getNeighbors(node)) {
            if (indices[neighbor] == -1) {
                strongConnect(neighbor);
                lowLinks[node] = Math.min(lowLinks[node], lowLinks[neighbor]);
            } else if (onStack[neighbor]) {
                lowLinks[node] = Math.min(lowLinks[node], indices[neighbor]);
            }
        }

        if (lowLinks[node] == indices[node]) {
            List<Integer> component = new ArrayList<>();
            int w;
            do {
                w = stack.pop();
                onStack[w] = false;
                component.add(w);
            } while (w != node);
            components.add(component);
        }
    }

    private Graph buildCondensationGraph() {
        Map<Integer, Integer> nodeToComponent = buildComponentMap();
        Graph condensation = new Graph(components.size(), true);

        for (int i = 0; i < components.size(); i++) {
            for (int node : components.get(i)) {
                for (int neighbor : graph.getNeighbors(node)) {
                    int j = nodeToComponent.get(neighbor);
                    if (i != j) {
                        int currentWeight = condensation.getEdgeWeight(i, j);
                        int newWeight = graph.getEdgeWeight(node, neighbor);
                        if (currentWeight == 0 || newWeight < currentWeight) {
                            condensation.addEdge(i, j, newWeight);
                        }
                    }
                }
            }
        }

        return condensation;
    }

    private Map<Integer, Integer> buildComponentMap() {
        Map<Integer, Integer> map = new HashMap<>();
        for (int i = 0; i < components.size(); i++) {
            for (int node : components.get(i)) {
                map.put(node, i);
            }
        }
        return map;
    }
}
