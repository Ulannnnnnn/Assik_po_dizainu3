package com.assik;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class MSTTest {

    static class GraphInput { int id; String name; List<String> nodes; List<Edge> edges; }
    static class InputData { List<GraphInput> graphs; }

    private InputData load() throws Exception {
        try (InputStream is = MSTTest.class.getClassLoader().getResourceAsStream("input.json")) {
            assertNotNull(is, "input.json not found in resources");
            String json = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return new Gson().fromJson(json, InputData.class);
        }
    }

    @Test
    void testAlgorithmsBasicCorrectness() throws Exception {
        for (GraphInput gi : load().graphs) {
            Graph g = new Graph(gi.nodes, gi.edges);
            var p = PrimAlgorithm.run(g);
            var k = KruskalAlgorithm.run(g);

            // количество рёбер в MST не превышает V-1
            assertTrue(p.mstEdges.size() <= Math.max(0, g.getVertexCount()-1), "Prim edges > V-1 on graph " + gi.id);
            assertTrue(k.mstEdges.size() <= Math.max(0, g.getVertexCount()-1), "Kruskal edges > V-1 on graph " + gi.id);

            // если граф связный, стоимости совпадают и ровно V-1 рёбер
            if (p.connected && k.connected) {
                assertEquals(g.getVertexCount()-1, p.mstEdges.size(), "Prim MST size wrong on " + gi.id);
                assertEquals(g.getVertexCount()-1, k.mstEdges.size(), "Kruskal MST size wrong on " + gi.id);
                assertEquals(p.totalCost, k.totalCost, "MST cost differs on " + gi.id);
                // acyclic (проверим через Union-Find на ребрах MST)
                assertTrue(isAcyclic(g.getNodes(), p.mstEdges));
                assertTrue(isAcyclic(g.getNodes(), k.mstEdges));
                // единая компонента
                assertTrue(singleComponent(g.getNodes(), p.mstEdges));
                assertTrue(singleComponent(g.getNodes(), k.mstEdges));
            }

            // метрики неотрицательны
            assertTrue(p.executionTimeMs >= 0 && k.executionTimeMs >= 0, "negative time on " + gi.id);
            assertTrue(p.operationCount >= 0 && k.operationCount >= 0, "negative ops on " + gi.id);
        }
    }

    private boolean isAcyclic(List<String> nodes, List<Edge> edges) {
        DSU dsu = new DSU(nodes);
        for (Edge e : edges) {
            if (!dsu.union(e.getFrom(), e.getTo())) return false; // попытка объединить уже соединённые → цикл
        }
        return true;
    }

    private boolean singleComponent(List<String> nodes, List<Edge> edges) {
        DSU dsu = new DSU(nodes);
        for (Edge e : edges) dsu.union(e.getFrom(), e.getTo());
        String root = dsu.find(nodes.get(0));
        for (String v : nodes) if (!dsu.find(v).equals(root)) return false;
        return true;
    }

    static class DSU {
        Map<String,String> p = new HashMap<>();
        Map<String,Integer> r = new HashMap<>();
        DSU(List<String> nodes){ for (String v: nodes){ p.put(v,v); r.put(v,0);} }
        String find(String x){ if(!p.get(x).equals(x)) p.put(x, find(p.get(x))); return p.get(x); }
        boolean union(String a,String b){
            String ra=find(a), rb=find(b); if(ra.equals(rb)) return false;
            int raR=r.get(ra), rbR=r.get(rb);
            if(raR<rbR) p.put(ra,rb);
            else if(raR>rbR) p.put(rb,ra);
            else { p.put(rb,ra); r.put(ra,raR+1); }
            return true;
        }
    }
}
