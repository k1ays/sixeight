package graph.scc;

import java.util.*;

public class SCCDetector {
    private final int n;
    private final List<List<Integer>> adj;
    private int time = 0;
    private int[] disc, low, stackMember;
    private Deque<Integer> stack;
    private List<List<Integer>> components;

    public SCCDetector(List<List<Integer>> adj) {
        this.adj = adj;
        this.n = adj.size();
    }

    public List<List<Integer>> findSCCs() {
        disc = new int[n];
        low = new int[n];
        stackMember = new int[n];
        stack = new ArrayDeque<>();
        components = new ArrayList<>();
        Arrays.fill(disc, -1);

        for (int i = 0; i < n; i++)
            if (disc[i] == -1)
                dfs(i);
        return components;
    }

    private void dfs(int u) {
        disc[u] = low[u] = ++time;
        stack.push(u);
        stackMember[u] = 1;

        for (int v : adj.get(u)) {
            if (disc[v] == -1) {
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (stackMember[v] == 1) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }

        if (low[u] == disc[u]) {
            List<Integer> comp = new ArrayList<>();
            while (true) {
                int v = stack.pop();
                stackMember[v] = 0;
                comp.add(v);
                if (v == u) break;
            }
            components.add(comp);
        }
    }
}
