# 05 — Recursive Function Design: Arrays and Strings

[Previous: Branching Recursion and Stack Complexity](04-recursion-branching-and-stack-complexity.md)

**Mental model:** Define what the function returns, identify the smallest directly solvable subproblem, then reduce the logical boundaries on each recursive call. The input itself need not change.

## 1. Sum of array elements

Example: `[3, 5, 2, 4]` → `14`.

```python
# Backward: sum of the first index elements
# Initial call: sum_backward(nums, len(nums))
def sum_backward(nums: list[int], index: int) -> int:
    if index == 0:
        return 0
    return sum_backward(nums, index - 1) + nums[index - 1]

# Forward: sum of elements from index to the end
# Initial call: sum_forward(nums, 0)
def sum_forward(nums: list[int], index: int) -> int:
    if index >= len(nums):
        return 0
    return sum_forward(nums, index + 1) + nums[index]
```

| | Backward | Forward |
|---|---|---|
| Logical range | `[0, index)` | `[index, n)` |
| Current element | `nums[index - 1]` | `nums[index]` |
| Index progression | `n → 0` | `0 → n` |
| Return values (unwinding) | `0 → 3 → 8 → 10 → 14` | `0 → 4 → 6 → 11 → 14` |

## 2. Maximum element

Example: `[-3, -8, -2, -5]` → `-2`. The array is non-empty.

**Contract:** Return the maximum element from `index` to the end (initial index `0`).

```python
def max_num(nums: list[int], index: int) -> int:
    if index == len(nums) - 1:
        return nums[index]

    remaining_max = max_num(nums, index + 1)
    if nums[index] > remaining_max:
        return nums[index]
    return remaining_max
```

Unwinding: `-5 → -2 → -2 → -2`.

A single-element subproblem is directly solvable. An empty-subproblem base case returning `-inf` also works for a non-empty input, but returning `0` fails for all-negative arrays. Using `max()` instead of an explicit comparison does not change the recursive execution model.

## 3. Check whether an array is sorted

**Contract:** Return whether the suffix starting at `curr_index` is sorted in non-decreasing order (initial index `0`).

```python
def is_sort_array(nums: list[int], curr_index: int) -> bool:
    next_index = curr_index + 1
    if next_index >= len(nums):
        return True
    if nums[curr_index] > nums[next_index]:
        return False
    return is_sort_array(nums, next_index)
```

Example: `[1, 5, 3, 7]` → compare `1 ≤ 5` → compare `5 > 3` → return `False` immediately.

An empty array, single element or equal adjacent values are valid. Comparisons happen during descent; the boolean result is propagated unchanged during unwinding.

## 4. Palindrome check

**Contract:** Return whether the inclusive range `[left, right]` is a palindrome (initial boundaries `0`, `len(s) - 1`).

```python
def is_palindrome(s: str, left: int, right: int) -> bool:
    if left >= right:
        return True
    if s[left] != s[right]:
        return False
    return is_palindrome(s, left + 1, right - 1)
```

```text
racecar  (0, 6)  r == r
 aceca   (1, 5)  a == a
  cec    (2, 4)  c == c
   e     (3, 3)  return True
```

The boundaries move inward, reducing the logical subproblem by two characters. Stop when they meet or cross. Two pointers still mean **single-branch recursion** because each invocation makes at most one recursive call.

## 5. Quick revision and complexity

| Exercise | Base case | Work performed | Time | Auxiliary stack |
|---|---|---|---|---|
| Sum | Empty range → `0` | Addition on unwinding | O(n) | O(n) |
| Maximum | Single element → value | Comparison on unwinding | O(n) | O(n) |
| Sorted array | No adjacent pair → `True` | Comparison on descent | O(n) | O(n) |
| Palindrome | Boundaries meet/cross → `True` | Comparison on descent | O(n) | O(n) |

Complexities are worst-case, with constant-cost element operations. Iterative versions are preferable for these exercises when minimizing auxiliary space: O(1). Sorted-array and palindrome checks are tail-recursive, but Python does not eliminate their recursive stack frames.

**Interview articulation:** I define the recursive function in terms of a specific range of the original input. Each invocation handles its own element or boundary pair and delegates a smaller range. The base case follows from the function contract; results are either combined or propagated unchanged during unwinding.