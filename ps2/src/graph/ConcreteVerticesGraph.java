package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * An implementation of Graph<String> that stores a list of Vertex objects,
 * each of which keeps its own incoming and outgoing edges
 * ("vertices-based" representation).
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = the weighted directed graph whose vertices are the labels
    //   of the Vertex objects in `vertices`, and which has an edge from s to t
    //   with weight w iff the Vertex labeled s has the entry t -> w in its
    //   `targets` map (equivalently, the Vertex labeled t has s -> w in `sources`).
    //
    // Representation invariant:
    //   - vertices is non-null and has no null elements
    //   - the labels of the vertices in the list are distinct
    //   - every key of a vertex's `targets` or `sources` map is the label of a
    //     vertex in the list
    //   - edges are stored consistently on both ends: Vertex s has t -> w in
    //     `targets` iff Vertex t has s -> w in `sources`
    //   (the weights are > 0 and the labels non-null: guaranteed by Vertex's own invariant)
    //
    // Safety from rep exposure:
    //   - `vertices` is private and final and is never returned or stored from a parameter
    //   - Vertex objects are never returned to the client; only Strings and
    //     Integers (immutable) are returned
    //   - vertices() returns an unmodifiable set of copied labels
    //   - sources() and targets() return fresh maps copied by Vertex.getSources()
    //     and Vertex.getTargets()

    /** Create an empty graph. */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    /** Assert the representation invariant. */
    private void checkRep() {
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null;
            boolean firstTime = labels.add(v.getLabel());
            assert firstTime;
        }
        for (Vertex v : vertices) {
            for (Map.Entry<String, Integer> out : v.getTargets().entrySet()) {
                Vertex t = find(out.getKey());
                assert t != null;
                assert out.getValue().equals(t.getSources().get(v.getLabel()));
            }
            for (Map.Entry<String, Integer> in : v.getSources().entrySet()) {
                Vertex s = find(in.getKey());
                assert s != null;
                assert in.getValue().equals(s.getTargets().get(v.getLabel()));
            }
        }
    }

    private static void requireLabel(String label) {
        if (label == null) {
            throw new IllegalArgumentException("vertex label must not be null");
        }
    }

    /** @return the Vertex labeled label, or null if there is none */
    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    /** @return the Vertex labeled label, creating and adding it if necessary */
    private Vertex findOrCreate(String label) {
        Vertex v = find(label);
        if (v == null) {
            v = new Vertex(label);
            vertices.add(v);
        }
        return v;
    }

    @Override
    public boolean add(String vertex) {
        requireLabel(vertex);
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        requireLabel(source);
        requireLabel(target);
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        int previous = 0;
        if (weight == 0) {
            Vertex s = find(source);
            Vertex t = find(target);
            if (s != null && t != null) {
                previous = s.setTarget(target, 0);
                t.setSource(source, 0);
            }
        } else {
            Vertex s = findOrCreate(source);
            Vertex t = findOrCreate(target);
            previous = s.setTarget(target, weight);
            t.setSource(source, weight);
        }
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        requireLabel(vertex);
        Vertex v = find(vertex);
        if (v == null) {
            return false;
        }
        for (Vertex other : vertices) {
            other.setTarget(vertex, 0);
            other.setSource(vertex, 0);
        }
        vertices.remove(v);
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        requireLabel(target);
        Vertex v = find(target);
        return (v == null) ? new HashMap<>() : v.getSources();
    }

    @Override
    public Map<String, Integer> targets(String source) {
        requireLabel(source);
        Vertex v = find(source);
        return (v == null) ? new HashMap<>() : v.getTargets();
    }

    /**
     * @return a human-readable description of this graph, with the vertices
     *         sorted alphabetically and the edges sorted by source, then target,
     *         e.g. "Graph{vertices=[A, B, C], edges=[A -> B (3), B -> C (5)]}"
     *         (same format as ConcreteEdgesGraph, so equal abstract values
     *         give equal strings)
     */
    @Override
    public String toString() {
        List<Vertex> sorted = new ArrayList<>(vertices);
        sorted.sort((a, b) -> a.getLabel().compareTo(b.getLabel()));
        List<String> labels = new ArrayList<>();
        List<String> edgeStrings = new ArrayList<>();
        for (Vertex v : sorted) {
            labels.add(v.getLabel());
            for (Map.Entry<String, Integer> e : new TreeMap<>(v.getTargets()).entrySet()) {
                edgeStrings.add(v.getLabel() + " -> " + e.getKey() + " (" + e.getValue() + ")");
            }
        }
        return "Graph{vertices=" + labels + ", edges=" + edgeStrings + "}";
    }
}

/**
 * A mutable vertex of a graph. It stores the weights of the edges that leave
 * it (targets) and of the edges that enter it (sources).
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> sources = new HashMap<>();
    private final Map<String, Integer> targets = new HashMap<>();

    // Abstraction function:
    //   AF(label, sources, targets) = the vertex named `label`, together with
    //   its incoming edges (s -> label with weight sources.get(s) for every key s)
    //   and its outgoing edges (label -> t with weight targets.get(t) for every key t).
    //
    // Representation invariant:
    //   - label is non-null
    //   - sources and targets are non-null, with non-null keys
    //   - every value in sources and targets is > 0
    //
    // Safety from rep exposure:
    //   - all fields are private; label is final and immutable (String)
    //   - the maps are final and never returned: getSources() and getTargets()
    //     return defensive copies (keys and values are immutable)
    //   - mutation is only possible through setSource() and setTarget(),
    //     which keep the invariant

    /**
     * Create a vertex with no edges.
     *
     * @param label the label of the vertex, must not be null
     * @throws IllegalArgumentException if label is null
     */
    Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label must not be null");
        }
        this.label = label;
        checkRep();
    }

    private void checkRep() {
        assert label != null;
        assert sources != null;
        assert targets != null;
        for (Map.Entry<String, Integer> e : sources.entrySet()) {
            assert e.getKey() != null;
            assert e.getValue() != null && e.getValue() > 0;
        }
        for (Map.Entry<String, Integer> e : targets.entrySet()) {
            assert e.getKey() != null;
            assert e.getValue() != null && e.getValue() > 0;
        }
    }

    /** @return the label of this vertex */
    String getLabel() {
        return label;
    }

    /** @return a copy of the incoming edges: source label -> weight */
    Map<String, Integer> getSources() {
        return new HashMap<>(sources);
    }

    /** @return a copy of the outgoing edges: target label -> weight */
    Map<String, Integer> getTargets() {
        return new HashMap<>(targets);
    }

    /**
     * Add, change or remove an outgoing edge of this vertex.
     *
     * @param target label of the target vertex, must not be null
     * @param weight nonnegative; 0 removes the edge
     * @return the previous weight of the edge, or 0 if there was none
     * @throws IllegalArgumentException if target is null or weight is negative
     */
    int setTarget(String target, int weight) {
        return update(targets, target, weight);
    }

    /**
     * Add, change or remove an incoming edge of this vertex.
     *
     * @param source label of the source vertex, must not be null
     * @param weight nonnegative; 0 removes the edge
     * @return the previous weight of the edge, or 0 if there was none
     * @throws IllegalArgumentException if source is null or weight is negative
     */
    int setSource(String source, int weight) {
        return update(sources, source, weight);
    }

    private int update(Map<String, Integer> map, String other, int weight) {
        if (other == null) {
            throw new IllegalArgumentException("label must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative: " + weight);
        }
        Integer previous = (weight == 0) ? map.remove(other) : map.put(other, weight);
        checkRep();
        return (previous == null) ? 0 : previous;
    }

    /** @return a string of the form "label [out={t=w, ...}, in={s=w, ...}]" with sorted keys */
    @Override
    public String toString() {
        return label + " [out=" + new TreeMap<>(targets) + ", in=" + new TreeMap<>(sources) + "]";
    }
}
