package com.assik;

import java.util.*;

public class KruskalAlgorithm {

    public static class Result {
        public List<Edge> mstEdges;
        public int totalCost;
        public int operationCount;
        public double executionTimeMs;
        public boolean connected; // NEW

        public Result(List<Edge> mstEdges, int totalCost, int operationCount, double executionTimeMs, boolean connected) {
            this.mstEdges = mstEdges;
            this.totalCost = totalCost;
            this.operationCount = operationCount;
            this.executionTimeMs = executionTimeMs;
            this.connected = connected;
        }
    }

    // Disjoint Set (Union-Find) with rank + path compression
    static class UnionFind {
        private final Map<String, String> parent = new HashMap<>();
        private final Map<String, Integer> rank = new HashMap<>();
        private int ops = 0; // локальный счётчик операций (find/union)

        public void makeSet(List<String> nodes) {
            for (String node : nodes) {
                parent.put(node, node); ops++;
                rank.put(node, 0); ops++;
            }
        }

        public String find(String node) {
            ops++;
            if (!parent.get(node).equals(node)) {
                parent.put(node, find(parent.get(node))); ops++; // path compression присвоение
            }
            return parent.get(node);
        }

        public boolean union(String a, String b) {
            String ra = find(a); String rb = find(b); ops += 0; // find уже посчитали
            if (ra.equals(rb)) { ops++; return false; }
            // union by rank
            int rra = rank.get(ra), rrb = rank.get(rb); ops += 2;
            if (rra < rrb) { parent.put(ra, rb); ops++; }
            else if (rra > rrb) { parent.put(rb, ra); ops++; }
            else { parent.put(rb, ra); rank.put(ra, rra + 1); ops += 2; }
            return true;
        }

        public int getOps() { return ops; }
    }

    public static Result run(Graph graph) {
        long startTime = System.nanoTime();

        List<Edge> mstEdges = new ArrayList<>();
        List<Edge> sorted = new ArrayList<>(graph.getEdges());
        // сортируем по весу
        sorted.sort(Comparator.comparingInt(Edge::getWeight));

        UnionFind uf = new UnionFind();
        uf.makeSet(graph.getNodes());

        for (Edge e : sorted) {
            if (mstEdges.size() == Math.max(0, graph.getVertexCount() - 1)) break;
            if (uf.union(e.getFrom(), e.getTo())) {
                mstEdges.add(e);
            }
        }

        long endTime = System.nanoTime();
        double elapsedMs = (endTime - startTime) / 1_000_000.0;

        int totalCost = mstEdges.stream().mapToInt(Edge::getWeight).sum();
        boolean connected = (graph.getVertexCount() == 0) || (mstEdges.size() == graph.getVertexCount() - 1);
        int operations = uf.getOps();

        return new Result(mstEdges, totalCost, operations, elapsedMs, connected);
    }
}
