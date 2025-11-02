package com.smartcity.dagsp;

import com.smartcity.model.Graph;
import java.util.*;

public class CriticalPath {

    public static class CriticalPathResult {
        public final int criticalPathLength;
        public final List<Integer> criticalPath;

        public CriticalPathResult(int criticalPathLength, List<Integer> criticalPath) {
            this.criticalPathLength = criticalPathLength;
            this.criticalPath = criticalPath;
        }
    }

    public CriticalPathResult findCriticalPath(Graph graph, List<Integer> topologicalOrder) {
        int n = graph.getNodeCount();
        int[] dist = new int[n];
        int[] pred = new int[n];

        Arrays.fill(dist, Integer.MIN_VALUE);
        Arrays.fill(pred, -1);

        for (int i = 0; i < n; i++) {
            dist[i] = 0;
        }

        // Process in topological order
        for (int node : topologicalOrder) {
            for (int neighbor : graph.getNeighbors(node)) {
                int weight = graph.getEdgeWeight(node, neighbor);
                if (dist[node] + weight > dist[neighbor]) {
                    dist[neighbor] = dist[node] + weight;
                    pred[neighbor] = node;
                }
            }
        }

        int maxDist = Integer.MIN_VALUE;
        int endNode = -1;
        for (int i = 0; i < n; i++) {
            if (dist[i] > maxDist) {
                maxDist = dist[i];
                endNode = i;
            }
        }

        List<Integer> path = reconstructPath(endNode, pred);

        return new CriticalPathResult(maxDist, path);
    }

    private List<Integer> reconstructPath(int endNode, int[] predecessors) {
        List<Integer> path = new ArrayList<>();
        for (int at = endNode; at != -1; at = predecessors[at]) {
            path.add(at);
        }
        Collections.reverse(path);
        return path;
    }

    public void printCriticalPath(CriticalPathResult result) {
        System.out.println("Critical Path Length: " + result.criticalPathLength);
        System.out.println("Critical Path: " + result.criticalPath);
    }
}