# Graph Foundations — DFS & BFS

**Understand graph representation. Derive traversal. Explain complexity.**

A compact foundation-first learning track for Java DSA interviews. It builds on recursion and prepares us for graph problem-solving patterns, including topological sort.

## Learning objectives

- Recognize graph terminology, types and representation choices.
- Construct an adjacency list from edges.
- Derive DFS independently using recursion and a shared visited set.
- Understand when iterative DFS is useful.
- Derive BFS using a queue and level-by-level exploration.
- Justify traversal time and auxiliary space complexity.

## V1 — Core foundations

| Module | Topics | Status |
|---|---|---|
| 01 — [Graph Fundamentals](graph-fundamentals.md) | Types, tree vs. graph, representations, adjacency-list construction, Java and complexity | Covered; notes for review |
| 02 — [Depth-First Search (DFS)](dfs.md) | Recursive intuition, visited set, pseudocode, Java, visual dry run, complexity and iterative DFS trade-offs | Covered; notes for review |
| 03 — Breadth-First Search (BFS) | Queue, visited timing, level traversal, shortest paths in unweighted graphs, pseudocode, Java and complexity | Next |

The BFS file (`bfs.md`) will be added after the lesson and review.

**Progress:** 2 of 3 foundational topics covered. Problem-solving exercises have not yet started.

## Learning workflow

**Concept → verbal derivation → pseudocode → visual dry run → Java → complexity → revision**

- Focus on understanding rather than memorizing traversal templates.
- Use the diagrams alongside exact dry-run tables to revise independently.
- Start interview-style problems in the Graph DFS/BFS pattern after the foundational concepts are complete.

## V1 completion criteria

Independently build an adjacency list, choose DFS or BFS based on the task, derive both algorithms, correctly manage visited state and explain complexity. Understand the iterative DFS alternative without making dedicated iterative practice a prerequisite.

## Future extensions

Keep this directory for foundational concepts. Pattern recognition, problem walkthroughs and problem-specific Java implementations belong in the graph patterns section of the playbook. Add deeper foundational topics only as learning needs evolve.
