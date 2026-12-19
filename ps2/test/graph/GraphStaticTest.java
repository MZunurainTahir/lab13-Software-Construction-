package graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;

import org.junit.jupiter.api.Test;

/**
 * Tests for the static method Graph.empty().
 */
public class GraphStaticTest {

    // Testing strategy for Graph.empty():
    //   The method has no inputs, so there is a single input partition.
    //   Output partitions:
    //     - the returned graph has no vertices
    //     - the returned graph has no edges (checked through sources/targets of a label)
    //     - every call returns a new, independent graph (modifying one does not affect another)

    // covers: the returned graph has no vertices
    @Test
    public void testEmptyVerticesEmpty() {
        assertEquals(Collections.emptySet(), Graph.empty().vertices(),
                "expected empty() graph to have no vertices");
    }

    // covers: the returned graph has no edges
    @Test
    public void testEmptyHasNoEdges() {
        Graph<String> graph = Graph.empty();
        assertTrue(graph.sources("A").isEmpty(), "expected no sources");
        assertTrue(graph.targets("A").isEmpty(), "expected no targets");
    }

    // covers: each call returns an independent graph
    @Test
    public void testEmptyReturnsIndependentGraphs() {
        Graph<String> first = Graph.empty();
        first.add("A");
        Graph<String> second = Graph.empty();
        assertEquals(Collections.emptySet(), second.vertices(),
                "expected a fresh graph that is not affected by changes to another one");
    }
}
