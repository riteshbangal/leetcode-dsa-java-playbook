# Graph DFS and BFS

Explore vertices and edges systematically using either depth-first search (DFS) or breadth-first search (BFS), while preventing repeated visits.

For graph representations and traversal templates, see [Graph Foundations](../00-fundamentals/graph/README.md). For problem definitions, examples and pseudocode, see [Problem Walkthrough](problem-walkthrough.md).

**Priority:** Mandatory | **Progress:** 4/5 core problems covered (guided reasoning and complexity; independent Java pending).

## 1. Core Mental Model

```text
Identify vertices and connections
              ↓
Build an adjacency list or use an implicit graph
              ↓
Choose DFS (depth-first) or BFS (level-by-level)
              ↓
Start from a vertex (or several starting vertices)
              ↓
Discover unvisited neighbours → Mark visited
              ↓
Stop when the objective is met or traversal is exhausted
```

| DFS | BFS |
| --- | --- |
| Explores a branch deeply before backtracking | Explores vertices in increasing distance from the source |
| Recursive call stack or explicit stack | FIFO queue |
| Useful for reachability and connected components | Useful for reachability, components and minimum-edge paths |
| No general shortest-path guarantee | Shortest path in an unweighted graph |

## 2. Pattern Recognition Map

```text
                       GRAPH TRAVERSAL
                              |
       +----------+-----------+-----------+----------+
       |          |           |           |          |
 Reachability  Components    Grid       Graph      Minimum
   DFS/BFS      DFS/BFS    DFS/BFS      cloning     steps
                                       DFS/BFS      BFS
```

| Recognition clue | Approach |
| --- | --- |
| Can I reach vertex X from vertex Y? | DFS or BFS; stop when the target is found |
| How many separate groups are there? | Start DFS/BFS from every still-unvisited vertex |
| Cells connected by allowed moves | Treat cells as vertices and moves as edges |
| Copy a graph while preserving connections | Traverse with a map from original to cloned vertices |
| Minimum moves, edges or simultaneous spread with equal-cost steps | BFS; use multiple starting vertices where appropriate |

**Quick check:** What constitutes a vertex? What constitutes an edge? Is the graph explicit or implicit? Do I need reachability, component counting or minimum distance?

## 3. Variation Map

| Variation | Problem | Status |
| --- | --- | --- |
| Reachability | [Find if Path Exists in Graph (1971)](problem-walkthrough.md#1-find-if-path-exists-in-graph) | Guided; Java pending |
| Connected components | [Number of Provinces (547)](problem-walkthrough.md#2-number-of-provinces) | Guided; Java pending |
| Implicit grid graph | [Number of Islands (200)](problem-walkthrough.md#3-number-of-islands) | Guided; Java pending |
| Graph traversal + mapping | [Clone Graph (133)](problem-walkthrough.md#4-clone-graph) | Guided; Java pending |
| Multi-source BFS | [Rotting Oranges (994)](https://leetcode.com/problems/rotting-oranges/) | Planned |

Walkthroughs and Java placeholders are added as each problem is covered.

## 4. Common Invariant

> Every discovered vertex is reachable from a traversal source. The visited state prevents the same vertex from being processed repeatedly.

For standard BFS, every queued vertex is already marked visited, and each vertex enters the queue at most once. FIFO preserves nondecreasing distance from a single source (or from the closest source for multi-source BFS).

For recursive DFS, mark the current vertex before exploring its neighbours. The recursion stack holds active calls, while the shared visited set retains all discovered vertices even after backtracking.

### Generic dry run — BFS vs. DFS

```text
        A
       / \
      B   C
     / \   \
    D   E---F

Neighbours (ordered): A:[B,C] B:[A,D,E] C:[A,F]
                      D:[B]   E:[B,F]   F:[C,E]

DFS discovery: A → B → D → E → F → C
BFS discovery: A → B → C → D → E → F
```

The traversal order depends on neighbour iteration order. Both algorithms discover the same set of reachable vertices.

## 5. Java Tools and Reusable Idioms

| Purpose | Idiom |
| --- | --- |
| Represent an adjacency list | `Map<Integer, List<Integer>> graph = new HashMap<>()` |
| Initialize all vertices | `graph.put(v, new ArrayList<>())` |
| Add undirected edge | `graph.get(u).add(v); graph.get(v).add(u);` |
| Track discovery | `Set<Integer> visited = new HashSet<>()` |
| BFS queue | `Queue<Integer> queue = new ArrayDeque<>()` |
| Enqueue / dequeue | `queue.offer(node)` / `queue.poll()` |
| Recursive DFS | Mark visited, then recurse on unvisited neighbours |
| Dense integer vertex IDs | `boolean[] visited = new boolean[n]` is an alternative to a set |

Avoid rebuilding graph representations during each traversal. Keep the visited state shared across separate component traversals when counting components.

## 6. Complexity

Assume adjacency-list representation, expected constant-time hash operations, amortized constant-time list append and queue operations, and constant work per visited vertex.

| Component | Time | Auxiliary space |
| --- | --- | --- |
| Construct adjacency list from edges | O(V + E) | O(V + E) when created internally |
| DFS (graph provided) | O(V + E) | O(V) |
| BFS (graph provided) | O(V + E) | O(V) |
| Construct graph + traverse | O(V + E) | O(V + E) |

V is the number of vertices; E is the number of edges. For an undirected graph, the adjacency list contains 2E entries. A single-source traversal examines only its reachable component, though building the full graph still requires processing all V vertices and E edges.

The input graph is excluded from auxiliary space only when it is already provided.

## 7. Common Mistakes

| Mistake | Correct approach |
| --- | --- |
| Store only one direction for an undirected edge | Add both directions to the adjacency list. |
| Forget isolated vertices | Initialize every known vertex even when it has no edges. |
| Mark visited after dequeueing | Mark when enqueuing to avoid duplicate pending entries. |
| Mark visited after recursive calls | Mark before exploring neighbours to prevent cycles. |
| Remove visited state during ordinary DFS backtracking | Retain visited state unless enumerating alternative paths. |
| Assume BFS is always faster than DFS | Both have the same worst-case traversal complexity. Choose by objective. |
| Use DFS for minimum unweighted distance without further logic | Use BFS for the minimum number of edges. |
| Claim O(V) space after constructing an adjacency list | Include O(V + E) graph construction space. |
| Ignore source equals destination | A zero-edge path is valid. |

## 8. Revision Checklist

- [ ] Recognize a graph, identify vertices and edges, and choose a representation.
- [ ] Construct an adjacency list independently, including isolated vertices.
- [ ] Derive recursive DFS and iterative BFS, and explain visited timing.
- [ ] Explain the invariant, termination condition and early return.
- [ ] Differentiate reachability from shortest path and connected components.
- [ ] Calculate time and auxiliary space, including preprocessing.
- [ ] Test cycles, disconnected graphs and identical source/destination.
