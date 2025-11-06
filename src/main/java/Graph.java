package graph;

import com.google.gson.Gson;
import java.io.FileReader;
import java.util.*;

/**
 * Directed weighted graph implementation
 */
public class Graph {
    private final int n; // number of vertices
    private final List<List<Edge>> adj; // adjacency list
    private final boolean directed;
    private final String weightModel; // "edge" or "node"

    public static class Edge {
        public int to;
        public int weight;

        public Edge(int to, int weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    public static class GraphData {
        public boolean directed;
        public int n;
        public List<EdgeData> edges;
        public int source;
        public String weight_model;
    }

    public static class EdgeData {
        public int u;
        public int v;
        public int w;
    }

    public Graph(int n, boolean directed, String weightModel) {
        this.n = n;
        this.directed = directed;
        this.weightModel = weightModel;
        this.adj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
    }

    public void addEdge(int u, int v, int weight) {
        adj.get(u).add(new Edge(v, weight));
    }

    public int getN() {
        return n;
    }

    public List<Edge> getAdj(int v) {
        return adj.get(v);
    }

    public boolean isDirected() {
        return directed;
    }

    public String getWeightModel() {
        return weightModel;
    }

    /**
     * Load graph from JSON file
     */
    public static Graph loadFromJson(String filename) throws Exception {
        Gson gson = new Gson();
        GraphData data = gson.fromJson(new FileReader(filename), GraphData.class);

        Graph g = new Graph(data.n, data.directed, data.weight_model);
        for (EdgeData e : data.edges) {
            g.addEdge(e.u, e.v, e.w);
        }

        return g;
    }

    /**
     * Create reverse graph (for Kosaraju's algorithm)
     */
    public Graph getReverse() {
        Graph rev = new Graph(n, directed, weightModel);
        for (int u = 0; u < n; u++) {
            for (Edge e : adj.get(u)) {
                rev.addEdge(e.to, u, e.weight);
            }
        }
        return rev;
    }
}