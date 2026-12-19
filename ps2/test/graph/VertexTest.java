package graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Tests for the Vertex class used by ConcreteVerticesGraph.
 */
public class VertexTest {

    // Testing strategy for Vertex:
    //   constructor: valid label / null label (invalid)
    //   setTarget / setSource: new edge / update of existing edge / weight 0 (removal)
    //                          / negative weight (invalid) / null label (invalid)
    //   observers: getLabel(), getTargets(), getSources() (copies)
    //   toString(): format "label [out={...}, in={...}]"

    @Test
    public void testNewVertexHasNoEdges() {
        Vertex v = new Vertex("A");
        assertEquals("A", v.getLabel());
        assertTrue(v.getTargets().isEmpty());
        assertTrue(v.getSources().isEmpty());
    }

    @Test
    public void testNullLabelThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Vertex(null));
    }

    @Test
    public void testSetTargetNewEdgeReturnsZero() {
        Vertex v = new Vertex("A");
        assertEquals(0, v.setTarget("B", 3));
        assertEquals(Map.of("B", 3), v.getTargets());
    }

    @Test
    public void testSetTargetUpdateReturnsPreviousWeight() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 3);
        assertEquals(3, v.setTarget("B", 8));
        assertEquals(Map.of("B", 8), v.getTargets());
    }

    @Test
    public void testSetTargetZeroRemovesEdge() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 3);
        assertEquals(3, v.setTarget("B", 0));
        assertTrue(v.getTargets().isEmpty());
    }

    @Test
    public void testSetTargetZeroOnMissingEdgeReturnsZero() {
        assertEquals(0, new Vertex("A").setTarget("B", 0));
    }

    @Test
    public void testSetSourceBehavesLikeSetTarget() {
        Vertex v = new Vertex("B");
        assertEquals(0, v.setSource("A", 2));
        assertEquals(Map.of("A", 2), v.getSources());
        assertEquals(2, v.setSource("A", 0));
        assertTrue(v.getSources().isEmpty());
    }

    @Test
    public void testTargetsAndSourcesAreIndependent() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 1);
        v.setSource("C", 2);
        assertEquals(Map.of("B", 1), v.getTargets());
        assertEquals(Map.of("C", 2), v.getSources());
    }

    @Test
    public void testGettersReturnCopies() {
        Vertex v = new Vertex("A");
        v.setTarget("B", 1);
        v.setSource("C", 2);
        v.getTargets().clear();
        v.getSources().clear();
        assertEquals(Map.of("B", 1), v.getTargets());
        assertEquals(Map.of("C", 2), v.getSources());
    }

    @Test
    public void testNegativeWeightThrows() {
        Vertex v = new Vertex("A");
        assertThrows(IllegalArgumentException.class, () -> v.setTarget("B", -1));
        assertThrows(IllegalArgumentException.class, () -> v.setSource("B", -1));
    }

    @Test
    public void testNullNeighbourThrows() {
        Vertex v = new Vertex("A");
        assertThrows(IllegalArgumentException.class, () -> v.setTarget(null, 1));
        assertThrows(IllegalArgumentException.class, () -> v.setSource(null, 1));
    }

    @Test
    public void testToStringFormat() {
        Vertex v = new Vertex("A");
        v.setTarget("C", 5);
        v.setTarget("B", 3);
        v.setSource("D", 1);
        assertEquals("A [out={B=3, C=5}, in={D=1}]", v.toString());
    }

    @Test
    public void testToStringWithoutEdges() {
        assertEquals("A [out={}, in={}]", new Vertex("A").toString());
    }
}
