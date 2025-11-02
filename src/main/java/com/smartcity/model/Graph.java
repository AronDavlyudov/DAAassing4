package com.smartcity.model;

import java.util.*;

public class Graph {
    private final int nodeCount;
    private final Map<Integer, List<Integer>> adjacencyList;
    private final Map<String, Integer> edgeWeights; // key: "from-to"
    private final boolean directed;

    public Graph(int nodeCount, boolean directed) {
        this.nodeCount = nodeCount;
        this.directed = directed;
        this.adjacencyList = new HashMap<>();
        this.edgeWeights = new HashMap<>();

        // Initialize adjacency list for all nodes
        for (int i = 0; i < nodeCount; i++) {
            adjacencyList.put(i, new ArrayList<>());
        }
    }

    public static Graph fromGraphData(GraphData graphData) {
        Graph graph = new Graph(graphData.getNodeCount(), graphData.isDirected());

        for (Edge edge : graphData.getEdges()) {
            graph.addEdge(edge.getFrom(), edge.getTo(), edge.getWeight());
        }

        return graph;
    }

    public void addEdge(int from, int to, int weight) {
        if (from >= nodeCount || to >= nodeCount) {
            throw new IllegalArgumentException("Node index out of bounds");
        }

        adjacencyList.get(from).add(to);
        edgeWeights.put(from + "-" + to, weight);

        // If undirected, add reverse edge
        if (!directed) {
            adjacencyList.get(to).add(from);
            edgeWeights.put(to + "-" + from, weight);
        }
    }

    public List<Integer> getNeighbors(int node) {
        return adjacencyList.getOrDefault(node, new ArrayList<>());
    }

    public int getEdgeWeight(int from, int to) {
        return edgeWeights.getOrDefault(from + "-" + to, 0);
    }

    public boolean hasEdge(int from, int to) {
        return edgeWeights.containsKey(from + "-" + to);
    }

    public int getNodeCount() {
        return nodeCount;
    }

    public int getEdgeCount() {
        return edgeWeights.size();
    }

    public Set<Integer> getNodes() {
        Set<Integer> nodes = new HashSet<>();
        for (int i = 0; i < nodeCount; i++) {
            nodes.add(i);
        }
        return nodes;
    }

    public Graph getTranspose() {
        if (!directed) {
            return this; // Transpose of undirected graph is itself
        }

        Graph transpose = new Graph(nodeCount, directed);

        for (int from = 0; from < nodeCount; from++) {
            for (int to : getNeighbors(from)) {
                transpose.addEdge(to, from, getEdgeWeight(from, to));
            }
        }

        return transpose;
    }

    public void printGraph() {
        System.out.println("Graph (n=" + nodeCount + "):");
        for (int i = 0; i < nodeCount; i++) {
            System.out.print("Node " + i + ": ");
            for (int neighbor : getNeighbors(i)) {
                System.out.print(neighbor + "(w=" + getEdgeWeight(i, neighbor) + ") ");
            }
            System.out.println();
        }
    }
}