# LFU Cache

[LeetCode 460 — LFU Cache](https://leetcode.com/problems/lfu-cache/) · Hard

**Learning status:** Reference implementation and walkthrough; independent implementation pending.

## Problem statement

Implement a fixed-capacity Least Frequently Used cache with average O(1) get and put.

- LFUCache(int capacity): initialize the cache.
- get(int key): return the stored value, or -1 on a miss. A successful get increases the frequency by one.
- put(int key, int value): insert a new key at frequency 1 or update an existing key and increase its frequency by one.
- If full, evict the least frequently used existing key before insertion. If several keys have the same minimum frequency, evict the least recently used among them.

The reference implementations support capacity zero as an always-empty cache and reject negative capacity. Values are nonnegative in the LeetCode contract.

## Recognition clues and pattern decision

Related: [LRU Cache](../lru-cache/), [Hashing](../../patterns/01-hashing/), [Linked List Pointers](../../patterns/08-linked-list-pointers/).

| Approach | Access/update | Eviction |
| --- | --- | --- |
| HashMap with frequency and recency | O(1) average | O(n) scan |
| Indexed min-heap with frequency/recency priority | O(log n) | O(log n) |
| HashMaps + ordered frequency buckets | O(1) amortized average | O(1) average |

A plain PriorityQueue does not offer efficient arbitrary removal by key; an indexed heap would be needed for the stated heap complexity.

## Step 1 — First map: locate an entry

```java
private static class Node {
    int value;
    int frequency = 1;

    Node(int value) {
        this.value = value;
    }
}

private final Map<Integer, Node> cache = new HashMap<>();
```

Example:

| Key | Node.value | Node.frequency |
| --- | --- | --- |
| 1 | 100 | 3 |
| 2 | 200 | 1 |
| 3 | 300 | 2 |
| 4 | 400 | 1 |

This gives direct access to any entry, but finding the minimum frequency still requires scanning the map.

## Step 2 — Second map: group keys by frequency

```java
private final Map<Integer, LinkedHashSet<Integer>> frequencyMap =
        new HashMap<>();
private int minFrequency = 0;
```

The second map does not map each node to its frequency. It maps a frequency to all keys currently having that frequency.

```text
cache: key -> Node(value, frequency)

frequencyMap:
  1 -> [2, 4]   oldest -> newest
  2 -> [3]
  3 -> [1]

minFrequency = 1
eviction candidate = key 2
```

Why LinkedHashSet rather than LinkedHashMap? Values already live in the first map. The buckets need only unique keys with insertion order, fast arbitrary removal and fast access to the oldest key.

| Collection | Preserves insertion order | Remove by key |
| --- | --- | --- |
| HashSet | No | O(1) average |
| ArrayList | Yes | O(n) |
| LinkedList | Yes | O(n) without a node reference |
| LinkedHashSet | Yes | O(1) average |

A LinkedHashMap can also be used for buckets, but storing redundant values is unnecessary. Unlike LRU's single access-ordered LinkedHashMap, LFU needs ordering within separate frequency groups.

## Core invariant

After each public operation:

- Every cached key belongs to exactly one nonempty bucket matching its node's frequency.
- Each bucket orders keys from least recently used to most recently used.
- When the cache is nonempty, minFrequency identifies the smallest nonempty bucket.
- The number of cached entries does not exceed capacity.

## Step 3 — Move a key to the next frequency

Suppose get(2) is called on the example above:

```text
Before: 1 -> [2, 4], 2 -> [3],    3 -> [1]
After:  1 -> [4],    2 -> [3, 2], 3 -> [1]
```

Remove key 2 from its old bucket, increment its node's frequency, and append it to the new bucket. Key 4 now becomes the eviction candidate.

```java
private void increaseFrequency(int key, Node node) {
    int oldFrequency = node.frequency;
    LinkedHashSet<Integer> keys = frequencyMap.get(oldFrequency);
    keys.remove(key);

    if (keys.isEmpty()) {
        frequencyMap.remove(oldFrequency);
        if (minFrequency == oldFrequency) {
            minFrequency++;
        }
    }

    node.frequency++;
    frequencyMap.computeIfAbsent(node.frequency,
            f -> new LinkedHashSet<>()).add(key);
}
```

Why can minFrequency increase by exactly one? If the old minimum bucket becomes empty during promotion, the promoted key immediately enters frequency oldFrequency + 1. No lower bucket remains, and that next frequency is now guaranteed to exist. This reasoning does not apply to arbitrary deletion or expiration.

## Step 4 — get

```java
public int get(int key) {
    Node node = cache.get(key);
    if (node == null) return -1;
    increaseFrequency(key, node);
    return node.value;
}
```

A miss changes nothing. A hit moves the entry into its next bucket.

## Step 5 — Evict the LFU key

```java
private void evictLFU() {
    LinkedHashSet<Integer> keys = frequencyMap.get(minFrequency);
    int victim = keys.iterator().next();
    keys.remove(victim);
    if (keys.isEmpty()) {
        frequencyMap.remove(minFrequency);
    }
    cache.remove(victim);
}
```

The iterator's first key is the oldest in the minimum-frequency bucket. This helper is used only on the full-cache insertion path, which immediately resets minFrequency to 1.

## Step 6 — put

```java
public void put(int key, int value) {
    if (capacity == 0) return;
    Node node = cache.get(key);
    if (node != null) {
        node.value = value;
        increaseFrequency(key, node);
        return;
    }
    if (cache.size() == capacity) {
        evictLFU();
    }
    cache.put(key, new Node(value));
    frequencyMap.computeIfAbsent(1,
            f -> new LinkedHashSet<>()).add(key);
    minFrequency = 1;
}
```

Evict before inserting: otherwise a new frequency-1 key could incorrectly evict itself.

## Dry run

Capacity = 2. Keys are ordered oldest to newest inside each bucket.

| Operation | Frequency 1 | Frequency 2 | minFrequency | Result |
| --- | --- | --- | --- | --- |
| put(1,10) | 1 | — | 1 | Insert |
| put(2,20) | 1,2 | — | 1 | Insert |
| get(1) | 2 | 1 | 1 | 10 |
| put(3,30) | 3 | 1 | 1 | Evict 2 |
| get(3) | — | 1,3 | 2 | 30 |
| put(4,40) | 4 | 3 | 1 | Evict 1 (LRU tie) |
| get(1) | 4 | 3 | 1 | -1 |

## Implementations

- [LFUCache.java](LFUCache.java): recommended Java solution using LinkedHashSet buckets.
- [LFUCacheUsingDoublyLinkedList.java](LFUCacheUsingDoublyLinkedList.java): manual alternative, reusing the LRU pointer operations. Each frequency has dummy head/tail nodes, with MRU at the front and LRU at the back. Nodes carry their keys and pointers so promotion and eviction need no traversal.

Both variants use two maps and a minimum-frequency tracker. No recursion is required.

## Complexity

get and put are amortized average O(1), including hash-table operations. Manual list insertion/removal is worst-case O(1). Live entries and nonempty frequency buckets number at most capacity. The abstract algorithm uses O(capacity) live space; the manual list version guarantees O(capacity) retained bucket/node storage apart from the two maps' O(capacity) backing storage. Java LinkedHashSet buckets may retain previously grown backing arrays as their membership shrinks; if a strict retained-memory bound matters, prefer the manual list version. Hash-table resizing is amortized, not worst-case constant time.

## Common mistakes

- Using HashSet and losing recency tie-breaking.
- Updating frequency without moving the key between buckets.
- Leaving empty buckets behind.
- Incrementing minFrequency when the emptied bucket was not the minimum.
- Forgetting to reset minFrequency to 1 after inserting a new key.
- Evicting on an existing-key update or after adding the new entry.
- Treating a cache hit as a read-only operation.

## Run the tests

Java 8 or newer, no dependencies:

```bash
javac LFUCache.java LFUCacheUsingDoublyLinkedList.java LFUCacheTest.java
java LFUCacheTest
```

The test runner checks both implementations, including frequency promotion, recency ties, updates, capacity zero/one, and randomized comparison to a simple scan-based reference model.

See [Interview follow-ups](interview-follow-ups.md) for recommended answers. Before claiming mastery, reimplement promotion and eviction independently and explain the minimum-frequency invariant.
