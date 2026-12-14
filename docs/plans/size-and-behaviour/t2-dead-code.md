# T2 Sweep dead code from the public build

**Now:** the public tree is the full source with features cut by markers.
Helpers that only cut features used can be left behind, still counted.

**Do:** script a pass over the generated public tree that lists private and
package methods, fields and classes with no remaining reference; review the
list; wrap each true orphan in the right `// public:cut` marker (full build
unchanged). Measure the saving with T1 before and after.
**Done when:** list reviewed, orphans cut, public tests pass, count recorded.
**Out of scope:** refactoring live code.
