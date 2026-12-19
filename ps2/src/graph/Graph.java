package graph;

import java.util.Map;
import java.util.Set;

/**
 * A mutable weighted directed graph with labeled vertices.
 *
 * Vertices are identified by their labels. Labels are non-null and compared
 * with equals(), so two vertices are the same vertex iff their labels are equal.
 * There is at most one edge from a given source to a given target; every edge
 * has a positive integer weight. An edge from a vertex to itself (a loop) is
 * allowed.
 *
 * PS2 / Lab 13 specification: Graph<L> with String labels is implemented twice,
 * by ConcreteEdgesGraph and ConcreteVerticesGraph.
 *
 * @param <L> type of vertex labels in this graph, must be immutable
 */
public interface Graph<L> {

    /**
     * Create an empty graph.
     *
     * @return a new graph with no vertices and no edges
     */
    public static Graph<String> empty() {
        return new ConcreteEdgesGraph();
    }

    /**
     * Add a vertex to this graph.
     *
     * @param vertex label for the new vertex, must not be null
     * @return true if this graph did not already include a vertex with the
     *         given label; otherwise false (and this graph is not modified)
     * @throws IllegalArgumentException if vertex is null
     */
    public boolean add(L vertex);

    /**
     * Add, change, or remove a weighted directed edge in this graph.
     * If weight is nonzero, add an edge or update the weight of that edge;
     * vertices with the given labels are added to this graph if they do not
     * already exist.
     * If weight is zero, remove the edge if it exists (the graph's vertices
     * are not otherwise modified, and no vertex is added).
     *
     * @param source label of the source vertex, must not be null
     * @param target label of the target vertex, must not be null
     * @param weight nonnegative weight of the edge
     * @return the previous weight of the edge, or zero if there was no such edge
     * @throws IllegalArgumentException if source or target is null,
     *         or weight is negative
     */
    public int set(L source, L target, int weight);

    /**
     * Remove a vertex from this graph; any edges to or from the vertex are
     * also removed.
     *
     * @param vertex label of the vertex to remove, must not be null
     * @return true if this graph included a vertex with the given label;
     *         otherwise false (and this graph is not modified)
     * @throws IllegalArgumentException if vertex is null
     */
    public boolean remove(L vertex);

    /**
     * Get all the vertices in this graph.
     *
     * @return an unmodifiable snapshot of the labels of the vertices in this
     *         graph; later changes to the graph are not reflected in it
     */
    public Set<L> vertices();

    /**
     * Get the source vertices with directed edges to a target vertex, and the
     * weights of those edges.
     *
     * @param target a label, must not be null
     * @return a new map whose key set is the set of labels of vertices such that
     *         this graph includes an edge from that vertex to target, and the
     *         value for each key is the (nonzero) weight of the edge from the
     *         key to target. Empty if target is not in the graph. The client may
     *         modify the returned map without affecting this graph.
     * @throws IllegalArgumentException if target is null
     */
    public Map<L, Integer> sources(L target);

    /**
     * Get the target vertices with directed edges from a source vertex, and the
     * weights of those edges.
     *
     * @param source a label, must not be null
     * @return a new map whose key set is the set of labels of vertices such that
     *         this graph includes an edge from source to that vertex, and the
     *         value for each key is the (nonzero) weight of the edge from source
     *         to the key. Empty if source is not in the graph. The client may
     *         modify the returned map without affecting this graph.
     * @throws IllegalArgumentException if source is null
     */
    public Map<L, Integer> targets(L source);
}
