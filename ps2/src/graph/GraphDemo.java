package graph;

/**
 * Small demonstration program: builds the same graph with both
 * implementations and prints the abstract value (toString) of each.
 */
public class GraphDemo {

    private static void build(Graph<String> g) {
        g.add("D");                 // isolated vertex
        g.set("A", "B", 3);         // A -> B (3), adds A and B
        g.set("B", "C", 5);         // B -> C (5), adds C
        g.set("A", "C", 2);
        g.set("C", "A", 7);
    }

    public static void main(String[] args) {
        Graph<String> edgesGraph = new ConcreteEdgesGraph();
        Graph<String> verticesGraph = new ConcreteVerticesGraph();
        build(edgesGraph);
        build(verticesGraph);

        System.out.println("ConcreteEdgesGraph    : " + edgesGraph);
        System.out.println("ConcreteVerticesGraph : " + verticesGraph);
        System.out.println();
        System.out.println("vertices()      = " + edgesGraph.vertices().stream().sorted().toList());
        System.out.println("sources(\"C\")    = " + edgesGraph.sources("C"));
        System.out.println("targets(\"A\")    = " + edgesGraph.targets("A"));

        System.out.println();
        System.out.println("set(\"A\", \"B\", 9) returns " + edgesGraph.set("A", "B", 9) + " (previous weight)");
        System.out.println("set(\"A\", \"B\", 0) returns " + edgesGraph.set("A", "B", 0) + " (edge removed)");
        System.out.println("remove(\"C\") returns " + edgesGraph.remove("C"));
        System.out.println("After updates         : " + edgesGraph);
        System.out.println("add(\"A\") returns " + edgesGraph.add("A") + " (duplicate vertex)");
    }
}
