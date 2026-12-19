package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph<String> that stores the vertices in a set and
 * the edges in a list of Edge objects ("edges-based" representation).
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = the weighted directed graph whose vertex set is
    //   `vertices` and which has an edge from s to t with weight w for every
    //   Edge(s, t, w) in `edges` (and no other edges).
    //
    // Representation invariant:
    //   - vertices and edges are non-null, and contain no null elements
    //   - the source and the target of every edge in `edges` are in `vertices`
    //   - every edge in `edges` has a weight > 0
    //   - no two edges in `edges` have the same (source, target) pair
    //
    // Safety from rep exposure:
    //   - both fields are private and final
    //   - Edge is immutable (all its fields are private, final and immutable)
    //   - vertices() returns an unmodifiable copy of the set, never the field itself
    //   - sources() and targets() return newly created maps
    //   - no method returns or stores a reference to `vertices` or `edges`;
    //     the only mutable data crossing the boundary are fresh copies
    //   - the vertex labels (Strings) and weights (ints) are immutable

    /** Create an empty graph. */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /** Assert the representation invariant. */
    private void checkRep() {
        assert vertices != null;
        assert edges != null;
        for (String v : vertices) {
            assert v != null;
        }
        Set<List<String>> seenPairs = new HashSet<>();
        for (Edge e : edges) {
            assert e != null;
            assert vertices.contains(e.getSource());
            assert vertices.contains(e.getTarget());
            assert e.getWeight() > 0;
            boolean firstTime = seenPairs.add(List.of(e.getSource(), e.getTarget()));
            assert firstTime;
        }
    }

    private static void requireLabel(String label) {
        if (label == null) {
            throw new IllegalArgumentException("vertex label must not be null");
        }
    }

    @Override
    public boolean add(String vertex) {
        requireLabel(vertex);
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        requireLabel(source);
        requireLabel(target);
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        int previous = 0;
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                previous = e.getWeight();
                it.remove();
                break;
            }
        }
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        requireLabel(vertex);
        if (!vertices.remove(vertex)) {
            return false;
        }
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        requireLabel(target);
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        requireLabel(source);
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    /**
     * @return a human-readable description of this graph, with the vertices
     *         sorted alphabetically and the edges sorted by source, then target,
     *         e.g. "Graph{vertices=[A, B, C], edges=[A -> B (3), B -> C (5)]}"
     */
    @Override
    public String toString() {
        List<String> sortedVertices = new ArrayList<>(vertices);
        Collections.sort(sortedVertices);
        List<Edge> sortedEdges = new ArrayList<>(edges);
        sortedEdges.sort(Comparator.comparing(Edge::getSource).thenComparing(Edge::getTarget));
        return "Graph{vertices=" + sortedVertices + ", edges=" + sortedEdges + "}";
    }
}

/**
 * An immutable weighted directed edge between two vertices of a graph.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = the directed edge from the vertex labeled
    //   `source` to the vertex labeled `target`, with the given weight.
    //
    // Representation invariant:
    //   source != null, target != null, weight >= 0
    //
    // Safety from rep exposure:
    //   All fields are private and final, and their types (String, int) are
    //   immutable. The class has no mutators, so an Edge is immutable and
    //   can be shared freely.

    /**
     * Create an edge.
     *
     * @param source label of the source vertex, must not be null
     * @param target label of the target vertex, must not be null
     * @param weight nonnegative weight of the edge
     * @throws IllegalArgumentException if source or target is null, or weight is negative
     */
    Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight >= 0;
    }

    /** @return the label of the source vertex */
    String getSource() {
        return source;
    }

    /** @return the label of the target vertex */
    String getTarget() {
        return target;
    }

    /** @return the weight of this edge */
    int getWeight() {
        return weight;
    }

    /** @return a string of the form "source -> target (weight)" */
    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
