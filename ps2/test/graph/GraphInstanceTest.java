package graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Tests for instance methods of Graph<String>.
 *
 * This class is abstract: every implementation of Graph<String> is tested by a
 * subclass that overrides emptyInstance() to return a new empty graph of that
 * implementation. Tests must always use emptyInstance(), never Graph.empty().
 */
public abstract class GraphInstanceTest {

    // Testing strategy
    //
    // add(vertex):
    //   graph state: empty / already containing other vertices
    //   vertex: new / already in the graph (duplicate)
    //   label: ordinary / empty string / differs only in case / null (invalid)
    //   output: true (added) / false (duplicate, graph unchanged)
    //
    // set(source, target, weight):
    //   weight: 0 / positive / negative (invalid)
    //   edge: does not exist / exists (update or remove)
    //   endpoints: both exist / one missing / both missing / source == target (loop)
    //   labels: null source / null target (invalid)
    //   output: previous weight (0 if there was no edge)
    //   side effects: missing vertices added only when weight > 0; edges are directed
    //
    // remove(vertex):
    //   vertex: present / absent / null (invalid)
    //   edges: none / only outgoing / only incoming / both / loop
    //   other edges of the graph must be kept
    //
    // vertices():
    //   graph: empty / one vertex / several vertices
    //   result: unmodifiable, and a snapshot (not affected by later changes)
    //
    // sources(target) and targets(source):
    //   vertex: absent / present without edges / with one edge / with several edges
    //   graph changes: after update of weight / after edge removal / after vertex removal
    //   result: independent copy (modifying it does not change the graph)
    //   label: null (invalid)

    /** @return a new empty graph of the implementation being tested */
    public abstract Graph<String> emptyInstance();

    private static Map<String, Integer> mapOf(Object... keyValues) {
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], (Integer) keyValues[i + 1]);
        }
        return map;
    }

    // ---------------------------------------------------------------- general

    @Test
    public void testAssertionsEnabled() {
        // checkRep() relies on assertions: run the tests with -ea (Eclipse does this by default)
        assertThrows(AssertionError.class, () -> {
            assert false;
        });
    }

    // ------------------------------------------------------- creating a graph

    // covers: graph state = empty
    @Test
    public void testInitialVerticesEmpty() {
        assertEquals(Collections.emptySet(), emptyInstance().vertices(),
                "expected new graph to have no vertices");
    }

    // ----------------------------------------------------------- add(vertex)

    // covers: new vertex, output true
    @Test
    public void testAddNewVertexReturnsTrue() {
        assertTrue(emptyInstance().add("A"));
    }

    // covers: new vertex appears in vertices()
    @Test
    public void testAddNewVertexAppearsInVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertEquals(Set.of("A"), graph.vertices());
    }

    // covers: duplicate vertex, output false
    @Test
    public void testAddDuplicateReturnsFalse() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertFalse(graph.add("A"));
    }

    // covers: duplicate vertex, graph unchanged
    @Test
    public void testAddDuplicateDoesNotChangeVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("A");
        assertEquals(Set.of("A"), graph.vertices());
    }

    // covers: duplicate vertex keeps its edges
    @Test
    public void testAddDuplicateKeepsEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 4);
        graph.add("A");
        assertEquals(mapOf("B", 4), graph.targets("A"));
    }

    // covers: graph already containing other vertices
    @Test
    public void testAddMultipleVertices() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("A"));
        assertTrue(graph.add("B"));
        assertTrue(graph.add("C"));
        assertEquals(Set.of("A", "B", "C"), graph.vertices());
    }

    // covers: label = empty string
    @Test
    public void testAddEmptyStringLabel() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add(""));
        assertEquals(Set.of(""), graph.vertices());
    }

    // covers: labels differing only in case are different vertices
    @Test
    public void testAddLabelsAreCaseSensitive() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("a"));
        assertTrue(graph.add("A"));
        assertEquals(Set.of("a", "A"), graph.vertices());
    }

    // covers: label = null
    @Test
    public void testAddNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> emptyInstance().add(null));
    }

    // ------------------------------------------------ set(source, target, w)

    // covers: weight > 0, edge does not exist, both endpoints missing, output 0
    @Test
    public void testSetNewEdgeReturnsZero() {
        assertEquals(0, emptyInstance().set("A", "B", 3));
    }

    // covers: both endpoints missing -> both added
    @Test
    public void testSetNewEdgeAddsMissingVertices() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        assertEquals(Set.of("A", "B"), graph.vertices());
    }

    // covers: one endpoint missing -> only the missing one is added
    @Test
    public void testSetNewEdgeWithOneExistingVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.set("A", "B", 2);
        assertEquals(Set.of("A", "B"), graph.vertices());
    }

    // covers: edge visible from both ends
    @Test
    public void testSetNewEdgeVisibleInTargetsAndSources() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        assertEquals(mapOf("B", 3), graph.targets("A"));
        assertEquals(mapOf("A", 3), graph.sources("B"));
    }

    // covers: both endpoints exist
    @Test
    public void testSetEdgeBetweenExistingVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        assertEquals(0, graph.set("A", "B", 5));
        assertEquals(Set.of("A", "B"), graph.vertices());
        assertEquals(mapOf("B", 5), graph.targets("A"));
    }

    // covers: edge exists, update, output = previous weight
    @Test
    public void testSetUpdateReturnsPreviousWeight() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        assertEquals(3, graph.set("A", "B", 7));
    }

    // covers: edge exists, update changes the weight, no second edge is created
    @Test
    public void testSetUpdateChangesWeightOnly() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        graph.set("A", "B", 7);
        assertEquals(mapOf("B", 7), graph.targets("A"));
        assertEquals(mapOf("A", 7), graph.sources("B"));
        assertEquals(Set.of("A", "B"), graph.vertices());
    }

    // covers: weight = 0, edge exists, output = previous weight, edge removed
    @Test
    public void testSetZeroRemovesEdge() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        assertEquals(3, graph.set("A", "B", 0));
        assertTrue(graph.targets("A").isEmpty());
        assertTrue(graph.sources("B").isEmpty());
    }

    // covers: weight = 0 does not remove the vertices
    @Test
    public void testSetZeroKeepsVertices() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        graph.set("A", "B", 0);
        assertEquals(Set.of("A", "B"), graph.vertices());
    }

    // covers: weight = 0, edge does not exist, vertices exist
    @Test
    public void testSetZeroOnMissingEdgeReturnsZero() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        assertEquals(0, graph.set("A", "B", 0));
        assertEquals(Set.of("A", "B"), graph.vertices());
    }

    // covers: weight = 0, endpoints missing -> no vertex is added
    @Test
    public void testSetZeroOnMissingVerticesDoesNotAddVertices() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "B", 0));
        assertEquals(Collections.emptySet(), graph.vertices());
    }

    // covers: source == target (loop)
    @Test
    public void testSetLoop() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("A", "A", 4));
        assertEquals(Set.of("A"), graph.vertices());
        assertEquals(mapOf("A", 4), graph.targets("A"));
        assertEquals(mapOf("A", 4), graph.sources("A"));
    }

    // covers: edges are directed
    @Test
    public void testSetEdgesAreDirected() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        assertTrue(graph.targets("B").isEmpty());
        assertTrue(graph.sources("A").isEmpty());
    }

    // covers: edges in both directions are independent
    @Test
    public void testSetOppositeEdgesAreIndependent() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        graph.set("B", "A", 8);
        assertEquals(mapOf("B", 3), graph.targets("A"));
        assertEquals(mapOf("A", 8), graph.targets("B"));
    }

    // covers: several edges from the same source
    @Test
    public void testSetSeveralEdgesFromSameSource() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        graph.set("A", "C", 2);
        assertEquals(mapOf("B", 1, "C", 2), graph.targets("A"));
    }

    // covers: several edges to the same target
    @Test
    public void testSetSeveralEdgesToSameTarget() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "C", 1);
        graph.set("B", "C", 2);
        assertEquals(mapOf("A", 1, "B", 2), graph.sources("C"));
    }

    // covers: weight < 0
    @Test
    public void testSetNegativeWeightThrows() {
        assertThrows(IllegalArgumentException.class, () -> emptyInstance().set("A", "B", -1));
    }

    // covers: negative weight leaves the graph unchanged
    @Test
    public void testSetNegativeWeightDoesNotModifyGraph() {
        Graph<String> graph = emptyInstance();
        assertThrows(IllegalArgumentException.class, () -> graph.set("A", "B", -5));
        assertEquals(Collections.emptySet(), graph.vertices());
    }

    // covers: source = null
    @Test
    public void testSetNullSourceThrows() {
        assertThrows(IllegalArgumentException.class, () -> emptyInstance().set(null, "B", 1));
    }

    // covers: target = null
    @Test
    public void testSetNullTargetThrows() {
        assertThrows(IllegalArgumentException.class, () -> emptyInstance().set("A", null, 1));
    }

    // -------------------------------------------------------- remove(vertex)

    // covers: vertex present, no edges, output true
    @Test
    public void testRemoveExistingVertexReturnsTrue() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertTrue(graph.remove("A"));
    }

    // covers: vertex removed from vertices()
    @Test
    public void testRemoveVertexDisappearsFromVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        graph.add("B");
        graph.remove("A");
        assertEquals(Set.of("B"), graph.vertices());
    }

    // covers: vertex absent, output false, graph unchanged
    @Test
    public void testRemoveMissingVertexReturnsFalse() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertFalse(graph.remove("Z"));
        assertEquals(Set.of("A"), graph.vertices());
    }

    // covers: removing from an empty graph
    @Test
    public void testRemoveFromEmptyGraphReturnsFalse() {
        assertFalse(emptyInstance().remove("A"));
    }

    // covers: vertex with outgoing edges
    @Test
    public void testRemoveVertexRemovesOutgoingEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        graph.remove("A");
        assertEquals(Set.of("B"), graph.vertices());
        assertTrue(graph.sources("B").isEmpty());
    }

    // covers: vertex with incoming edges
    @Test
    public void testRemoveVertexRemovesIncomingEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        graph.remove("B");
        assertEquals(Set.of("A"), graph.vertices());
        assertTrue(graph.targets("A").isEmpty());
    }

    // covers: vertex with a loop
    @Test
    public void testRemoveVertexWithLoop() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "A", 2);
        assertTrue(graph.remove("A"));
        assertEquals(Collections.emptySet(), graph.vertices());
    }

    // covers: other edges of the graph are kept
    @Test
    public void testRemoveVertexKeepsOtherEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        graph.set("B", "C", 2);
        graph.set("C", "A", 3);
        graph.remove("A");
        assertEquals(Set.of("B", "C"), graph.vertices());
        assertEquals(mapOf("C", 2), graph.targets("B"));
        assertEquals(mapOf("B", 2), graph.sources("C"));
    }

    // covers: removed vertex can be added again, without its old edges
    @Test
    public void testRemoveThenAddAgainHasNoOldEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 1);
        graph.set("B", "A", 2);
        graph.remove("A");
        assertTrue(graph.add("A"));
        assertTrue(graph.targets("A").isEmpty());
        assertTrue(graph.sources("A").isEmpty());
        assertTrue(graph.targets("B").isEmpty());
    }

    // covers: vertex = null
    @Test
    public void testRemoveNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> emptyInstance().remove(null));
    }

    // ------------------------------------------------------------ vertices()

    // covers: result is unmodifiable
    @Test
    public void testVerticesIsUnmodifiable() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        Set<String> vertices = graph.vertices();
        assertThrows(UnsupportedOperationException.class, () -> vertices.add("B"));
        assertThrows(UnsupportedOperationException.class, () -> vertices.remove("A"));
        assertEquals(Set.of("A"), graph.vertices());
    }

    // covers: result is a snapshot
    @Test
    public void testVerticesIsSnapshot() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        Set<String> before = graph.vertices();
        graph.add("B");
        assertEquals(Set.of("A"), before);
        assertEquals(Set.of("A", "B"), graph.vertices());
    }

    // ------------------------------------------------ sources() and targets()

    // covers: vertex absent
    @Test
    public void testSourcesOfUnknownVertexIsEmpty() {
        assertTrue(emptyInstance().sources("A").isEmpty());
    }

    @Test
    public void testTargetsOfUnknownVertexIsEmpty() {
        assertTrue(emptyInstance().targets("A").isEmpty());
    }

    // covers: vertex present without edges
    @Test
    public void testSourcesOfIsolatedVertexIsEmpty() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertTrue(graph.sources("A").isEmpty());
    }

    @Test
    public void testTargetsOfIsolatedVertexIsEmpty() {
        Graph<String> graph = emptyInstance();
        graph.add("A");
        assertTrue(graph.targets("A").isEmpty());
    }

    // covers: sources/targets only report edges that were not removed
    @Test
    public void testSourcesAndTargetsAfterEdgeRemoval() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "C", 1);
        graph.set("B", "C", 2);
        graph.set("A", "C", 0);
        assertEquals(mapOf("B", 2), graph.sources("C"));
        assertTrue(graph.targets("A").isEmpty());
    }

    // covers: result is an independent copy (targets)
    @Test
    public void testTargetsResultIsIndependentCopy() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        Map<String, Integer> result = graph.targets("A");
        result.put("Z", 99);
        result.clear();
        assertEquals(mapOf("B", 3), graph.targets("A"));
    }

    // covers: result is an independent copy (sources)
    @Test
    public void testSourcesResultIsIndependentCopy() {
        Graph<String> graph = emptyInstance();
        graph.set("A", "B", 3);
        Map<String, Integer> result = graph.sources("B");
        result.put("Z", 99);
        result.clear();
        assertEquals(mapOf("A", 3), graph.sources("B"));
    }

    // covers: label = null
    @Test
    public void testSourcesNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> emptyInstance().sources(null));
    }

    @Test
    public void testTargetsNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> emptyInstance().targets(null));
    }
}
