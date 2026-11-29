# Time-Based Key-Value Store — Interview Follow-ups

Representative interview questions and recommended answers.

## 1. Why HashMap + ArrayList?

The HashMap provides average O(1) access to each key's history. The ArrayList stores multiple timestamp/value entries, supports indexed access and allows iterative binary search. Strictly increasing set timestamps guarantee sorted order by appending.

## 2. Why a custom Entry rather than an inner HashMap?

Each entry has exactly two fields, timestamp and value. An immutable typed object is explicit, readable and avoids redundant hash-table overhead. An unordered inner HashMap cannot efficiently find the greatest timestamp below a target without additional ordering information.

## 3. Does ArrayList automatically sort timestamps?

No. It preserves insertion order. The input constraint makes each per-key list sorted. If that constraint is removed, choose a different data structure or explicitly maintain sorting.

## 4. Do we need binary search during set?

No. Append directly, since incoming timestamps are strictly increasing. The operation is amortized average O(1). Only get needs binary search.

## 5. How does floor search differ from standard binary search?

Standard exact-match search returns only a matching target. Floor search finds the greatest timestamp <= target. When the midpoint is feasible, record it and search farther right for a better candidate. Otherwise search left. Return empty string if none is feasible.

## 6. Why not use LinkedList for each history?

Binary search relies on efficient indexed access. ArrayList provides O(1) get(index); LinkedList traversal by index is linear. A linked list therefore does not support the same O(log m) binary-search implementation.

## 7. What if timestamps arrive out of order?

Use HashMap<String, NavigableMap<Integer, String>> with a TreeMap per key. TreeMap.put maintains order and floorEntry finds the latest valid timestamp. Both take logarithmic time. See [TimeMapUsingTreeMap.java](TimeMapUsingTreeMap.java). Binary search for an ArrayList insertion position is logarithmic, but shifting elements is linear.

## 8. What if timestamps can repeat?

The original problem excludes duplicates. Define whether duplicate timestamps overwrite the value, retain all versions, or use a tie-breaker. The TreeMap alternative overwrites. For an append-only history with nondecreasing timestamps and last-write-wins semantics, rightmost floor search also works.

## 9. How would you make it thread-safe?

Protect reads and writes with the same synchronization mechanism. A simple solution synchronizes set and get; a shared read/write lock permits concurrent reads. ConcurrentHashMap alone is insufficient because each mutable ArrayList or TreeMap also requires protection during concurrent updates and searches. Per-key locking is a possible refinement, with careful safe publication and lifecycle management.

## 10. What if the history grows indefinitely?

Define a retention policy based on age or number of versions. Removing old versions may change answers to historical queries. For a time-window policy, retain the last entry before the cutoff if queries within the window must still resolve that value. Avoid repeatedly removing the first element of ArrayList because it shifts later entries; consider batched compaction or a suitable ordered structure.

## 11. What complexity and tests would you explain?

Let m be the history length for one key, N the total number of stored entries. Under the original contract, set is amortized average O(1), get is O(log(m + 1)), storage is O(N), and iterative search uses O(1) auxiliary space. Test missing keys, boundaries, gaps, exact matches, interleaved keys and backward-in-time queries. Compare randomized operations to a linear-scan reference. Test out-of-order timestamps separately for TreeMap.

## Suggested interview sequence

Identify the sorted timestamp constraint, explain the per-key list of immutable entries, implement append-only set, then implement iterative floor search and dry-run a query between two timestamps. Discuss the TreeMap alternative only after the core solution.
