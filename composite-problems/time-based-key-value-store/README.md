# Time-Based Key-Value Store

[LeetCode 981 — Time Based Key-Value Store](https://leetcode.com/problems/time-based-key-value-store/) · Medium

**Learning status:** Reference implementation and walkthrough; independent implementation pending.

## Problem statement

Implement a TimeMap that stores multiple historical values for each key and retrieves the value valid at a requested timestamp.

- `TimeMap()`: initialize an empty store.
- `void set(String key, String value, int timestamp)`: store a value for the key at that timestamp.
- `String get(String key, int timestamp)`: return the value associated with the largest stored timestamp less than or equal to the requested timestamp. Return an empty string if no such entry exists.

**Important constraint:** All timestamps supplied to set are strictly increasing. Calls to get can request timestamps in any order. This guarantees that each key's history is sorted by timestamp simply by appending entries.

## Recognition clues and pattern decision

| Requirement | Data structure or algorithm |
| --- | --- |
| Fast lookup by key | HashMap |
| Multiple historical values for a key | ArrayList |
| Store timestamp and value together | Immutable Entry object |
| Find largest timestamp <= requested timestamp | Iterative binary search (floor search) |

The main solution is HashMap + ArrayList + binary search. No recursion is required.

An ArrayList preserves insertion order; it does not sort automatically. The increasing-timestamp input constraint makes sorting unnecessary. An inner HashMap would not naturally support ordered timestamp queries. A list of custom Entry objects is clearer and avoids a separate hash table for every timestamp/value pair.

## Core invariant

After each set call:

- Each key maps to its own independent ArrayList of entries.
- Each entry holds an immutable timestamp and value.
- Each list is strictly increasing by timestamp under the problem's input contract.
- get never modifies the stored history.

```text
HashMap<String, List<Entry>>

"price" -> [(1, "100"), (4, "200"), (8, "300")]
"stock" -> [(9, "50"), (12, "75"), (15, "90")]
```

## Step-by-step implementation

The complete solution is [TimeMap.java](TimeMap.java).

### 1. Define the entry and map

```java
private static class Entry {
    final int timestamp;
    final String value;

    Entry(int timestamp, String value) {
        this.timestamp = timestamp;
        this.value = value;
    }
}

private final Map<String, List<Entry>> map = new HashMap<>();
```

Each entry has two fields. The map finds the appropriate key's history, not an individual timestamp.

### 2. Implement set

```java
public void set(String key, String value, int timestamp) {
    map.computeIfAbsent(key, k -> new ArrayList<>())
       .add(new Entry(timestamp, value));
}
```

computeIfAbsent creates a new list only if the key is missing. Otherwise, reuse the existing list. Append the new entry. There is no sorting or binary search during insertion.

### 3. Implement get using iterative binary search

```java
public String get(String key, int timestamp) {
    List<Entry> entries = map.get(key);
    if (entries == null) {
        return "";
    }

    int left = 0;
    int right = entries.size() - 1;
    String result = "";

    while (left <= right) {
        int mid = left + (right - left) / 2;
        Entry entry = entries.get(mid);

        if (entry.timestamp <= timestamp) {
            result = entry.value;
            left = mid + 1;
        } else {
            right = mid - 1;
        }
    }

    return result;
}
```

This is a floor search, not an exact-match-only binary search.

- If the middle timestamp is valid (<= target), save its value and search farther right for a newer valid entry.
- If it is too large, discard the middle entry and everything to its right.
- When the search terminates, result contains the latest valid value or the empty string.

The binary-search invariant: result is the value at the best feasible index examined so far; any potentially better feasible index lies within the remaining search interval. Strict timestamp ordering makes it safe to discard each half.

An exact match could return immediately because timestamps are unique, but the above uniform floor-search logic also handles exact matches.

## Dry run

```java
set("price", "100", 1);
set("price", "200", 4);
set("price", "300", 8);
```

Find get("price", 6):

| Iteration | left | right | mid | Timestamp | Action | Result |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | 0 | 2 | 1 | 4 | Valid; left = 2 | "200" |
| 2 | 2 | 2 | 2 | 8 | Too large; right = 1 | "200" |

left > right, so return "200".

| Query | Output | Reason |
| --- | --- | --- |
| get("price", 1) | "100" | Exact match |
| get("price", 3) | "100" | Latest earlier entry |
| get("price", 4) | "200" | Exact match |
| get("price", 6) | "200" | Latest earlier entry |
| get("price", 10) | "300" | After last timestamp |
| get("price", 0) | "" | Before first timestamp (illustrative outside the positive timestamp constraint) |
| get("unknown", 5) | "" | Missing key |

## Alternative: TreeMap for unordered timestamps

[TimeMapUsingTreeMap.java](TimeMapUsingTreeMap.java) uses a HashMap from key to a NavigableMap backed by TreeMap.

```java
private final Map<String, NavigableMap<Integer, String>> map =
        new HashMap<>();
```

Each TreeMap maintains timestamps in sorted order. set inserts via put(timestamp, value), and get uses floorEntry(timestamp).

This is useful when timestamps arrive out of order. Binary search on an ArrayList could find the insertion position in O(log m), but shifting elements to insert there would cost O(m). TreeMap handles both insertion and floor lookup in O(log m).

The TreeMap alternative defines duplicate timestamps to overwrite the previous value; duplicates are excluded by the original LeetCode contract.

## Complexity

Let m be the number of entries for the requested key and N the total number of historical entries.

| Operation | HashMap + ArrayList | HashMap + TreeMap |
| --- | --- | --- |
| set | O(1) amortized average | O(log(m + 1)) |
| get | O(log(m + 1)) | O(log(m + 1)) |
| Retained space | O(N) | O(N) |

The lookup in the outer HashMap is average O(1). Iterative binary search uses O(1) auxiliary space. Hash-table and ArrayList resizing are amortized, not worst-case constant time. TreeMap costs above include average constant-time outer map access.

## Common mistakes and edge cases

- Assuming ArrayList sorts automatically.
- Using an inner HashMap and scanning timestamps on every get.
- Sorting on every set despite the strictly increasing input guarantee.
- Returning only exact matches rather than the latest earlier entry.
- Moving left when a valid timestamp is found, instead of searching farther right.
- Returning an entry whose timestamp is greater than the target.
- Sharing one list across multiple keys.
- Missing key, query before first entry, exact match, gap between entries, query after last entry, interleaved keys, and repeated get calls.

## Run the tests

From this directory, using Java 8 or newer:

```bash
javac TimeMap.java TimeMapUsingTreeMap.java TimeMapTest.java
java TimeMapTest
```

The [test runner](TimeMapTest.java) checks both variants under the original contract, including randomized comparison with a scan-based reference model. It also tests unordered timestamps and duplicate-timestamp updates for the TreeMap variant.

## Interview revision

Explain the sorted-input guarantee first, choose the map and per-key list, show why set is an append, and implement iterative floor search. Discuss TreeMap if the interviewer removes the increasing-timestamp constraint.

See [Interview follow-ups](interview-follow-ups.md).
