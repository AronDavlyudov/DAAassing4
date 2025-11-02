package com.smartcity.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Edge {
    @JsonProperty("u")
    private int from;

    @JsonProperty("v")
    private int to;

    @JsonProperty("w")
    private int weight;

    public Edge() {}

    public Edge(int from, int to, int weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
    }

    public int getFrom() { return from; }
    public int getTo() { return to; }
    public int getWeight() { return weight; }

    public void setFrom(int from) { this.from = from; }
    public void setTo(int to) { this.to = to; }
    public void setWeight(int weight) { this.weight = weight; }

    @Override
    public String toString() {
        return String.format("(%d -> %d, w=%d)", from, to, weight);
    }
}