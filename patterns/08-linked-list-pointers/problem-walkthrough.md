# Linked List Pointers — Problem Walkthrough

Use this file for revision after attempting each problem independently. Examples and corrected misunderstandings are preserved from the original session. Pseudocode follows the repository Java implementations, using [ListNode.java](ListNode.java).

## 1. Reverse Linked List

**Problem:** Given the head of a singly linked list, reverse its links in place and return the new head.

Example input:

```text
1 -> 2 -> 3 -> null
```

Output:

```text
3 -> 2 -> 1 -> null
```

**Key realization**

Moving `current` does not reverse anything. Reversal requires changing `current.next`.

Before a rewire:

```text
previous       current       next
    |             |            |
    v             v            v
   null           1 ----------> 2 -> 3 -> null
```

Save first, then rewire:

```java
ListNode next = current.next;
current.next = previous;
previous = current;
current = next;
```

**Corrected misunderstanding**

Initially, moving `previous = current` and `current = current.next` first left the current node structurally unchanged and risked losing the suffix. The corrected order is:

> save future path -> reverse current link -> advance references.

| Iteration | Reversed prefix (previous) | Unprocessed suffix (current) |
| --- | --- | --- |
| Start | null | 1 → 2 → 3 |
| 1 | 1 | 2 → 3 |
| 2 | 2 → 1 | 3 |
| 3 | 3 → 2 → 1 | null |

**Invariant:** previous heads the reversed prefix; current heads the unprocessed suffix.

**Pseudocode:**

```text
function reverseList(head):
    previous = null
    current = head

    while current != null:
        next = current.next
        current.next = previous
        previous = current
        current = next

    return previous
```

**Java implementation:** [ReverseLinkedList.java](ReverseLinkedList.java).

**Complexity:** `O(n)` time and `O(1)` auxiliary space.

**Strong articulation:** “Save the original successor before changing current.next, so I never lose the unprocessed suffix. Each step extends the reversed prefix.”

---

## 2. Middle of the Linked List

**Problem:** Return the middle node of a singly linked list. For an even-length list, return the second middle.

Odd:

```text
1 -> 2 -> 3 -> 4 -> 5
          ^
        middle
```

Even:

```text
1 -> 2 -> 3 -> 4 -> 5 -> 6
               ^
          second middle
```

**Straightforward approach**

Count length, then traverse to position `(n / 2) + 1` using one-based positions. This is still O(n), but uses two passes.

**One-pass reasoning**

`slow` moves one link for every two links moved by `fast`. Therefore slow covers half the distance.

```java
while (fast != null && fast.next != null) {
    slow = slow.next;
    fast = fast.next.next;
}
```

**Corrected misunderstanding**

The condition is not `fast.next.next != null`. `fast.next.next` is allowed to become null. We only require `fast` and `fast.next` to exist before evaluating the two-step move.

**Invariant:** After t iterations, slow moved t links and fast moved 2t links from head.

**Pseudocode:**

```text
function middleNode(head):
    slow = head
    fast = head

    while fast != null and fast.next != null:
        slow = slow.next
        fast = fast.next.next

    return slow
```

**Java implementation:** [MiddleOfLinkedList.java](MiddleOfLinkedList.java).

**Complexity:** `O(n)` time and `O(1)` auxiliary space.

**Strong articulation:** “Fast advances twice as quickly as slow, so when fast cannot advance two links, slow identifies the middle (the second middle for even length).”

---

## 3. Linked List Cycle

**Problem:** Return whether following next references from head eventually revisits the same node.

Example (cycle):

```text
1 -> 2 -> 3 -> 4 -> 5
          ^         |
          |_________|
```

**Straightforward approach**

Store visited node references in a `HashSet`. Re-seeing the same node reference means a cycle.

**Floyd's cycle detection**

Use slow/fast pointers without a set. In a finite acyclic list, fast reaches null. In a cycle, both pointers eventually enter the cycle and the faster pointer catches the slower one.

```java
if (slow == fast) {
    return true;
}
```

Compare references, not values. The example above returns `true`; a list ending at null returns `false`.

**Infinite-list clarification**

The standard DSA model assumes finitely many allocated nodes. A finite reachable structure that never reaches null must repeat a node and therefore contain a cycle. A truly infinite acyclic generated stream is outside this problem model.

**Invariant:** After both pointers enter a cycle, fast gains one position per iteration modulo cycle length; in an acyclic list fast reaches null or the last node.

**Pseudocode:**

```text
function hasCycle(head):
    slow = head
    fast = head

    while fast != null and fast.next != null:
        slow = slow.next
        fast = fast.next.next

        if slow == fast:
            return true

    return false
```

**Java implementation:** [LinkedListCycle.java](LinkedListCycle.java).

**Complexity:** `O(n)` time for n distinct reachable nodes and `O(1)` auxiliary space.

**Strong articulation:** “In a cycle the faster pointer eventually catches the slower one. I compare references after movement, not node values.”

---

## 4. Merge Two Sorted Lists

**Problem:** Merge two nondecreasing singly linked lists by reusing their nodes. Return the merged head.

Input:

```text
list1: 1 -> 3 -> 5
list2: 2 -> 4 -> 6
```

Output:

```text
1 -> 2 -> 3 -> 4 -> 5 -> 6
```

**Dummy and tail**

Only one new sentinel node is created:

```java
ListNode dummy = new ListNode(-1);
ListNode tail = dummy;
```

`tail` is another reference to the same sentinel initially, not a second node.

**Important distinction**

```java
tail.next = list1;   // changes structure
tail = tail.next;    // moves tail reference
list1 = list1.next;  // moves traversal reference
```

**Corrected misunderstandings**

- Compare current values, not `next` values.
- Attach nodes, not copied values.
- `tail = list1` does not connect the remainder; `tail.next = list1` does.
- Return `dummy.next`, because `dummy` is not part of the result.

**Invariant:** tail is the last selected node; list1 and list2 point to the first unmerged nodes.

**Pseudocode:**

```text
function mergeTwoLists(list1, list2):
    dummy = new ListNode(-1)
    tail = dummy

    while list1 != null and list2 != null:
        if list1.val <= list2.val:
            tail.next = list1
            list1 = list1.next
        else:
            tail.next = list2
            list2 = list2.next
        tail = tail.next

    if list1 == null and list2 != null:
        tail.next = list2
    if list2 == null and list1 != null:
        tail.next = list1

    return dummy.next
```

**Java implementation:** [MergeTwoSortedLists.java](MergeTwoSortedLists.java).

**Complexity:** `O(n + m)` time and `O(1)` auxiliary space; nodes are reused.

**Strong articulation:** “Choose the smaller current node, attach it after tail, move the corresponding input reference, and advance tail. Attach the remaining sorted suffix when one input is exhausted.”

---

## 5. Remove Nth Node From End

**Problem:** Given a singly linked list and valid n (1 through list length), remove the nth node from the end and return the possibly changed head.

Example:

```text
1 -> 2 -> 3 -> 4 -> 5
n = 2
```

Remove node 4:

```text
1 -> 2 -> 3 -> 5
```

**Why a dummy helps**

A sentinel before head makes head deletion identical to deleting an internal node.

```text
dummy -> 1 -> 2 -> ...
```

**Fixed-gap strategy**

Both pointers start at dummy. Move fast `n + 1` steps ahead, then move both one step at a time until fast reaches null.

At termination, slow is immediately before the target:

```java
slow.next = slow.next.next;
```

**Corrected misunderstanding**

A counter plus one moving pointer did not maintain a structural gap. The one-pass solution needs two references whose distance stays fixed.

For the example with n = 2, the gap is 3 links:

| Stage | slow | fast |
| --- | --- | --- |
| After setup | dummy | 3 |
| Move 1 | 1 | 4 |
| Move 2 | 2 | 5 |
| Move 3 | 3 | null |

Now slow is node 3, immediately before node 4. Bypass node 4.

**Invariant:** After setup, fast stays n + 1 links ahead of slow; when fast is null, slow is the predecessor of the target.

**Pseudocode:**

```text
function removeNthFromEnd(head, n):
    dummy = new ListNode(0)
    dummy.next = head

    slow = dummy
    fast = dummy

    // Step 1: Establish the fixed gap
    repeat n + 1 times:
        fast = fast.next

    // Step 2: Move together until fast reaches null
    while fast != null:
        slow = slow.next
        fast = fast.next

    // Step 3: Bypass the target
    slow.next = slow.next.next
    return dummy.next
```

**Java implementation:** [RemoveNthNodeFromEnd.java](RemoveNthNodeFromEnd.java).

**Complexity:** `O(L)` time for list length L and `O(1)` auxiliary space.

**Strong articulation:** “A sentinel handles head deletion uniformly. Maintaining a gap of n + 1 puts slow exactly one node before the removal target.”

## Deferred revision — Reorder List

Reorder List was intentionally not completed in this session. It should be used during revision to compose:

1. middle finding,
2. splitting,
3. reversing the second half,
4. alternating merge,
5. cycle-safe termination.

The repository should not mark this problem as completed until it is independently worked through.

## Cross-Problem Comparison

| Problem | Main pointer pattern | Return |
| --- | --- | --- |
| Reverse | Preserve next and rewire | previous (new head) |
| Middle | Slow/fast relative speed | slow |
| Cycle | Slow/fast identity | Boolean |
| Merge | Dummy + tail + input heads | dummy.next |
| Remove Nth | Dummy + fixed gap | dummy.next |

## Final Revision Drill

- Define what each pointer represents.
- Distinguish reference movement from structural mutation.
- Explain which links must be preserved and why.
- State the invariant and loop termination condition.
- Derive time and auxiliary space.
