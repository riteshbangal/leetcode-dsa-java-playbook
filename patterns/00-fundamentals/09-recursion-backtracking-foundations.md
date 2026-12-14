# 09 — Backtracking Foundations

[Previous: Tree Recursion and Result Composition](08-recursion-tree-and-result-composition.md)

> **Mental model:** Choose → Explore → Undo → Explore the alternative. Returning from recursion restores execution control; undo restores shared working state.

> [!IMPORTANT]
> **Revision TODO: [Permutations (LeetCode 46)](#8-permutations-leetcode-46--todo-revisit)** — revisit and implement independently.

## 1. Subsets — include or exclude

Given distinct integers, return all possible subsets (including the empty subset). Order does not matter. Each element has two independent choices: include or exclude.

```text
Input:  [1, 2]
Output: [[1, 2], [1], [2], []]
```

```mermaid
graph TD
    R["index 0: []"] -->|Include 1| RI["index 1: [1]"]
    R -->|Exclude 1| RE["index 1: []"]
    RI -->|Include 2| RII["index 2: [1, 2]"]
    RI -->|Exclude 2| RIE["index 2: [1]"]
    RE -->|Include 2| REI["index 2: [2]"]
    RE -->|Exclude 2| REE["index 2: []"]
```

Each level decides one element. Each leaf is a completed subset. These nodes represent logical states, not separately allocated `path` lists.

## 2. Recursive function design

**Contract:** Explore every include/exclude choice starting at `index`, using the existing path as the prefix. Save completed subsets to `result` and restore `path` to its entry state before returning.

| Parameter | Responsibility |
|---|---|
| `nums` | Original input; shared, not modified |
| `index` | Next element to decide; local to each invocation |
| `path` | Shared working subset; mutations are undone |
| `result` | Shared output collection; saved snapshots are retained |

```python
def explore(nums, index, path, result):
    if index == len(nums):
        result.append(path.copy())
        return
    path.append(nums[index])
    explore(nums, index + 1, path, result)
    path.pop()
    explore(nums, index + 1, path, result)


if __name__ == "__main__":
    nums = [1, 2]
    path = []
    result = []
    explore(nums, 0, path, result)
    print(f"Result={result}")
```

**Output:** `Result=[[1, 2], [1], [2], []]`

Both recursive calls advance to `index + 1`. They differ only in the working state: the first includes `nums[index]`; the second excludes it because `pop()` has restored the path. The base case saves a copy, then returns. The function modifies `result` in place and returns `None`.

## 3. Execution trace — all 24 events

[Open interactive step-by-step visualizer](https://riteshbangal.github.io/leetcode-dsa-java-playbook/assets/subsets-backtracking-trace.html) — runs directly in your browser via GitHub Pages; no download required. The static table below is also available for quick revision.

```text
1  def explore(nums, index, path, result):
2      if index == len(nums):
3          result.append(path.copy())
4          return
5      path.append(nums[index])
6      explore(nums, index + 1, path, result)
7      path.pop()
8      explore(nums, index + 1, path, result)
       # implicit return at function end
```

Frame labels: `R` is the root call (index 0); append `I` for an include call (line 6) or `E` for an exclude call (line 8). For example, `RI` is index 1 after including 1; `RIE` is index 2 after including 1 and excluding 2. Stack order is bottom → top, shown **after** each event. “Line” identifies the statement causing that event (entry uses the caller's call line). Condition checks and argument evaluation are grouped into entry events; implicit returns are separate events.

| Step | Event | Line | Active stack | Shared path | Newly saved |
|---:|---|---:|---|---|---|
| 1 | Enter R | 1 | `R` | `[]` | — |
| 2 | Include 1 | 5 | `R` | `[1]` | — |
| 3 | Enter RI | 6 | `R → RI` | `[1]` | — |
| 4 | Include 2 | 5 | `R → RI` | `[1, 2]` | — |
| 5 | Enter RII | 6 | `R → RI → RII` | `[1, 2]` | — |
| 6 | Save snapshot | 3 | `R → RI → RII` | `[1, 2]` | `[1, 2]` |
| 7 | Return from RII | 4 | `R → RI` | `[1, 2]` | — |
| 8 | Undo 2 | 7 | `R → RI` | `[1]` | — |
| 9 | Enter RIE | 8 | `R → RI → RIE` | `[1]` | — |
| 10 | Save snapshot | 3 | `R → RI → RIE` | `[1]` | `[1]` |
| 11 | Return from RIE | 4 | `R → RI` | `[1]` | — |
| 12 | Return from RI | end | `R` | `[1]` | — |
| 13 | Undo 1 | 7 | `R` | `[]` | — |
| 14 | Enter RE | 8 | `R → RE` | `[]` | — |
| 15 | Include 2 | 5 | `R → RE` | `[2]` | — |
| 16 | Enter REI | 6 | `R → RE → REI` | `[2]` | — |
| 17 | Save snapshot | 3 | `R → RE → REI` | `[2]` | `[2]` |
| 18 | Return from REI | 4 | `R → RE` | `[2]` | — |
| 19 | Undo 2 | 7 | `R → RE` | `[]` | — |
| 20 | Enter REE | 8 | `R → RE → REE` | `[]` | — |
| 21 | Save snapshot | 3 | `R → RE → REE` | `[]` | `[]` |
| 22 | Return from REE | 4 | `R → RE` | `[]` | — |
| 23 | Return from RE | end | `R` | `[]` | — |
| 24 | Return from R | end | `empty` | `[]` | — |

Final state: `path = []`, `result = [[1, 2], [1], [2], []]`.

**Focus on steps 6–13:** after saving `[1, 2]`, the base-case frame returns but the list is still `[1, 2]`. Only step 8 (`pop`) removes 2. The exclude branch saves `[1]`. After the whole `RI` invocation returns, the root undoes its own choice of 1 in step 13. The next branch can now start with an empty path.

## 4. Special notes — why the undo and copy matter

### Returning is not undoing

- `return` removes a stack frame; it does not reverse mutations to a shared object.
- `path.pop()` reverses the current invocation's include decision, not a child's decision.
- Without `pop()`, the exclude branch would incorrectly inherit the included element.

In Chapter 07, both recursive branches needed the current element, so we undid the choice **after both calls**. Here, only the include branch needs the element, so undo happens **between the calls**. Place the undo where the next choice needs the restored state, not mechanically after the last recursive call.

### Save snapshots, not the working reference

| Python | Java (`List<Integer> path`) |
|---|---|
| `path.append(nums[index])` | `path.add(nums[index]);` |
| `path.pop()` | `path.remove(path.size() - 1);` |
| `result.append(path.copy())` | `result.add(new ArrayList<>(path));` |

`path.copy()` creates a new, still mutable list. It is a shallow copy, sufficient for integers. Without it, every saved entry references the same working list and the final output would be `[[], [], [], []]` for this example. Undo affects `path`, not the already saved snapshots.

### Common pitfalls

| Mistake | Consequence |
|---|---|
| Return `result` without saving at the base case | No completed subset is collected |
| Recurse with unchanged index on exclusion | No progress toward the base case |
| Print `explore(...)` directly | Prints `None`, not the shared output list |
| Save `path` without copying | Saved subsets change during later mutations |

## 5. Complexity

| Measure | Complexity |
|---|---|
| Number of subsets | 2ⁿ |
| Number of invocations | 2ⁿ⁺¹ − 1 |
| Exploration without copying | O(2ⁿ) |
| Time including snapshots | O(n × 2ⁿ) |
| Maximum stack depth | n + 1 |
| Auxiliary space, excluding output | O(n) |
| Output space / total space (n ≥ 1) | O(n × 2ⁿ) |

Each element appears in half the subsets, so for `n ≥ 1` there are exactly `n × 2^(n−1)` saved element references. Only one root-to-leaf path is active at a time; the stack and shared working list require O(n) space. Append/pop are amortized O(1); copying a path of length k costs O(k). Printing the entire result is excluded from the algorithm's time bound. Empty input produces one empty subset.

## 6. Combinations (LeetCode 77) — reuse include/exclude recursion

Given `n` and `k`, return all combinations of exactly `k` distinct numbers from `1` to `n`.

```text
Input: n = 4, k = 2
Output: [[1, 2], [1, 3], [1, 4], [2, 3], [2, 4], [3, 4]]
```

**Key insight:** Reuse the Subsets algorithm but change its base cases. Instead of generating all subsets and filtering them afterward, save and stop as soon as the path reaches size `k`.

```python
def explore(nums, index, path, result, k):
    if len(path) == k:
        result.append(path.copy())
        return

    if index == len(nums):
        return

    path.append(nums[index])
    explore(nums, index + 1, path, result, k)  # Include
    path.pop()
    explore(nums, index + 1, path, result, k)  # Exclude


def combine(n, k):
    result = []
    explore(list(range(1, n + 1)), 0, [], result, k)
    return result
```

**Revision notes:**

- Checking the desired length only when `index == len(nums)` is correct, but still explores every subset.
- Returning immediately when `len(path) == k` avoids exploring unnecessary descendants (pruning).
- Check success before input exhaustion: `path = [3, 4]`, `index = 4`, `k = 2` must be saved.
- Include/exclude calls and undo placement remain unchanged. The fixed length is the only change to the decision logic.

## 7. Combinations — loop-based backtracking

Instead of explicit include/exclude calls, iterate over the remaining candidates.

```python
def explore(nums, index, path, result, k):
    if len(path) == k:
        result.append(path.copy())
        return

    for i in range(index, len(nums)):
        path.append(nums[i])
        explore(nums, i + 1, path, result, k)
        path.pop()
```

Start with `explore(nums, 0, [], result, k)`. The loop implicitly handles exclusion by advancing to the next candidate. Recurse with `i + 1`, not `index + 1`, to continue after the actual selected element. No explicit exhaustion base case is needed: an empty loop returns naturally.

## 8. Permutations (LeetCode 46) — TODO: revisit

> [!IMPORTANT]
> **TODO — HIGH PRIORITY FOR REVISION.** The solution was reviewed, but independent derivation and execution tracing are still pending. Revisit before treating this topic as mastered.

Generate every ordering of distinct input elements. Unlike combinations, order matters: `[1, 2]` and `[2, 1]` are different arrangements. Every frame considers all unused elements.

```python
def explore(nums, path, used, result):
    if len(path) == len(nums):
        result.append(path.copy())
        return

    for i in range(len(nums)):
        if used[i]:
            continue

        path.append(nums[i])
        used[i] = True
        explore(nums, path, used, result)
        path.pop()
        used[i] = False
```

Initialize with `explore(nums, [], [False] * len(nums), result)`. Both `path` and `used` must be restored before the next iteration. Time: O(n × n!); auxiliary space: O(n); output space: O(n × n!).

**Revision checklist:**

- [ ] Trace `[1, 2, 3]` manually, including `path`, `used` and the loop position in each frame.
- [ ] Explain why the loop starts at zero in every invocation, unlike combinations.
- [ ] Explain why both `path.pop()` and `used[i] = False` are necessary.
- [ ] Derive and implement the solution independently without referring to the code.

## Interview articulation — Subsets

I model each element as an include/exclude decision. I choose an element, recurse to the next index, restore the shared path, and explore the exclusion. At the base case I save an independent snapshot. Both branches advance the index. The algorithm generates 2ⁿ subsets in O(n × 2ⁿ) time, with O(n) auxiliary space excluding output.

---

*Coverage: Subsets and both Combinations approaches covered. Permutations reviewed but deferred for independent practice.*
