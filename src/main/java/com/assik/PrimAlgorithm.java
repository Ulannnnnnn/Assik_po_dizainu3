package com.assik;

import java.util.*;

public class PrimAlgorithm {

    public static class Result {
        public List<Edge> mstEdges;
        public int totalCost;
        public int operationCount;    // считаем ключевые действия: добавления/извлечения из кучи, проверки
        public double executionTimeMs;
        public boolean connected;     // NEW

        public Result(List<Edge> mstEdges, int totalCost, int operationCount, double executionTimeMs, boolean connected) {
            this.mstEdges = mstEdges;
            this.totalCost = totalCost;
            this.operationCount = operationCount;
            this.executionTimeMs = executionTimeMs;
            this.connected = connected;
        }
    }

    private static class PQItem implements Comparable<PQItem> {
        Edge edge;
        int weight;
        PQItem(Edge e) { this.edge = e; this.weight = e.getWeight(); }
        @Override public int compareTo(PQItem o) { return Integer.compare(this.weight, o.weight); }
    }

    public static Result run(Graph graph) {
        long startTime = System.nanoTime();

        List<Edge> mstEdges = new ArrayList<>();
        int operations = 0;

        List<String> nodes = graph.getNodes();
        if (nodes.isEmpty()) {
            double elapsed = (System.nanoTime() - startTime) / 1_000_000.0;
            return new Result(mstEdges, 0, operations, elapsed, true);
        }

        Set<String> visited = new HashSet<>();
        PriorityQueue<PQItem> pq = new PriorityQueue<>();

        // стартуем с первой вершины
        String start = nodes.get(0);
        visited.add(start);

        // кладём только смежные рёбра
        for (Edge e : graph.neighbors(start)) {
            pq.add(new PQItem(e)); operations++;
        }

        while (!pq.isEmpty() && mstEdges.size() < nodes.size() - 1) {
            PQItem item = pq.poll(); operations++;
            Edge edge = item.edge;

            String u = edge.getFrom();
            String v = edge.getTo();

            String newNode = null;
            if (visited.contains(u) && !visited.contains(v)) newNode = v;
            else if (visited.contains(v) && !visited.contains(u)) newNode = u;
            else continue; // либо оба посещены (skip), либо оба не посещены (непограничное ребро)

            mstEdges.add(edge);
            visited.add(newNode);

            // добавляем в кучу только рёбра из newNode, ведущие к непосещённым
            for (Edge e : graph.neighbors(newNode)) {
                String other = e.getFrom().equals(newNode) ? e.getTo() : e.getFrom();
                if (!visited.contains(other)) { pq.add(new PQItem(e)); operations++; }
            }
        }

        long endTime = System.nanoTime();
        double elapsedMs = (endTime - startTime) / 1_000_000.0;

        int totalCost = mstEdges.stream().mapToInt(Edge::getWeight).sum();
        boolean connected = (visited.size() == nodes.size());

        return new Result(mstEdges, totalCost, operations, elapsedMs, connected);
    }
}
