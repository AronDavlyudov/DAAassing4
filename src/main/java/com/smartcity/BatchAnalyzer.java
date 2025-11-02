package com.smartcity;

import com.smartcity.model.GraphData;
import com.smartcity.model.Graph;
import com.smartcity.scc.TarjanSCC;
import com.smartcity.scc.SCCResult;
import com.smartcity.topo.TopologicalSort;
import com.smartcity.dagsp.DAGShortestPath;
import com.smartcity.dagsp.CriticalPath;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.util.*;

public class BatchAnalyzer {

    public static void main(String[] args) {
        try {
            System.out.println("=== Batch Analysis of All Datasets ===\n");

            ObjectMapper mapper = new ObjectMapper();
            String[] categories = {"small", "medium", "large"};

            List<AnalysisResult> results = new ArrayList<>();

            for (String category : categories) {
                File categoryDir = new File("data/" + category);
                if (categoryDir.exists()) {
                    File[] files = categoryDir.listFiles((dir, name) -> name.endsWith(".json"));
                    if (files != null) {
                        Arrays.sort(files); // Sort files for consistent order
                        for (File file : files) {
                            System.out.println("Analyzing: " + file.getName());
                            try {
                                AnalysisResult result = analyzeDataset(mapper, file);
                                results.add(result);
                                System.out.println("✓ Completed: " + file.getName());
                            } catch (Exception e) {
                                System.err.println("✗ Failed to analyze: " + file.getName() + " - " + e.getMessage());
                            }
                            System.out.println();
                        }
                    }
                }
            }

            printSummary(results);

        } catch (Exception e) {
            System.err.println("Error in batch analysis: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static AnalysisResult analyzeDataset(ObjectMapper mapper, File file) throws Exception {
        GraphData graphData = mapper.readValue(file, GraphData.class);
        Graph graph = Graph.fromGraphData(graphData);

        AnalysisResult result = new AnalysisResult();
        result.datasetName = file.getName();
        result.nodeCount = graphData.getNodeCount();
        result.edgeCount = graphData.getEdges().size();

        long startTime = System.nanoTime();

        TarjanSCC tarjan = new TarjanSCC();
        SCCResult sccResult = tarjan.findSCC(graph);
        result.sccTime = System.nanoTime() - startTime;
        result.sccCount = sccResult.getComponents().size();
        result.largestSCC = sccResult.getComponents().stream()
                .mapToInt(List::size)
                .max().orElse(0);

        startTime = System.nanoTime();
        TopologicalSort topo = new TopologicalSort();
        try {
            List<Integer> topoOrder = topo.topologicalSort(sccResult.getCondensationGraph());
            result.topoTime = System.nanoTime() - startTime;
            result.isDAG = true;

            startTime = System.nanoTime();
            DAGShortestPath sp = new DAGShortestPath();
            Map<Integer, Integer> componentMap = sccResult.getComponentMap();
            int sourceComponent = componentMap.get(graphData.getSource());
            DAGShortestPath.ShortestPathResult spResult =
                    sp.findShortestPaths(sccResult.getCondensationGraph(), sourceComponent, topoOrder);
            result.spTime = System.nanoTime() - startTime;

            // Critical Path
            startTime = System.nanoTime();
            CriticalPath cp = new CriticalPath();
            CriticalPath.CriticalPathResult cpResult =
                    cp.findCriticalPath(sccResult.getCondensationGraph(), topoOrder);
            result.cpTime = System.nanoTime() - startTime;
            result.criticalPathLength = cpResult.criticalPathLength;

        } catch (IllegalArgumentException e) {
            result.isDAG = false;
            result.topoTime = result.spTime = result.cpTime = 0;
            result.criticalPathLength = 0;
        }

        result.print();
        return result;
    }

    private static void printSummary(List<AnalysisResult> results) {
        System.out.println("\n" + "=".repeat(120));
        System.out.println("SUMMARY OF ALL DATASETS");
        System.out.println("=".repeat(120));
        System.out.printf("%-25s %-6s %-6s %-4s %-8s %-6s %-10s %-10s %-10s %-10s %-12s%n",
                "Dataset", "Nodes", "Edges", "SCCs", "Max SCC", "DAG", "SCC(ms)", "Topo(ms)", "SP(ms)", "CP(ms)", "CP Length");
        System.out.println("-".repeat(120));

        for (AnalysisResult result : results) {
            System.out.printf("%-25s %-6d %-6d %-4d %-8d %-6s %-10.3f %-10.3f %-10.3f %-10.3f %-12d%n",
                    result.datasetName,
                    result.nodeCount,
                    result.edgeCount,
                    result.sccCount,
                    result.largestSCC,
                    result.isDAG ? "Yes" : "No",
                    result.sccTime / 1_000_000.0,
                    result.topoTime / 1_000_000.0,
                    result.spTime / 1_000_000.0,
                    result.cpTime / 1_000_000.0,
                    result.criticalPathLength);
        }

        // Calculate averages
        System.out.println("-".repeat(120));
        if (!results.isEmpty()) {
            double avgSccTime = results.stream().mapToLong(r -> r.sccTime).average().orElse(0) / 1_000_000.0;
            double avgTopoTime = results.stream().mapToLong(r -> r.topoTime).average().orElse(0) / 1_000_000.0;
            double avgSpTime = results.stream().mapToLong(r -> r.spTime).average().orElse(0) / 1_000_000.0;
            double avgCpTime = results.stream().mapToLong(r -> r.cpTime).average().orElse(0) / 1_000_000.0;

            System.out.printf("%-25s %-6s %-6s %-4s %-8s %-6s %-10.3f %-10.3f %-10.3f %-10.3f %-12s%n",
                    "AVERAGES", "", "", "", "", "",
                    avgSccTime, avgTopoTime, avgSpTime, avgCpTime, "");
        }
    }

    static class AnalysisResult {
        String datasetName;
        int nodeCount;
        int edgeCount;
        int sccCount;
        int largestSCC;
        boolean isDAG;
        long sccTime;
        long topoTime;
        long spTime;
        long cpTime;
        int criticalPathLength;

        void print() {
            System.out.printf("Results for %s:%n", datasetName);
            System.out.printf("  Nodes: %d, Edges: %d, Density: %.4f%n",
                    nodeCount, edgeCount, (double) edgeCount / (nodeCount * (nodeCount - 1)));
            System.out.printf("  SCCs: %d, Largest SCC: %d nodes%n", sccCount, largestSCC);
            System.out.printf("  Is DAG: %s%n", isDAG ? "Yes" : "No");
            System.out.printf("  Times: SCC=%.3fms, Topo=%.3fms, SP=%.3fms, CP=%.3fms%n",
                    sccTime / 1_000_000.0, topoTime / 1_000_000.0,
                    spTime / 1_000_000.0, cpTime / 1_000_000.0);
            if (isDAG) {
                System.out.printf("  Critical Path Length: %d%n", criticalPathLength);
            }
        }
    }
}