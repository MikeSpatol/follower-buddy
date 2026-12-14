# T6 Move more features to the full build only (your call)

The biggest lever, and the only one that removes things Hub players see.
Costs by file in the public build (feature grouping by name is [guess]):

| Feature | Main files | Tokens |
|---|---|---|
| Skilling company | SkillingController, Borrow (+ parts of others) | 18,400+ |
| Keeping company (idle habits) | KeepingCompany | 5,200 |
| Errands | ErrandController | 4,300 |
| Moments | Moments | 3,400 |
| Crossing watch (agility etc.) | CrossingWatch, Crossing | 4,100 |
| Combat parking | SpectateController | 2,400 |
| Memory window | MemoryDialog | 2,400 |

**Do:** only on your pick; add `// public:cut <feature>` markers and the
manifest entry, then measure with T1.
