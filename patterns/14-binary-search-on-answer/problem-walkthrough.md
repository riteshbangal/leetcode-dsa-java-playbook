# Binary Search on Answer — Problem Walkthrough

For each problem, derive the answer space, feasibility condition and monotonicity before choosing the binary search direction.

## 1. Sqrt(x)

**Problem:** Given a non-negative integer `x`, return its square root rounded down, without using built-in exponent functions or operators. See [LeetCode 69](https://leetcode.com/problems/sqrtx/).

Example:

```text
x = 4
answer = 2

x = 30
answer = 5

x = 0
answer = 0
```

Search `[0, x]` because the integer square root of a non-negative integer cannot exceed `x`. A candidate is feasible if `mid * mid <= x`. Once a square exceeds `x`, all larger squares also exceed it. Find the last true (maximum feasible answer).

**Invariant:** `result` is the best feasible candidate recorded so far, initialized to the feasible fallback `0`. Any larger feasible candidate remains within `[low, high]`.

**Pseudocode:**

```text
function mySqrt(x):
    low = 0
    high = x
    result = 0

    while low <= high:
        mid = low + (high - low) / 2

        if mid * mid <= x:
            result = mid
            low = mid + 1
        else:
            high = mid - 1

    return result
```

**Java implementation:** [SqrtX.java](SqrtX.java) — placeholder for independent practice. Use `(long) mid * mid` to avoid integer overflow.

**Complexity:** `O(log(x + 2))` time (commonly `O(log x)`), `O(1)` auxiliary space. Each iteration halves the range; checking a square takes constant time.

**Strong articulation:** “I search the numeric range from zero to x for the largest integer whose square is at most x. Since feasibility is monotonic, I record feasible midpoints and search right for a better answer; otherwise I discard the right half.”


## 2. Koko Eating Bananas

**Problem:** Given an array of positive banana pile sizes `piles` and `h` hours, return the minimum positive integer eating speed `k` that allows Koko to finish all piles within `h` hours. Each hour she eats up to `k` bananas from only one pile; unused time cannot be transferred to another pile. The problem guarantees `h >= length(piles)`. See [LeetCode 875](https://leetcode.com/problems/koko-eating-bananas/).

Example:

```text
piles = [3, 6, 7, 11]
h = 8
answer = 4

piles = [4, 4, 4]
h = 4
answer = 4
```

Search eating speeds from `1` to `max(piles)`; the upper bound finishes every pile in one hour. For each candidate speed, sum the ceiling of each pile divided by that speed. A speed is feasible when total required hours are at most `h`. Increasing speed cannot increase the required hours, so feasibility is monotonic (first true). Dividing the combined pile sum by `h` provides only a lower bound, not a guaranteed feasible speed, because each pile consumes whole hours independently.

**Invariant:** `result` is the smallest feasible speed recorded so far, initialized to the guaranteed feasible upper bound. Any smaller feasible speed remains within `[low, high]`.

**Pseudocode:**

```text
function minEatingSpeed(piles, h):
    low = 1
    high = max(piles)
    result = high

    while low <= high:
        mid = low + (high - low) / 2

        if isFeasible(piles, mid, h):
            result = mid
            high = mid - 1
        else:
            low = mid + 1

    return result


function isFeasible(piles, speed, h):
    totalHours = 0

    for pile in piles:
        totalHours += ceil(pile / speed)

    return totalHours <= h
```

**Java implementation:** [KokoEatingBananas.java](KokoEatingBananas.java) — placeholder for independent practice. For positive integers, use `(pile + (long) speed - 1) / speed` for ceiling division (without truncating before rounding); accumulate hours in a `long`.

**Complexity:** `O(n log(M + 1))` time (commonly `O(n log M)`), `O(1)` auxiliary space, where `n` is the number of piles and `M = max(piles)`. Finding the maximum costs `O(n)`, and each binary search iteration performs a linear feasibility check.

**Strong articulation:** “I binary search the eating speed from one to the largest pile size. For each candidate, I sum the required whole hours per pile. Since increasing speed cannot increase the required hours, I record feasible speeds and search left for the minimum feasible speed.”

## 3. Capacity to Ship Packages Within D Days

**Problem:** Given positive package weights `weights` and a limit of `days` days, return the minimum ship capacity that allows every package to be shipped within that limit. Packages must be shipped in their original order, cannot be split, and their combined daily weight cannot exceed the capacity. See [LeetCode 1011](https://leetcode.com/problems/capacity-to-ship-packages-within-d-days/).

Example:

```text
weights = [3, 2, 2, 4, 1, 4]
days = 3
answer = 6

Day 1: [3, 2] -> 5
Day 2: [2, 4] -> 6
Day 3: [1, 4] -> 5

weights = [1, 2, 3]
days = 1
answer = 6
```

Search capacities from `max(weights)` to `sum(weights)`: the ship must carry the heaviest package, and the total weight can be shipped in one day. For a candidate capacity, greedily load the longest consecutive prefix that fits each day. This reaches at least as far after each day as any other valid schedule, minimizing the required days. When the next package would exceed capacity, start a new day and load that package there.

A capacity is feasible if `requiredDays <= days`. Any feasible schedule remains valid at a larger capacity, so feasibility is monotonic (first true). Binary search chooses which capacity to test; greedy traversal determines its feasibility.

**Invariant:** Before each binary search iteration, `result` is the smallest feasible capacity recorded so far, and any smaller feasible capacity lies within `[low, high]`. In the helper, `currentWeight` is the weight loaded on the current day, and `requiredDays` counts days opened so far.

**Pseudocode:**

```text
function shipWithinDays(weights, days):
    low = max(weights)
    high = sum(weights)
    result = high

    while low <= high:
        mid = low + (high - low) / 2

        if isFeasible(weights, mid, days):
            result = mid
            high = mid - 1
        else:
            low = mid + 1

    return result


function isFeasible(weights, capacity, days):
    requiredDays = 1
    currentWeight = 0

    for weight in weights:
        if currentWeight + weight > capacity:
            requiredDays++
            currentWeight = 0

        currentWeight += weight

    return requiredDays <= days
```

**Java implementation:** [CapacityToShipPackagesWithinDDays.java](CapacityToShipPackagesWithinDDays.java) — placeholder for independent practice.

**Complexity:** `O(n log(S - M + 2))` time and `O(1)` auxiliary space, where `n` is the number of packages, `S = sum(weights)` and `M = max(weights)`. Computing the bounds takes `O(n)`; each binary search iteration uses a linear greedy feasibility check.

**Strong articulation:** “I binary search capacities between the heaviest package and the total weight. For each candidate, I greedily load as many consecutive packages as possible each day. If all packages fit within the allowed days, I record the capacity and search left; otherwise I search right.”

## 4. Magnetic Force Between Two Balls

**Problem:** Given distinct basket positions `position` and `m` balls, place all balls in different baskets to maximize the minimum distance between any two placed balls. The distance is the difference between position values, not array indices. See [LeetCode 1552](https://leetcode.com/problems/magnetic-force-between-two-balls/).

Example:

```text
position = [1, 2, 3, 4, 7], m = 3
answer = 3 (place at 1, 4, 7)

position = [1, 2, 3, 4, 10000], m = 3
answer = 3 (place at 1, 4, 10000)

position = [1, 2, 3, 4, 5], m = 3
answer = 2 (place at 1, 3, 5)
```

Sort the positions and search candidate minimum distances from `1` to `max(position) - min(position)`. For a candidate distance, place the first ball at the leftmost basket, then greedily place each next ball at the earliest basket at least that distance from the last placed ball. This leaves maximum room for subsequent balls: the i-th greedy placement is no farther right than the i-th placement of any valid arrangement.

A distance is feasible if `count >= m`. If a distance is feasible, every smaller distance is also feasible (last true). Record a feasible midpoint and search right for a larger minimum distance.

**Invariant:** `result` stores the largest feasible distance recorded so far (initially `0`); any larger feasible distance remains within `[low, high]`. In the helper, `lastPlaced` is the position of the most recently placed ball, and `count` counts balls placed with consecutive gaps of at least the candidate distance.

**Pseudocode:**

```text
function maxDistance(position, m):
    sort(position)
    low = 1
    high = position[length(position) - 1] - position[0]
    result = 0

    while low <= high:
        mid = low + (high - low) / 2

        if isFeasible(position, mid, m):
            result = mid
            low = mid + 1
        else:
            high = mid - 1

    return result


function isFeasible(position, distance, m):
    lastPlaced = position[0]
    count = 1

    for i from 1 to length(position) - 1:
        if position[i] - lastPlaced >= distance:
            count++
            lastPlaced = position[i]

    return count >= m
```

**Dry run:**

```text
position = [1, 2, 3, 4, 7], m = 3
low = 1, high = 7 - 1 = 6

Greedy helper (distance = 3):

Basket:      1     2     3     4     7
Action:    Place  Skip  Skip  Place Place
Gap:         -     1     2     3     3
lastPlaced:  1     1     1     4     7
count:       1     1     1     2     3

1 -------- 4 -------- 7
     3           3

count = 3 >= m -> feasible

Binary search (last true):

Range   Mid  Greedy placement  Count  Feasible  Result  Next range
[1,6]    3   [1,4,7]             3      Yes       3      [4,6]
[4,6]    5   [1,7]               2      No        3      [4,4]
[4,4]    4   [1,7]               2      No        3      [4,3]

low > high -> return 3
```

**Java implementation:** [MagneticForceBetweenTwoBalls.java](MagneticForceBetweenTwoBalls.java) — placeholder for independent practice.

**Complexity:** `O(n log n + n log(R + 1))` time, where `n` is the number of baskets and `R = max(position) - min(position)`. Binary search and greedy traversal use `O(1)` auxiliary space, excluding the sorting workspace.

**Strong articulation:** “I sort the basket positions and binary search the minimum distance between placed balls. For each candidate, I greedily place balls at the earliest valid baskets, preserving room for the remaining balls. If I can place at least m balls, I record the distance and search right; otherwise I search left.”
