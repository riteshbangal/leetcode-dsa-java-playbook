# Python Sorting Fundamentals

[Sorting Fundamentals](README.md) · [Roadmap](roadmap.md)

> **Intuition:** Use built-in sorting for ordinary values. For custom ordering, pass a function that extracts the field to sort by. A lambda is simply a shorter way to write that function.

## 1. Choosing the right API

| API | Modifies input? | Returns |
|---|---|---|
| `list.sort()` | Yes | None |
| `sorted(iterable)` | No | New list |

Use built-in sorting unless implementing the algorithm is the task. No imports are needed for these examples.

## 2. Ascending and descending

```python
nums = [4, 2, 8, 1]

result = sorted(nums)
# result: [1, 2, 4, 8]
# nums remains unchanged

nums.sort()
# [1, 2, 4, 8]

nums.sort(reverse=True)
# [8, 4, 2, 1]
```

Both APIs accept `key` and `reverse`. Only lists have the sort method; sorted accepts any iterable. Never assign nums = nums.sort(), because sort returns None.

## 3. Custom sorting using a function

### List of objects

```python
class Employee:
    def __init__(self, name, salary):
        self.name = name
        self.salary = salary

employees = [
    Employee("Alice", 90000),
    Employee("Bob", 70000),
    Employee("David", 80000)
]
```

Use a regular function:

```python
def get_salary(employee):
    return employee.salary

employees.sort(key=get_salary)
```

Python calls the key function once per element, then orders the original objects by the returned values.

```text
Alice -> 90000
Bob   -> 70000
David -> 80000

Sorted: Bob, David, Alice
```

Equivalent lambda:

```python
employees.sort(key=lambda employee: employee.salary)
```

Descending salary:

```python
employees.sort(key=get_salary, reverse=True)
```

### List of tuples

```python
employees = [
    ("Alice", 90000),
    ("Bob", 70000),
    ("David", 80000)
]

def get_salary(employee):
    return employee[1]

employees.sort(key=get_salary)
```

Equivalent lambda:

```python
employees.sort(key=lambda employee: employee[1])
# [("Bob", 70000), ("David", 80000), ("Alice", 90000)]
```

### List of dictionaries

```python
employees = [
    {"name": "Alice", "salary": 90000},
    {"name": "Bob", "salary": 70000}
]

def get_salary(employee):
    return employee["salary"]

employees.sort(key=get_salary)
```

Equivalent lambda:

```python
employees.sort(key=lambda employee: employee["salary"])
```

### Remember

| Element type | Access |
|---|---|
| Class object | `employee.salary` |
| Tuple or list | `employee[1]` |
| Dictionary | `employee["salary"]` |

Only the way you access the key changes. Lambda is not specific to tuples.

### Java vs Python

```java
employees.sort(
    Comparator.comparingInt(Employee::getSalary)
);
```

```python
employees.sort(key=lambda employee: employee.salary)
```

Java uses a comparator to determine the ordering of two objects. Python normally extracts a key from each object and compares the keys.

## 4. Multiple fields

Return a tuple of keys. Python compares the first field, then the second if the first is equal.

### Object list

Using the Employee class from section 3:

```python
employees = [
    Employee("Alice", 90000),
    Employee("David", 70000),
    Employee("Bob", 70000)
]

def get_sort_key(employee):
    return (employee.salary, employee.name)

employees.sort(key=get_sort_key)
# Bob, David, Alice
```

Equivalent lambda:

```python
employees.sort(
    key=lambda employee: (employee.salary, employee.name)
)
```

### Tuple list

```python
employees = [
    ("Alice", 90000),
    ("David", 70000),
    ("Bob", 70000)
]

def get_sort_key(employee):
    return (employee[1], employee[0])

employees.sort(key=get_sort_key)
```

Equivalent lambda:

```python
employees.sort(
    key=lambda employee: (employee[1], employee[0])
)
# [("Bob", 70000), ("David", 70000), ("Alice", 90000)]
```

Both examples sort by salary ascending, then name ascending. reverse=True reverses the entire ordering, including tie-breakers. Mixed directions can be handled with stable separate sorts, but are deferred for later revision.

## 5. Practical DSA applications

### Merge Intervals — sort by start

```python
intervals = [[5, 8], [1, 4], [3, 6]]

def get_start(interval):
    return interval[0]

intervals.sort(key=get_start)
# [[1, 4], [3, 6], [5, 8]]
```

Equivalent lambda:

```python
intervals.sort(key=lambda interval: interval[0])
```

### Greedy scheduling — sort by end

```python
def get_end(interval):
    return interval[1]

intervals.sort(key=get_end)
```

Equivalent lambda:

```python
intervals.sort(key=lambda interval: interval[1])
```

Sorting intervals by start or end supports different algorithms. Include O(n log n) sorting time in the total complexity.

## 6. Complexity and properties

| Property | CPython sorting |
|---|---|
| Best time | O(n) |
| Average time | O(n log n) |
| Worst time | O(n log n) |
| Auxiliary space | O(n) worst case |
| Stable | Yes |
| Adaptive | Yes |

CPython uses an adaptive stable merge sort in the TimSort family. Modern versions use Powersort to select merge order. These are implementation details, not universal Python requirements. Time bounds assume constant-cost keys and comparisons.

Stability means equal keys retain their original relative order, including when reverse=True.

## 7. Common pitfalls

- list.sort() modifies the list and returns None.
- sorted() returns a new shallow list, not deep copies.
- Pass the function itself: key=get_salary, not key=get_salary().
- Class objects need a key function unless they define a suitable ordering.
- reverse=True reverses all fields of a tuple key.
- Modifying a list does not imply O(1) auxiliary space.

## 8. Interview revision

| Requirement | Syntax |
|---|---|
| Ascending | `nums.sort()` |
| Descending | `nums.sort(reverse=True)` |
| New sorted list | `sorted(nums)` |

**Tuple list — salary:**

```python
employees.sort(key=lambda employee: employee[1])
```

**Object list — salary:**

```python
employees.sort(key=lambda employee: employee.salary)
```

**Dictionary list — salary:**

```python
employees.sort(key=lambda employee: employee["salary"])
```

**Tuple list — salary, then name:**

```python
employees.sort(
    key=lambda employee: (employee[1], employee[0])
)
```

**Object list — salary, then name:**

```python
employees.sort(
    key=lambda employee: (employee.salary, employee.name)
)
```

**Equivalent regular function for objects:**

```python
def get_sort_key(employee):
    return (employee.salary, employee.name)

employees.sort(key=get_sort_key)
```

Remember: extract the key, let Python sort. No additional libraries are necessary.

### References

- [Python Sorting HOW TO](https://docs.python.org/3/howto/sorting.html)
- [Python built-in sorted](https://docs.python.org/3/library/functions.html#sorted)
- [CPython sorting design notes](https://github.com/python/cpython/blob/main/Objects/listsort.txt)
