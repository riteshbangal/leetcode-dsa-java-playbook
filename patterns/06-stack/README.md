# Stack

A stack preserves unresolved work, completed values, previous state, or survivors when the most recently stored item must be handled before older items. LIFO (last in, first out) is the mechanism; the reasoning is why the newest item must be resolved first.

For problem definitions, examples, invariants and complete pseudocode, see [Problem Walkthrough](problem-walkthrough.md). This chapter covers ordinary Stack; [Monotonic Stack](../07-monotonic-stack/) is a separate pattern.

## 1. Core Mental Model

```text
Problem statement → Important clues → Why most recent first?
        ↓
Define stack entry → Define what the whole stack represents
        ↓
Push / inspect / pop → Resolve current item → Reconstruct answer
        ↓
Invariant → Time and space complexity
```

| Concept | Meaning | Stack example |
| --- | --- | --- |
| Pattern | Reusable strategy for resolving recent state first | Stack |
| Stack entry | Information retained for future work | Opening bracket, survivor, operand, directory, saved minimum |
| Top | Most recently stored item | Latest unmatched opening bracket |
| Push | Preserve an item that is still needed | Store an unmatched opening or surviving asteroid |
| Peek | Inspect the top without removing it | Check whether a closing bracket matches |
| Pop | Remove or consume the top | Cancel a duplicate or consume an operand |
| Invariant | What the stack represents after processing a prefix | All unmatched openings, in nesting order |
| Reconstruction | Restore the required output order | Read surviving characters bottom to top |

A stack is not justified simply because an input is scanned left to right. Ask: **Why must the newest relevant item be handled before the older ones?**

## 2. Pattern Recognition Map

```text
                     STACK (LIFO)
                           |
       +-------------------+-------------------+
       |                   |                   |
   MATCH / CANCEL     SAVE / RESTORE      RESOLVE / COMBINE
       |                   |                   |
   brackets,          minimum at depth,   postfix operands,
   adjacent pairs     directory history   nested text, collisions
```

### Fast Decision Rules

| Recognition clue | What to store | Core decision |
| --- | --- | --- |
| Nested opening and closing symbols | Unmatched openings | Closing symbol must match the top; otherwise reject |
| Repeated adjacent cancellation | Surviving characters | Equal to top → pop; otherwise push |
| Constant-time minimum with push/pop | Value and minimum at its depth | Store enough history to restore the previous minimum |
| Postfix expression | Completed numeric values | Pop right operand, then left; push the result |
| Undo latest directory / canonical path | Accepted directory names | Ignore empty and dot; parent component pops when possible |
| Nested repetition or parsing | Unresolved tokens and completed fragments | Closing delimiter resolves the latest unfinished section |
| Collision with earlier survivors | Surviving asteroid values | Repeatedly compare the current item with the top |

### Ordinary Stack vs. Monotonic Stack vs. Queue

| Pattern | Main invariant | Typical clue |
| --- | --- | --- |
| Ordinary Stack | Most recent unresolved or surviving item is next | Nesting, cancellation, undo, evaluation |
| Monotonic Stack | Entries are ordered by value (increasing or decreasing, as required) | Next/previous greater or smaller, Daily Temperatures |
| Queue | Oldest queued item is next | FIFO processing, level-order traversal |

An ordinary stack need not be numerically sorted. The top is the latest relevant item, not necessarily the smallest or largest.

## 3. Variation Map

| Variation | Recognition clue | Stack entry / key logic | Problem |
| --- | --- | --- | --- |
| Matching | Closing bracket must match the latest opening | Opening character; reject mismatch or missing opening | [Valid Parentheses](problem-walkthrough.md#1-valid-parentheses) |
| Adjacent cancellation | Repeatedly remove equal neighbors | Surviving character; pop matching top | [Remove All Adjacent Duplicates](problem-walkthrough.md#2-remove-all-adjacent-duplicates-in-string) |
| Metadata per depth | Retrieve minimum in constant time after pop | Pair of value and minimum at depth | [Min Stack](problem-walkthrough.md#3-min-stack) |
| Expression evaluation | Operator follows its operands | Integer result; pop right then left | [Evaluate Reverse Polish Notation](problem-walkthrough.md#4-evaluate-reverse-polish-notation) |
| Canonical representation | Parent directory undoes latest accepted directory | Directory name; reconstruct bottom to top | [Simplify Path](problem-walkthrough.md#5-simplify-path) |
| Nested decoding | Innermost completed expression resolves first | Raw tokens and decoded fragments; restore order | [Decode String](problem-walkthrough.md#6-decode-string) |
| Repeated collision | One incoming item can remove many survivors | Asteroid value; continue only while current survives | [Asteroid Collision](problem-walkthrough.md#7-asteroid-collision) |

Choose the entry type from what must be remembered: a value, index, string, or full state. Do not retain an index when only a value matters, or only a value when earlier metadata must be restored.

## 4. Common Invariant

> After processing a prefix, the stack contains exactly the state still needed from that prefix, with the most recent relevant entry on top.

| Variation | Invariant / checkpoint |
| --- | --- |
| Valid Parentheses | After every valid processed prefix, the stack contains exactly its unmatched openings in nesting order. |
| Adjacent Duplicates | The stack is the fully reduced processed prefix; no removable adjacent equal pair remains. |
| Min Stack | Every entry records the minimum of all values from the bottom through its own depth. |
| RPN | After each token, the stack contains completed numeric values not yet consumed by an operator. |
| Simplify Path | After each component, the stack contains the canonical directory sequence so far. |
| Decode String | Completed encoded sections are decoded fragments; unfinished tokens remain in logical order. |
| Asteroid Collision | After each asteroid, the stack contains exactly the survivors in original order with no remaining possible collision. |

### When to use if versus while

| Situation | Decision |
| --- | --- |
| A closing bracket resolves exactly one opening | One check and pop |
| An incoming duplicate cancels with the latest survivor | One check and pop |
| A single current item may destroy multiple earlier survivors | Repeat with a while loop |
| A closing delimiter completes an entire nested expression | Pop until the matching delimiter |

A pop must have a reason: the removed state is resolved, cancelled, consumed, replaced, or no longer part of the current answer. For Min Stack, popping also restores the metadata stored at the previous depth.

## 5. Java Tools and Reusable Idioms

### Stack operations with ArrayDeque

Prefer the modern Deque interface to the legacy synchronized Stack class.

```java
Deque<Integer> stack = new ArrayDeque<>();
stack.push(value);
int top = stack.peek();     // inspect, assuming nonempty
int removed = stack.pop();  // remove, assuming nonempty
boolean empty = stack.isEmpty();
```

| Operation | Meaning |
| --- | --- |
| `push(x)` | Insert at top (front of deque) |
| `peek()` | Inspect top; returns null when empty |
| `pop()` | Remove and return top; throws on empty |
| `isEmpty()` | Check before accessing possibly empty stack |
| `removeLast()` | Remove bottom when reconstructing original order |
| `size()` | Number of retained entries |

Unboxing a null result from peek into int or char causes a NullPointerException. Use the same end for push, peek, and pop.

### Match or cancel once

```java
// Adjacent-duplicate cancellation
for (char current : s.toCharArray()) {
    if (!stack.isEmpty() && stack.peek() == current) {
        stack.pop();
    } else {
        stack.push(current);
    }
}
```

Here stack is a Deque<Character>. For bracket validation, a mismatching closing bracket must return false rather than be pushed.

### Repeated resolution

```text
for each current item:
    alive = true
    while alive and stack not empty and canInteract(top, current):
        if top is permanently removed:
            pop top
            if current is also destroyed:
                alive = false
        else:
            alive = false
    if alive:
        push current
```

### Save and restore nested state

```text
opening delimiter:
    preserve unfinished outer work
    begin inner work

closing delimiter:
    resolve inner work
    restore / combine with outer work
```

In the repository's raw-token decoder, a closing bracket triggers popping fragments and count digits, restoring their order, and pushing the decoded fragment back.

### Reusable details

| Purpose | Java idiom / rule |
| --- | --- |
| Restore minimum on pop | Store an Entry(value, minimumAtDepth) for each push |
| Evaluate postfix expression | `right = stack.pop(); left = stack.pop();` then calculate left operator right |
| Distinguish minus operator from negative number | Match the entire token against +, -, *, / |
| Parse path components | `path.split("/")`; ignore empty components and "." |
| Reconstruct original order | Append `stack.removeLast()` until empty, using StringBuilder for text |
| Restore decoded fragments | Use a temporary deque of whole fragments; do not reverse their individual characters |
| Restore multi-digit count | Append popped digits, then reverse once before parsing |
| Check collision direction | `!stack.isEmpty() && stack.peek() > 0 && current < 0` |

## 6. Complexity

Let n denote input length (or number of tokens/entries for the corresponding problem). For decoding, L is final output length and W is the total number of characters copied or produced while assembling and expanding all bracket expressions.

| Problem | Time | Space |
| --- | --- | --- |
| Valid Parentheses | O(n) | O(n) auxiliary |
| Remove All Adjacent Duplicates | O(n) | O(n) auxiliary |
| Min Stack | O(1) amortized push; O(1) pop, top, getMin | O(n) stored entries |
| Evaluate Reverse Polish Notation | O(n) for bounded integer tokens; otherwise include parsing cost | O(n) auxiliary |
| Simplify Path | O(n) in path characters | O(n) auxiliary, including split components |
| Decode String | O(n + W + L), output-sensitive | O(n + L) peak including output and intermediate text |
| Asteroid Collision | O(n) | O(n) auxiliary |

### Complexity Memory Rules

- ArrayDeque end operations are constant time amortized; an occasional resize can cost more.
- A nested while does not automatically mean O(n²). In Asteroid Collision each asteroid is pushed at most once and popped at most once, so total stack operations are linear.
- A constant-size entry does not imply constant total space: the stack can hold n entries at once.
- Reconstruction adds a linear pass over survivors or output.
- Decode String is not necessarily O(n) or even O(n + L) time for the raw-token implementation: nested expressions may copy the same decoded text repeatedly. Count intermediate materialization as well as final output. Avoid repeated prepending.
- For an output string of length L, producing it takes at least Ω(L) time and storing it requires Ω(L) output space.

## 7. Common Mistakes

| Mistake | Correct approach |
| --- | --- |
| Choosing Stack because scanning is left to right | Explain why LIFO is required. |
| Confusing peek and pop | Inspect first when a decision depends on the top; pop only when safe. |
| Reading an empty top | Guard with isEmpty when emptiness is possible. |
| Describing push rather than the entry meaning | State exactly what one entry and the entire stack represent. |
| Matching any earlier opening bracket | Match only the top and reject wrong types immediately. |
| Returning true just because all input was read | For bracket validation, also require an empty stack. |
| Comparing adjacent duplicates against the previous original character | Compare against the latest surviving character. |
| Keeping one global minimum without history | Store minimum at every depth; the new top's value alone need not be the minimum. |
| Reversing RPN operand order | First popped is right operand; second is left. |
| Treating negative numeric tokens as operators | Compare the whole token against the four operators. |
| Treating slash as a split component or treating "..." as parent | Ignore only empty strings and "."; ".." moves to parent. |
| Popping above the root | Ignore parent operations when the directory stack is empty. |
| Reversing the answer | Reconstruct from the bottom when original order matters. |
| Reversing characters inside decoded fragments | Reverse the fragment sequence, not each fragment. |
| Forgetting multi-digit counts or final decoded fragments | Restore digits in order and join the whole final stack. |
| Using if for multiple possible asteroid collisions | Continue while the current asteroid survives and can collide. |
| Continuing after the current asteroid is destroyed | Stop; push only survivors. |
| Assuming ordinary Stack maintains sorted values | Use Monotonic Stack only when an ordering invariant is required. |

## 8. Revision Checklist

- [ ] Can I identify why the most recent item is resolved first?
- [ ] Can I define one stack entry and the whole-stack invariant?
- [ ] Can I specify push, peek and pop conditions and guard empty access?
- [ ] Can I explain why a bracket mismatch cannot be fixed by searching deeper?
- [ ] Can I explain why adjacent cancellation uses the most recent survivor?
- [ ] Can I explain why Min Stack needs minimum history at each depth?
- [ ] Can I correctly pop the right and left RPN operands?
- [ ] Can I distinguish ignored, popped and pushed path components?
- [ ] Can I restore nested fragments and multi-digit counts in the correct order?
- [ ] Can I explain the three asteroid collision outcomes and why only one continues?
- [ ] Can I reconstruct an output in original order without reversing fragments?
- [ ] Can I justify amortized linear stack work and worst-case space?
- [ ] Can I distinguish ordinary Stack from Monotonic Stack?
- [ ] Can I derive complete pseudocode and articulate the invariant without reading Java?

### Interview Articulation Template

> The stack stores ___. After processing a prefix, it contains ___. I push when ___ and pop when ___ because ___. The top is sufficient because ___. Each entry is pushed/popped at most ___ times (or the work is output-sensitive), giving ___ time and ___ space.
