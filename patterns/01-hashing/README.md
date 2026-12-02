# Hashing

Hashing is a problem-solving pattern for fast membership lookup, frequency counting, index tracking and grouping. Use a `HashSet` when only existence matters, and a `HashMap` when each key needs additional information.

For problem definitions, examples, invariants and pseudocode, see [Problem Walkthrough](problem-walkthrough.md).

## 1. Core Mental Model

```text
Problem statement → Important clues → Candidate pattern
        ↓
Invariant → What information must be remembered?
        ↓
Choose data structure → Algorithm → Java implementation
        ↓
Time and space complexity
```

| Concept | Meaning | Hashing example |
| --- | --- | --- |
| Pattern | Reusable problem-solving strategy | Hashing |
| Data structure | How information is stored | `HashSet`, `HashMap` |
| Invariant | What remains true during the algorithm | `seen` contains previously processed values |
| Algorithm | Exact steps for the problem | Check current value, then insert it |

## 2. Pattern Recognition Map

```text
                         HASHING
                            |
        +-------------------+-------------------+
        |                   |                   |
     EXISTENCE           EXTRA INFO          GROUPING
        |                   |                   |
     HashSet              HashMap             HashMap
        |                   |                   |
 seen before?            count?            signature?
 duplicate?              index?                |
 common?                 occurrence?           v
 neighbor exists?                          List/items
        |
 only recent values matter?
        |
        v
 HashSet + Sliding Window
```

### Fast Decision Rules

| What must I remember? | Data structure / approach |
| --- | --- |
| Does it exist? | `HashSet<T>` |
| How many times? | `HashMap<T, Integer>` — value → count |
| Where did I see it? | `HashMap<T, Integer>` — value → index |
| Which group does it belong to? | `HashMap<K, List<T>>` — signature → items |
| Only values from the previous `k` positions? | `HashSet<T>` + sliding window for membership-only queries |

## 3. Variation Map

| Variation | Recognition clue | What to store | Key logic | Problem |
| --- | --- | --- | --- | --- |
| Existence lookup | Duplicate / seen before | Set of previous values | Check before adding | [Contains Duplicate](problem-walkthrough.md#1-contains-duplicate), [First Duplicate Value](problem-walkthrough.md#10-first-value-whose-second-occurrence-is-encountered) |
| Complement lookup with indices | Two values sum to target; return indices | Map: value → index | Look up `target - x` before storing `x` | [Two Sum](problem-walkthrough.md#2-two-sum--unsorted-array-return-indices) |
| Complement lookup for existence | Pair with absolute difference `k` | Set of previous values | Check `x - k` and `x + k` before adding | [Pair With Absolute Difference](problem-walkthrough.md#9-pair-with-absolute-difference-k) |
| Frequency comparison | Same characters and counts | Map: character → count | Count first string, decrement for second | [Valid Anagram](problem-walkthrough.md#3-valid-anagram) |
| Frequency + original order | First character with total count one | Map: character → count | Count first, scan original input again | [First Unique Character](problem-walkthrough.md#6-first-unique-character-in-a-string) |
| Frequency threshold | First value to reach a given count | Map: value → count | Increment and check threshold | [First Third Occurrence](problem-walkthrough.md#11-first-value-whose-third-occurrence-is-encountered) |
| Intersection | Unique values common to two arrays | Membership set + result set | Check membership and deduplicate result | [Unique Common Elements](problem-walkthrough.md#4-unique-common-elements-of-two-arrays) |
| First / last occurrence | Earliest or latest index | Map: value → index | Preserve first; overwrite last | [First / Last Occurrence Tracking](problem-walkthrough.md#5-first--last-occurrence-tracking) |
| Consecutive values | Longest consecutive sequence in unsorted input | Set of all distinct values | Expand only if `x - 1` is absent | [Longest Consecutive Sequence](problem-walkthrough.md#7-longest-consecutive-sequence) |
| Grouping by property | Items with a common signature | Map: signature → list of items | Compute sorted or frequency key; append original item | [Group Anagrams](problem-walkthrough.md#8-group-anagrams--grouping-by-property) |
| Bounded recent lookup | Duplicate within index distance `k` | Set of recent values | Check, insert and evict oldest | [Contains Nearby Duplicate](problem-walkthrough.md#12-contains-nearby-duplicate--distance--k) |

## 4. Common Invariant

For one-pass hashing:

> Before processing the current element, the set or map contains the required information from elements already processed.

| Structure / state | Invariant |
| --- | --- |
| `seen` | Contains all distinct values from earlier positions. |
| `freq` | Contains exact occurrence counts in the processed prefix. |
| `indexByValue` | Maps processed values to valid earlier indices. |
| `first` / `last` | Stores the earliest / latest index of every processed value. |
| `groups` | Each key identifies a group containing all processed items with that signature. |
| `window` | Before index `i`, contains values from the previous at most `k` positions. |

For preprocessing-based problems, adapt the invariant: the set may contain the **entire input** (Longest Consecutive Sequence), or the map may contain **complete frequencies** before a second scan (First Unique Character).

An invariant describes the meaning of the maintained state, not the current decision or an edge case. For example, `seen.contains(x)` is a condition; `seen contains all distinct earlier values` is an invariant.

## 5. Java Tools and Reusable Idioms

| Purpose | Java idiom |
| --- | --- |
| Membership | `seen.contains(x)` |
| Insert into set | `seen.add(x)` |
| Map key lookup | `map.containsKey(x)` / `map.get(x)` |
| Increment frequency | `freq.put(x, freq.getOrDefault(x, 0) + 1)` |
| Alternative frequency increment | `freq.merge(x, 1, Integer::sum)` |
| Preserve first index | `first.putIfAbsent(x, i)` |
| Update latest index | `last.put(x, i)` |
| Append to a group | `groups.computeIfAbsent(key, k -> new ArrayList<>()).add(x)` |
| Remove an expired value | `window.remove(x)` |

### Common One-Pass Skeleton

```text
state = empty set or map
for each current element:
    check state for a match, if required
    update state with current element
return result
```

Check before inserting when a match must come from an earlier position. For frequency thresholds, increment before checking the new count. Preprocessing, grouping and multi-pass problems adapt this skeleton rather than following it mechanically.

## 6. Complexity

Typical hashing solutions have expected `O(n)` time and `O(n)` extra space. Basic hash operations are expected `O(1)`; collisions, key construction and key comparison may affect the actual cost.

| Scenario | Time | Extra space |
| --- | --- | --- |
| Single pass with constant-cost hash operations | Expected `O(n)` | `O(d)` |
| Two passes over the same input | Expected `O(n)` | `O(d)` |
| Two arrays, membership and unique intersection | Expected `O(n + m)` | `O(n + r)` |
| Longest consecutive sequence, expand only from starts | Expected `O(n)` | `O(d)` |
| Bounded membership window (`k > 0`) | Expected `O(n)` | `O(min(n, k + 1))` |
| Group anagrams using sorted signatures | Expected `O(n · k log k)` for `k >= 2` | `O(n · (k + 1))` including keys and groups |
| Group anagrams using frequency signatures (26 lowercase letters) | Expected `O(n · (k + 1))` | `O(n)` including bounded keys and group references |

`n`, `m` = input lengths (or number of words); `d` = distinct values; `r` = distinct common values; `k` = window bound or maximum word length, depending on the problem. Extra space excludes the returned output unless stated otherwise.

### Complexity Memory Rules

- One or a constant number of linear scans → usually `O(n)` time, if work per item is constant on average.
- Store up to `n` values → `O(n)` space; use `O(d)` when only distinct values are stored.
- `n` words, sorting up to `k` characters per word → `O(n · k log k)` time for `k >= 2`.
- Fixed-alphabet anagram grouping: count characters in `int[26]` and serialize with `Arrays.toString(freq)` instead of sorting → expected `O(n · k)` for `k >= 1`. Use a content-based key, not the array itself. See [Group Anagrams improvement](problem-walkthrough.md#8-group-anagrams--grouping-by-property).
- Two arrays of lengths `n` and `m`, each scanned once → usually `O(n + m)` time.
- Nested loops do not automatically mean quadratic time: count the total work. Each distinct value in Longest Consecutive Sequence belongs to only one expanded run.

## 7. Common Mistakes

| Mistake | Correct approach |
| --- | --- |
| Confusing an invariant with a condition or edge case | Describe what the state represents throughout execution. |
| Inserting before checking for an earlier match | Check first to avoid using the same element twice. |
| Choosing the wrong data structure | Use a set for membership; a map for count, index or grouping. |
| Losing index information | Store indices when the output requires positions. |
| Overwriting the first occurrence | Use `putIfAbsent`; overwrite only for the latest index. |
| Assuming hash iteration order matches input order | Scan the original input when the answer requires the first occurrence. |
| Confusing frequency with consecutive-sequence length | Count consecutive distinct values, starting only at values without a predecessor. |
| Overwriting a group list | Append the original item to its existing group. |
| Retaining expired values | Evict elements outside the permitted window. |
| Ignoring key construction or multiple input dimensions | Include sorting, string lengths and all input sizes in time analysis. |
| Mixing time and space reasoning | Count total operations separately from stored information. |

## 8. Revision Checklist

- [ ] Can I identify whether the problem needs membership, frequency, index, grouping or bounded recent lookup?
- [ ] Can I justify `HashSet` versus `HashMap` and state what each key/value represents?
- [ ] Can I state the invariant without confusing it with a condition or edge case?
- [ ] Do I check before inserting when the same element must not be reused?
- [ ] Do I preserve original input order when the problem asks for the first occurrence?
- [ ] Can I distinguish frequency from consecutive-sequence length?
- [ ] Do I append to existing groups instead of overwriting them?
- [ ] Can I derive the pseudocode independently?
- [ ] Have I accounted for key construction, all input dimensions (`n`, `m`, `k`) and expected hash operation cost?
- [ ] Can I explain time and space complexity separately?
