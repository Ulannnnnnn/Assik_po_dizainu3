package com.assik;

import java.util.*;

public class Graph {
    private final List<String> nodes;
    private final List<Edge> edges;
    private final Map<String, List<Edge>> adj; // NEW

    public Graph(List<String> nodes, List<Edge> edges) {
        this.nodes = nodes != null ? new ArrayList<>(nodes) : new ArrayList<>();
        this.edges = edges != null ? new ArrayList<>(edges) : new ArrayList<>();
        this.adj = new HashMap<>();
        buildAdjacency();
    }

    private void buildAdjacency() {
        for (String v : nodes) adj.put(v, new ArrayList<>());
        for (Edge e : edges) {
            // граф неориентированный
            adj.get(e.getFrom()).add(e);
            adj.get(e.getTo()).add(e);
        }
    }

    public List<String> getNodes() { return nodes; }
    public List<Edge> getEdges() { return edges; }

    public List<Edge> neighbors(String node) {
        return adj.getOrDefault(node, Collections.emptyList());
    }

    public int getVertexCount() { return nodes.size(); }
    public int getEdgeCount() { return edges.size(); }

    public void addEdge(Edge edge) {
        edges.add(edge);
        // поддержать adj
        adj.computeIfAbsent(edge.getFrom(), k -> new ArrayList<>()).add(edge);
        adj.computeIfAbsent(edge.getTo(), k -> new ArrayList<>()).add(edge);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ").append(nodes).append("\n");
        sb.append("Edges:\n");
        for (Edge e : edges) {
            sb.append("  ").append(e).append("\n");
        }
        return sb.toString();
    }
}
