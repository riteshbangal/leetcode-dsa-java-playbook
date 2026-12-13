# 08 — Tree Recursion and Result Composition

[Previous: Local vs. Shared Mutable State](07-recursion-local-and-shared-state.md)

> Define what the function promises to do for any subtree. Delegate the smaller problems to recursive calls, then combine their results or modify the current node.

Examples use binary tree nodes with `value`, `left` and `right` attributes.

## 1. Maximum Depth of Binary Tree — numerical result composition

**Contract:** Return the maximum number of nodes on a path from the given node to a leaf. An empty tree has depth `0`.

```python
def max_depth(node):
    if node is None:
        return 0

    left = max_depth(node.left)
    right = max_depth(node.right)

    return 1 + max(left, right)
```

```mermaid
graph BT
    L["Left subtree: 3"] --> P["Parent: 1 + max(3, 1) = 4"]
    R["Right subtree: 1"] --> P
```

The child invocations return their depths independently. The parent adds `1` for itself. This is **bottom-up information flow**.

### Why is auxiliary space O(h)?

```text
Balanced tree (7 nodes)       Skewed tree (7 nodes)
          1                   1
        /   \                  \
       2     3                  2
      / \   / \                  \
     4   5 6   7                  3
                                   \
                                    4
                                     \
                                      5
                                       \
                                        6
                                         \
                                          7

Active path: 1 → 2 → 4        Active path: 1 → ... → 7
```

| Complexity | Balanced tree | Completely skewed tree |
|---|---|---|
| Time | O(n) | O(n) |
| Auxiliary space | O(log n) | O(n) |

- Time counts all invocations: `n` non-null nodes and `n + 1` null children, or `2n + 1` calls in total. This is O(n), not exponential.
- Space counts the maximum simultaneously active frames. The left subtree finishes before the right subtree starts. Only one root-to-node path is active at a time (plus a possible null base-case frame).
- For a perfect binary tree with `h` levels, `n = 2^h - 1`, so `h = log₂(n + 1)`. A height-balanced tree therefore has O(log n) height; a skewed tree can have height `n`.

**Mental model:** Time = total work; stack space = maximum active recursion depth, O(h), when each frame uses constant auxiliary space.

## 2. Same Tree — boolean composition using AND

**Contract:** Return whether two subtrees have identical structure and node values.

```python
def is_same_tree(p, q):
    if p is None and q is None:
        return True

    if p is None or q is None:
        return False

    if p.value != q.value:
        return False

    left = is_same_tree(p.left, q.left)
    right = is_same_tree(p.right, q.right)

    return left and right
```

| Condition | Result |
|---|---|
| Both nodes absent | `True` |
| Exactly one node absent | `False` |
| Values differ | `False` |
| Both nodes exist with equal values | Both subtrees must match |

**Base-case pitfall:** Checking different values only when both nodes exist does not handle the case where exactly one is `None`. Accessing that node's children would fail. Handle null cases before dereferencing either node.

### Readability vs. short-circuit evaluation

```python
# Compact: skips the right subtree if the left subtree does not match.
return (is_same_tree(p.left, q.left)
        and is_same_tree(p.right, q.right))
```

```python
# Explicit early return: readable and also short-circuits.
left = is_same_tree(p.left, q.left)
if not left:
    return False

return is_same_tree(p.right, q.right)
```

The original separate-variable implementation evaluates both subtrees before combining results. The two alternatives avoid unnecessary traversal when the left subtree returns `False`. Worst-case complexity remains unchanged.

## 3. Path Sum — downward arguments and upward results

**Contract:** Return whether a path from the given node to an actual leaf has a sum equal to `target_sum`.

```python
def has_path_sum(node, target_sum):
    if node is None:
        return False

    if node.left is None and node.right is None:
        return target_sum == node.value

    remaining = target_sum - node.value
    left = has_path_sum(node.left, remaining)
    right = has_path_sum(node.right, remaining)

    return left or right
```

- **Downward:** Pass the remaining target to both children. Each invocation gets its own local integer value.
- **Upward:** Return `True` if at least one subtree contains a valid path. No shared mutable state or explicit undo is required.

### Special note — a null child is not a leaf

```text
Target = 5                 Target = 8
      5                          5
     / \                        / \
  None  3                    None  3

False                      True
```

The only actual root-to-leaf path in this tree is `5 → 3`, with sum `8`. Node `5` has a child, so it is not a leaf. `None` represents an absent node, not an endpoint or a node with value zero.

The tempting base case `if node is None: return target_sum == 0` is incorrect: for target `5`, it would return `True` on the missing left child even though no valid root-to-leaf path sums to `5`. It also incorrectly accepts an empty tree for target `0`.

For target `8`, the left invocation returns `False` and the actual leaf `3` returns `True`. The root combines them with `False or True`, which is `True`.

## 4. Invert Binary Tree — in-place recursive transformation

**Contract:** Invert the subtree rooted at the given node in place and return its root (or `None` for an empty tree).

### Preorder vs. postorder

**Preorder — swap before recursion:**

```python
def invert_tree(node):
    if node is None:
        return None

    temp = node.left
    node.left = node.right
    node.right = temp

    invert_tree(node.left)
    invert_tree(node.right)

    return node
```

**Postorder — swap after recursion:**

```python
def invert_tree_postorder(node):
    if node is None:
        return None

    invert_tree_postorder(node.left)
    invert_tree_postorder(node.right)

    temp = node.left
    node.left = node.right
    node.right = temp

    return node
```

Both implementations modify existing node objects, so the recursive return values do not need to be captured. The parent still references the same subtree roots, whose children have been inverted in place.

```text
Original           Preorder: root swapped     Postorder: node 2 swapped
    1                       1                          1
   / \                     / \                        / \
  2   3                   3   2                      2   3
 / \                         / \                    / \
4   5                       4   5                  5   4

Both approaches eventually produce:
    1
   / \
  3   2
     / \
    5   4
```

| Approach | Swap order (including leaves) | Final result |
|---|---|---|
| Preorder | 1 → 3 → 2 → 5 → 4 | Inverted tree |
| Postorder | 4 → 5 → 2 → 3 → 1 | Same inverted tree |

Leaves swap two null references, which does not change them.

> **Special note — changing statement placement does not necessarily change the final result.** Moving the swap from before the recursive calls (descent) to after the recursive calls (unwinding) changes execution order, but not the final inverted tree. Every non-null invocation executes its own swap exactly once. In preorder, both already-swapped child references are recursively inverted; in postorder, both original subtrees are inverted before their references are swapped. The final left subtree is the inverted original right subtree, and vice versa, in both cases.

This works because the two subtrees of a proper binary tree are independent and both are fully processed. It is not a general rule: moving statements across recursive calls can change results when an operation depends on traversal order, child results or shared mutable state.

## Quick revision

| Problem | Downward information | Current-node work / upward result |
|---|---|---|
| Maximum Depth | Child node | `1 + max(left, right)` |
| Same Tree | Corresponding node pair | Value check + `left and right` |
| Path Sum | Child node + remaining target | Leaf validation + `left or right` |
| Invert Tree | Child node | Swap child references; return node |

All four have O(n) worst-case time and O(h) auxiliary stack space for a single tree of `n` nodes and height `h`. For Same Tree, O(n) and O(h) are worst-case bounds using the larger input's node count and maximum input height. Short-circuiting may reduce actual work.

## Interview articulation

I define the recursive function's contract for a subtree, handle null and leaf conditions according to the problem, then delegate to the children. Depending on the requirement, I combine their results numerically or logically, pass additional information through parameters, or mutate the current node. I choose whether to process the node before or after recursion based on its dependencies. Time depends on total work, while auxiliary stack space depends on the maximum active recursion depth.
