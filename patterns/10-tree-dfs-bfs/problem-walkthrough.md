# Tree DFS and BFS — Problem Walkthrough

Use this file for revision after first attempting the problems independently. Pseudocode follows the repository Java implementations.

```text
DFS: go down → child returns → parent resumes → combine or propagate

BFS: snapshot current level → process exactly that many nodes
     → children wait for next round
```

Here, height and maximum depth count nodes (null has height 0); diameter counts edges. Let `n` be the number of nodes, `h` the tree height, and `w` the maximum width. Auxiliary space excludes returned output. The shared node type is [TreeNode.java](TreeNode.java).

## 1. Maximum Depth of Binary Tree — LeetCode 104

**Learning status:** Independently implemented after guided reasoning.

**Problem:** Return the maximum number of nodes on a path from the root to a leaf.

Example:

```text
        3
       / \
      9   20
         /  \
        15   7

answer = 3
```

**Recursive contract**

```text
maxDepth(node) = maximum depth of the subtree rooted at node
```

Base case:

```text
maxDepth(null) = 0
```

Recursive case:

```text
leftDepth  = maxDepth(node.left)
rightDepth = maxDepth(node.right)

return 1 + max(leftDepth, rightDepth)
```

**Bottom-up trace**

```text
depth(9)  = 1
depth(15) = 1
depth(7)  = 1

depth(20) = 1 + max(1, 1) = 2
depth(3)  = 1 + max(1, 2) = 3
```

**Invariant:** The value returned by `maxDepth(node)` is the longest downward node-count path starting exactly at `node`.

**Pseudocode:**

```text
function maxDepth(root):
    if root == null:
        return 0

    leftDepth = maxDepth(root.left)
    rightDepth = maxDepth(root.right)

    return 1 + max(leftDepth, rightDepth)
```

**Java implementation:** [MaximumDepthOfBinaryTree.java](MaximumDepthOfBinaryTree.java).

**Complexity:** `O(n)` time and `O(h)` auxiliary recursion space.

**Strong articulation:** “Each call returns the longest downward path in nodes. I take the greater child depth and add one for the current node.”

---

## 2. Same Tree — LeetCode 100

**Learning status:** Guided implementation.

**Problem:** Return `true` when two binary trees have identical structure and equal values at every corresponding position.

Example:

```text
p:          q:
    1           1
   / \         / \
  2   3       2   3

answer = true
```

Different shape must fail even when the same values appear:

```text
p:          q:
    1           1
   /             \
  2               2

answer = false
```

**Base cases**

```text
p == null && q == null -> true
p == null || q == null -> false
p.val != q.val         -> false
```

Otherwise both corresponding subtrees must match:

```text
same(left, left) AND same(right, right)
```

**Invariant:** Every recursive pair represents the same structural position in the two candidate trees.

**Pseudocode:**

```text
function isSameTree(p, q):
    if p == null and q == null:
        return true
    if p == null or q == null:
        return false
    if p.val != q.val:
        return false

    return isSameTree(p.left, q.left)
           and isSameTree(p.right, q.right)
```

**Java implementation:** [SameTree.java](SameTree.java).

**Complexity:** Worst-case `O(min(n, m) + 1)` time and `O(min(h1, h2) + 1)` auxiliary recursion space, for trees with `n`, `m` nodes and heights `h1`, `h2`.

**Strong articulation:** “I compare nodes at the same structural position, reject a mismatch in value or presence, and require both corresponding child pairs to match.”

---

## 3. Invert Binary Tree — LeetCode 226

**Learning status:** Guided implementation.

**Problem:** Swap the left and right child of every node and return the root.

Example:

```text
before:             after:

        4                   4
       / \                 / \
      2   7               7   2
     / \ / \             / \ / \
    1  3 6  9           9  6 3  1
```

**Local responsibility**

One node only needs to do:

```text
temp = node.left
node.left = node.right
node.right = temp
```

Then recursion ensures every descendant performs the same local operation.

**Uneven tree reminder**

```text
        1
       / \
      2   3
     /
    4
```

The shallow `3` branch finishing does not stop the `2 -> 4` branch. `return` ends only the current recursive call.

**Invariant:** After `invertTree(node)` returns, the complete subtree rooted at `node` is inverted.

**Pseudocode:**

```text
function invertTree(root):
    if root == null:
        return null

    temp = root.left
    root.left = root.right
    root.right = temp

    invertTree(root.left)
    invertTree(root.right)

    return root
```

**Java implementation:** [InvertBinaryTree.java](InvertBinaryTree.java).

**Complexity:** `O(n)` time and `O(h)` auxiliary recursion space. The tree is modified in place.

**Strong articulation:** “Each call swaps the current node's children, then independently inverts both child subtrees. Returning from one child does not end the other call.”

---

## 4. Diameter of Binary Tree — LeetCode 543

**Learning status:** Guided implementation.

**Problem:** Return the number of **edges** in the longest path between any two nodes. The path does not need to pass through the root.

Example:

```text
        1
       / \
      2   3
     / \
    4   5

one longest path: 4 -> 2 -> 1 -> 3
answer = 3 edges
```

**Two quantities at every node**

The helper returns depth upward:

```text
1 + max(leftDepth, rightDepth)
```

But it also creates a diameter candidate through the current node:

```text
leftDepth + rightDepth
```

Why different?

```text
parent can extend only one downward branch
current node can connect left branch + right branch
```

**Full recursion trace**

For:

```text
        1
       / \
      2   3
     / \
    4   5
```

`maxDiameter` is reset to `0` for each public method call.

| Node finishing | `leftDepth` | `rightDepth` | Candidate | `maxDiameter` | Depth returned |
| --- | ---: | ---: | ---: | ---: | ---: |
| 4 | 0 | 0 | 0 | 0 | 1 |
| 5 | 0 | 0 | 0 | 0 | 1 |
| 2 | 1 | 1 | 2 | 2 | 2 |
| 3 | 0 | 0 | 0 | 2 | 1 |
| 1 | 2 | 1 | 3 | 3 | 3 |

The public method must return `maxDiameter`, not `depth(root)`.

**Call-stack visualization**

When Java is evaluating node `2`:

```text
depth(1) -> paused, waiting for depth(2)
depth(2) -> paused, waiting for depth(4)
depth(4) -> running
```

After `depth(4)` returns `1`:

```text
depth(4) frame disappears

depth(2) resumes exactly where it paused
leftDepth = 1
next statement -> depth(5)
```

It does **not** restart `depth(2)` from the top and does not call `depth(4)` again.

**Shared vs local state**

```text
leftDepth / rightDepth -> local to one stack frame
maxDiameter            -> one shared class field
```

So when node `2` updates `maxDiameter` to `2`, node `1` later sees that same shared value.

**Invariant:** `depth(node)` always returns the best one-branch depth from `node`, while `maxDiameter` stores the best two-branch path discovered anywhere so far.

**Pseudocode:**

```text
shared maxDiameter

function diameterOfBinaryTree(root):
    maxDiameter = 0
    depth(root)
    return maxDiameter

function depth(node):
    if node == null:
        return 0

    leftDepth = depth(node.left)
    rightDepth = depth(node.right)

    maxDiameter = max(maxDiameter, leftDepth + rightDepth)

    return 1 + max(leftDepth, rightDepth)
```

**Java implementation:** [DiameterOfBinaryTree.java](DiameterOfBinaryTree.java).

**Complexity:** `O(n)` time and `O(h)` auxiliary recursion space. The shared maximum uses `O(1)` extra space.

**Strong articulation:** “For the parent I return a one-branch depth, but at each node I combine the two child depths to evaluate a path through that node. The largest such edge count is the diameter.”

---

## 5. Balanced Binary Tree — LeetCode 110

**Learning status:** Guided implementation.

**Problem:** A binary tree is height-balanced when, at **every node**:

```text
|leftHeight - rightHeight| <= 1
```

Example — this tree is balanced:

```text
    2
   /
  3
```

because:

```text
leftHeight = 1
rightHeight = 0
difference = 1
```

Balanced does not mean "zero children or two children". That is a different structural property.

**Optimized sentinel idea**

A helper normally returns height:

```text
0, 1, 2, ...
```

Use `-1` to mean:

```text
this subtree is already unbalanced
```

Algorithm:

```text
height(null) -> 0

leftHeight = height(left)
if leftHeight == -1 -> return -1

rightHeight = height(right)
if rightHeight == -1 -> return -1

if abs(leftHeight - rightHeight) > 1 -> return -1

return 1 + max(leftHeight, rightHeight)
```

The public answer is:

```text
height(root) != -1
```

**Why not use `0` as failure?**

Because `0` already means a valid empty-subtree height.

**Invariant:** Every non-negative helper return is a valid subtree height. `-1` means no caller needs to calculate a meaningful height anymore.

**Pseudocode:**

```text
function isBalanced(root):
    return height(root) != -1

function height(node):
    if node == null:
        return 0

    leftHeight = height(node.left)
    if leftHeight == -1:
        return -1

    rightHeight = height(node.right)
    if rightHeight == -1:
        return -1

    if abs(leftHeight - rightHeight) > 1:
        return -1

    return 1 + max(leftHeight, rightHeight)
```

**Java implementation:** [BalancedBinaryTree.java](BalancedBinaryTree.java).

**Complexity:** `O(n)` worst-case time (each node is processed at most once) and `O(h)` auxiliary recursion space.

**Strong articulation:** “I calculate height bottom-up, returning -1 as soon as a subtree is unbalanced. The parent can immediately propagate failure instead of recalculating heights.”

---

## 6. Binary Tree Level Order Traversal — LeetCode 102

**Learning status:** Guided implementation.

**Problem:** Return node values grouped by tree level.

Example:

```text
        3
       / \
      9   20
         /  \
        15   7
```

Answer:

```text
[
  [3],
  [9, 20],
  [15, 7]
]
```

**Why BFS?**

DFS naturally goes deep. This problem explicitly asks for horizontal level order, so use a FIFO queue.

**`levelSize` boundary**

At the beginning of each outer iteration:

```java
int levelSize = queue.size();
```

Everything currently in the queue belongs to the current level. Children added during the inner loop belong to the next level.

Trace:

```text
        1
       / \
      2   3
     / \   \
    4   5   6
           / \
          7   8
```

| Round | Queue before | `levelSize` | Values collected | Queue after |
| ---: | --- | ---: | --- | --- |
| 1 | `[1]` | 1 | `[1]` | `[2,3]` |
| 2 | `[2,3]` | 2 | `[2,3]` | `[4,5,6]` |
| 3 | `[4,5,6]` | 3 | `[4,5,6]` | `[7,8]` |
| 4 | `[7,8]` | 2 | `[7,8]` | `[]` |

**Invariant:** `levelSize` freezes the number of current-level nodes before next-level children are added.

**Pseudocode:**

```text
function levelOrder(root):
    result = empty list
    if root == null:
        return result

    queue = empty FIFO queue
    queue.offer(root)

    while not queue.isEmpty():
        levelSize = queue.size()
        level = empty list

        for i = 0 to levelSize - 1:
            node = queue.poll()
            level.add(node.val)

            if node.left != null:
                queue.offer(node.left)
            if node.right != null:
                queue.offer(node.right)

        result.add(level)

    return result
```

**Java implementation:** [BinaryTreeLevelOrderTraversal.java](BinaryTreeLevelOrderTraversal.java).

**Complexity:** `O(n)` time and `O(w)` auxiliary queue space, excluding the `O(n)` returned values.

**Strong articulation:** “At each outer iteration I capture the current queue size and process exactly those nodes; children enter the next level. This gives one list per level.”

---

## 7. Binary Tree Right Side View — LeetCode 199

**Learning status:** Guided implementation.

**Problem:** Return the rightmost visible node at every level.

Example:

```text
        1
       / \
      2   3
       \   \
        5   4

answer = [1, 3, 4]
```

Do not simply follow `right` pointers. A level may have no direct right child but still have a visible node.

**Reuse level-order BFS**

With children enqueued left-to-right, process one fixed level:

```text
i = 0 ... levelSize - 1
```

The rightmost node is processed when:

```text
i == levelSize - 1
```

Add only that node's value to the answer.

| Level | Nodes in left-to-right order | Selected |
| --- | --- | --- |
| 0 | `[1]` | `1` |
| 1 | `[2, 3]` | `3` |
| 2 | `[5, 4]` | `4` |

**Ordering consistency**

Two valid designs exist:

```text
left first, right second -> take last node of level
right first, left second -> take first node of level
```

Do not mix the two rules.

**Invariant:** Under left-to-right enqueue order, the last node among the original `levelSize` nodes is the rightmost existing node of the level.

**Pseudocode:**

```text
function rightSideView(root):
    result = empty list
    if root == null:
        return result

    queue = empty FIFO queue
    queue.offer(root)

    while not queue.isEmpty():
        levelSize = queue.size()

        for i = 0 to levelSize - 1:
            node = queue.poll()

            if node.left != null:
                queue.offer(node.left)
            if node.right != null:
                queue.offer(node.right)

            if i == levelSize - 1:
                result.add(node.val)

    return result
```

**Java implementation:** [BinaryTreeRightSideView.java](BinaryTreeRightSideView.java).

**Complexity:** `O(n)` time and `O(w)` auxiliary queue space, excluding the `O(h)` result (one value per level).

**Strong articulation:** “I reuse level-order BFS, enqueue children left-to-right, and retain only the last node of each fixed-size level.”

---

## 8. Lowest Common Ancestor of a Binary Tree — LeetCode 236

**Learning status:** Reference solution after guided reasoning.

**Problem:** Return the lowest node that has both target nodes `p` and `q` in its subtree. A node may be an ancestor of itself. The standard problem guarantees that both distinct target nodes exist in the tree.

Example:

```text
        3
       / \
      5   1
     / \ / \
    6  2 0  8
      / \
     7   4
```

Examples:

```text
p = 5, q = 1 -> LCA = 3
p = 5, q = 4 -> LCA = 5
```

**Recursive meaning**

A call may return:

```text
null -> found neither target
p    -> found p / p is current node
q    -> found q / q is current node
LCA  -> lower subtree already resolved the answer
```

Base cases:

```text
root == null       -> null
root == p || root == q -> root
```

After searching both sides:

```text
left != null && right != null -> return root
only left non-null            -> return left
only right non-null           -> return right
both null                     -> return null
```

**Why return immediately when `root == p || root == q`?**

The standard problem guarantees both target nodes exist in the tree. If the other target is below the current target node, the current target is already the lowest common ancestor; if the other target is elsewhere, an ancestor will later receive non-null evidence from both sides.

**Invariant:** A non-null return is the most relevant node discovered in that subtree. Two non-null child returns mean the current node is the first split point.

**Pseudocode:**

```text
function lowestCommonAncestor(root, p, q):
    if root == null:
        return null

    if root == p or root == q:
        return root

    left = lowestCommonAncestor(root.left, p, q)
    right = lowestCommonAncestor(root.right, p, q)

    if left != null and right != null:
        return root

    if left != null:
        return left

    return right
```

**Java implementation:** [LowestCommonAncestorOfBinaryTree.java](LowestCommonAncestorOfBinaryTree.java).

**Complexity:** `O(n)` worst-case time and `O(h)` auxiliary recursion space.

**Strong articulation:** “I propagate a found target or resolved ancestor upward. If both sides report a relevant node, the current node is the lowest split point; if only one side reports a node, I propagate it.”

---

## 9. Subtree of Another Tree — LeetCode 572

**Learning status:** Guided implementation.

**Problem:** Return `true` when `subRoot` appears somewhere inside `root` as an exact subtree, matching both structure and values. The local implementation also treats an empty candidate tree as a match.

Example:

```text
root:
        3
       / \
      4   5
     / \
    1   2

subRoot:
      4
     / \
    1   2

answer = true
```

An extra descendant makes a candidate fail:

```text
root candidate:       subRoot:
      4                   4
     / \                 / \
    1   2               1   2
       /
      0

answer for this candidate = false
```

**Two-method decomposition**

Search method:

```text
isSubtree(root, subRoot)
```

asks:

```text
Does the match start here?
OR does it start somewhere in the left subtree?
OR does it start somewhere in the right subtree?
```

Exact matcher:

```text
isSameTree(candidate, subRoot)
```

requires:

```text
both null -> true
one null  -> false
values differ -> false
otherwise left AND right must both match
```

**Important Java distinction**

```java
root == subRoot
```

checks whether both variables reference the exact same object. It does **not** mean two independently built trees have equal structure and values.

Use `isSameTree` for structural equality.

**Invariant:** `isSubtree` explores every possible candidate root until one exact `isSameTree` comparison succeeds.

**Pseudocode:**

```text
// Step 1: Search for a candidate root
function isSubtree(root, subRoot):
    if subRoot == null:
        return true
    if root == null:
        return false

    if isSameTree(root, subRoot):
        return true

    return isSubtree(root.left, subRoot)
           or isSubtree(root.right, subRoot)

// Step 2: Verify complete structure and values
function isSameTree(first, second):
    if first == null and second == null:
        return true
    if first == null or second == null:
        return false
    if first.val != second.val:
        return false

    return isSameTree(first.left, second.left)
           and isSameTree(first.right, second.right)
```

**Java implementation:** [SubtreeOfAnotherTree.java](SubtreeOfAnotherTree.java).

**Complexity:** For nonempty trees with `n` main-tree nodes and `m` candidate nodes, worst-case `O(n * m)` time and `O(hRoot)` auxiliary recursion space. The nested search and comparison follow a single main-tree path; `O(hRoot + hSub)` is a looser upper bound. An empty tree is handled in constant time.

**Strong articulation:** “I separate searching candidate roots from verifying exact equality. Search uses OR because any candidate can succeed; comparison uses AND because both corresponding subtrees must match.”

## Cross-Problem Comparison

| Problem | Traversal | Key state / return |
| --- | --- | --- |
| Maximum Depth | Postorder DFS | One subtree height |
| Same Tree | Paired DFS | Boolean match |
| Invert Tree | Preorder DFS | Mutated root |
| Diameter | Postorder DFS | Height + shared maximum diameter |
| Balanced Tree | Postorder DFS | Height or `-1` |
| Level Order | BFS | One list per level |
| Right Side View | BFS | Last node per level, left-first ordering |
| Lowest Common Ancestor | DFS | Found target or resolved ancestor |
| Subtree | DFS + exact paired DFS | Candidate search OR, exact comparison AND |

## Final Revision Drill

1. For a recursive tree problem, can you write the helper's return contract in one sentence before coding?
2. Can you draw the active call stack and identify which caller is paused?
3. Can you explain why returning from a child does not restart its parent?
4. Can you distinguish local stack-frame variables from shared class state?
5. Can you recognize when a parent needs one child result versus both child results?
6. Can you explain when a sentinel such as `-1` is cleaner than a separate boolean?
7. Can you derive the BFS `levelSize` technique without memorizing it?
8. Can you choose DFS when information must flow from subtrees and BFS when processing is level-oriented?
9. Can you explain why Binary Search Tree rules are not required anywhere in this chapter?
