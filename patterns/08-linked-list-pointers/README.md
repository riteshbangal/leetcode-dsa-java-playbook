# Linked List Pointers

A linked-list variable holds a reference to a node. Moving a local reference is different from changing a node's `next` field.

For problem definitions, examples and complete pseudocode, see [Problem Walkthrough](problem-walkthrough.md).

## 1. Core Mental Model

```text
Problem statement → Identify pointer roles
        ↓
Preserve reachability → Move references / rewire links
        ↓
Invariant → Return the correct head or node → Complexity
```

| Concept | Meaning |
| --- | --- |
| Node | Object containing a value and a next reference |
| Pointer/reference | Variable referring to an existing node (or null) |
| Traversal | Move a local reference to another node |
| Rewiring | Change a node's next field |
| Reachability | Keep a reference path to nodes still needed |
| Dummy | Separate sentinel node before the real head |
| Slow / fast | Different movement speeds or a fixed gap |

### Reference Movement vs. Rewiring

```text
Traversal changes which node a variable refers to.
Rewiring changes which node another node points to.
```

Example:

```java
current = current.next;      // move local reference
current.next = previous;     // mutate list structure
```

For every pointer assignment ask:

1. What node does each reference point to now?
2. Does this move only a local reference or mutate the list?
3. Which portion is processed?
4. Which portion remains unprocessed?
5. Can the unprocessed portion still be reached?

### Node Identity vs. Value

Two different nodes may contain the same value. When identity matters, compare references:

```java
slow == fast
```

not values:

```java
slow.val == fast.val
```

## 2. Pattern Recognition Map

| Recognition clue | Pointer strategy | Core decision |
| --- | --- | --- |
| Reverse links | Previous + current + next | Save successor before rewiring |
| Middle node | Slow / fast at 1:2 speed | Fast reaches end, slow is halfway |
| Cycle / repeated node | Slow / fast at 1:2 speed | Compare node identity after moving |
| Merge two sorted lists | Dummy + tail + two input heads | Attach the smaller current node |
| Nth from end / remove node | Dummy + fixed-gap pointers | Fast starts ahead; slow stops before target |

## 3. Variation Map

| Problem | Variation | Pointer roles |
| --- | --- | --- |
| Reverse | In-place rewiring | previous = reversed head; current = first unprocessed |
| Middle | Relative speed | slow = midpoint candidate; fast = end detector |
| Cycle | Floyd's algorithm | slow and fast meet only if a cycle exists |
| Merge Two Lists | Sorted merge | dummy = stable start; tail = last selected; list1/list2 = next candidates |
| Remove Nth | Fixed gap | slow = predecessor; fast = n + 1 links ahead |

### Chapter Status

**Completed: core foundation with five problems.**

Reorder List is intentionally deferred to revision as the advanced composition problem.

| Problem | Main idea | Status |
| --- | --- | --- |
| Reverse Linked List | Preserve next, rewire, then advance | Completed |
| Middle of the Linked List | Slow/fast relative speed | Completed |
| Linked List Cycle | Floyd cycle detection and node identity | Completed |
| Merge Two Sorted Lists | Dummy + tail + structural reconnection | Completed |
| Remove Nth Node From End | Dummy + fixed pointer gap | Completed |
| Reorder List | Middle + reverse + alternating merge | Deferred to revision |

### Implementations

The Java implementations live directly in this pattern folder, matching the established pattern-folder convention used by chapters such as `05-binary-search`.

| Problem | Implementation |
| --- | --- |
| Reverse Linked List | [ReverseLinkedList.java](ReverseLinkedList.java) |
| Middle of the Linked List | [MiddleOfLinkedList.java](MiddleOfLinkedList.java) |
| Linked List Cycle | [LinkedListCycle.java](LinkedListCycle.java) |
| Merge Two Sorted Lists | [MergeTwoSortedLists.java](MergeTwoSortedLists.java) |
| Remove Nth Node From End | [RemoveNthNodeFromEnd.java](RemoveNthNodeFromEnd.java) |

All implementations share the simple [ListNode.java](ListNode.java) representation for local compilation and revision.

## 4. Common Invariant

| Problem | Invariant |
| --- | --- |
| Reverse | previous heads the reversed prefix; current heads the unprocessed suffix |
| Middle | After t iterations, slow moved t links and fast moved 2t links |
| Cycle | If there is a cycle, once both pointers enter it, fast gains one position per iteration modulo cycle length |
| Merge | tail is the last selected node; input pointers mark the first unmerged nodes |
| Remove Nth | The n + 1 gap makes slow the target's predecessor when fast becomes null |

## 5. Java Tools and Reusable Idioms

### Reverse Links Safely

Invariant:

> `previous` points to the head of the already-reversed prefix, while `current` points to the first unprocessed node.

Safe update order:

```java
ListNode next = current.next;
current.next = previous;
previous = current;
current = next;
```

The first assignment preserves reachability before the structural mutation.

### Relative-Speed Pointers

For middle finding:

> `slow` moves one node for every two nodes moved by `fast`.

Safe loop condition:

```java
while (fast != null && fast.next != null)
```

`fast.next.next` is allowed to become `null`; we only need `fast` and `fast.next` to be safe to dereference.

For cycle detection, if a finite reachable list is acyclic, traversal reaches `null`. If it contains a cycle, slow and fast eventually refer to the same node.

### Dummy Nodes and Fixed-Gap Pointers

A dummy node gives a stable node before the real head:

```text
dummy -> real head -> ...
```

This makes operations involving the first real node look like ordinary middle-of-list operations.

**Merge Two Sorted Lists**

- `dummy` is the stable sentinel.
- `tail` points to the last node of the merged portion.
- `list1` and `list2` point to the first unmerged nodes.

```java
tail.next = list1;    // structural mutation
tail = tail.next;     // move tail reference
list1 = list1.next;   // move traversal reference
```

Return `dummy.next`, not `dummy` and not `tail`.

**Remove Nth Node From End**

Start `slow` and `fast` at `dummy`, move `fast` ahead by `n + 1`, then move both until `fast == null`.

Invariant:

> The fixed gap keeps `slow` one node before the removal target when `fast` reaches `null`.

Removal:

```java
slow.next = slow.next.next;
```

## 6. Complexity

| Problem | Time | Auxiliary space |
| --- | --- | --- |
| Reverse Linked List | O(n) | O(1) |
| Middle of the Linked List | O(n) | O(1) |
| Linked List Cycle | O(n) | O(1) |
| Merge Two Sorted Lists | O(n + m) | O(1) |
| Remove Nth Node From End | O(n) | O(1) |

A fixed number of reference variables is O(1) space even though those references are reassigned many times.

## 7. Common Mistakes

| Mistake | Correct thinking |
| --- | --- |
| Treating a node reference as the node's value. | A reference identifies the object, not its stored value. |
| Saying a node is "gone" when the real problem is lost reachability. | Preserve a path to any unprocessed nodes. |
| Rewiring `current.next` before preserving the original next node. | Save current.next first. |
| Describing `previous` only as the last visited node instead of the head of the reversed prefix. | previous is the head of the entire reversed prefix. |
| Returning the original head after reversal. | Return previous, the new head. |
| Claiming three pointers imply O(n) space; a constant number of references is O(1). | Fixed reference count means O(1) auxiliary space. |
| Checking `fast.next.next != null` instead of checking that `fast` and `fast.next` are safe to dereference. | Check fast and fast.next before a two-step move. |
| Comparing node values instead of node identity for cycle detection. | Compare slow == fast after movement. |
| Creating two dummy nodes conceptually; `tail` is a reference, not a second node. | tail initially references the same sentinel as dummy. |
| Writing `tail = list1` when the goal is structural attachment via `tail.next = list1`. | Set tail.next to attach; reassign tail to traverse. |
| Returning `dummy` instead of `dummy.next`. | Return dummy.next. |
| Using a fake `dummy = head`; a sentinel must be a separate node when head deletion needs uniform handling. | Create a separate sentinel before head. |

## 8. Revision Checklist

- [ ] Explain reference movement versus structural mutation.
- [ ] State the reversal invariant without looking at code.
- [ ] Explain why saving `next` must happen before rewiring.
- [ ] Trace odd and even middle finding and explain the loop condition.
- [ ] Explain why `slow == fast` checks node identity.
- [ ] Explain why Floyd's algorithm needs no visited set.
- [ ] Explain the distinct roles of `dummy`, `tail`, `list1`, and `list2`.
- [ ] Explain why `dummy.next` is returned.
- [ ] Derive the `n + 1` gap for Remove Nth Node From End.
- [ ] Revisit Reorder List by composing middle finding, reversal, and alternating merge.

### Interview Articulation Template

> `___` points to ___. `___` points to ___. The invariant is ___. Before changing a link I preserve ___. This assignment mutates the list: ___. These assignments only move local references: ___. The algorithm visits each node ___ times, so time is ___ and auxiliary space is ___.
