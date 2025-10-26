package com.assik;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {

    static class GraphInput {
        int id;
        String name;
        List<String> nodes;
        List<Edge> edges;
    }
    static class InputData { List<GraphInput> graphs; }

    static class AlgorithmResult {
        public List<Edge> mst_edges;
        public int total_cost;
        public int operations_count;
        public double execution_time_ms;
        public boolean connected;

        public AlgorithmResult(List<Edge> edges, int cost, int ops, double time, boolean connected) {
            this.mst_edges = edges;
            this.total_cost = cost;
            this.operations_count = ops;
            this.execution_time_ms = time;
            this.connected = connected;
        }
    }

    static class OutputGraph {
        int graph_id;
        String name;
        Map<String, Integer> input_stats;
        AlgorithmResult prim;
        AlgorithmResult kruskal;
        boolean costs_equal;
        String note;

        public OutputGraph(GraphInput g, Graph graph, AlgorithmResult prim, AlgorithmResult kruskal) {
            this.graph_id = g.id;
            this.name = g.name;
            this.input_stats = Map.of(
                    "vertices", graph.getVertexCount(),
                    "edges",    graph.getEdgeCount()
            );
            this.prim = prim;
            this.kruskal = kruskal;
            this.costs_equal = prim.connected && kruskal.connected && (prim.total_cost == kruskal.total_cost);
            this.note = (!prim.connected || !kruskal.connected) ? "disconnected graph: no MST" : "";
        }
    }

    static class OutputData { List<OutputGraph> results = new ArrayList<>(); }

    public static void main(String[] args) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        try {
            // read input.json from resources
            String inputJson;
            try (InputStream is = Main.class.getClassLoader().getResourceAsStream("input.json")) {
                if (is == null) throw new FileNotFoundException("input.json not found in resources");
                inputJson = new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            }
            InputData input = gson.fromJson(inputJson, InputData.class);
            if (input == null || input.graphs == null) throw new IllegalStateException("No graphs in input.json");

            OutputData out = new OutputData();
            StringBuilder csv = new StringBuilder("graph_id;name;algo;total_cost;exec_ms;ops;vertices;edges;connected;costs_equal;note\n");

            for (GraphInput g : input.graphs) {
                Graph graph = new Graph(g.nodes, g.edges);

                var prim = PrimAlgorithm.run(graph);
                var kruskal = KruskalAlgorithm.run(graph);

                var primOut = new AlgorithmResult(
                        prim.mstEdges, prim.totalCost, prim.operationCount, prim.executionTimeMs, prim.connected);
                var kruskalOut = new AlgorithmResult(
                        kruskal.mstEdges, kruskal.totalCost, kruskal.operationCount, kruskal.executionTimeMs, kruskal.connected);

                var og = new OutputGraph(g, graph, primOut, kruskalOut);
                out.results.add(og);

                // CSV rows
                csv.append(og.graph_id).append(";").append(s(og.name)).append(";Prim;")
                        .append(primOut.total_cost).append(";")
                        .append(primOut.execution_time_ms).append(";")
                        .append(primOut.operations_count).append(";")
                        .append(og.input_stats.get("vertices")).append(";")
                        .append(og.input_stats.get("edges")).append(";")
                        .append(primOut.connected).append(";")
                        .append(og.costs_equal).append(";")
                        .append(s(og.note)).append("\n");

                csv.append(og.graph_id).append(";").append(s(og.name)).append(";Kruskal;")
                        .append(kruskalOut.total_cost).append(";")
                        .append(kruskalOut.execution_time_ms).append(";")
                        .append(kruskalOut.operations_count).append(";")
                        .append(og.input_stats.get("vertices")).append(";")
                        .append(og.input_stats.get("edges")).append(";")
                        .append(kruskalOut.connected).append(";")
                        .append(og.costs_equal).append(";")
                        .append(s(og.note)).append("\n");
            }

            // write output.json and results.csv to working dir
            Files.writeString(Paths.get("output.json"), gson.toJson(out));
            Files.writeString(Paths.get("results.csv"), csv.toString());

            System.out.println("Success. Saved output.json and results.csv in working directory.");

        } catch (Exception e) {
            System.err.println("Error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

    private static String s(String x) { return x == null ? "" : x.replace(";", ","); }
}
