package com.smartcity.dagsp;

import com.smartcity.model.Graph;
import java.util.*;

public class DAGShortestPath {

    public static class ShortestPathResult {
        public final int[] distances;
        public final int[] predecessors;

        public ShortestPathResult(int[] distances, int[] predecessors) {
            this.distances = distances;
            this.predecessors = predecessors;
        }
    }

    public ShortestPathResult findShortestPaths(Graph graph, int source, List<Integer> topologicalOrder) {
        int n = graph.getNodeCount();
        int[] dist = new int[n];
        int[] pred = new int[n];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(pred, -1);
        dist[source] = 0;

        // Process nodes in topological order
        for (int node : topologicalOrder) {
            if (dist[node] != Integer.MAX_VALUE) {
                for (int neighbor : graph.getNeighbors(node)) {
                    int weight = graph.getEdgeWeight(node, neighbor);
                    if (dist[node] + weight < dist[neighbor]) {
                        dist[neighbor] = dist[node] + weight;
                        pred[neighbor] = node;
                    }
                }
            }
        }

        return new ShortestPathResult(dist, pred);
    }

    public List<Integer> reconstructPath(int target, int[] predecessors) {
        List<Integer> path = new ArrayList<>();
        if (predecessors[target] == -1 && target != 0) {
            return path; // No path exists
        }

        for (int at = target; at != -1; at = predecessors[at]) {
            path.add(at);
        }
        Collections.reverse(path);
        return path;
    }

    public void printShortestPaths(int source, int[] distances, int[] predecessors) {
        System.out.println("Shortest paths from node " + source + ":");
        for (int i = 0; i < distances.length; i++) {
            if (distances[i] == Integer.MAX_VALUE) {
                System.out.println("  to node " + i + ": NO PATH");
            } else {
                List<Integer> path = reconstructPath(i, predecessors);
                System.out.println("  to node " + i + ": distance=" + distances[i] + ", path=" + path);
            }
        }
    }
}