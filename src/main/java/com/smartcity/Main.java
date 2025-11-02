package com.smartcity;

import com.smartcity.model.GraphData;
import com.smartcity.model.Graph;
import com.smartcity.model.Edge;
import com.smartcity.scc.TarjanSCC;
import com.smartcity.scc.SCCResult;
import com.smartcity.topo.TopologicalSort;
import com.smartcity.dagsp.DAGShortestPath;
import com.smartcity.dagsp.CriticalPath;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("=== Smart City Scheduling System ===\n");

            // Если не указан файл, используем маленький граф по умолчанию
            String datasetPath = "data/small/small_1_simple_dag.json";
            if (args.length > 0) {
                datasetPath = args[0];
            }

            GraphData graphData = loadGraphData(datasetPath);
            runAnalysis(graphData, datasetPath);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.out.println("\nAvailable datasets:");
            listAvailableDatasets();
        }
    }

    private static GraphData loadGraphData(String filePath) throws Exception {
        File dataFile = new File(filePath);
        ObjectMapper mapper = new ObjectMapper();

        if (dataFile.exists()) {
            System.out.println("Loading graph from: " + filePath);
            return mapper.readValue(dataFile, GraphData.class);
        } else {
            // Если файл не найден, создаем тестовые данные
            System.out.println("File not found: " + filePath);
            System.out.println("Using default test data.");
            return createDefaultGraphData();
        }
    }

    private static void runAnalysis(GraphData graphData, String datasetName) {
        System.out.println("Analyzing: " + datasetName);
        System.out.println("Graph data: " + graphData);

        Graph graph = Graph.fromGraphData(graphData);
        graph.printGraph();

        System.out.println("\n" + "=".repeat(60));

        System.out.println("\n--- SCC Analysis ---");
        long startTime = System.nanoTime();
        TarjanSCC tarjan = new TarjanSCC();
        SCCResult sccResult = tarjan.findSCC(graph);
        long sccTime = System.nanoTime() - startTime;

        sccResult.printComponents();
        System.out.printf("SCC Time: %.3f ms%n", sccTime / 1_000_000.0);

        System.out.println("\n--- Condensation Graph ---");
        Graph condensationGraph = sccResult.getCondensationGraph();
        condensationGraph.printGraph();

        System.out.println("\n--- Topological Sort ---");
        startTime = System.nanoTime();
        TopologicalSort topo = new TopologicalSort();
        List<Integer> topoOrder;
        try {
            topoOrder = topo.topologicalSort(condensationGraph);
            long topoTime = System.nanoTime() - startTime;
            topo.printTopologicalOrder(topoOrder);
            System.out.printf("Topological Sort Time: %.3f ms%n", topoTime / 1_000_000.0);

            System.out.println("\n--- Shortest Paths in DAG ---");
            startTime = System.nanoTime();
            DAGShortestPath sp = new DAGShortestPath();

            Map<Integer, Integer> componentMap = sccResult.getComponentMap();
            int sourceComponent = componentMap.get(graphData.getSource());
            System.out.println("Source node " + graphData.getSource() + " is in component " + sourceComponent);

            DAGShortestPath.ShortestPathResult spResult =
                    sp.findShortestPaths(condensationGraph, sourceComponent, topoOrder);
            long spTime = System.nanoTime() - startTime;

            sp.printShortestPaths(sourceComponent, spResult.distances, spResult.predecessors);
            System.out.printf("Shortest Path Time: %.3f ms%n", spTime / 1_000_000.0);

            System.out.println("\n--- Critical Path Analysis ---");
            startTime = System.nanoTime();
            CriticalPath cp = new CriticalPath();
            CriticalPath.CriticalPathResult cpResult =
                    cp.findCriticalPath(condensationGraph, topoOrder);
            long cpTime = System.nanoTime() - startTime;

            cp.printCriticalPath(cpResult);
            System.out.printf("Critical Path Time: %.3f ms%n", cpTime / 1_000_000.0);

            System.out.println("\n=== PERFORMANCE SUMMARY ===");
            System.out.printf("SCC: %.3f ms%n", sccTime / 1_000_000.0);
            System.out.printf("Topological Sort: %.3f ms%n", topoTime / 1_000_000.0);
            System.out.printf("Shortest Path: %.3f ms%n", spTime / 1_000_000.0);
            System.out.printf("Critical Path: %.3f ms%n", cpTime / 1_000_000.0);
            System.out.printf("Total: %.3f ms%n", (sccTime + topoTime + spTime + cpTime) / 1_000_000.0);

        } catch (IllegalArgumentException e) {
            System.out.println("Cannot perform topological sort: " + e.getMessage());
            System.out.println("The condensation graph still contains cycles.");
        }
    }

    private static GraphData createDefaultGraphData() {
        GraphData graphData = new GraphData();
        graphData.setDirected(true);
        graphData.setNodeCount(8);
        graphData.setSource(0);
        graphData.setWeightModel("edge");

        List<Edge> edges = Arrays.asList(
                new Edge(0, 1, 3),
                new Edge(1, 2, 2),
                new Edge(2, 3, 4),
                new Edge(3, 1, 1),
                new Edge(4, 5, 2),
                new Edge(5, 6, 5),
                new Edge(6, 7, 1)
        );

        graphData.setEdges(edges);
        return graphData;
    }

    private static void listAvailableDatasets() {
        String[] categories = {"small", "medium", "large"};

        for (String category : categories) {
            File categoryDir = new File("data/" + category);
            if (categoryDir.exists() && categoryDir.isDirectory()) {
                System.out.println("\n--- " + category.toUpperCase() + " DATASETS ---");
                File[] files = categoryDir.listFiles((dir, name) -> name.endsWith(".json"));
                if (files != null) {
                    for (File file : files) {
                        System.out.println("  data/" + category + "/" + file.getName());
                    }
                }
            }
        }

        System.out.println("\nUsage examples:");
        System.out.println("  mvn exec:java -Dexec.mainClass=\"com.smartcity.Main\"");
        System.out.println("  mvn exec:java -Dexec.mainClass=\"com.smartcity.Main\" -Dexec.args=\"data/medium/medium_2_dense_dag.json\"");
        System.out.println("  mvn exec:java -Dexec.mainClass=\"com.smartcity.BatchAnalyzer\"");
    }
}