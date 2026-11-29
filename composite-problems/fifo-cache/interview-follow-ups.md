# FIFO Cache — Interview Follow-ups

Representative interview questions and recommended answers.

## 1. Why HashMap + Queue instead of HashMap + doubly linked list?

FIFO never reorders an existing entry when it is read or updated. The queue only needs to append new keys and remove the oldest key. A doubly linked list is unnecessary unless the API requires arbitrary removal or reordering.

## 2. Why ArrayDeque rather than LinkedList or PriorityQueue?

ArrayDeque implements a FIFO queue with amortized O(1) endpoint operations and avoids per-entry linked-list nodes. LinkedList also works, but has more node overhead. PriorityQueue orders by priority instead of insertion order and generally takes O(log n) for insertion or polling.

## 3. Does updating an existing key change its position?

No, under this problem's contract. Update the value in the map and return without touching the queue. If a different contract treats updates as fresh insertions, arbitrary removal and reordering would require a different structure.

## 4. Can you implement FIFO using LinkedHashMap?

Yes. Set accessOrder=false (the default), and override removeEldestEntry to return size() > capacity. Reads and existing-key updates preserve insertion order. See [the implementation](FIFOCacheUsingLinkedHashMap.java). By contrast, accessOrder=true implements LRU.

## 5. How would you make it thread-safe?

The two structures must remain consistent. Synchronize the complete get and put methods using the same monitor, or use a shared read/write lock: get only reads, while put modifies the map and potentially the queue. ConcurrentHashMap and a concurrent queue alone cannot make the combined capacity check and eviction atomic. For the LinkedHashMap version, use the same synchronization discipline.

## 6. What if we add remove(key) or TTL?

Removing an arbitrary key from ArrayDeque takes O(n). Use an insertion-ordered LinkedHashMap or HashMap plus custom doubly linked list for average O(1) deletion by key. TTL also requires an expiry policy; lazy expiration on access and proactive expiry scheduling are different options. Avoid leaving stale queue keys that might later evict a reinserted entry.

## 7. When is FIFO preferable to LRU or LFU?

FIFO is simple, has low metadata overhead, and does not require recency writes on cache hits. It may evict a frequently accessed entry simply because it was inserted early. LRU prioritizes recent accesses; LFU prioritizes frequency. Choose according to workload and hit-rate requirements, not a universally superior policy.

## 8. How would you test it?

Check misses, capacity one, repeated gets, updates at full capacity, eviction, reinsertion of an evicted key, zero key/value, and invalid capacity. Specifically verify that reading or updating the oldest entry does not save it from eviction. Compare against a simple insertion-ordered reference model; see [FIFOCacheTest.java](FIFOCacheTest.java).

## 9. What complexity would you claim?

Average O(1) lookup, amortized average O(1) insertion and eviction, and O(capacity) retained storage. ArrayDeque and HashMap may resize, so the time guarantee is not worst-case O(1) for each operation.

## Suggested interview sequence

State the insertion-order contract, use a map plus queue, explain why no recency refresh is needed, and dry-run a full cache where the oldest key is read immediately before eviction. Mention the LinkedHashMap alternative.
