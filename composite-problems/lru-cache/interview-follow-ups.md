# LRU Cache — Interview Follow-ups

These are representative interview questions and recommended responses, not a claim about a particular company's interview.

## 1. Why HashMap and doubly linked list?

A HashMap provides average O(1) lookup by key. The doubly linked list maintains access order and supports O(1) removal and insertion when the node reference is known. The least recently used node is directly accessible at tail.prev. The two structures are kept consistent after every operation.

## 2. Why not use a singly linked list?

A reference to a singly linked node does not give its predecessor, so arbitrary removal generally requires a linear scan. A doubly linked list provides both neighbors directly. Alternative designs can track predecessors explicitly, but are more complex.

## 3. Why dummy nodes and why store the key?

Dummy head/tail nodes eliminate empty-list and endpoint special cases. Store the key in each real node so that eviction from the list also removes the matching map entry in average O(1).

## 4. Can you implement it using LinkedHashMap?

Yes. Set accessOrder=true and override removeEldestEntry to return size() > capacity. A successful get and an existing-key put refresh access order. Iteration order is least to most recently accessed. See [the alternative implementation](LRUCacheUsingLinkedHashMap.java). In a DSA round, demonstrate the underlying data structures unless the interviewer permits the library shortcut.

## 5. Is it thread-safe? How would you make it so?

No. A successful get changes recency, so both get and put mutate shared state. Synchronize both methods on the same monitor, or protect all map/list operations with the same ReentrantLock. The complete lookup, movement and eviction sequence must be atomic.

```java
public synchronized int get(int key) {
    Node node = cache.get(key);
    if (node == null) return -1;
    moveToFront(node);
    return node.value;
}
```

Apply the same synchronized modifier to put, keeping its entire implementation inside the critical section. ConcurrentHashMap alone does not protect the list or cross-structure invariant. A read lock for get is insufficient because hits mutate access order.

For higher throughput, discuss contention on the global recency list, segmented caches (which relax exact global LRU), or a production library such as Caffeine. Choose based on workload and correctness requirements.

## 6. How would you support TTL?

Add an expiry timestamp per entry. Define whether TTL starts at insertion/update or is refreshed on access. On get, treat an expired entry as a miss and remove it from both structures. Lazy expiration alone can leave stale entries occupying capacity; define whether put must reclaim expired entries before evicting live ones. For proactive expiration, use a min-heap (typically O(log n) scheduling/removal, with stale-event handling) or a timing wheel. Use an injectable monotonic time source for relative durations and deterministic tests. TTL and LRU are separate policies.

## 7. How would you extend it to LFU?

Track access frequency rather than just recency. A key-to-node map, frequency-to-doubly-linked-list map, and minFrequency counter can support average O(1) operations. Within a frequency bucket, evict the least recently used entry to break ties. On access, move the entry to the next frequency bucket and maintain minFrequency. This is a separate composite problem; no LFU implementation is included here.

## 8. How would you change the eviction policy to MRU?

MRU evicts the most recently used existing entry. With the same list orientation, choose head.next as the victim. For a full cache, evict before inserting the new key, otherwise the new entry itself would become the eviction target. Clarify semantics with the interviewer. No separate MRU implementation is included.

## 9. What about zero capacity or negative values?

LeetCode specifies positive capacity and nonnegative values. The reference implementations reject nonpositive capacity. In a general API, explicitly choose whether zero capacity is valid (an always-empty cache) or invalid. If negative values are legal, -1 is ambiguous; prefer OptionalInt or a separate presence indicator.

## 10. How would you test it?

Cover empty cache, hits/misses, access-order eviction, existing-key updates, repeated accesses, capacity one, and invalid capacity. Assert that size never exceeds capacity, entries are unique, and map/list remain consistent. Test both implementations against the same behavioral contract; add randomized comparison against a simple reference model and concurrent stress tests if thread safety is required.

## 11. What are the complexity and limitations?

get is average O(1), put is amortized average O(1), and retained space is O(capacity). The list operations are worst-case O(1); HashMap resizing and collisions mean overall operations are not guaranteed constant time in every case. Exact LRU can also suffer from scan pollution and global-lock contention. For production, first establish requirements for capacity (entries vs bytes), hit rate, expiration, concurrency and observability.
