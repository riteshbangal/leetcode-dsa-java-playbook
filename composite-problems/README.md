# Composite DSA Problems

Composite problems combine multiple previously learned data structures and algorithmic techniques to satisfy a particular set of constraints. Unlike [patterns](../patterns/), these chapters focus on composing techniques into a working data structure.

| Problem | Pattern combination | Learning status |
| --- | --- | --- |
| [LRU Cache](lru-cache/) | Hashing + doubly linked list | Reference solution; independent practice pending |
| [LFU Cache](lfu-cache/) | Hashing + ordered frequency buckets | Reference solution; independent practice pending |
| [MRU Cache](mru-cache/) | Hashing + doubly linked list | Reference variation of LRU |
| [FIFO Cache](fifo-cache/) | Hashing + queue | Reference solution; independent practice pending |
| [Insert Delete GetRandom O(1)](insert-delete-getrandom/) | Hashing + ArrayList + swap and remove | Reference solution; independent practice pending |
| [Time-Based Key-Value Store](time-based-key-value-store/) | Hashing + ArrayList + binary search | Reference solution; independent practice pending |

## Learning workflow

Clues → Pattern combination → Invariant → Implementation → Complexity → Testing → Follow-ups.

Keep each problem directly under this directory, using a descriptive lowercase kebab-case name. Keep the canonical implementation, walkthrough, tests and interview follow-ups together. Do not duplicate implementations in other chapters.
