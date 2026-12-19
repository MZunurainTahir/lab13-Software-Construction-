# Lab 13 – Abstract Data Type (Graph<String>)

**Course:** SE-314 Software Construction, Fall 2026
**Student:** Muhammad Zun U Rain Tahir | **CMS ID:** 527352 | **Class:** BESE 15 B
**Instructor:** Dr. Sidra Sultana | **Lab Engineer:** Mr. Aftab Farooq

## About
This lab implements the abstract data type `Graph<L>`, a mutable weighted directed graph with labeled vertices, for `String` labels (`Graph<String>`). It is based on MIT 6.005 Problem Set 2, problems 1 and 2.

- **Task 1:** testing strategy and JUnit 5 tests for `Graph<String>` that work for any implementation.
- **Task 2:** two implementations of the same ADT, each with abstraction function, representation invariant, rep-exposure argument, `checkRep()` and `toString()`.

## Project structure
- `ps2/src/graph/Graph.java` – the `Graph<L>` interface and its specification
- `ps2/src/graph/ConcreteEdgesGraph.java` – edges-based implementation (with class `Edge`)
- `ps2/src/graph/ConcreteVerticesGraph.java` – vertices-based implementation (with class `Vertex`)
- `ps2/src/graph/GraphDemo.java` – demo program that prints both implementations
- `ps2/test/graph/GraphStaticTest.java` – tests for `Graph.empty()`
- `ps2/test/graph/GraphInstanceTest.java` – abstract test class for all instance methods (uses `emptyInstance()`)
- `ps2/test/graph/ConcreteEdgesGraphTest.java`, `EdgeTest.java` – tests for the edges-based implementation
- `ps2/test/graph/ConcreteVerticesGraphTest.java`, `VertexTest.java` – tests for the vertices-based implementation

## Graph operations
- `add(vertex)` – adds a vertex, returns false if it already exists
- `set(source, target, weight)` – adds, updates or (weight 0) removes an edge, returns the previous weight
- `remove(vertex)` – removes a vertex and all its edges
- `vertices()` – unmodifiable snapshot of all vertices
- `sources(target)` / `targets(source)` – maps of neighbouring vertices and edge weights

## How to run
1. Open the project in Eclipse with `ps2/src` and `ps2/test` as source folders and JUnit 5 on the build path.
2. Run the tests: right-click a test class (or the `ps2/test` folder) and choose Run As > JUnit Test.
3. Run the demo: right-click `GraphDemo.java` and choose Run As > Java Application.

## Test results
| Test class | Tests | Result |
|---|---|---|
| GraphStaticTest | 3 | All passed |
| ConcreteEdgesGraphTest | 57 | All passed |
| EdgeTest | 8 | All passed |
| ConcreteVerticesGraphTest | 58 | All passed |
| VertexTest | 13 | All passed |
| **Total** | **139** | **0 failures** |
