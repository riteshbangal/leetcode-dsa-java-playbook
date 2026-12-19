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

## 2. Number of Provinces

**Problem:** Given an adjacency matrix `isConnected` representing direct connections between cities, return the number of provinces (connected components). Cities connected indirectly also belong to the same province. See [LeetCode 547](https://leetcode.com/problems/number-of-provinces/).

Examples:

```text
isConnected = [[1,1,0,0],
               [1,1,1,0],
               [0,1,1,0],
               [0,0,0,1]]

0 --- 1 --- 2       3

answer = 2

isConnected = [[1,0,0],
               [0,1,0],
               [0,0,1]]
answer = 3
```

**Recognition:** Counting connected components. Use recursive DFS with one shared visited set. Each DFS started from an unvisited vertex in the outer loop discovers exactly one province.

**Pseudocode:**

```text
function findCircleNum(matrix):
    n = matrix.length
    graph = empty map of lists

    // Step 1: Construct adjacency list
    for i = 0 to n - 1:
        graph[i] = empty list
        for j = 0 to n - 1:
            if i != j and matrix[i][j] == 1:
                graph[i].add(j)

    // Step 2: Count provinces
    visited = empty set
    provinceCount = 0

    for node in graph:
        if node not in visited:
            dfs(node, graph, visited)
            provinceCount++

    return provinceCount


function dfs(node, graph, visited):
    if node in visited:
        return

    visited.add(node)

    for adjacentNode in graph.get(node):
        dfs(adjacentNode, graph, visited)
```

**Java implementation:** [NumberOfProvinces.java](NumberOfProvinces.java) — placeholder.

**Complexity:** **O(V²) time**, **O(V + E) auxiliary space** (V = cities, E = undirected edges).
- Time: matrix scan O(V²) + DFS O(V + E).
- Space: adjacency list O(V + E), visited set and recursion stack O(V).
- Alternative: DFS directly on the matrix uses O(V²) time and O(V) auxiliary space.

**Strong articulation:** “I construct the adjacency list from the matrix and maintain one shared visited set. I iterate over every vertex, and whenever a vertex is not visited, I initiate DFS and increment the province count once. DFS marks all cities in that province, so I skip them in subsequent iterations.”
