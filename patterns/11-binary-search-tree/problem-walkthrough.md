# Binary Search Tree — Problem Walkthrough

Use this file for revision after attempting each problem independently. Pseudocode follows the repository Java implementations, using [TreeNode.java](TreeNode.java).

Ordered navigation eliminates an impossible subtree; inorder traversal produces ascending values only for a valid strict BST. Let n be the number of nodes and h be the height. Auxiliary space excludes returned output.

## 1. Search in a Binary Search Tree — LeetCode 700

**Learning status:** Independently implemented.

**Problem:** Given a valid BST and target, return the node with that value (the subtree rooted at it), or null if absent.

Example:

```text
        4
       / \
      2   7
     / \
    1   3

target = 2 -> subtree rooted at 2
target = 5 -> null
```

**Recognition**

A target value is being searched in a BST. Ordering means only one subtree can still contain the target.

```text
target < node.val -> left
target > node.val -> right
equal             -> return node
```

**Invariant:** If the target exists, after each comparison it can exist only in the subtree we choose next.

**Pseudocode:**

```text
function searchBST(root, target):
    node = root

    while node != null:
        if target < node.val:
            node = node.left
        else if target > node.val:
            node = node.right
        else:
            return node

    return null
```

**Java implementation:** [SearchInBinarySearchTree.java](SearchInBinarySearchTree.java).

**Complexity:** `O(h)` time and `O(1)` auxiliary space (iterative). Balanced: `O(log n)`; skewed: `O(n)`.

**Strong articulation:** “The BST invariant rules out an entire subtree on every comparison; I follow only the side where the target could exist.”

---

## 2. Validate Binary Search Tree — LeetCode 98

**Learning status:** Guided implementation.

**Problem:** Return whether a binary tree obeys strict BST ordering at every node, including all descendants.

**Key mistake to avoid**

Example: immediate-child checks are insufficient. The answer for the tree below is false.

```text
        10
       /  \
      5    15
          /  \
         6    20
```

Although `6 < 15`, node `6` violates the ancestor constraint from `10`.

**Recursive state**

Each node receives an allowed interval:

```text
lower < node.val < upper
```

Then:

```text
left  -> (lower, node.val)
right -> (node.val, upper)
```

Use `long` sentinels so valid integer extremes are not rejected.

**Invariant:** Every recursive call validates the current node against all ancestor constraints summarized by its lower and upper bounds.

**Pseudocode:**

```text
function isValidBST(root):
    return validate(root, Long.MIN_VALUE, Long.MAX_VALUE)

function validate(node, lower, upper):
    if node == null:
        return true

    if node.val <= lower or node.val >= upper:
        return false

    return validate(node.left, lower, node.val)
           and validate(node.right, node.val, upper)
```

**Java implementation:** [ValidateBinarySearchTree.java](ValidateBinarySearchTree.java).

**Complexity:** `O(n)` worst-case time and `O(h)` auxiliary recursion space.

**Strong articulation:** “Each call enforces the open interval inherited from all ancestors. Passing tighter bounds to each child catches violations that immediate-parent checks miss.”

---

## 3. Kth Smallest Element in a BST — LeetCode 230

**Learning status:** Guided implementation.

**Problem:** Return the kth smallest value in a valid BST, with k between 1 and the number of nodes.

Example:

```text
    3
   / \
  1   4
   \
    2

inorder = [1, 2, 3, 4]
k = 2 -> 2
```

**Recognition**

Inorder traversal of a valid BST produces ascending values:

```text
Left -> Node -> Right
```

Therefore the kth node processed in inorder is the kth smallest value.

**State**

```text
count = number of nodes processed in inorder
when count == k -> current value is the answer
```

Increment the counter when processing the current node, not while descending left.

The repository helper returns from the matching call only. Its callers may resume and process later nodes; the saved answer is not overwritten. Do not claim global early termination.

**Invariant:** Until the kth value is found, count equals the number of smallest BST values processed. After count reaches k, answer holds the kth smallest value permanently.

**Pseudocode:**

```text
shared count, answer

function kthSmallest(root, k):
    count = 0
    inorder(root, k)
    return answer

function inorder(node, k):
    if node == null:
        return

    inorder(node.left, k)

    count++
    if count == k:
        answer = node.val
        return

    inorder(node.right, k)
```

**Java implementation:** [KthSmallestElementInBST.java](KthSmallestElementInBST.java).

**Complexity:** `O(n)` worst-case time and `O(h)` auxiliary recursion space. The Java implementation does not globally terminate all remaining calls when k is found.

**Strong articulation:** “Inorder processes ascending values. I count only when visiting the node, save the kth value once, and return it from the public method.”

---

## 4. Lowest Common Ancestor of a BST — LeetCode 235

**Learning status:** Guided implementation.

**Problem:** Given a valid BST and two distinct existing target nodes p and q, return their lowest common ancestor (a node may be its own ancestor).

Example:

```text
        6
       / \
      2   8
     / \ / \
    0  4 7  9

p = 2, q = 8 -> LCA = 6
p = 2, q = 4 -> LCA = 2
```

At current node:

```text
p and q both smaller -> LCA must be left
p and q both larger  -> LCA must be right
otherwise            -> current is the first split / one target equals current
```

Do not compare targets against the current node's children; compare `p.val` and `q.val` directly with `root.val`.

**Invariant:** While both targets lie strictly on the same side, the LCA must lie on that side. The first node where they no longer share a side is their LCA.

**Pseudocode:**

```text
function lowestCommonAncestor(root, p, q):
    if root == null:
        return null

    if p.val < root.val and q.val < root.val:
        return lowestCommonAncestor(root.left, p, q)

    if p.val > root.val and q.val > root.val:
        return lowestCommonAncestor(root.right, p, q)

    return root
```

**Java implementation:** [LowestCommonAncestorOfBST.java](LowestCommonAncestorOfBST.java).

**Complexity:** `O(h)` time and `O(h)` auxiliary recursion space for this implementation.

**Strong articulation:** “When both targets fall on the same side, their LCA must be there. The first split or target equality identifies the LCA.”

---

## 5. Insert into a Binary Search Tree — LeetCode 701

**Learning status:** Independently reasoned / Guided implementation.

**Problem:** Insert a new value not already in a valid BST and return the resulting root.

Example:

```text
before:          after inserting 5:
      4                  4
     / \                / \
    2   7              2   7
                          /
                         5
```

Insertion follows the same navigation as search:

```text
Search: reach null -> target is absent
Insert: reach null -> new node belongs there
```

For the iterative solution, preserve the parent before moving:

```text
parent = current
current = current.left / current.right
```

When `current == null`, attach the new node to `parent.left` or `parent.right`.

Empty-tree edge case:

```text
root == null -> new TreeNode(val) becomes the root
```

**Invariant:** At each comparison, BST ordering determines the only subtree where the new value may be inserted without violating the invariant.

**Pseudocode:**

```text
function insertIntoBST(root, val):
    if root == null:
        return new TreeNode(val)

    node = root
    parent = null

    while node != null:
        parent = node

        if val < node.val:
            node = node.left
        else:
            node = node.right

    if val < parent.val:
        parent.left = new TreeNode(val)
    else:
        parent.right = new TreeNode(val)

    return root
```

**Java implementation:** [InsertIntoBinarySearchTree.java](InsertIntoBinarySearchTree.java).

**Complexity:** `O(h)` time and `O(1)` auxiliary space, with one new tree node added.

**Strong articulation:** “I follow the only valid insertion path and remember the last non-null parent, then attach the new node at its missing child.”

---

## 6. Minimum Absolute Difference in BST — LeetCode 530

**Learning status:** Guided implementation.

**Problem:** Given a BST with at least two nodes under the problem's integer-value constraints, return the smallest absolute difference between values of any two distinct nodes.

Example:

```text
    4
   / \
  2   6
 / \
1   3

inorder = [1, 2, 3, 4, 6]
answer = 1
```

**Key transformation**

Do not compare every pair and do not compare only physical parent/child pairs.

BST inorder gives a sorted sequence:

```text
1 -> 3 -> 4 -> 6 -> 7 -> 8 -> 10
```

In a sorted sequence, the minimum difference must occur between adjacent values. Therefore remember only:

```text
previous inorder value
minimum difference seen so far
```

For each current inorder node:

```text
difference = current.val - previous
minimum = min(minimum, difference)
previous = current.val
```

A PriorityQueue could sort all values, but it would discard the BST advantage: heap insertion gives `O(n log n)` overall, while inorder processes the already-ordered structure in `O(n)`.

**Iterative inorder**

Use:

```java
Deque<TreeNode> stack = new ArrayDeque<>();
```

The explicit `Deque` performs the same pending-work role that Java's call stack performs in recursive inorder.

**Invariant:** `previous` is the immediately preceding value in ascending inorder order, so comparing it with the current value checks the only earlier candidate that can give the current node's smallest difference.

**Pseudocode:**

```text
function getMinimumDifference(root):
    stack = empty stack
    current = root
    previous = null
    minDifference = Integer.MAX_VALUE

    while current != null or not stack.isEmpty():
        while current != null:
            stack.push(current)
            current = current.left

        current = stack.pop()

        if previous != null:
            minDifference = min(minDifference, current.val - previous)

        previous = current.val
        current = current.right

    return minDifference
```

**Java implementation:** [MinimumAbsoluteDifferenceInBST.java](MinimumAbsoluteDifferenceInBST.java).

**Complexity:** `O(n)` time and `O(h)` auxiliary stack space.

**Strong articulation:** “Inorder gives ascending values, so the closest pair must be adjacent. I need only the previous value, not all prior values or a heap.”

## Deferred revision — Delete Node in a BST (LeetCode 450)

Not part of this preliminary core pass.

Revision should cover:

```text
no children -> remove node
one child   -> replace node with child
two children -> replace using inorder successor/predecessor, then repair subtree
```

## Cross-Problem Comparison

| Problem | Variation | Key state |
| --- | --- | --- |
| Search | Ordered navigation | Current node |
| Validate | Recursive bounds | Lower and upper |
| Kth Smallest | Recursive inorder | Count + answer |
| LCA | Ordered navigation | Targets and current node |
| Insert | Ordered navigation | Current node + parent |
| Minimum Difference | Iterative inorder | Stack + previous + minimum |

## Final Revision Drill

1. Can you distinguish ordinary Binary Search from Binary Search Tree reasoning?
2. Can you explain why a BST can eliminate one subtree during search?
3. Can you produce a counterexample showing why local child comparisons do not validate a BST?
4. Can you derive ancestor bounds for left and right recursive calls?
5. Can you explain why inorder is sorted only because of the BST invariant?
6. Can you derive Kth Smallest without using a heap?
7. Can you derive BST LCA without using the generic-tree LCA algorithm?
8. Can you insert iteratively while retaining the parent of the null position?
9. Can you implement iterative inorder using `Deque` + `ArrayDeque`?
10. Can you explain why adjacent inorder values are enough for Minimum Difference?
11. Can you state complexity using `h` first, then discuss balanced and skewed trees?
12. Can you solve the deferred Delete Node problem independently during revision?
