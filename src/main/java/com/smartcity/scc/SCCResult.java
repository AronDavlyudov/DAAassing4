package com.smartcity.scc;

import com.smartcity.model.Graph;
import java.util.*;

public class SCCResult {
    private final List<List<Integer>> components;
    private final Map<Integer, Integer> componentMap; // node -> component index
    private final Graph condensationGraph;

    public SCCResult(List<List<Integer>> components, Map<Integer, Integer> componentMap, Graph condensationGraph) {
        this.components = components;
        this.componentMap = componentMap;
        this.condensationGraph = condensationGraph;
    }

    public List<List<Integer>> getComponents() { return components; }
    public Map<Integer, Integer> getComponentMap() { return componentMap; }
    public Graph getCondensationGraph() { return condensationGraph; }

    public void printComponents() {
        System.out.println("Strongly Connected Components:");
        for (int i = 0; i < components.size(); i++) {
            System.out.println("Component " + i + ": " + components.get(i) + " (size: " + components.get(i).size() + ")");
        }
        System.out.println("Total components: " + components.size());
    }
}