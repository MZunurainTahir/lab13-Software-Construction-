package graph;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Tests for ConcreteEdgesGraph. The inherited tests of GraphInstanceTest run
 * against this implementation; the tests below cover toString().
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    // Testing strategy for ConcreteEdgesGraph.toString():
    //   graph: empty / vertices without edges / vertices with edges
    //   insertion order: sorted / not sorted (output must be sorted)
    //   after modification: after remove / after edge removal

    @Test
    public void testToStringEmptyGraph() {
        assertEquals("Graph{vertices=[], edges=[]}", emptyInstance().toString());
    }

    @Test
    public void testToStringVerticesWithoutEdgesAreSorted() {
        Graph<String> graph = emptyInstance();
        graph.add("B");
        graph.add("A");
        assertEquals("Graph{vertices=[A, B], edges=[]}", graph.toString());
    }

    @Test
    public void testToStringWithEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        graph.set("B", "C", 5);
        assertEquals("Graph{vertices=[A, B, C], edges=[A -> B (3), B -> C (5)]}", graph.toString());
    }

    @Test
    public void testToStringEdgesSortedRegardlessOfInsertionOrder() {
        Graph<String> graph = emptyInstance();
        graph.set("B", "C", 5);
        graph.set("A", "C", 2);
        graph.set("A", "B", 3);
        assertEquals("Graph{vertices=[A, B, C], edges=[A -> B (3), A -> C (2), B -> C (5)]}",
                graph.toString());
    }

    @Test
    public void testToStringAfterRemovals() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        graph.set("B", "C", 5);
        graph.set("A", "B", 0);
        graph.remove("C");
        assertEquals("Graph{vertices=[A, B], edges=[]}", graph.toString());
    }
}
