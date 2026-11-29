# RandomizedSet — Interview Follow-ups

Representative interview questions and recommended answers.

## 1. Why not use HashSet alone?

A HashSet supports average O(1) insert and remove, but it has no index-based access. Selecting a random index and walking its iterator takes O(n); copying to an array also takes O(n). An ArrayList gives direct indexed access.

## 2. Why does the HashMap store value -> index?

The remove method receives the value. The map finds its index in average O(1), while the ArrayList already provides index -> value. The structures complement each other.

## 3. How do you know the insertion index?

Append to the end of the list. Before insertion, list.size() is the next available index. The current last index is list.size() - 1.

## 4. Why Swap and Remove?

ArrayList removal from the middle shifts later elements and invalidates their recorded indices. Since order is irrelevant, overwrite the removed position with the last value, update its map index, remove the last list position, and delete the requested key from the map. Only a constant number of operations is required.

## 5. What if the requested value is already last?

The same implementation works. It overwrites the last value with itself, then removes the last list position and its map entry. Ensure map.remove(val) happens after map.put(lastValue, index).

## 6. Why is getRandom uniform?

For n stored distinct values there are n occupied indices, and each value occurs exactly once. Random.nextInt(n) chooses each index with equal probability under the usual pseudorandom-generator model, so every stored value has probability 1/n. The map is not needed for this operation.

## 7. What if duplicates are allowed?

[LeetCode 381 — Insert Delete GetRandom O(1) — Duplicates allowed](https://leetcode.com/problems/insert-delete-getrandom-o1-duplicates-allowed/) is a separate variation. Map each value to a set of its occupied indices and maintain a list of occurrences. Remove one occurrence, move the last occurrence into its position, and update the affected index sets. Random selection from the list gives probability proportional to multiplicity. Handle the case where the moved and removed values are equal carefully.

## 8. Can you preserve insertion order?

Not with the same swap-and-remove approach. Arbitrary deletion from a dense, ordered ArrayList requires shifting subsequent entries. A linked structure preserves relative order but lacks constant-time random indexing. Clarify which guarantees may be relaxed before choosing an alternative.

## 9. How would you make it thread-safe?

Protect the map and list with the same lock. insert and remove must execute atomically across both structures; getRandom must not race with a removal between reading size and accessing the selected index. A ConcurrentHashMap alone is insufficient. A read/write lock can allow simultaneous read-only random selections, provided the random-number generator is also safe to share.

## 10. What edge cases and complexity would you explain?

Duplicate insertion, absent removal, deleting the first/middle/last value, deleting the last remaining element, reinsertion, and negative/zero values. Test random results for membership; a statistical test can detect gross distribution bias but cannot prove uniformity. The uniform-index argument establishes the intended distribution.

Claim O(1) amortized average insert, O(1) average remove and O(1) expected random access; O(n) live storage. Java collections may retain backing capacity after shrinking, so retained space can reflect the maximum historical size.

## Suggested interview sequence

Explain why a HashSet alone fails, choose the map/list directions, implement insert and getRandom, demonstrate the middle-removal problem, then implement Swap and Remove. State the invariant and dry-run removing the last element.
