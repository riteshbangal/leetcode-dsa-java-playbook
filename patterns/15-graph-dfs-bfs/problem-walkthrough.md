# Graph DFS and BFS — Problem Walkthrough

For each problem, identify the graph representation and traversal objective before deriving the algorithm.

## 1. Find if Path Exists in Graph

**Problem:** Given an undirected graph with `n` vertices numbered from `0` to `n - 1` and an array of edges, return whether the destination is reachable from the source. It is not necessary to return the path or its length. See [LeetCode 1971](https://leetcode.com/problems/find-if-path-exists-in-graph/).

Examples:

```text
n = 3
edges = [[0,1], [1,2], [2,0]]
source = 0, destination = 2

      1
     / \
    0---2

answer = true

n = 6
edges = [[0,1], [0,2], [3,5], [5,4], [4,3]]
source = 0, destination = 5

      0               3
     / \             / \
    1   2           4---5

answer = false

n = 1, edges = []
source = 0, destination = 0
answer = true (zero-edge path)
```

**Recognition:** Reachability — either DFS or BFS works. Choose BFS with a queue and a visited set; the shortest path is not required.

**Pseudocode:**

```text
function validPath(n, edges, source, destination):

    if source == destination:
        return true

    // Step 1: Construct the adjacency list
    graph = empty map of lists

    for vertex = 0 to n - 1:
        graph[vertex] = empty list

    for each (u, v) in edges:
        graph[u].add(v)
        graph[v].add(u)

    // Step 2: Perform BFS from source
    visited = empty set
    queue = empty queue

    queue.offer(source)
    visited.add(source)

    while queue is not empty:
        node = queue.poll()

        for adjacentNode in graph.get(node):

            if adjacentNode == destination:
                return true

            if adjacentNode not in visited:
                visited.add(adjacentNode)
                queue.offer(adjacentNode)

    return false
```

**Java implementation:** [FindIfPathExistsInGraph.java](FindIfPathExistsInGraph.java) — placeholder.

**Complexity:** Worst case, **O(V + E) time**, **O(V + E) auxiliary space** (V = vertices, E = edges).
- Time: graph construction + BFS.
- Space: constructed adjacency list O(V + E); visited set and queue O(V).
- If source equals destination: O(1) time and space.

**Strong articulation:** “I first check whether source equals destination. Otherwise, I construct an adjacency list, adding both directions for every edge. I start BFS from the source and enqueue only unvisited neighbours. If I find the destination, I return true immediately; if the queue becomes empty, I return false.”
