# Depth-First Search (DFS)

[Graph learning roadmap](README.md) · [Previous: Graph Fundamentals](graph-fundamentals.md)

## 1. Intuition

DFS explores one path as deeply as possible before backtracking and exploring other neighbours.

- **Recursive DFS:** uses the implicit recursion call stack.
- **Iterative DFS:** uses an explicit stack.

Our initial focus is recursive DFS. The call stack automatically preserves unfinished calls and their progress through their neighbour lists.

## 2. Example

![The six-vertex undirected graph and its adjacency list. Discovery numbers give the DFS order A, B, D, E, F, C; green edges are discovery edges and the dashed edge A-C is not used to discover a new vertex.](../../../assets/graph/dfs-discovery-order.png)

Undirected adjacency list (neighbour order matters):

```text
A → [B, C]
B → [A, D, E]
C → [A, F]
D → [B]
E → [B, F]
F → [C, E]
```

Starting at A, the discovery order is **A → B → D → E → F → C**.

A vertex may appear in several neighbour lists; therefore, we must prevent repeated processing and infinite recursion in graphs with cycles.

## 3. Derive the algorithm

1. If the current vertex is already visited, return immediately (base case).
2. Otherwise, mark it as visited.
3. Retrieve its neighbours from the adjacency list.
4. Iterate over each neighbour and recursively call DFS.
5. Return automatically when there are no remaining neighbours.

**Mark a vertex before exploring neighbours**, not after. All recursive calls share the same visited set. The call stack handles backtracking; no explicit stack is needed.

### Pseudocode

```text
dfs(node, graph, visited):
    if visited.contains(node):
        return

    visited.add(node)

    adjacent_vertices = graph.get(node)
    for each adjacent_vertex in adjacent_vertices:
        dfs(adjacent_vertex, graph, visited)
```

The already-visited guard prevents repeated processing. A call may still occur for a visited vertex, but it returns immediately.

### Java implementation

The method belongs inside a class; import `java.util.*`.

```java
static void dfs(int node, Map<Integer, List<Integer>> graph,
                Set<Integer> visited) {
    if (visited.contains(node)) {
        return;
    }

    visited.add(node);

    for (int neighbour : graph.get(node)) {
        dfs(neighbour, graph, visited);
    }
}
```

Initialize a `HashSet<Integer>` and pass it to the initial call:

```java
Set<Integer> visited = new HashSet<>();
dfs(startNode, graph, visited);
```

This Java version assumes integer vertex IDs and an adjacency-list entry for every vertex, including vertices without neighbours. The letter labels in the example are for readability.

If you need to collect the traversal order or do other node-specific processing, do that immediately after marking the vertex as visited. A `HashSet` itself does not preserve insertion order.

## 4. Dry run — recursion stack and visited set

The images show the same 12 discovery/return steps as the table below. Green is the current vertex, blue is previously discovered, and gray is unvisited. Green edges connect the active DFS calls.

![Steps 1–6: visit A, visit B, visit D, return from D, visit E, visit F. Each snapshot shows the active call stack and accumulated visited set.](../../../assets/graph/dfs-trace-1.png)

![Steps 7–12: visit C, return from C, F, E, B, and A. The call stack becomes empty while the visited set remains complete.](../../../assets/graph/dfs-trace-2.png)

### Exact trace

Stack is shown **bottom → top**; the rightmost frame is the current active call. The visited set is displayed in discovery order for readability. Immediate-return calls for already-visited vertices are omitted as separate frames but noted in the next action.

| Step | Event | Active stack | Visited | Next action |
|---:|---|---|---|---|
| 1 | Visit A | A | A | Explore B |
| 2 | Visit B | A,B | A,B | Skip A; explore D |
| 3 | Visit D | A,B,D | A,B,D | Skip B |
| 4 | Return from D | A,B | A,B,D | B resumes; explore E |
| 5 | Visit E | A,B,E | A,B,D,E | Skip B; explore F |
| 6 | Visit F | A,B,E,F | A,B,D,E,F | Explore C |
| 7 | Visit C | A,B,E,F,C | A,B,D,E,F,C | Skip A and F |
| 8 | Return from C | A,B,E,F | A,B,D,E,F,C | F skips E |
| 9 | Return from F | A,B,E | A,B,D,E,F,C | E has no remaining neighbours |
| 10 | Return from E | A,B | A,B,D,E,F,C | B has no remaining neighbours |
| 11 | Return from B | A | A,B,D,E,F,C | A skips C |
| 12 | Return from A | Empty | A,B,D,E,F,C | Traversal complete |

**Focus on step 4:** the call `dfs(D)` has finished and its stack frame is removed. `dfs(B)` resumes in its neighbour loop, but D remains in the visited set.

**Focus on step 12:** all recursive calls have returned. The stack is empty, while all six vertices remain visited.

## 5. Recursion stack vs. visited set

| Recursion stack | Visited set |
|---|---|
| Active, unfinished recursive calls | All discovered vertices |
| Temporary state | Persistent shared state throughout traversal |
| Frames removed on return | Entries retained during backtracking |
| Automatically managed by the runtime | Explicitly maintained by our algorithm |

### Why not remove a vertex from the visited set on backtracking?

Consider step 4: D is no longer on the recursion stack, but it remains visited.

If we explicitly removed previously discovered vertices on return, another path could rediscover and process them. This is redundant for standard graph DFS, which processes every reachable vertex only once.

Path-enumeration backtracking may intentionally remove entries because it has a different objective: exploring alternative paths rather than simply visiting every reachable vertex.

## 6. Complexity analysis

Assumptions: adjacency-list input, all vertices reachable from the starting vertex, expected constant-time hash operations, and constant processing per vertex.

### Time: O(V + E)

- Each vertex is marked and processed once: O(V).
- The neighbour loop examines each adjacency-list entry once.
- An undirected graph has 2E adjacency entries; a directed graph has E entries.
- Even an immediate-return call to an already-visited neighbour costs time.

For an undirected graph: O(V + 2E) = **O(V + E)**.

The nested neighbour loops across recursive calls do not imply O(V²): count the total number of adjacency entries examined across the full traversal.

### Auxiliary space: O(V)

| Component | Complexity | Reason |
|---|---|---|
| Visited set | O(V) | At most one entry per vertex |
| Recursion stack | O(V) | Worst-case path through all vertices; a skipped call adds at most one temporary frame |
| Overall auxiliary space | O(V) | Visited set + peak call-stack space |

Worst-case active recursion depth can grow linearly in a chain graph. It depends on the maximum simultaneous call depth, not the total number of calls.

The graph is provided as input, so its O(V + E) storage is excluded from auxiliary space.

For a single starting vertex in a disconnected graph, replace V and E with the number of reachable vertices and examined edges, respectively.

## 7. Disconnected graphs

A single call to DFS only visits vertices reachable from its starting vertex. To traverse the full graph, reuse one visited set and start DFS from each still-unvisited vertex.

```text
visited = empty set

for each vertex in graph:
    if vertex not in visited:
        dfs(vertex, graph, visited)
```

Total time remains O(V + E) and auxiliary space remains O(V). This is a useful extension of the single-source traversal when working with disconnected graphs.

## 8. Recursive vs. iterative DFS

| Recursive DFS | Iterative DFS |
|---|---|
| Implicit recursion call stack | Explicit stack |
| Concise and intuitive | More control over the stack |
| Deep recursion can overflow Java's call stack | Avoids recursion-related stack overflow |
| O(V + E) time, O(V) auxiliary space | O(V + E) time, O(V) auxiliary space with appropriate visited tracking |

Iterative DFS is useful when recursion depth is a concern. Marking vertices when pushing avoids duplicate pending entries; exact discovery order depends on the implementation and neighbour ordering.

For our current interview roadmap, we understand the iterative concept but defer detailed implementation practice.

## 9. Quick revision

- Derive the algorithm using the visited guard, processing and neighbour loop.
- Mark visited **before** recursion; do not remove visited vertices when backtracking.
- Recursive DFS uses an implicit stack — no explicit stack implementation.
- Distinguish discovery order from active call-stack order.
- Explain O(V + E) time and O(V) auxiliary space independently.
- Distinguish single-source DFS from whole-graph traversal.

**Interview articulation:** I mark the current vertex as visited, recursively explore each neighbour from the adjacency list, and rely on the call stack to backtrack. A shared visited set prevents cycles and duplicate processing.

[Back to graph learning roadmap](README.md) · [Next: Breadth-First Search (BFS)](bfs.md).
