# Insert Delete GetRandom O(1)

[LeetCode 380 — Insert Delete GetRandom O(1)](https://leetcode.com/problems/insert-delete-getrandom-o1/) · Medium

**Learning status:** Reference implementation and walkthrough; independent implementation pending.

## Problem statement

Implement a RandomizedSet supporting three operations:

- `RandomizedSet()`: initialize an empty set.
- `boolean insert(int val)`: insert a value if absent, returning true; otherwise return false.
- `boolean remove(int val)`: remove a value if present, returning true; otherwise return false.
- `int getRandom()`: return a uniformly random current value. The problem guarantees that the set is nonempty when called.

All operations must run in O(1) average time. Each stored value must have the same probability of being returned. Duplicate values are not allowed. Insertion order does not need to be preserved.

## Recognition clues and pattern decision

A HashSet alone supports average O(1) insert and remove, but cannot retrieve an element by index. Knowing its size is insufficient for random access without traversing or copying its elements.

An ArrayList supports constant-time indexed access, but finding a value or removing an arbitrary middle element takes linear time.

Combine them:

| Structure | Responsibility |
| --- | --- |
| HashMap<Integer, Integer> | Value -> index in the ArrayList |
| ArrayList<Integer> | Index -> actual value |
| Random | Generate a uniformly distributed index |

Related pattern: [Hashing](../../patterns/01-hashing/).

### Why value -> index, not index -> value?

remove(val) receives a value, not its index. The map must find the index directly. The ArrayList already provides the reverse direction.

```text
index:       0   1   2   3
ArrayList: [10, 20, 30, 40]

HashMap: 10 -> 0
         20 -> 1
         30 -> 2
         40 -> 3
```

list.get(1) returns 20; map.get(20) returns 1.

## Core invariant

At the end of each public operation:

- Every stored value appears exactly once in the ArrayList and exactly once as a map key.
- For each value v, list.get(map.get(v)) == v (numeric equality).
- map.size() == list.size().
- All indices from 0 through list.size() - 1 are occupied, with no holes.

## Step-by-step implementation

The complete solution is [RandomizedSet.java](RandomizedSet.java).

### 1. Initialize the structures

```java
private final Map<Integer, Integer> map = new HashMap<>();
private final List<Integer> list = new ArrayList<>();
private final Random random = new Random();
```

### 2. Insert a value

```java
public boolean insert(int val) {
    if (map.containsKey(val)) {
        return false;
    }

    map.put(val, list.size());
    list.add(val);
    return true;
}
```

The new element's index is list.size() **before** appending.

For example, if the list contains [10, 20, 30], its size is 3. The next value is inserted at index 3. The current last index is size - 1, which is 2.

### 3. Return a random value

```java
public int getRandom() {
    return list.get(random.nextInt(list.size()));
}
```

nextInt(size) selects an index between 0 and size - 1, inclusive. Since all values appear exactly once, selecting a uniform index selects a uniform value. No lookup in the map is needed.

The complete implementation also explicitly rejects an empty set, although LeetCode guarantees nonempty calls.

### 4. Remove a value using Swap and Remove

Suppose we want to remove 20 from [10, 20, 30, 40].

Ordinary list.remove(1) shifts 30 and 40 to the left and requires updating both map indices. In general, this takes O(n).

Order is irrelevant, so overwrite the removed position with the last value instead:

```text
Before:      [10, 20, 30, 40]
                   ^
                 index 1

Overwrite:   [10, 40, 30, 40]
Update map:  40 -> 1

Remove last: [10, 40, 30]
Remove map entry: 20

Final map: 10 -> 0, 40 -> 1, 30 -> 2
```

Only one surviving element's index changes.

```java
public boolean remove(int val) {
    if (!map.containsKey(val)) {
        return false;
    }

    int index = map.get(val);
    int lastIndex = list.size() - 1;
    int lastValue = list.get(lastIndex);

    list.set(index, lastValue);
    map.put(lastValue, index);

    list.remove(lastIndex);
    map.remove(val);

    return true;
}
```

The temporary duplicate exists only inside remove. When removing the last element itself, lastValue equals val, and the final map.remove(val) still removes the correct entry. No special branch is required.

Java overload warning: List<Integer>.remove(int index) removes by index; remove(Integer.valueOf(val)) removes by value and requires a search. Use the primitive lastIndex variable to remove the last position.

## Dry run

| Operation | Return | ArrayList | HashMap (value -> index) |
| --- | --- | --- | --- |
| insert(10) | true | [10] | 10:0 |
| insert(20) | true | [10,20] | 10:0, 20:1 |
| insert(30) | true | [10,20,30] | 10:0, 20:1, 30:2 |
| insert(40) | true | [10,20,30,40] | 10:0, 20:1, 30:2, 40:3 |
| insert(20) | false | [10,20,30,40] | unchanged |
| remove(20) | true | [10,40,30] | 10:0, 40:1, 30:2 |
| getRandom() | 10, 40 or 30 | unchanged | unchanged |
| remove(30) | true | [10,40] | 10:0, 40:1 |
| remove(99) | false | [10,40] | unchanged |
| insert(50) | true | [10,40,50] | 10:0, 40:1, 50:2 |

## Complexity

| Operation | Time |
| --- | --- |
| insert | O(1) amortized average |
| remove | O(1) average |
| getRandom | O(1) expected |
| Live entries | O(n) space |

HashMap and ArrayList may retain their backing capacity after removals, so Java retained storage can reflect the historical maximum set size. Resizing and hash collisions prevent a worst-case constant-time guarantee for all operations. Random.nextInt uses rejection sampling for some bounds, so its cost is expected constant time.

## Common mistakes and edge cases

- Storing index -> value in the map, duplicating the list's responsibility.
- Using size - 1 instead of size for a new element's index.
- Removing from the middle of the ArrayList and shifting subsequent values.
- Forgetting to update the moved last value's index.
- Removing the map entry too early and accidentally reintroducing it when deleting the last element.
- Duplicate insert, missing removal, last-element removal, singleton removal, empty-set behavior, zero and negative values.

## Run the tests

Java 8 or newer; no external dependencies:

```bash
javac RandomizedSet.java RandomizedSetTest.java
java RandomizedSetTest
```

The [test runner](RandomizedSetTest.java) includes deterministic edge cases and randomized comparison against a HashSet reference.

## Interview revision

Explain why a HashSet is insufficient, the value-to-index invariant, why new indices equal size before append, and why order-independent removal permits moving the last element. See [Interview follow-ups](interview-follow-ups.md).
