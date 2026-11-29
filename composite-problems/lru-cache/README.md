# LRU Cache

[LeetCode 146 — LRU Cache](https://leetcode.com/problems/lru-cache/) · Medium

**Learning status:** Reference implementation and walkthrough; independent implementation pending.

## Problem statement

Build a fixed-capacity cache that evicts the least recently used entry when inserting a new key would exceed capacity.

- `LRUCache(int capacity)`: initialize a cache with positive capacity.
- `int get(int key)`: return the value, or -1 if missing. A hit refreshes recency.
- `void put(int key, int value)`: insert or update a key, making it most recently used. Evict the least recently used entry if necessary.

Both operations must take O(1) average time. LeetCode uses nonnegative values, so -1 unambiguously represents a miss.

## Recognition clues and pattern decision

| Approach | Lookup | Refresh recency | Evict oldest |
| --- | --- | --- | --- |
| List of entries | O(n) | O(n) | O(1) with a suitable list endpoint |
| HashMap with timestamps | O(1) average | O(1) average | O(n) scan |
| Doubly linked list alone | O(n) | O(1) given node | O(1) |
| HashMap + doubly linked list | O(1) average | O(1) | O(1) |

Use a HashMap from key to node, plus a doubly linked list ordered from most recently used (MRU) to least recently used (LRU). No recursion is required.

The map locates a node directly; the list moves or removes a known node without searching for its predecessor. Each node stores its key so eviction can remove the corresponding map entry.

Related patterns: [Hashing](../../patterns/01-hashing/) and [Linked List Pointers](../../patterns/08-linked-list-pointers/).

## Core invariant

At the end of every public operation:

- Each cached key maps to exactly one real node, and every real node has exactly one matching map entry.
- The list is ordered from MRU to LRU; head.next is MRU and tail.prev is LRU when nonempty.
- Adjacent nodes have consistent next and prev links.
- The number of real nodes equals the map size and does not exceed capacity.

The dummy head and tail are never cached or evicted.

```text
HashMap: 1 -> node A, 2 -> node B
HEAD <-> A(1,10) <-> B(2,20) <-> TAIL
          MRU         LRU
```

## Step-by-step implementation

The complete manual solution is [LRUCache.java](LRUCache.java).

### 1. Define the node and initialize the list

A node contains an immutable key, mutable value and previous/next pointers. Create two dummy nodes and connect head.next to tail and tail.prev to head. Maintain a capacity and an initially empty map.

### 2. Remove a known node

```java
private void removeNode(Node node) {
    node.prev.next = node.next;
    node.next.prev = node.prev;
}
```

Before: A <-> B <-> C. After removing B: A <-> C. Both neighbors must be reconnected. Only call this for a real linked node.

### 3. Add a node immediately after head

```java
private void addToFront(Node node) {
    node.prev = head;
    node.next = head.next;
    head.next.prev = node;
    head.next = node;
}
```

The old first node may be tail when the cache is empty. The same four assignments work in both cases. Only insert a new or detached node.

### 4. Move a node to the MRU position

```java
private void moveToFront(Node node) {
    removeNode(node);
    addToFront(node);
}
```

The map still points to the same node object; it does not need updating.

### 5. Implement get

```java
public int get(int key) {
    Node node = cache.get(key);
    if (node == null) return -1;
    moveToFront(node);
    return node.value;
}
```

A miss leaves the cache unchanged. A hit is a structural write because it changes access order.

### 6. Implement put

```java
public void put(int key, int value) {
    Node node = cache.get(key);
    if (node != null) {
        node.value = value;
        moveToFront(node);
        return;
    }
    Node newNode = new Node(key, value);
    cache.put(key, newNode);
    addToFront(newNode);
    if (cache.size() > capacity) {
        Node lru = tail.prev;
        removeNode(lru);
        cache.remove(lru.key);
    }
}
```

Updating an existing key does not increase the size. A new entry is added at the front; if capacity is exceeded, remove the last real node from both structures.

## Dry run

Capacity = 2. Order is MRU to LRU.

| Operation | Return | List order |
| --- | --- | --- |
| get(1) | -1 | empty |
| put(1, 10) | — | 1 |
| put(2, 20) | — | 2, 1 |
| get(1) | 10 | 1, 2 |
| put(3, 30) | — | 3, 1 (evicted 2) |
| get(2) | -1 | 3, 1 |
| put(1, 11) | — | 1, 3 |
| put(4, 40) | — | 4, 1 (evicted 3) |

## Complexity

| Operation | Time | Auxiliary space per operation |
| --- | --- | --- |
| get | O(1) average | O(1) |
| put | O(1) amortized average | O(1), excluding retained entry and occasional map resize |
| removeNode / addToFront / moveToFront | O(1) | O(1) |

Total retained space is O(capacity). HashMap operations are not guaranteed constant time in every worst case; resizing is amortized.

## Java standard-library alternative

[LRUCacheUsingLinkedHashMap.java](LRUCacheUsingLinkedHashMap.java) enables access order with the third LinkedHashMap constructor argument set to true, and overrides removeEldestEntry to enforce capacity. In this variant iteration order is LRU to MRU.

For a DSA interview, explain the manual approach first and ask whether using LinkedHashMap is acceptable. Neither implementation is thread-safe.

## Common mistakes and edge cases

- Forgetting to refresh recency on get or update.
- Creating duplicate list nodes when updating a key.
- Removing a node from the list but not the map.
- Inserting an already linked node without detaching it first.
- Updating only one direction of a doubly linked list.
- Using insertion order instead of access order in LinkedHashMap.
- Using a singly linked list with no predecessor lookup and claiming O(1) arbitrary removal.
- Empty cache, missing or evicted key, capacity one, repeated access, existing-key update and zero key/value.
- These implementations reject nonpositive capacity explicitly.

## Run the tests

From this directory, using Java 8 or later:

```bash
javac LRUCache.java LRUCacheUsingLinkedHashMap.java LRUCacheTest.java
java LRUCacheTest
```

The [test runner](LRUCacheTest.java) checks both implementations without external dependencies.

## Interview revision

Explain the O(1) requirements, choose structures, state the invariant, implement helpers, then get/put and dry-run an eviction. For additional discussion, see [Interview follow-ups](interview-follow-ups.md).
