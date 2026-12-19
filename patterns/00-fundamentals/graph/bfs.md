# Breadth-First Search (BFS)

[Graph learning roadmap](README.md) · [Previous: DFS](dfs.md)

## 1. Intuition

BFS explores vertices level by level, in increasing distance from the starting vertex.

- Uses an explicit FIFO queue (first in, first out).
- No recursion or backtracking is required.
- A visited set prevents duplicate queue entries and repeated processing.

## 2. Example

![BFS discovery tree and levels](../../../assets/graph/bfs-discovery-order.png)

Undirected adjacency list (neighbour order matters):

```text
A → [B, C]
B → [A, D, E]
C → [A, F]
D → [B]
E → [B, F]
F → [C, E]
```

Starting at A, traversal order is **A → B → C → D → E → F**.

## 3. Derive the algorithm

1. Initialize a queue and visited set.
2. Enqueue the starting vertex and mark it visited.
3. While the queue is not empty, remove its front vertex.
4. Retrieve its neighbours. For each unvisited neighbour, mark it visited and enqueue it.
5. Terminate when the queue is empty.

### Pseudocode

```text
bfs(startNode, graph):
    visited = empty set
    queue = empty queue
    queue.offer(startNode)
    visited.add(startNode)

    while queue is not empty:
        node = queue.poll()
        adjacentNodes = graph.get(node)
        for adjacentNode in adjacentNodes:
            if adjacentNode not in visited:
                visited.add(adjacentNode)
                queue.offer(adjacentNode)
```

### Java implementation

The method belongs inside a class; import `java.util.*`.

```java
static void bfs(int startNode, Map<Integer, List<Integer>> graph) {
    Set<Integer> visited = new HashSet<>();
    Queue<Integer> queue = new ArrayDeque<>();
    queue.offer(startNode);
    visited.add(startNode);

    while (!queue.isEmpty()) {
        int node = queue.poll();
        List<Integer> adjacentNodes = graph.get(node);
        for (int adjacentNode : adjacentNodes) {
            if (!visited.contains(adjacentNode)) {
                queue.offer(adjacentNode);
                visited.add(adjacentNode);
            }
        }
    }
}
```

Assumes integer vertex IDs and an adjacency-list entry for every vertex, including isolated vertices. `offer()` inserts at the rear; `poll()` removes the front. To collect traversal order, append each polled vertex to a result list; `HashSet` does not preserve insertion order.

## 4. Dry run — queue and visited set

Green = current vertex; blue = processed; orange = queued; gray = unseen. Snapshots show state after each processing step.

![Initialization and processing A, B, C](../../../assets/graph/bfs-trace-1.png)

![Processing D, E, F](../../../assets/graph/bfs-trace-2.png)

Queue is shown **front → rear**. Visited entries are shown in discovery order for readability.

| Step | Event | Queue | Visited | Action |
|---:|---|---|---|---|
| 0 | Initialize | A | A | Enqueue A |
| 1 | Process A | B,C | A,B,C | Discover B,C |
| 2 | Process B | C,D,E | A,B,C,D,E | Skip A; discover D,E |
| 3 | Process C | D,E,F | A,B,C,D,E,F | Skip A; discover F |
| 4 | Process D | E,F | A,B,C,D,E,F | Skip B |
| 5 | Process E | F | A,B,C,D,E,F | Skip B,F |
| 6 | Process F | Empty | A,B,C,D,E,F | Skip C,E; finish |

**Focus on step 2:** C is already waiting, so it is processed before D and E. FIFO enforces level order.

## 5. Queue vs. visited set

| Queue | Visited set |
|---|---|
| Discovered vertices awaiting processing | All discovered vertices |
| Temporary state | Persistent state throughout traversal |
| Entries removed by `poll()` | Entries retained |

### Why mark visited on insertion?

C discovers F at step 3. E encounters F at step 5, while F is still queued. If F were marked only on removal, E could enqueue F again, leaving `[F, F]` instead of `[F]`.

Marking on insertion prevents duplicate pending entries. Marking immediately before or after `offer()` is equivalent in this single-threaded algorithm.

## 6. Complexity analysis

Assumptions: adjacency-list input, all vertices reachable, expected constant-time hash operations, amortized constant-time queue operations, constant work per vertex.

### Time: O(V + E)

- Each vertex is enqueued and dequeued once: O(V).
- Each adjacency entry is examined once: E entries for directed graphs, 2E for undirected graphs.
- The inner loop examines only the current vertex's neighbours, not all edges for every vertex.

For the example: 6 vertices, 6 undirected edges, 12 neighbour iterations. O(V + 2E) = **O(V + E)**.

### Auxiliary space: O(V)

| Component | Complexity | Reason |
|---|---|---|
| Visited set | O(V) | One entry per discovered vertex |
| Queue | O(V) | At most one pending entry per vertex |
| Local variables | O(1) | Existing adjacency lists are referenced, not copied |
| Overall | O(V) | Sum of the above |

A star graph with the center as source queues V − 1 vertices after processing the center. Input graph storage O(V + E) is excluded from auxiliary space.

For a single-source traversal of a disconnected graph, count only reachable vertices and examined edges.

## 7. Disconnected graphs

A single BFS visits only vertices reachable from its starting vertex. For full traversal, initialize one shared visited set and run BFS from each still-unvisited vertex, passing that set into a modified BFS helper instead of creating a new set inside it. Total time O(V + E); auxiliary space O(V).

## 8. BFS vs. DFS — pattern recognition

![Shortest path from A to F through C](../../../assets/graph/bfs-shortest-path.png)

| Path | Edges |
|---|---:|
| A → B → E → F | 3 |
| A → C → F | 2 |

BFS explores all vertices at distance 1 before distance 2, and so on. The first discovery of F therefore guarantees the minimum number of edges from A. DFS may discover F through a longer path first.

BFS guarantees shortest paths in unweighted (or equal positive edge-weight) graphs, not arbitrary weighted graphs. To reconstruct a path, record each vertex's parent when first discovered.

| Requirement | Preferred approach |
|---|---|
| Reachability / connected components (undirected) | DFS or BFS |
| Minimum edges / equal-cost moves | BFS |
| Level-by-level traversal | BFS |
| Deep exploration / backtracking | DFS |

Both standard traversals take O(V + E) time and O(V) auxiliary space. Recursive DFS uses the call stack; BFS uses a queue. Actual peak memory depends on graph structure.

## 9. Quick revision

- Queue is FIFO: `offer()` and `poll()`.
- Mark visited when enqueuing, not when dequeuing.
- Process until the queue is empty; no backtracking.
- Explain O(V + E) time and O(V) auxiliary space independently.
- Distinguish single-source traversal from full-graph traversal.
- Recognize shortest unweighted path and minimum-step problems.

**Interview articulation:** I enqueue the starting vertex and mark it visited. While the queue is nonempty, I dequeue a vertex and enqueue its unvisited neighbours, marking them immediately. FIFO ensures level-by-level exploration and the visited set prevents duplicate processing.

[Back to graph learning roadmap](README.md)
