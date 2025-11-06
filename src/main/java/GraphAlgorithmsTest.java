import graph.*;
import graph.scc.TarjanSCC;
import graph.topo.TopologicalSort;
import graph.dagsp.DAGShortestPath;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

/**
 * JUnit tests for graph algorithms
 */
public class GraphAlgorithmsTest {

    @Test
    public void testTarjanSCC_SimpleCycle() {
        // Graph: 0->1->2->0 (one SCC)
        graph.Graph g = new Graph(3, true, "edge");
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 0, 1);

        TarjanSCC tarjan = new TarjanSCC(g);
        List<List<Integer>> sccs = tarjan.findSCCs();

        assertEquals("Should have 1 SCC", 1, sccs.size());
        assertEquals("SCC should have 3 vertices", 3, sccs.get(0).size());
    }

    @Test
    public void testTarjanSCC_TwoComponents() {
        // Graph: 0->1->2->1 and 3->4->3
        Graph g = new Graph(5, true, "edge");
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 1, 1);
        g.addEdge(3, 4, 1);
        g.addEdge(4, 3, 1);

        TarjanSCC tarjan = new TarjanSCC(g);
        List<List<Integer>> sccs = tarjan.findSCCs();

        assertEquals("Should have 3 SCCs", 3, sccs.size());
    }

    @Test
    public void testTarjanSCC_NoSCC() {
        // DAG: 0->1->2
        Graph g = new Graph(3, true, "edge");
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);

        TarjanSCC tarjan = new TarjanSCC(g);
        List<List<Integer>> sccs = tarjan.findSCCs();

        assertEquals("Should have 3 SCCs (each vertex is its own SCC)", 3, sccs.size());
        for (List<Integer> scc : sccs) {
            assertEquals("Each SCC should have 1 vertex", 1, scc.size());
        }
    }

    @Test
    public void testTopologicalSort_SimpleDAG() {
        // DAG: 0->1->2, 0->2
        Graph g = new Graph(3, true, "edge");
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(0, 2, 1);

        TopologicalSort topo = new TopologicalSort(g);
        List<Integer> order = topo.kahnSort();

        assertNotNull("Should return valid order", order);
        assertEquals("Should contain all vertices", 3, order.size());

        // Verify topological property: u comes before v for edge u->v
        int pos0 = order.indexOf(0);
        int pos1 = order.indexOf(1);
        int pos2 = order.indexOf(2);

        assertTrue("0 should come before 1", pos0 < pos1);
        assertTrue("1 should come before 2", pos1 < pos2);
        assertTrue("0 should come before 2", pos0 < pos2);
    }

    @Test
    public void testTopologicalSort_CycleDetection() {
        // Graph with cycle: 0->1->2->0
        Graph g = new Graph(3, true, "edge");
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 0, 1);

        TopologicalSort topo = new TopologicalSort(g);
        List<Integer> order = topo.kahnSort();

        assertNull("Should return null for cyclic graph", order);
    }

    @Test
    public void testDAGShortestPath_SimplePath() {
        // DAG: 0->1(w=3)->2(w=2)
        Graph g = new Graph(3, true, "edge");
        g.addEdge(0, 1, 3);
        g.addEdge(1, 2, 2);

        DAGShortestPath dagSP = new DAGShortestPath(g);
        int[] dist = dagSP.shortestPaths(0);

        assertEquals("Distance to 0", 0, dist[0]);
        assertEquals("Distance to 1", 3, dist[1]);
        assertEquals("Distance to 2", 5, dist[2]);
    }

    @Test
    public void testDAGShortestPath_MultiplePathsChoosesShorter() {
        // DAG: 0->1(w=3)->2(w=2), 0->2(w=10)
        Graph g = new Graph(3, true, "edge");
        g.addEdge(0, 1, 3);
        g.addEdge(1, 2, 2);
        g.addEdge(0, 2, 10);

        DAGShortestPath dagSP = new DAGShortestPath(g);
        int[] dist = dagSP.shortestPaths(0);

        assertEquals("Should choose shorter path 0->1->2", 5, dist[2]);
    }

    @Test
    public void testDAGLongestPath() {
        // DAG: 0->1(w=3)->2(w=2), 0->2(w=4)
        Graph g = new Graph(3, true, "edge");
        g.addEdge(0, 1, 3);
        g.addEdge(1, 2, 2);
        g.addEdge(0, 2, 4);

        DAGShortestPath dagSP = new DAGShortestPath(g);
        DAGShortestPath.LongestPathResult result = dagSP.longestPath(0);

        assertEquals("Longest path length", 5, result.length);
        assertEquals("Critical path should be [0, 1, 2]", Arrays.asList(0, 1, 2), result.criticalPath);
    }

    @Test
    public void testCondensationGraph() {
        // Graph: 0->1->2->1, 3->4->3, 2->3
        Graph g = new Graph(5, true, "edge");
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 1, 1);
        g.addEdge(2, 3, 1);
        g.addEdge(3, 4, 1);
        g.addEdge(4, 3, 1);

        TarjanSCC tarjan = new TarjanSCC(g);
        List<List<Integer>> sccs = tarjan.findSCCs();
        Graph condensation = tarjan.buildCondensation();

        // Should have 3 SCCs: {0}, {1,2}, {3,4}
        assertEquals("Should have 3 SCCs", 3, sccs.size());
        assertEquals("Condensation should have 3 nodes", 3, condensation.getN());

        // Condensation should be a DAG
        TopologicalSort topo = new TopologicalSort(condensation);
        List<Integer> order = topo.kahnSort();
        assertNotNull("Condensation should be a DAG", order);
    }

    @Test
    public void testEmptyGraph() {
        Graph g = new Graph(0, true, "edge");

        TarjanSCC tarjan = new TarjanSCC(g);
        List<List<Integer>> sccs = tarjan.findSCCs();
        assertEquals("Empty graph should have 0 SCCs", 0, sccs.size());
    }

    @Test
    public void testSingleVertex() {
        Graph g = new Graph(1, true, "edge");

        TarjanSCC tarjan = new TarjanSCC(g);
        List<List<Integer>> sccs = tarjan.findSCCs();

        assertEquals("Should have 1 SCC", 1, sccs.size());
        assertEquals("SCC should contain vertex 0", Integer.valueOf(0), sccs.get(0).get(0));
    }

    @Test
    public void testDisconnectedComponents() {
        // Two separate components: 0->1 and 2->3
        Graph g = new Graph(4, true, "edge");
        g.addEdge(0, 1, 1);
        g.addEdge(2, 3, 1);

        TarjanSCC tarjan = new TarjanSCC(g);
        List<List<Integer>> sccs = tarjan.findSCCs();

        assertEquals("Should have 4 SCCs", 4, sccs.size());
    }
}