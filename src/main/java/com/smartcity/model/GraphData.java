package com.smartcity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class GraphData {
    @JsonProperty("directed")
    private boolean directed;

    @JsonProperty("n")
    private int nodeCount;

    @JsonProperty("edges")
    private List<Edge> edges;

    @JsonProperty("source")
    private int source;

    @JsonProperty("weight_model")
    private String weightModel;

    public GraphData() {}

    public boolean isDirected() { return directed; }
    public int getNodeCount() { return nodeCount; }
    public List<Edge> getEdges() { return edges; }
    public int getSource() { return source; }
    public String getWeightModel() { return weightModel; }

    public void setDirected(boolean directed) { this.directed = directed; }
    public void setNodeCount(int nodeCount) { this.nodeCount = nodeCount; }
    public void setEdges(List<Edge> edges) { this.edges = edges; }
    public void setSource(int source) { this.source = source; }
    public void setWeightModel(String weightModel) { this.weightModel = weightModel; }

    @Override
    public String toString() {
        return String.format("Graph{n=%d, edges=%d, directed=%s, source=%d, weight_model=%s}",
                nodeCount, edges.size(), directed, source, weightModel);
    }
}