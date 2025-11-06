import com.google.gson.*;
import graph.scc.SCCDetector;
import graph.topo.TopologicalSort;
import graph.dagsp.DAGShortestPaths;
import graph.dagsp.DAGShortestPaths.Edge;

import java.io.FileReader;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        JsonObject root = JsonParser.parseReader(new FileReader("data/tasks.json")).getAsJsonObject();
        int n = root.get("n").getAsInt();
        JsonArray edgesJson = root.getAsJsonArray("edges");
        int source = root.get("source").getAsInt();

        List<List<Integer>> adj = new ArrayList<>();
        List<Edge> edges = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (JsonElement e : edgesJson) {
            JsonObject o = e.getAsJsonObject();
            int u = o.get("u").getAsInt();
            int v = o.get("v").getAsInt();
            int w = o.get("w").getAsInt();
            adj.get(u).add(v);
            edges.add(new Edge(u, v, w));
        }

        // 1️⃣ SCC detection
        SCCDetector scc = new SCCDetector(adj);
        List<List<Integer>> comps = scc.findSCCs();
        System.out.println("SCCs:");
        for (List<Integer> c : comps)
            System.out.println(" " + c + " (size=" + c.size() + ")");

        // 2️⃣ Condensation graph
        int m = comps.size();
        Map<Integer,Integer> nodeToComp = new HashMap<>();
        for (int i = 0; i < m; i++)
            for (int v : comps.get(i))
                nodeToComp.put(v, i);

        List<List<Integer>> dag = new ArrayList<>();
        for (int i = 0; i < m; i++) dag.add(new ArrayList<>());
        for (Edge e : edges) {
            int cu = nodeToComp.get(e.u), cv = nodeToComp.get(e.v);
            if (cu != cv && !dag.get(cu).contains(cv))
                dag.get(cu).add(cv);
        }

        // 3️⃣ Topological order
        List<Integer> topo = TopologicalSort.kahn(dag);
        System.out.println("\nTopological order of components: " + topo);

        // 4️⃣ Shortest & Longest paths on DAG (edge-weighted)
        DAGShortestPaths dsp = new DAGShortestPaths(n, edges);
        List<Integer> fullTopo = TopologicalSort.kahn(adj);
        var shortest = dsp.shortestPaths(source, fullTopo);
        var longest = dsp.longestPaths(source, fullTopo);

        System.out.println("\nShortest distances from source " + source + ": " + shortest);
        System.out.println("Longest distances from source " + source + ": " + longest);
    }
}
