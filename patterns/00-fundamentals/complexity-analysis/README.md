# Complexity Analysis — Time & Space

**Identify the input. Count the work. Measure peak memory. Justify the complexity.**

A foundation-first learning track for independently deriving the time and space complexity of unfamiliar Java algorithms and explaining the reasoning in technical interviews.

## Learning objectives

- Identify input sizes and independent variables.
- Derive complexity from operation counts rather than memorized patterns.
- Analyze iterative, recursive and mixed algorithms.
- Distinguish total space, auxiliary space, output space and recursion stack usage.
- Account for the cost of Java and Python collections and library operations.
- Explain assumptions, compare alternative solutions and identify optimization opportunities.

## V1 — Core foundations

V1 focuses on practical interview readiness for common easy and medium DSA problems. It builds a reusable analytical framework without requiring advanced mathematical analysis upfront.

| Part | Topic | Coverage | Status | File |
| --- | --- | --- | --- | --- |
| 01 | Complexity Fundamentals | Input size, operation counting, growth rates, Big O, simplification rules, best/average/worst cases, input/auxiliary/output/total space | Completed | [01-fundamentals.md](01-fundamentals.md) |
| 02 | Big Omega and Big Theta | Lower and tight asymptotic bounds; distinction from execution cases | Optional — deferred | [02-big-omega-and-theta.md](02-big-omega-and-theta.md) |
| 03 | Iterative Complexity | Sequential and nested loops, dependent bounds, logarithmic growth, multiple input variables, aggregate loop counting | Completed | [03-iterative-complexity.md](03-iterative-complexity.md) |
| 04 | Recursive Complexity | Number of calls, work per call, recursion trees, basic recurrence relations, call-stack depth, memoization | Completed | [04-recursive-complexity.md](04-recursive-complexity.md) |
| 05 | Space Complexity | Input/output space, auxiliary space, allocations, peak live memory, iterative vs. recursive space | Completed | [05-space-complexity.md](05-space-complexity.md) |
| 06 | Practical Complexity Analysis | Java and Python collections and APIs, sorting, basic amortized analysis, mixed algorithms, time–space trade-offs, DSA patterns and independent assessment | Completed | [06-practical-analysis.md](06-practical-analysis.md) |

**Progress:** 5/5 mandatory modules completed (100%). Part 02 is optional and excluded from V1 completion.

**V1 status:** All mandatory learning topics covered; additional independent assessments and revision remain available for practice.

Revision follow-up (deferred): Part 04 branching recursion, Part 05 final assessment and Part 06 mixed practical assessment. Part 02 (Big Omega and Big Theta) remains optional.

All V1 module notes are linked above. Future extensions can be added as needed.

## Reusable analysis framework

Apply this checklist to every algorithm, including unfamiliar code:

1. Define the input size(s), such as n, m, V and E, and relevant assumptions.
2. Identify operations and their costs, including helper methods and library calls.
3. Determine execution frequency; use sums, geometric progressions or recurrences where appropriate.
4. Combine costs and simplify to a justified asymptotic bound, retaining independent input variables.
5. Calculate peak simultaneously live memory, including recursive stack frames and temporary allocations.
6. State auxiliary and output space separately when relevant.
7. Specify the case being analyzed (worst, average, best, expected or amortized, as applicable) and validate the reasoning.

Do not assume that nested loops are always quadratic, recursion is always exponential, or every collection operation is constant time. Big O describes an asymptotic upper bound; it is not itself a synonym for worst-case analysis.

## Learning workflow

**Concept → Java example → Independent derivation → Review → Unseen exercises → Documentation**

- Study one concept at a time; introduce examples with increasing difficulty.
- Attempt the time and space complexity independently before viewing the explanation.
- Explain the operation count, peak memory and assumptions aloud.
- Review mistakes and test the same reasoning on variations.
- Reuse existing DSA solutions where useful rather than duplicating canonical implementations.
- Generate and review each module's Markdown notes before committing; update the roadmap as modules are completed.

Each module will contain conceptual explanations, derivation steps, Java examples, common pitfalls, practice questions and concise revision notes.

## V1 completion criteria

V1 is complete when the learner can independently analyze unseen interview-level iterative, recursive and mixed Java methods; justify their time and auxiliary space bounds; distinguish total work from peak memory; account for relevant library costs; and compare brute-force and optimized approaches.

## Future extensions — V2 and beyond

The roadmap is extensible. The following are candidate topics, not prerequisites for V1 or a fixed module sequence:

- Advanced recurrence relations and the Master Theorem.
- Advanced amortized analysis (aggregate, accounting and potential methods).
- Graph and advanced algorithm complexity, including representation-dependent costs.
- Time/space trade-offs and deeper complexity optimization techniques.

Add numbered modules or extend existing material as learning needs evolve; preserve completed foundation modules and update this README with the new scope.

## Related material

- [Recursion foundations](../recursion/)
- [Pattern index and progress](../../README.md)
- [Overall learning roadmap](../../../ROADMAP.md)
