# T4 Keep test-only hooks out of the public build

**Now:** 25 methods in main code are called only from tests (for example
`StanceLibrary.setManual` 165, `FollowerDialog.getTargets/getLines/getPages`,
`openForTest`, `showForTest`), about 700 tokens. Tests are not counted, but
these hooks live in main code, so they are.
**Do:** mark them `// public:cut testhooks` and cut the tests that use them
from the public tree in the same feature; the full build keeps both.
**Trade-off:** those behaviours are then tested in the full build only (which
is where we develop and run tests anyway).
**Effect:** about -700 tokens (name-based scan, [guess] +/-20%).
