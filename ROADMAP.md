# DSA Learning Roadmap

A target curriculum for Java-based coding interviews, especially Senior/Staff backend and platform engineering roles with predominantly Easy/Medium problems.

This document defines the **learning destination and sequence**, not current progress. See the [pattern index and progress tracker](patterns/README.md) for learning status.

## Learning path

```mermaid
flowchart TD
    A["01–11 · Core data structures and patterns"] --> B["12–14 · Intervals, Greedy, Binary Search on Answer"]
    B --> C["Recursion Fundamentals"]
    C --> D["15–17 · Graph DFS/BFS, Topological Sort, Union Find"]
    D --> E["18 · Data Structure Design"]
    E --> F["19–20 · Backtracking and 1D DP"]
    F --> G["21–23 · Advanced DP"]
    F --> H["Mixed problems and timed interview practice"]
    G --> H
```

## Target curriculum

| # | Pattern / foundation | Priority | Core learning scope |
| --- | --- | --- | --- |
| 01 | Hashing | Mandatory | Frequency maps, membership and lookup |
| 02 | Two Pointers | Mandatory | Pair search, converging pointers and in-place traversal |
| 03 | Sliding Window | Mandatory | Fixed and variable windows; validity and shrinking |
| 04 | Prefix Sum | Mandatory | Cumulative sums, range queries and prefix-frequency maps |
| 05 | Binary Search | Mandatory | Sorted search, boundaries and termination |
| 06 | Stack | Mandatory | LIFO, nesting, cancellation and saved state |
| 07 | Monotonic Stack | Recommended | Nearest greater/smaller boundaries and amortized analysis |
| 08 | Linked List Pointers | Mandatory | Rewiring, dummy nodes, fast/slow pointers and gaps |
| 09 | Heap / Priority Queue | Mandatory | Top K, selection and merging sorted streams |
| 10 | Tree DFS and BFS | Mandatory | Subtree contracts, recursive/iterative DFS and level traversal |
| 11 | Binary Search Tree | Mandatory | Ordered search, validation, inorder traversal and insertion |
| 12 | Intervals & Sweep Line | Mandatory | Boundary semantics, merge/insert, intersections, scheduling and basic event sweeps |
| 13 | Greedy | Mandatory | Safe local choices, exchange arguments, reachability and counterexamples |
| 14 | Binary Search on Answer | Recommended | Monotonic feasibility, search space and boundary selection |
| — | Recursion Fundamentals | Foundational | Call frames, contracts, base cases, termination, result propagation, branching and shared state |
| 15 | Graph DFS and BFS | Mandatory | Adjacency lists, grids, components, visited state and unweighted shortest paths |
| 16 | Topological Sort | Recommended | DAG dependencies, Kahn’s algorithm and DFS cycle detection |
| 17 | Union Find | Optional | Disjoint sets, connectivity, path compression and union by size/rank |
| 18 | Data Structure Design | Mandatory | API contracts, operation complexity, LRU Cache, Min Stack and Design HashMap |
| 19 | Backtracking | Recommended | Choose/explore/undo, subsets, permutations and combinations |
| 20 | One-Dimensional DP | Mandatory | State, transitions, base cases, memoization and tabulation |
| 21 | Two-Dimensional DP | Optional | Grid and two-index state transitions |
| 22 | Knapsack-Style DP | Optional | Take/skip, capacity and iteration direction |
| 23 | Subsequence DP | Optional | Sequence alignment and two-sequence state transitions |

## Preparation priorities

- **Mandatory:** core Easy/Medium variants to master for this target.
- **Recommended:** valuable breadth; prioritize according to target companies and available time.
- **Optional:** useful for more algorithm-intensive interviews; defer when time is limited.
- **Foundational:** recursion is a prerequisite skill, not an additional numbered pattern.

These priorities are preparation judgments, not universal employer requirements or measured question-frequency rankings. The numbers indicate learning order, not relative importance. If time is limited, prioritize mandatory topics and practice over optional breadth.

## Learning strategy

1. Learn each pattern through a small set of canonical problems, with explicit invariants and correctness reasoning.
2. Build recursion fluency before graph traversal and backtracking; compare recursive DFS with iterative DFS and top-down DP with bottom-up DP.
3. Consolidate data structure design using the [composite problems](composite-problems/README.md) and existing chapter solutions instead of duplicating code.
4. Practice unseen mixed Easy and Medium problems independently, then add time pressure and mock interviews.
5. Revisit mistakes, boundary conditions, complexity and technical explanations.

**Target outcome:** independently recognize the appropriate technique, derive and justify a correct solution, implement it in Java, test edge cases and explain its complexity under interview conditions.
