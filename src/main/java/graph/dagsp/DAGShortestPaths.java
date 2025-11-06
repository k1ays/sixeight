package graph.dagsp;

import java.util.*;

public class DAGShortestPaths {
    static class Edge {
        int u, v, w;
        Edge(int u, int v, int w) { this.u = u; this.v = v; this.w = w; }
    }

    private final int n;
    private final List<List<Edge>> adj;

    public DAGShortestPaths(int n, List<Edge> edges) {
        this.n = n;
        adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (Edge e : edges) adj.get(e.u).add(e);
    }

    /** Topological Sort using DFS */
    private List<Integer> topoSort() {
        boolean[] visited = new boolean[n];
        Deque<Integer> stack = new ArrayDeque<>();
        for (int i = 0; i < n; i++)
            if (!visited[i])
                dfs(i, visited, stack);
        List<Integer> order = new ArrayList<>();
        while (!stack.isEmpty()) order.add(stack.pop());
        return order;
    }

    private void dfs(int u, boolean[] visited, Deque<Integer> stack) {
        visited[u] = true;
        for (Edge e : adj.get(u))
            if (!visited[e.v])
                dfs(e.v, visited, stack);
        stack.push(u);
    }

    /** Shortest paths from a source node in a DAG */
    public Map<Integer, Integer> shortestPaths(int source) {
        List<Integer> topo = topoSort();
        Map<Integer, Integer> dist = new HashMap<>();
        for (int i = 0; i < n; i++) dist.put(i, Integer.MAX_VALUE);
        dist.put(source, 0);

        for (int u : topo) {
            if (dist.get(u) == Integer.MAX_VALUE) continue;
            for (Edge e : adj.get(u)) {
                int newDist = dist.get(u) + e.w;
                if (newDist < dist.get(e.v))
                    dist.put(e.v, newDist);
            }
        }
        return dist;
    }

    public static void main(String[] args) {
        // Build the example graph
        List<Edge> edges = List.of(
                new Edge(0, 1, 3),
                new Edge(1, 2, 2),
                new Edge(2, 3, 4),
                new Edge(3, 1, 1),
                new Edge(4, 5, 2),
                new Edge(5, 6, 5),
                new Edge(6, 7, 1)
        );
        DAGShortestPaths dag = new DAGShortestPaths(8, edges);

        int source = 4;
        Map<Integer, Integer> dist = dag.shortestPaths(source);

        System.out.println("Shortest distances from source " + source + ":");
        for (int i = 0; i < 8; i++)
            System.out.println("  to " + i + " = " +
                    (dist.get(i) == Integer.MAX_VALUE ? "∞" : dist.get(i)));
    }
}
