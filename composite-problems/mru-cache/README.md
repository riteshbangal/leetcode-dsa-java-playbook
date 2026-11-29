# MRU Cache

**Learning status:** Reference variation of [LRU Cache](../lru-cache/).

Most Recently Used (MRU) evicts the most recently accessed existing entry when a new key is inserted into a full cache.

## What stays the same?

Reuse the [LRU implementation](../lru-cache/LRUCache.java): HashMap<Integer, Node>, doubly linked list with dummy head/tail, positive capacity, get, removeNode, addToFront and moveToFront. A hit or existing-key update moves its node to the front. A miss returns -1 and leaves recency unchanged.

## The only method that changes: put

| | LRU | MRU |
| --- | --- | --- |
| Eviction candidate | tail.prev | head.next |
| Eviction timing in the reference implementation | After inserting | Before inserting |

Replace the existing put method with:

```java
public void put(int key, int value) {
    Node node = cache.get(key);

    if (node != null) {
        node.value = value;
        moveToFront(node);
        return;
    }

    if (cache.size() == capacity) {
        Node mru = head.next;
        removeNode(mru);
        cache.remove(mru.key);
    }

    Node newNode = new Node(key, value);
    cache.put(key, newNode);
    addToFront(newNode);
}
```

**Important:** The removeNode helper itself is unchanged. Evict before inserting, otherwise the newly inserted node would be the MRU victim. This assumes the eviction policy chooses among existing entries to make room for a new one.

## Dry run

Capacity = 2; order shown from MRU to LRU.

| Operation | Order | Result |
| --- | --- | --- |
| put(1, 10) | 1 | Insert |
| put(2, 20) | 2, 1 | Insert |
| get(1) | 1, 2 | Return 10 |
| put(3, 30) | 3, 2 | Evict 1 |
| get(1) | 3, 2 | Return -1 |

## Complexity

get and put: O(1) amortized average time. Retained space: O(capacity). No recursion or new data structure is required.

This is a policy variation, not a separate algorithmic pattern. No duplicate Java implementation is needed.
