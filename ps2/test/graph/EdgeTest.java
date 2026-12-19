package graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Tests for the Edge class used by ConcreteEdgesGraph.
 */
public class EdgeTest {

    // Testing strategy for Edge:
    //   constructor: valid (positive weight / zero weight / empty-string labels)
    //                invalid (null source / null target / negative weight)
    //   observers: getSource(), getTarget(), getWeight()
    //   toString(): format "source -> target (weight)"

    @Test
    public void testGetters() {
        Edge edge = new Edge("A", "B", 3);
        assertEquals("A", edge.getSource());
        assertEquals("B", edge.getTarget());
        assertEquals(3, edge.getWeight());
    }

    @Test
    public void testZeroWeightIsAllowed() {
        assertEquals(0, new Edge("A", "B", 0).getWeight());
    }

    @Test
    public void testEmptyStringLabelsAreAllowed() {
        Edge edge = new Edge("", "", 1);
        assertEquals("", edge.getSource());
        assertEquals("", edge.getTarget());
    }

    @Test
    public void testLoopEdge() {
        Edge edge = new Edge("A", "A", 2);
        assertEquals(edge.getSource(), edge.getTarget());
    }

    @Test
    public void testToStringFormat() {
        assertEquals("A -> B (3)", new Edge("A", "B", 3).toString());
    }

    @Test
    public void testNullSourceThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Edge(null, "B", 1));
    }

    @Test
    public void testNullTargetThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Edge("A", null, 1));
    }

    @Test
    public void testNegativeWeightThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Edge("A", "B", -1));
    }
}
