# FIFO Cache

[Related LeetCode 146 — LRU Cache](https://leetcode.com/problems/lru-cache/) · Medium (related problem)

FIFO is an interview variation of a fixed-capacity cache, not presented here as a separate numbered LeetCode problem.

**Learning status:** Reference implementation and walkthrough; independent implementation pending.

## Problem statement

Build a fixed-capacity First In, First Out cache that evicts the earliest inserted existing entry when a new key is inserted into a full cache.

- `FIFOCache(int capacity)`: initialize a cache with positive capacity.
- `int get(int key)`: return the stored value or -1 if missing. Do not change insertion order.
- `void put(int key, int value)`: insert a new key or update an existing key. Updating preserves its original insertion position. Evict the oldest inserted key if necessary.

Both operations should take O(1) average time. Assume nonnegative values so that -1 represents a miss. Both implementations reject nonpositive capacity.

## Recognition clues and pattern decision

FIFO needs fast key lookup and insertion-order eviction. Unlike [LRU](../lru-cache/), [MRU](../mru-cache/) and [LFU](../lfu-cache/), access history does not matter.

| Cache | Evicts | Hit/update changes eviction order? |
| --- | --- | --- |
| LRU | Least recently accessed | Yes |
| MRU | Most recently accessed | Yes |
| LFU | Least frequently accessed, then LRU | Yes |
| FIFO | Earliest inserted | No |

Use a HashMap for lookup and a Queue backed by ArrayDeque for insertion order. No custom node, doubly linked list or recursion is necessary. A queue alone would require a scan to find an arbitrary key; a plain HashMap does not maintain insertion order.

## Core invariant

After every public operation:

- Each cached key appears exactly once in the queue.
- Every queued key has a matching map entry.
- The queue orders entries from earliest to latest insertion; its front is the eviction candidate.
- Map size equals queue size and never exceeds capacity.

```text
cache: 1 -> 100, 2 -> 200, 3 -> 300
queue: [1, 2, 3]
        oldest  newest
```

Even after repeated get(1) calls, key 1 remains the eviction candidate.

## Step-by-step implementation

The complete solution is [FIFOCache.java](FIFOCache.java).

### 1. Initialize the structures

```java
private final int capacity;
private final Map<Integer, Integer> cache = new HashMap<>();
private final Queue<Integer> queue = new ArrayDeque<>();
```

The queue stores keys only; their values are already in the map.

### 2. Implement get

```java
public int get(int key) {
    return cache.getOrDefault(key, -1);
}
```

Unlike LRU, a hit does not modify the ordering mechanism.

### 3. Update an existing key

```java
if (cache.containsKey(key)) {
    cache.put(key, value);
    return;
}
```

Do not enqueue the key again. Its original insertion position must be preserved.

### 4. Evict when full and insert the new key

```java
if (cache.size() == capacity) {
    int oldest = queue.poll();
    cache.remove(oldest);
}
cache.put(key, value);
queue.offer(key);
```

The queue is guaranteed nonempty when full because capacity is positive and the invariant holds.

## Dry run

Capacity = 2. Queue order is oldest to newest.

| Operation | Return | Queue | Result |
| --- | --- | --- | --- |
| get(1) | -1 | empty | Miss |
| put(1, 10) | — | 1 | Insert |
| put(2, 20) | — | 1, 2 | Insert |
| get(1) | 10 | 1, 2 | Order unchanged |
| put(1, 11) | — | 1, 2 | Update; order unchanged |
| put(3, 30) | — | 2, 3 | Evict 1 |
| get(1) | -1 | 2, 3 | Miss |
| put(1, 100) | — | 3, 1 | Evict 2; reinsert 1 |

## Java standard-library alternative

[FIFOCacheUsingLinkedHashMap.java](FIFOCacheUsingLinkedHashMap.java) uses insertion order instead of access order. The third constructor argument is the only change to the [LinkedHashMap-based LRU solution](../lru-cache/LRUCacheUsingLinkedHashMap.java):

```java
cache = new LinkedHashMap<Integer, Integer>(16, 0.75f, false) {
    @Override
    protected boolean removeEldestEntry(Map.Entry<Integer, Integer> eldest) {
        return size() > capacity;
    }
};
```

- false: insertion order (FIFO; also the default).
- true: access order (LRU).

Replacing an existing value does not change insertion order. Removing a key and inserting it again places it at the end. Neither reference implementation is thread-safe.

## Complexity

| Operation | HashMap + ArrayDeque | LinkedHashMap |
| --- | --- | --- |
| get | O(1) average | O(1) average |
| put | O(1) amortized average | O(1) amortized average |
| Retained space | O(capacity) | O(capacity) |

ArrayDeque and hash-table resizing can occasionally take linear time; the bounds are amortized, not worst-case guarantees.

## Common mistakes and edge cases

- Enqueuing an existing key twice.
- Refreshing order during get or update, accidentally implementing LRU.
- Removing from the queue without removing the corresponding map entry.
- Using access-order LinkedHashMap instead of insertion order.
- Empty cache, missing key, capacity one, repeated reads, updates at full capacity, evicted key reinsertion and zero key/value.

## Run the tests

From this directory with Java 8 or newer:

```bash
javac FIFOCache.java FIFOCacheUsingLinkedHashMap.java FIFOCacheTest.java
java FIFOCacheTest
```

The [test runner](FIFOCacheTest.java) checks both implementations against the same behavioral contract and a simple independent FIFO model.

## Interview revision

Explain why insertion order is sufficient, identify the map and queue invariant, and demonstrate that reads and updates never affect eviction order. Mention LinkedHashMap as the concise Java alternative.

See [Interview follow-ups](interview-follow-ups.md).
