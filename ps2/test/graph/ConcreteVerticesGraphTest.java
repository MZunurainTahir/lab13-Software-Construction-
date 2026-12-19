package graph;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Tests for ConcreteVerticesGraph. The inherited tests of GraphInstanceTest run
 * against this implementation; the tests below cover toString().
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    // Testing strategy for ConcreteVerticesGraph.toString():
    //   same partitions as ConcreteEdgesGraph.toString(); the two
    //   implementations must print the same text for the same abstract value.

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

    @Test
    public void testSameAbstractValueGivesSameStringAsEdgesGraph() {
        Graph<String> edgesGraph = new ConcreteEdgesGraph();
        Graph<String> verticesGraph = emptyInstance();
        for (Graph<String> g : java.util.List.of(edgesGraph, verticesGraph)) {
            g.add("D");
            g.set("A", "B", 3);
            g.set("C", "A", 7);
            g.set("B", "B", 1);
        }
        assertEquals(edgesGraph.toString(), verticesGraph.toString());
    }
}
