# Radix Sort

[Sorting Fundamentals](README.md) · [Roadmap](roadmap.md)

**Priority:** Optional  
**Status:** HashMap-based approach covered; revisit array-based stable Counting Sort implementation.

> **Intuition:** Start with the units digit. Group numbers into digit buckets 0–9, collect the buckets in ascending order while preserving insertion order, and repeat for tens, hundreds and higher digits until the maximum value has no digits left. Stable passes preserve earlier digit ordering, producing a fully sorted array.

| Best | Average | Worst | Auxiliary space | In-place | Stable | Adaptive |
| --- | --- | --- | --- | --- | --- | --- |
| O(n + d(n + b)) | O(n + d(n + b)) | O(n + d(n + b)) | O(n + b) | No | Yes | No |

*HashMap-based LSD variant; n = elements, d = digit passes, b = radix (10). Standard average/amortized map and list costs; all-zero input needs only the initial scan.*

## 1. Visual walkthrough

Radix Sort orders integers digit by digit rather than comparing entire numbers. The least-significant-digit (LSD) variant starts with the units digit and progresses toward the most significant digit. Decimal radix 10 uses ten buckets (0–9); other bases are possible.

Unlike Counting Sort over an entire integer range, the bucket count depends on the chosen radix, not the maximum integer.

![Two-pass Radix Sort bucket grouping](../../../assets/radix-sort-buckets.svg)

## 2. Dry run and stability

Input: `[42, 13, 21, 32, 11]`.

| Bucket | Units pass | Tens pass (using previous output) |
|---|---|---|
| 0 | — | — |
| 1 | 21, 11 | 11, 13 |
| 2 | 42, 32 | 21 |
| 3 | 13 | 32 |
| 4 | — | 42 |
| 5–9 | — | — |

After units: `[21, 11, 42, 32, 13]`.

After tens: `[11, 13, 21, 32, 42]`.

Collect buckets in ascending digit order and preserve insertion order within each bucket. Stability preserves the ordering established by earlier passes. For example, 11 must remain before 13 in the tens bucket.

## 3. Digit extraction and pseudocode

Use integer division and modulo: `digit = (num / exp) % 10`.

| Position | exp | Digit of 842 |
|---|---:|---:|
| Units | 1 | 2 |
| Tens | 10 | 4 |
| Hundreds | 100 | 8 |

Assume non-negative integers.

```text
function radixSort(nums):
    if nums.length <= 1:
        return nums

    max = maximum(nums)
    exp = 1

    while max / exp > 0:
        // Step 1: Group numbers by current digit
        buckets = HashMap<Integer, List<Integer>>
        for num in nums:
            digit = (num / exp) % 10
            initialize list if key is absent
            buckets[digit].add(num)

        // Step 2: Collect buckets in ascending order
        index = 0
        for digit = 0..9:
            if buckets.containsKey(digit):
                for num in buckets[digit]:
                    nums[index] = num
                    index++

        // Step 3: Move to next digit
        exp = exp * 10

    return nums
```

A fresh map is created per pass. Do not rely on HashMap iteration order.

## 4. Java implementation

```java
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RadixSort {
    public static void sort(int[] nums) {
        int max = 0;
        for (int num : nums) {
            if (num < 0) {
                throw new IllegalArgumentException("Non-negative integers required");
            }
            max = Math.max(max, num);
        }
        if (nums.length <= 1) return;

        for (long exp = 1; max / exp > 0; exp *= 10) {
            // Step 1: Group numbers by digit
            Map<Integer, List<Integer>> buckets = new HashMap<>();
            for (int num : nums) {
                int digit = (int) ((num / exp) % 10);
                buckets.computeIfAbsent(digit, k -> new ArrayList<>())
                       .add(num);
            }

            // Step 2: Collect buckets in digit order
            int index = 0;
            for (int digit = 0; digit < 10; digit++) {
                List<Integer> bucket = buckets.get(digit);
                if (bucket != null) {
                    for (int num : bucket) {
                        nums[index++] = num;
                    }
                }
            }
        }
    }
}
```

The long exponent prevents overflow for int inputs. This implementation assumes non-null input and explicitly rejects negative integers. All-zero input requires no digit passes.

## 5. Time and space complexity

Let n be the number of elements, b the radix (10 here), and d the number of digit passes.

| Operation | Complexity |
|---|---|
| Find maximum | Θ(n) |
| Group per pass | O(n) average, amortized |
| Collect per pass | Θ(n + b) |
| Total time | O(n + d(n + b)) |
| Peak auxiliary space | O(n + b) |

For fixed base 10 and d >= 1, time is Θ(dn) under standard HashMap and ArrayList assumptions. Existing sorted order does not reduce the number of passes. All-zero input takes Θ(n). The bucket lists store all n values; boxing adds overhead.

## 6. Sorting properties and implementation choices

| Property | LSD Radix Sort with ordered buckets |
|---|---|
| Comparison-based | No |
| Stable | Yes, if each digit pass preserves insertion order |
| Strictly in-place | No |
| Adaptive to existing order | No |

HashMap is not prohibited in interviews unless explicitly restricted. It makes grouping intuitive. Indexed buckets avoid hashing and make ascending traversal natural for a small contiguous digit domain. Primitive arrays can further reduce boxing and allocation overhead.

## 7. When to use or avoid

Use for bounded-width integer keys or suitable fixed-format keys, especially when comparison sorting or full-range Counting Sort is less attractive. Avoid when digit extraction is expensive, the number of passes is large, memory is constrained, or the keys do not have a convenient radix representation. Signed integers require additional handling; this lesson covers non-negative integers only.

## 8. Interview revision and future revisit

- Explain why the digit becomes the bucket key.
- Extract digits with integer division and modulo.
- Explain why HashMap iteration order is not sufficient.
- Explain why stable grouping is required.
- Derive O(n + d(n + b)) time and O(n + b) space.
- Test empty, singleton, duplicates, zero, different digit lengths and Integer.MAX_VALUE.

### Revisit needed — array-based implementation

- [ ] Replace HashMap with indexed buckets to compare design choices.
- [ ] Implement a stable digit pass using primitive frequency arrays, cumulative counts and a separate output array.
- [ ] Traverse input right-to-left when placing records using exclusive cumulative ending positions.
- [ ] Reuse buffers across passes and compare allocation/boxing overhead.
- [ ] Revisit signed integer handling.

The stable Counting Sort variant is intentionally deferred; the HashMap-based approach is the primary learning implementation.
