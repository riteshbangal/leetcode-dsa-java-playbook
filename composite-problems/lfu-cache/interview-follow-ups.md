# LFU Cache — Interview Follow-ups

Representative questions, not confirmed questions for a particular employer.

## 1. Why two maps?

The first maps keys to nodes (value and frequency) for average O(1) lookup. The second maps a frequency to an ordered group of keys. It makes finding and removing the least recently used entry at the minimum frequency efficient. minFrequency avoids scanning the groups.

## 2. Why LinkedHashSet, not LinkedHashMap or HashSet?

The bucket only needs unique keys, insertion order, and average O(1) removal by key. LinkedHashSet supplies these without storing extra values. HashSet loses ordering; a LinkedHashMap could work but adds unnecessary value mappings. The first key is the oldest because every promotion appends to the destination bucket.

## 3. Why not PriorityQueue or TreeMap?

A PriorityQueue does not support efficient arbitrary deletion without extra indexing. An indexed heap or TreeMap can support logarithmic updates but does not satisfy the average O(1) target. A frequency map plus minFrequency is enough because promotions increase frequency exactly by one.

## 4. Why can minFrequency be incremented by one?

Only when promotion empties the minimum bucket: the promoted entry moves from f to f+1 and guarantees that f+1 exists. A new insertion resets the minimum to 1. Arbitrary deletions do not share this guarantee.

## 5. How would you implement it without LinkedHashSet?

Use a HashMap from key to Node and another from frequency to custom doubly linked lists. Each node stores key, value, frequency, prev and next. Each list uses sentinel nodes, inserts at the MRU end, and evicts at the LRU end. See [manual implementation](LFUCacheUsingDoublyLinkedList.java). Explain its similarity to [LRU Cache](../lru-cache/).

## 6. Why evict before inserting?

If all existing entries have frequency above 1, inserting first could make the new entry the least frequently used and incorrectly evict it. The requirement is to evict an existing entry to make room.

## 7. How would you make it thread-safe?

Neither reference implementation is thread-safe. Both get hits and put mutate the maps, buckets and minimum tracker. Synchronize the entire get and put operations using the same monitor or lock. ConcurrentHashMap alone does not make the cross-structure invariant atomic. For high throughput, discuss contention, approximate eviction and production libraries.

## 8. How would you support TTL?

Store expiration metadata and remove expired entries from the key map and their bucket. Lazy expiration can leave entries consuming capacity, so define how writes reclaim them. Arbitrary removal of the last key in the minimum bucket breaks the simple minFrequency++ rule. Consider a TreeMap (logarithmic updates) or an ordered doubly linked chain of nonempty frequency buckets for direct minimum access. A heap or timing wheel can schedule expirations, with stale-event handling and a monotonic clock.

## 9. What are LFU's disadvantages?

Lifetime frequency can retain formerly popular items indefinitely. Aging, decay or windowed frequency counts can adapt to changes. Production workloads may also favor admission policies such as TinyLFU rather than exact LFU. Long-running counters can overflow; choose a larger counter or explicitly define aging and its semantics. The bounded LeetCode operation count makes int sufficient here.

## 10. How does LFU compare with LRU and MRU?

LRU evicts the oldest access globally. MRU evicts the newest existing access. LFU evicts the smallest frequency, using oldest access only as a tie-breaker. Neither LRU nor LFU is universally better: recency adapts rapidly, frequency favors repeated access.

## 11. How would you test it?

Cover capacity zero and one, misses, updates at full capacity, multiple keys sharing frequency, promotions that empty minimum and nonminimum buckets, and new insertions resetting the minimum. Compare randomized operations against a straightforward frequency-and-timestamp reference model, as in [LFUCacheTest.java](LFUCacheTest.java).

## 12. What complexity would you claim?

Average amortized O(1) get and put; O(capacity) live entries and buckets. Hash-table resizing and collisions mean this is not a worst-case constant-time guarantee. A Java LinkedHashSet may retain backing capacity after deletions, so the manual doubly linked list approach is preferable if strict retained space is essential. Neither variant is production-ready without a clear concurrency and expiration contract.

## Suggested interview sequence

Explain the tie rule, choose the two maps, state the invariant, implement frequency promotion, then get/put and eviction. Dry-run a tied frequency before discussing concurrency and TTL.
