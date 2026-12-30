# 05 | Space Complexity

**Mandatory · Interview revision**

## 1. Mental model — peak live memory

**Total space = Input space + Auxiliary space + Output space**

Count distinct memory once, at the same time. Auxiliary space excludes input and returned output under our convention.

![Space classification](../../../assets/complexity-space-breakdown.png)

> Count the amount of additional memory simultaneously required, not the number of times a variable is declared or an object is allocated.

## 2. Memory inside loops — reused vs. retained

> ```java
> int sum(int[] nums) {
>     int result = 0;
>     for (int num : nums) {
>         int doubled = num * 2;
>         result += doubled;
>     }
>     return result;
> }
> ```
>
> Each iteration performs constant work. The previous local value of doubled is no longer needed, so only a constant amount of working memory is required.

> ```java
> int sumWithList(int[] nums) {
>     List<Integer> doubled = new ArrayList<>();
>     int result = 0;
>     for (int num : nums) doubled.add(num * 2);
>     for (int num : doubled) result += num;
>     return result;
> }
> ```
>
> The list retains n values. Appending n elements takes O(n) amortized time, including occasional resizing.

| Metric | Local variable | Growing list |
|---|---|---|
| Time | O(n) | O(n) amortized |
| Auxiliary | O(1) | O(n) |
| Input | O(n) | O(n) |
| Output | O(1) | O(1) |
| Total | O(n) | O(n) |

```text
Iteration    Local variable      Retained list
1            [2]                 [2]
2            [4]                 [2, 4]
3            [6]                 [2, 4, 6]
4            [8]                 [2, 4, 6, 8]

Peak         1 value             4 values
```

Java can reuse the local-variable slot; the actual physical location is implementation-dependent. Reinitializing a primitive does not require n simultaneously live variables.

### Objects follow the same rule

> ```java
> for (int i = 0; i < n; i++) {
>     Employee emp = new Employee();
>     // process emp without retaining it
> }
> ```
> O(1) peak live auxiliary space, assuming constant-size objects and no retained references.
>
> ```java
> List<Employee> employees = new ArrayList<>();
> for (int i = 0; i < n; i++) {
>     employees.add(new Employee());
> }
> ```
> O(n) auxiliary space if the list is working data, because all objects remain reachable.

Both create n objects. Garbage collection is not instantaneous, so observed JVM heap usage can exceed the peak live-memory model. Allocation volume and peak live space are distinct metrics.

## 3. Shared references vs. copying

> ```java
> int[] temp = nums;
> temp[0] = 100;
> ```
> Reference assignment: only one array exists.
>
> ```java
> int[] temp = nums.clone();
> temp[0] = 100;
> ```
> Array cloning: creates a new array and copies n primitive elements.

```text
Reference assignment               Array cloning
nums ───┐                          nums ──→ [1, 2, 3]
        ├──→ [100, 2, 3]
temp ───┘                          temp ──→ [100, 2, 3]
```

| Metric | Assignment | Cloning |
|---|---|---|
| Time | O(1) | O(n) |
| Auxiliary | O(1) | O(n) |
| Total (nonempty input) | O(n) | O(n) |
| Input modified? | Yes | No |

**Key question:** Do the references point to the same array or different arrays? Java passes reference values by value. A primitive array clone copies values; an object-array clone is shallow and copies references, not the referenced objects.

## 4. Recursion — stack plus live heap allocations

> ```java
> int sum(int[] nums, int n) {
>     if (n == 0) return 0;
>     return nums[n - 1] + sum(nums, n - 1);
> }
> ```
> All frames share the original array.
>
> ```java
> int sumWithCopy(int[] nums, int n) {
>     if (n == 0) return 0;
>     int[] temp = nums.clone();
>     int rest = sumWithCopy(temp, n - 1);
>     return temp[n - 1] + rest;
> }
> ```
> Each frame clones the full original-length array. Reading temp after the child returns makes its lifetime explicit.

```text
Shared array                       Independent retained copies
frame(n)   ─┐                      frame(n)   → copy of n elements
frame(n-1) ─┼─→ original array     frame(n-1) → copy of n elements
...        ─┤                      ...
frame(0)   ─┘                      frame(1)   → copy of n elements
```

| Metric | Shared array | Full copy per non-base call |
|---|---|---|
| Time | O(n) | O(n²) |
| Stack | O(n) | O(n) |
| Additional arrays | O(1) | O(n²) |
| Auxiliary | O(n) | O(n²) |
| Total | O(n) | O(n²) |

Copies have the same length n even when the remaining-count parameter decreases. Count all live allocations along the deepest active path. Do not multiply stack depth by input size when the input is shared.

## 5. In-place vs. new output

> ```java
> void reverse(int[] nums) {
>     int left = 0, right = nums.length - 1;
>     while (left < right) {
>         int temp = nums[left];
>         nums[left++] = nums[right];
>         nums[right--] = temp;
>     }
> }
> ```
> ⌊n/2⌋ swaps, O(n) time and O(1) extra working memory.
>
> ```java
> int[] reversed(int[] nums) {
>     int n = nums.length;
>     int[] result = new int[n];
>     for (int i = 0; i < n; i++)
>         result[i] = nums[n - 1 - i];
>     return result;
> }
> ```
> n writes, O(n) time; the new array is returned output.

| Metric | In-place | New output array |
|---|---|---|
| Time | O(n) | O(n) |
| Auxiliary (excluding output) | O(1) | O(1) |
| Separate output | None | O(n) |
| Additional memory including output | O(1) | O(n) |
| Total space | O(n) | O(n) |
| Preserves original? | No | Yes |

An in-place algorithm can still use a recursion stack or other auxiliary memory. In interviews, state whether output is included in the extra-space bound.

## 6. Quick interview revision

| Scenario | Peak additional working memory |
|---|---|
| Fixed number of primitive locals | O(1) |
| Repeated creation of disposable fixed-size objects | O(1) live memory |
| Retaining n fixed-size objects in a collection | O(n) |
| Assigning another reference to an existing array | O(1) |
| Cloning a size-n primitive array as working data | O(n) |
| Depth-n recursion sharing one input array | O(n) |
| Depth-n recursion retaining full-size n copies | O(n²) |

**Checklist:** What already exists? What is newly allocated? Is it shared, copied, discarded or retained? What is the peak simultaneous live memory? Is it working space or returned output?

> Count memory, not operations. Count objects, not just references. Count peak live memory, not cumulative allocations.

[Back to Complexity Analysis](README.md)
