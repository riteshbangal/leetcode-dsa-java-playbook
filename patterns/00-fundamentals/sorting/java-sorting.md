# Java Sorting Fundamentals

[Sorting Fundamentals](README.md) · [Roadmap](roadmap.md)

> **Intuition:** Use the built-in array or list sorting API to order values directly. For objects or custom ordering, define which key comes first using a Comparator; chain comparators for tie-breakers. Implement sorting manually only when the task requires it.

## 1. Which API should I use?

| Data | API |
|---|---|
| Primitive array | `Arrays.sort(nums)` |
| Object array | `Arrays.sort(items, comparator)` |
| Mutable list | `list.sort(comparator)` |
| Mutable list | `Collections.sort(list)` |

Prefer built-in sorting unless implementing the sorting algorithm is itself the task. All four APIs above modify the supplied array or list.

## 2. Arrays.sort()

```java
import java.util.Arrays;
import java.util.Comparator;

int[] nums = {4, 2, 8, 1};
Arrays.sort(nums);
// [1, 2, 4, 8]
```

### Descending order

Primitive arrays do not accept comparators. For an object array:

```java
Integer[] nums = {4, 2, 8, 1};
Arrays.sort(nums, Comparator.reverseOrder());
// [8, 4, 2, 1]
```

For an `int[]`, sort ascending and reverse using two pointers if descending order is required. This avoids boxing.

### Sort a subrange

```java
int[] nums = {9, 4, 2, 8, 1};
Arrays.sort(nums, 1, 4);
// [9, 2, 4, 8, 1]
```

The start index is inclusive; the end index is exclusive.

## 3. List.sort() and Collections.sort()

```java
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;

List<Integer> nums = new ArrayList<>(
    List.of(4, 2, 8, 1)
);

Collections.sort(nums);              // ascending
nums.sort(Comparator.naturalOrder()); // ascending
nums.sort(Comparator.reverseOrder()); // descending
```

`Collections.sort(list)` delegates to `list.sort(null)` in modern Java. A null comparator means natural ordering. Prefer `list.sort(comparator)` when specifying custom ordering.

**Pitfall:** `List.of(...)` creates an unmodifiable list. Copy it into an `ArrayList` before sorting. `Arrays.asList(...)` is fixed-size but supports element replacement and sorting.

## 4. Comparable vs Comparator

- `Comparable<T>` defines a type's natural ordering via `compareTo`.
- `Comparator<T>` defines an external ordering via `compare`.

The comparison result means:

| Result | Meaning |
|---|---|
| Negative | First comes before second |
| Zero | Equal in this ordering |
| Positive | First comes after second |

```java
Comparator<Integer> asc = Integer::compare;
Comparator<Integer> desc = (a, b) -> Integer.compare(b, a);
```

Avoid `(a, b) -> a - b`: subtraction can overflow and violate comparator ordering. Comparators must be consistent and transitive.

## 5. Sort objects and multiple fields

Examples use Java 17+ records.

```java
record Employee(String name, int salary, int age) {}

List<Employee> employees = new ArrayList<>(List.of(
    new Employee("Asha", 90, 35),
    new Employee("Ben", 100, 30),
    new Employee("Chen", 100, 28)
));
```

### One field

```java
employees.sort(Comparator.comparingInt(Employee::salary));
```

### Multiple fields

Salary descending, then age ascending, then name ascending:

```java
employees.sort(
    Comparator.comparingInt(Employee::salary)
        .reversed()
        .thenComparingInt(Employee::age)
        .thenComparing(Employee::name)
);
```

Result: Chen, Ben, Asha.

**Key trick:** `thenComparing` is only used when the preceding comparison returns zero. Place `reversed()` immediately after the comparator you want to reverse; applying it at the end reverses the entire chain.

## 6. DSA interview applications

### Sort intervals by start, then end

```java
int[][] intervals = {{5, 8}, {1, 4}, {1, 3}};
Arrays.sort(intervals,
    Comparator.comparingInt((int[] a) -> a[0])
              .thenComparingInt(a -> a[1]));
// [[1, 3], [1, 4], [5, 8]]
```

An `int[][]` is an array of references to `int[]` objects, so a comparator is supported.

### Sort strings by length, then alphabetically

```java
String[] words = {"pear", "a", "kiwi", "to"};
Arrays.sort(words,
    Comparator.comparingInt(String::length)
              .thenComparing(Comparator.naturalOrder()));
// [a, to, kiwi, pear]
```

### Keep the original unchanged

```java
int[] sorted = nums.clone(); // nums is an int[] here
Arrays.sort(sorted);
```

For lists, use `new ArrayList<>(original)` and sort the copy. These are shallow copies.

## 7. Complexity and stability

For standard interview analysis, budget O(n log n) sorting time for the usual Java sorting APIs. Comparator cost must also be considered: if each comparison costs O(c), comparison work can cost O(c × n log n).

| API | Stability |
|---|---|
| `Arrays.sort(int[])` | Not a stable record sort |
| `Arrays.sort(T[])` | Guaranteed stable |
| `List.sort()` | Guaranteed stable |
| `Collections.sort()` | Guaranteed stable |

Modern OpenJDK commonly uses a Dual-Pivot Quicksort-based implementation for primitive arrays (with specialized strategies for some types and inputs) and TimSort-based adaptive sorting for object arrays. These implementation details can vary by JDK version and type. Object sorting can use O(n) temporary references; primitive sorting is not guaranteed by the API to use O(1) auxiliary space. List implementation and comparator behavior also matter.

**Important:** Modifying the original array does not automatically imply constant auxiliary space. Stability preserves the relative order of elements whose comparison returns zero.

## 8. Quick interview revision

- Use `Arrays.sort` for arrays and `List.sort` for lists.
- Use `Comparator.comparingInt`, `comparingLong`, `comparingDouble` or `comparing` for custom keys.
- Use `reversed()` for descending and `thenComparing()` for tie-breakers.
- Never assume HashMap iteration order is sorted.
- Include sorting cost in the overall algorithm complexity.
- Know whether sorting mutates the input and whether stability matters.

### Practice independently

1. Sort an integer array descending without boxing.
2. Sort intervals by end time, then start time.
3. Sort employees by salary descending, then name ascending.
4. Explain why a comparator cannot be passed to `Arrays.sort(int[])`.
5. Explain the difference between natural and custom ordering.

**Next lesson:** Python sorting fundamentals (`sorted`, `list.sort`, key functions, reverse, stable multi-key sorting).
