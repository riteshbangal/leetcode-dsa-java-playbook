# Tree DFS and BFS

Binary-tree problems become easier when each recursive call has one clear contract: **What does this call return about the subtree rooted at this node?** For BFS, ask: **What does the queue represent at the start of this level?**

For examples, traces and complete pseudocode, see [Problem Walkthrough](problem-walkthrough.md). This chapter covers general binary trees; it does not assume sorted node values. [Binary Search Tree](../11-binary-search-tree/) and [Binary Search](../05-binary-search/) are separate patterns.

## 1. Core Mental Model

```text
Problem statement → Identify tree structure and requested result
        ↓
Subtree information / branch exploration → DFS
Level-by-level processing                 → BFS
        ↓
Define recursive return contract or queue state
        ↓
Base case → Process children → Combine / propagate / collect
        ↓
Invariant → Time and space complexity
```

| Concept | Meaning |
| --- | --- |
| Root | Starting node of a tree or subtree |
| Leaf | Node with no children |
| Depth / height | Depth is distance from the root (specify units); subtree height here counts nodes on its longest downward path |
| DFS (Depth-First Search) | Explore a branch deeply before returning to unfinished work |
| BFS (Breadth-First Search) | Visit nodes in increasing level order |
| Recursive return contract | What one call promises to return about its subtree |
| Shared state | A result accumulated across multiple calls, e.g. maximum diameter |
| Level boundary | Number of current-level nodes, captured before adding children |

A node naturally creates two smaller subproblems:

```text
        node
       /    \
    left    right
```

**DFS:** solve children independently, then combine or propagate their results. Some problems, such as Invert Tree, perform the local operation before descending.

### Recursion: Pause → Child Call → Resume

When Java evaluates:

```java
int leftDepth = depth(node.left);
int rightDepth = depth(node.right);
```

it must finish the entire `depth(node.left)` call before moving to the next line.

For:

```text
        1
       / \
      2   3
     / \
    4   5
```

one part of the call stack looks like:

```text
depth(1)   waiting for depth(2)
depth(2)   waiting for depth(4)
depth(4)   running
```

When `depth(4)` returns, the `depth(2)` call does **not restart**. It resumes at the exact statement after the completed child call.

Each call owns its own local variables:

```text
depth(1): node = 1
depth(2): node = 2
depth(4): node = 4
```

Returning from `depth(4)` removes only that stack frame. The paused `depth(2)` frame is still there.

## 2. Pattern Recognition Map

```text
                    GENERAL BINARY TREE
                           |
              +------------+------------+
              |                         |
             DFS                       BFS
              |                         |
      subtree / path / compare    levels / visible nodes
      mutate / search / combine    minimum edge-distance
              |                         |
      recursion or stack          FIFO queue
```

### Fast Decision Rules

| Recognition clue | Choose | Core decision |
| --- | --- | --- |
| Maximum depth / subtree height | DFS | Return height from each child |
| Identical values and structure | DFS on two trees | Compare corresponding nodes |
| Modify every node / swap children | DFS | Apply the same local operation to each node |
| Longest path anywhere in tree | DFS + shared answer | Return one branch; evaluate both branches |
| Height balance at every node | DFS + sentinel | Return height or failure |
| Level order / values grouped by level | BFS | Process one queue-size snapshot |
| Rightmost node at every level | BFS | Enqueue left first; select last node per level |
| Common ancestor of two node references | DFS | Propagate targets; detect split point |
| Exact subtree match anywhere | DFS + exact matcher | Search candidate roots, then compare both subtrees |

### DFS vs. BFS

| Aspect | DFS | BFS |
| --- | --- | --- |
| Processing order | Follow one branch before the next | Process each level before the next |
| Data structure | Recursion call stack or explicit stack | FIFO queue |
| Typical output | Subtree result, path, comparison | Level groups, selected node per level, shortest unweighted distance |
| Auxiliary space | `O(h)` for these recursive solutions | `O(w)` queue |

DFS can be iterative; recursion is not synonymous with DFS. BFS can be implemented recursively, but the queue-based iterative form is natural.

## 3. Variation Map

| Problem | Variation | Return / state |
| --- | --- | --- |
| Maximum Depth | Bottom-up DFS | `1 + max(leftDepth, rightDepth)` |
| Same Tree | Paired DFS | Boolean: same value AND both subtrees match |
| Invert Binary Tree | In-place DFS | Swap children, recurse, return root |
| Diameter | DFS with global aggregation | Return height; update `maxDiameter` with `leftDepth + rightDepth` |
| Balanced Tree | DFS with sentinel | Height >= 0 or `-1` for imbalance |
| Level Order | Level-by-level BFS | Queue + list for each level |
| Right Side View | Level-by-level BFS | Last node of each left-to-right level |
| Lowest Common Ancestor | DFS with node propagation | Target, resolved LCA, or null |
| Subtree | DFS search + paired DFS | Boolean: current match OR left match OR right match |

### Chapter Status

**Completed: preliminary core coverage with nine problems.**

This status records first-pass pattern coverage, not independent mastery. Recursion-stack tracing, DFS return contracts, BFS level boundaries, and the problems below should still be revisited independently during revision.

| Problem | Main idea | Learning status |
| --- | --- | --- |
| Maximum Depth of Binary Tree | Return subtree depth upward | Independently implemented after guided reasoning |
| Same Tree | Compare corresponding structure and values | Guided implementation |
| Invert Binary Tree | Mutate each node, then recurse into both subtrees | Guided implementation |
| Diameter of Binary Tree | Return depth locally while updating a global diameter | Guided implementation |
| Balanced Binary Tree | Return height or sentinel `-1` for imbalance | Guided implementation |
| Binary Tree Level Order Traversal | BFS queue with a fixed `levelSize` snapshot | Guided implementation |
| Binary Tree Right Side View | Capture the last node of each BFS level | Guided implementation |
| Lowest Common Ancestor of a Binary Tree | Propagate relevant nodes upward; split point is the LCA | Reference solution after guided reasoning |
| Subtree of Another Tree | DFS search + exact Same Tree comparison | Guided implementation |

### Implementations

All chapter implementations and supporting code live directly in this folder.

| Problem | Implementation |
| --- | --- |
| Maximum Depth of Binary Tree | [MaximumDepthOfBinaryTree.java](MaximumDepthOfBinaryTree.java) |
| Same Tree | [SameTree.java](SameTree.java) |
| Invert Binary Tree | [InvertBinaryTree.java](InvertBinaryTree.java) |
| Diameter of Binary Tree | [DiameterOfBinaryTree.java](DiameterOfBinaryTree.java) |
| Balanced Binary Tree | [BalancedBinaryTree.java](BalancedBinaryTree.java) |
| Binary Tree Level Order Traversal | [BinaryTreeLevelOrderTraversal.java](BinaryTreeLevelOrderTraversal.java) |
| Binary Tree Right Side View | [BinaryTreeRightSideView.java](BinaryTreeRightSideView.java) |
| Lowest Common Ancestor of a Binary Tree | [LowestCommonAncestorOfBinaryTree.java](LowestCommonAncestorOfBinaryTree.java) |
| Subtree of Another Tree | [SubtreeOfAnotherTree.java](SubtreeOfAnotherTree.java) |
| Local binary-tree node support | [TreeNode.java](TreeNode.java) |

## 4. Common Invariant

**DFS:** each recursive call solves exactly the subtree rooted at the node passed into it. Its return value must have a consistent meaning at every depth.

| Problem | Invariant |
| --- | --- |
| Maximum Depth | Returned height is the longest downward path in nodes from the current node. Null has height 0. |
| Same Tree | Each recursive pair occupies the same relative structural position. |
| Invert Tree | After a call returns, every node in its subtree has its children swapped. |
| Diameter | Returned depth extends only one branch; shared maximum also considers two branches joined at the current node. |
| Balanced Tree | Nonnegative return is a valid height; `-1` propagates a detected imbalance. |
| Level Order | At the start of an outer iteration, the queue contains exactly the current level. |
| Right Side View | With left-before-right enqueuing, the last node of the level is its rightmost existing node. |
| LCA | With both targets guaranteed present, a return is null, one target, or the resolved LCA. Two non-null child results identify a split point. |
| Subtree | Candidate roots are searched until a complete structure-and-value match succeeds. |

### BFS: The `levelSize` Boundary

For level-order problems, take a snapshot before processing a level:

```java
int levelSize = queue.size();
```

At that exact moment:

> Every node currently in the queue belongs to the current level.

Any children enqueued while those `levelSize` nodes are processed belong to the next level.

Example:

```text
        1
       / \
      2   3
     / \   \
    4   5   6
           / \
          7   8
```

| Round | Queue at start | `levelSize` | Process now | Queue after round |
| ---: | --- | ---: | --- | --- |
| 1 | `[1]` | 1 | `1` | `[2,3]` |
| 2 | `[2,3]` | 2 | `2,3` | `[4,5,6]` |
| 3 | `[4,5,6]` | 3 | `4,5,6` | `[7,8]` |
| 4 | `[7,8]` | 2 | `7,8` | `[]` |

The queue does not store explicit level numbers; the size snapshot creates the boundary.

## 5. Java Tools and Reusable Idioms

### Recursive DFS

```java
int depth(TreeNode node) {
    if (node == null) {
        return 0;
    }
    int left = depth(node.left);
    int right = depth(node.right);
    return 1 + Math.max(left, right);
}
```

Preorder processes the node before its children; inorder processes it between the left and right calls; postorder processes it after both children. Subtree heights, balance and diameter need child results before combining them.

### DFS: Return Value vs. Shared Answer

| Quantity | Formula | Why |
| --- | --- | --- |
| Depth returned upward | `1 + max(leftDepth, rightDepth)` | A parent can extend only one branch |
| Diameter candidate | `leftDepth + rightDepth` | A path through this node joins two branches (edge count) |
| Balanced height | `1 + max(leftHeight, rightHeight)` | Valid only when both child heights are valid and differ by at most 1 |
| Imbalance sentinel | `-1` | Distinct from valid height 0; propagate immediately |

### Queue-Based BFS

```java
Queue<TreeNode> queue = new LinkedList<>();
if (root != null) {
    queue.offer(root);
}

while (!queue.isEmpty()) {
    int levelSize = queue.size();

    for (int i = 0; i < levelSize; i++) {
        TreeNode node = queue.poll();

        // Process node (or select i == levelSize - 1).

        if (node.left != null) {
            queue.offer(node.left);
        }
        if (node.right != null) {
            queue.offer(node.right);
        }
    }
}
```

`offer()` enqueues at the back; `poll()` removes from the front. `ArrayDeque<TreeNode>` is also suitable when only non-null nodes are enqueued.

### Reusable Details

| Situation | Rule |
| --- | --- |
| Compare exact tree structure and values | Both null → true; exactly one null or unequal values → false; both child pairs must match |
| Find given node references | Use identity: `root == p \|\| root == q` |
| Search any matching subtree | Separate candidate search (OR) from exact comparison (AND) |
| Right side view | Left-first queue → last node; right-first queue → first node |
| Explicit iterative DFS | `Deque<TreeNode>` with `push()` / `pop()`; push right before left to visit left first |

## 6. Complexity

Let `n` be the number of nodes, `h` the height in nodes, and `w` the maximum width. Auxiliary space excludes the returned output.

| Problem | Time | Auxiliary space |
| --- | --- | --- |
| Maximum Depth | `O(n)` | `O(h)` recursion |
| Same Tree | `O(min(n, m) + 1)` worst case | `O(min(h1, h2) + 1)` recursion |
| Invert Binary Tree | `O(n)` | `O(h)` recursion |
| Diameter of Binary Tree | `O(n)` | `O(h)` recursion |
| Balanced Binary Tree | `O(n)` worst case | `O(h)` recursion |
| Level Order Traversal | `O(n)` | `O(w)` queue |
| Right Side View | `O(n)` | `O(w)` queue |
| Lowest Common Ancestor | `O(n)` worst case | `O(h)` recursion |
| Subtree of Another Tree | `O(n * m)` worst case | `O(hRoot)` recursion |

For Same Tree, `n, m` and `h1, h2` refer to the two trees. For Subtree, `n, m` are the sizes of the nonempty main and candidate trees. The nested search and comparison descend along a single main-tree path: `O(hRoot)` stack space (the looser `O(hRoot + hSub)` bound is also valid). Empty-input base cases take constant time and space.

### Complexity Memory Rules

| Tree shape | Height | Maximum width |
| --- | --- | --- |
| Perfect binary tree | `O(log n)` | `O(n)` |
| Skewed tree | `O(n)` | `O(1)` |

- A balanced tree has logarithmic height; arbitrary trees may be skewed.
- Level Order returns `O(n)` output; Right Side View returns `O(h)` output. These are separate from queue space.
- A recursive implementation uses call-stack space even without an explicit collection.

## 7. Common Mistakes

| Mistake | Correct thinking |
| --- | --- |
| Using a leaf as the universal base case | Use null as the base case where the contract requires it. |
| Assuming a return stops all recursion or restarts the parent | Only the current frame ends; the caller resumes after the child call. |
| Treating local node variables as shared | Every call owns its own local variables. |
| Returning depth instead of diameter | Return the shared maximum from the public method; reset it for each invocation. |
| Mixing depth and diameter formulas | Return one branch; combine both child heights for an edge-count diameter. |
| Assuming balance means zero or two children | Balance requires child-height difference at most 1 at every node. |
| Using 0 as an imbalance sentinel | 0 is a valid null-subtree height; use -1. |
| Continuing height calculations after a child returns -1 | Propagate the failure immediately. |
| Polling before taking levelSize or recalculating it inside the loop | Freeze the queue size before processing the level. |
| Using i == levelSize for last node | Last valid zero-based index is levelSize - 1. |
| Enqueuing right-first but selecting last | Keep enqueue and selection rules consistent. |
| Comparing tree structure with root == subRoot | Compare shape and values with isSameTree. |
| Comparing LCA targets by value rather than identity | Given p and q are references, use identity; the standard problem guarantees both exist. |
| Accepting a matching candidate root value as a subtree | Both complete descendant structures and all values must match. |
| Assuming every tree is a BST | General binary tree nodes have no required ordering. |

## 8. Revision Checklist

- [ ] Can I state exactly what one recursive call returns before writing code?
- [ ] Can I trace a call stack using "pause -> child finishes -> resume"?
- [ ] Can I explain why each recursive call has its own local `node`?
- [ ] Can I distinguish information returned upward from global/shared state updated during traversal?
- [ ] Can I derive Maximum Depth from `depth(null) = 0`?
- [ ] Can I write Same Tree base cases without mixing up one-null and both-null cases?
- [ ] Can I explain why Invert Tree processes uneven branches completely?
- [ ] Can I derive Diameter's two quantities without memorizing the code?
- [ ] Can I derive the `-1` sentinel solution for Balanced Binary Tree?
- [ ] Can I explain why balance allows one missing child when the height difference is only `1`?
- [ ] Can I derive BFS level boundaries from a queue-size snapshot?
- [ ] Can I implement Level Order Traversal from scratch?
- [ ] Can I derive Right Side View as "one selected node per level"?
- [ ] Can I explain why two non-null LCA child results make the current node the split point?
- [ ] Can I separate "search for candidate root" from "exact tree comparison" in Subtree?
- [ ] Can I explain recursive DFS vs iterative DFS vs BFS without treating recursion as synonymous with DFS?

### Interview Articulation Template

For recursive DFS:

> My helper solves the problem for the subtree rooted at the current node. The base case is ___. I recursively obtain ___ from the left and ___ from the right. The current node then combines those results by ___. The helper returns ___ upward. Each node is visited ___ times (including any repeated matching), giving ___ time and ___ auxiliary space.

For BFS:

> I use a queue because the problem is level-oriented. At the beginning of each outer iteration, `queue.size()` is the number of nodes in the current level. I process exactly that many nodes and enqueue their children, which therefore form the next level. This visits every node once in `O(n)` time and uses up to `O(w)` queue space.
