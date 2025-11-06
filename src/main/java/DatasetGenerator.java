import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileWriter;
import java.util.*;

/**
 * Generator for test datasets of various sizes and structures
 */
public class DatasetGenerator {

    static class GraphData {
        boolean directed = true;
        int n;
        List<EdgeData> edges = new ArrayList<>();
        int source;
        String weight_model = "edge";
    }

    static class EdgeData {
        int u, v, w;

        EdgeData(int u, int v, int w) {
            this.u = u;
            this.v = v;
            this.w = w;
        }
    }

    public static void main(String[] args) {
        // Generate 9 datasets: 3 small, 3 medium, 3 large

        // Small datasets (6-10 nodes)
        generateDataset("data/small_cyclic_1.json", 6, 8, true, "Small cyclic graph with 1 cycle");
        generateDataset("data/small_dag_1.json", 7, 9, false, "Small DAG");
        generateDataset("data/small_multi_scc.json", 8, 12, true, "Small graph with 2 SCCs");

        // Medium datasets (10-20 nodes)
        generateDataset("data/medium_sparse.json", 12, 15, true, "Medium sparse graph");
        generateDataset("data/medium_dense.json", 15, 40, true, "Medium dense graph with multiple SCCs");
        generateDataset("data/medium_dag.json", 18, 25, false, "Medium DAG");

        // Large datasets (20-50 nodes)
        generateDataset("data/large_sparse.json", 30, 45, true, "Large sparse graph");
        generateDataset("data/large_dense.json", 40, 120, true, "Large dense graph");
        generateDataset("data/large_dag.json", 50, 80, false, "Large DAG for performance testing");

        System.out.println("All 9 datasets generated successfully!");
    }

    /**
     * Generate a dataset with specified parameters
     */
    private static void generateDataset(String filename, int n, int numEdges, boolean includeCycles, String description) {
        System.out.println("Generating: " + filename);
        System.out.println("  " + description);
        System.out.println("  Nodes: " + n + ", Edges: " + numEdges + ", Cyclic: " + includeCycles);

        GraphData data = new GraphData();
        data.n = n;
        data.source = 0;

        Random rand = new Random(filename.hashCode()); // Deterministic based on filename
        Set<String> edgeSet = new HashSet<>();

        if (includeCycles) {
            // Create graph with cycles
            // First, create a backbone path to ensure connectivity
            for (int i = 0; i < n - 1; i++) {
                int weight = rand.nextInt(10) + 1;
                data.edges.add(new EdgeData(i, i + 1, weight));
                edgeSet.add(i + "-" + (i + 1));
            }

            // Add a cycle: connect last vertex back to middle
            int cycleBack = n / 3;
            int weight = rand.nextInt(10) + 1;
            data.edges.add(new EdgeData(n - 1, cycleBack, weight));
            edgeSet.add((n - 1) + "-" + cycleBack);

            // Add another cycle if we have enough nodes
            if (n >= 8) {
                int start = n / 2;
                int end = start + 2;
                if (end < n) {
                    weight = rand.nextInt(10) + 1;
                    String edge = end + "-" + start;
                    if (!edgeSet.contains(edge)) {
                        data.edges.add(new EdgeData(end, start, weight));
                        edgeSet.add(edge);
                    }
                }
            }

            // Fill remaining edges randomly
            while (data.edges.size() < numEdges) {
                int u = rand.nextInt(n);
                int v = rand.nextInt(n);
                if (u != v) {
                    String edge = u + "-" + v;
                    if (!edgeSet.contains(edge)) {
                        weight = rand.nextInt(10) + 1;
                        data.edges.add(new EdgeData(u, v, weight));
                        edgeSet.add(edge);
                    }
                }
            }

        } else {
            // Create DAG (no cycles)
            // Use topological levels to ensure no back edges
            int levelsCount = Math.min(5, n / 2);
            List<List<Integer>> levels = new ArrayList<>();
            for (int i = 0; i < levelsCount; i++) {
                levels.add(new ArrayList<>());
            }

            // Distribute vertices across levels
            for (int i = 0; i < n; i++) {
                int level = (i * levelsCount) / n;
                levels.get(level).add(i);
            }

            // Add edges only from lower levels to higher levels
            int edgesAdded = 0;
            for (int level = 0; level < levelsCount - 1 && edgesAdded < numEdges; level++) {
                for (int u : levels.get(level)) {
                    // Connect to next levels
                    for (int nextLevel = level + 1; nextLevel < levelsCount && edgesAdded < numEdges; nextLevel++) {
                        if (!levels.get(nextLevel).isEmpty()) {
                            int v = levels.get(nextLevel).get(rand.nextInt(levels.get(nextLevel).size()));
                            String edge = u + "-" + v;
                            if (!edgeSet.contains(edge)) {
                                int weight = rand.nextInt(10) + 1;
                                data.edges.add(new EdgeData(u, v, weight));
                                edgeSet.add(edge);
                                edgesAdded++;
                            }
                        }
                    }
                }
            }

            // Add more edges if needed
            while (data.edges.size() < numEdges) {
                int u = rand.nextInt(n);
                int v = rand.nextInt(n);
                if (u < v) { // Ensure DAG property (u < v)
                    String edge = u + "-" + v;
                    if (!edgeSet.contains(edge)) {
                        int weight = rand.nextInt(10) + 1;
                        data.edges.add(new EdgeData(u, v, weight));
                        edgeSet.add(edge);
                    }
                }
            }
        }

        // Write to file
        try {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            FileWriter writer = new FileWriter(filename);
            gson.toJson(data, writer);
            writer.close();
            System.out.println("  ✓ Generated with " + data.edges.size() + " edges\n");
        } catch (Exception e) {
            System.err.println("  ✗ Error: " + e.getMessage() + "\n");
        }
    }
}