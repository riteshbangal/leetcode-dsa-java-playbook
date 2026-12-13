# 07 — Local vs. Shared Mutable State

[Previous: Information Flow and Tail Recursion](06-recursion-information-flow-and-tail-recursion.md)

> Each recursive invocation has independent local bindings, but those bindings can reference the same mutable object. **Stack unwinding restores execution control, not object state.**

## 1. Single-branch recursion — shared state

```python
def explore(n: int, path: list[int]):
    if n == 0:
        return

    path.append(n)              # Choose
    explore(n - 1, path)        # Explore
    print(path)
    # path.pop()                # Undo: enable to restore state

path = []
explore(3, path)
print("Final:", path)
```

During descent, the same list changes from `[]` → `[3]` → `[3, 2]` → `[3, 2, 1]`. At the base case, all recursive invocations reference the same list object:

```mermaid
graph LR
    A["explore(0): n = 0"] --> L["Shared list: [3, 2, 1]"]
    B["explore(1): n = 1"] --> L
    C["explore(2): n = 2"] --> L
    D["explore(3): n = 3"] --> L
    E["Original caller"] --> L
    style L fill:#dcfce7,stroke:#15803d,color:#14532d
```

### Unwinding — with and without restoration

| Resumed invocation | Printed without `pop()` | Printed with `pop()` | After `pop()` |
|---|---|---|---|
| `explore(1)` | `[3, 2, 1]` | `[3, 2, 1]` | `[3, 2]` |
| `explore(2)` | `[3, 2, 1]` | `[3, 2]` | `[3]` |
| `explore(3)` | `[3, 2, 1]` | `[3]` | `[]` |
| Final caller's list | `[3, 2, 1]` | `[]` | — |

Every non-base invocation appends exactly one element. If restoration is needed, it must remove that element before returning. Without `pop()`, the mutation survives even after its frame is removed.

## 2. Mutation vs. creating a new object

```python
def explore_copy(n: int, path: list[int]):
    if n == 0:
        return

    path = path + [n]           # New list; rebind local path
    explore_copy(n - 1, path)
    print(path)
```

For `explore_copy(3, path)` with an initially empty list, the references at maximum depth are:

```text
TOP
explore_copy(0) ──┐
explore_copy(1) ──┴──→ [3, 2, 1]   (3 elements)
explore_copy(2) ──────→ [3, 2]      (2 elements)
explore_copy(3) ──────→ [3]         (1 element)
Original caller ─────→ []          (0 elements)
BOTTOM
```

Output: `[3, 2, 1]`, `[3, 2]`, `[3]`. The original list remains `[]`. No undo is needed: each non-base invocation rebinds its local `path` to a new list. The base-case invocation shares the last list but does not mutate it.

### Python vs. Java

| Operation | Python (built-in list) | Java (`List<Integer>` backed by `ArrayList`) |
|---|---|---|
| Mutate the existing list | `path.append(n)` | `path.add(n)` |
| Undo last append | `path.pop()` | `path.remove(path.size() - 1)` |
| Create and extend a new list | `path = path + [n]` | `path = new ArrayList<>(path); path.add(n);` |

In Python, `path += [n]` also mutates a built-in list. Both languages support local reference reassignment without changing the caller's reference: Python binds local parameters to objects; Java passes reference values by value. **New list ≠ immutable list.** These copies are shallow, so nested mutable elements may still be shared.

### Complexity — single-branch example

| Measure | Shared list + append/pop | Copy a growing list |
|---|---:|---:|
| Peak recursive frames | O(n) | O(n) |
| Peak list storage | O(n) | O(n²) |
| Time (excluding printing) | O(n) | O(n²) |
| Total auxiliary space | **O(n)** | O(n²) |

At maximum depth, one shared list stores `n` element references; the separate lists store `1 + 2 + ... + n = n(n + 1)/2` references. Count object sizes, not just object counts. Assumes fixed-size values/references and amortized constant-time append/pop. Printing the full paths adds O(n²) element visits.

## 3. Branching recursion — preventing state leakage

```python
def explore(n: int, path: list[int]):
    if n == 0:
        print(path)
        return

    path.append(n)              # Choose
    explore(n - 1, path)        # Explore A
    explore(n - 1, path)        # Explore B
    path.pop()                  # Undo

path = []
explore(2, path)
print("Final:", path)
```

```mermaid
graph TD
    R["#1 explore(2)"] -->|A| A["#2 explore(1)"]
    R -->|B| B["#5 explore(1)"]
    A --> C["#3 explore(0)"]
    A --> D["#4 explore(0)"]
    B --> E["#6 explore(0)"]
    B --> F["#7 explore(0)"]
```

The first branch completes before the second begins. Because all invocations share the same list, the critical point is the state **between the two branches**.

| Execution event | Without `pop()` | With `pop()` |
|---|---|---|
| Root appends 2 | `[2]` | `[2]` |
| Branch A appends 1 | `[2, 1]` | `[2, 1]` |
| Branch A's two leaves print | `[2, 1]` twice | `[2, 1]` twice |
| **Branch A returns; B not yet started** | **`[2, 1]`** | **`[2]`** |
| Branch B appends 1 | `[2, 1, 1]` | `[2, 1]` |
| Branch B's two leaves print | `[2, 1, 1]` twice | `[2, 1]` twice |
| Branch B returns | `[2, 1, 1]` | `[2]` |
| Root returns (final list) | `[2, 1, 1]` | `[]` |

### Why undo after both branches?

```text
Incoming path: [2]
  explore(1)
    append(1)     → [2, 1]
    explore A     → [2, 1]
    explore B     → [2, 1]
    pop()         → [2]
  return
Restored path: [2]
```

**Invariant:** Each invocation with restoration returns with the same list contents it received. Both child calls need the current invocation's choice, so undo it only after both children return. The base case returns before appending, so `0` never enters the list.

For this branching example, the number of calls is Θ(2^n). With restoration, peak auxiliary space is O(n) (path + stack); without restoration, the list grows to Θ(2^n). Printing and retained output are excluded.

## 4. Quick revision — which approach to prefer?

| Approach | When to use |
|---|---|
| Mutate shared state | When changes should persist across calls, e.g. a graph's global visited set |
| **Mutate + undo** | When sibling branches need independent paths; preferred for backtracking to reduce copying |
| Copy + local reassignment | When separate state is simpler or needed; account for copy time and space |

**Special note:** If saving completed paths for later use, save a snapshot (`path.copy()` in Python or `new ArrayList<>(path)` in Java), not a reference to the shared list. Otherwise subsequent undo operations will affect the saved reference. For nested mutable elements, a shallow copy may not be sufficient.

## Interview articulation

Each recursive frame has its own local variables, but references can point to the same mutable object. Unwinding does not undo object mutations. For independent branches, I use **Choose → Explore → Undo** to restore the path before returning. This avoids state leakage and is typically more memory-efficient than copying a growing list at every recursive call.
