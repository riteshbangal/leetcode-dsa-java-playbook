# Graph Fundamentals

[Graph learning roadmap](README.md) · [Next: Depth-First Search](dfs.md)

**A graph represents relationships between vertices.** Before learning traversal, understand what a graph is, how it differs from a tree, and how to represent it in code.

## 1. Core terminology

- **Vertex (node):** an individual entity. `V` denotes the number of vertices.
- **Edge:** a connection between two vertices. `E` denotes the number of edges.
- **Neighbour (adjacent vertex):** a vertex directly connected by an edge. In a directed graph, an outgoing adjacency list stores the destinations of outgoing edges.
- **Path:** a sequence of vertices connected by edges.
- **Cycle:** a closed path with no repeated vertices except the start/end and no repeated edges.
- **Connected component:** a maximal group of mutually reachable vertices in an undirected graph.

## 2. Types of graphs

![Six graph examples comparing undirected and directed, unweighted and weighted, and connected and disconnected graphs.](../../../assets/graph/graph-types.png)

These are independent classifications:

- **Direction:** an undirected edge works both ways; a directed edge works only in the arrow's direction.
- **Weight:** unweighted edges have no assigned cost; weighted edges carry a value such as distance or cost.
- **Connectivity (undirected graphs):** in a connected graph, every vertex is reachable from every other vertex. A disconnected graph has multiple connected components.

A graph may, for example, be both directed and weighted. Whether it has cycles is another independent property.

## 3. Tree vs. graph

![A connected tree with four vertices and three edges, alongside a four-vertex graph with a cycle and two paths between A and D.](../../../assets/graph/tree-vs-graph.png)

Every tree is a graph, but not every graph is a tree.

A tree is a connected, acyclic, undirected graph. For a tree with `V` vertices:

- There are exactly `V - 1` edges.
- There is exactly one simple path between any two vertices.

A general graph may contain cycles, disconnected components and multiple paths between the same vertices. This is why graph traversal needs to track which vertices have already been visited.

## 4. Graph representations

All three representations below describe the same undirected graph.

![The same four-vertex graph represented as an edge list, adjacency matrix and adjacency list.](../../../assets/graph/graph-representations.png)

### Edge list

Store each edge as a pair of vertices.

```text
[[0, 1], [0, 2], [1, 3], [2, 3]]
```

### Adjacency matrix

`matrix[u][v] = 1` indicates an edge from `u` to `v` (0 otherwise).

```text
    0 1 2 3
0   0 1 1 0
1   1 0 0 1
2   1 0 0 1
3   0 1 1 0
```

For an undirected graph, the matrix is symmetric.

### Adjacency list

For every vertex, store the list of its neighbours.

```text
0 → [1, 2]
1 → [0, 3]
2 → [0, 3]
3 → [1, 2]
```

In Java, one common representation is `Map<Integer, List<Integer>>`. If vertex IDs are consecutive, a list of lists or an array of lists also works.

### Representation trade-offs

| Operation | Edge list | Adjacency matrix | Adjacency list |
|---|---|---|---|
| Space | O(E) | O(V²) | O(V + E) |
| Enumerate neighbours of u | O(E) | O(V) | O(degree(u)) |
| Check whether u connects to v | O(E) | O(1) | O(degree(u)) |

Assumptions: simple graph, list-backed adjacency lists and direct indexing (matrix) or expected O(1) map lookup. Edge-list space excludes a separate collection of vertices; for directed graphs, use the outgoing degree for adjacency-list operations.

**Our default for DFS and BFS is an adjacency list**, especially for sparse graphs, because we can iterate directly over the actual neighbours.

## 5. Construct an adjacency list

Process each edge once:

- Undirected edge `(u, v)`: add `v` to `u`'s list and `u` to `v`'s list.
- Directed edge `(u, v)`: add only `v` to `u`'s list.
- Initialize every known vertex, including vertices with no neighbours.

### Pseudocode (undirected graph)

```text
graph = empty map

for each vertex in vertices:
    graph[vertex] = empty list

for each (u, v) in edges:
    graph[u].add(v)
    graph[v].add(u)

return graph
```

### Dry run

Input: vertices `[0, 1, 2, 3]`, edges `[[0,1], [0,2], [1,3], [2,3]]`.

| Edge processed | graph[0] | graph[1] | graph[2] | graph[3] |
|---|---|---|---|---|
| Initial | [] | [] | [] | [] |
| (0,1) | [1] | [0] | [] | [] |
| (0,2) | [1,2] | [0] | [0] | [] |
| (1,3) | [1,2] | [0,3] | [0] | [1] |
| (2,3) | [1,2] | [0,3] | [0,3] | [1,2] |

### Java implementation

The following method belongs inside a class; import `java.util.*`.

```java
static Map<Integer, List<Integer>> buildGraph(int n, int[][] edges) {
    Map<Integer, List<Integer>> graph = new HashMap<>();

    for (int v = 0; v < n; v++) {
        graph.put(v, new ArrayList<>());
    }

    for (int[] edge : edges) {
        int u = edge[0];
        int v = edge[1];

        graph.get(u).add(v);
        graph.get(v).add(u);
    }

    return graph;
}
```

Assumes vertex IDs `0` through `n - 1` and valid edge endpoints. For a directed graph, omit the second `add`.

If only edges are given, an adjacency list can be built lazily:

```java
graph.computeIfAbsent(u, k -> new ArrayList<>()).add(v);
graph.computeIfAbsent(v, k -> new ArrayList<>()).add(u);
```

However, edge-only initialization omits isolated vertices. If the vertex set is known, initialize it explicitly.

### Complexity

- **Time:** O(V + E) with vertex initialization, assuming expected constant-time hash operations and amortized constant-time list append. Edge-only construction takes expected O(E).
- **Output space:** O(V + E), including 2E neighbour entries for an undirected graph or E for a directed graph.
- **Auxiliary space:** O(1) excluding the returned graph and its internal storage.

## 6. Quick revision

- Graph = vertices + edges.
- Every tree is a graph; a general graph may contain cycles and multiple paths.
- Adjacency list = map from a vertex to its neighbours.
- Store each undirected edge twice in an adjacency list; store each directed edge once.
- Initialize even isolated vertices if known.
- Adjacency-list construction: O(V + E) time and O(V + E) output space.

**Interview articulation:** I use an adjacency list because it stores only actual connections, and I can retrieve each vertex's neighbours directly for traversal.

[Next: Depth-First Search (DFS) →](dfs.md)
