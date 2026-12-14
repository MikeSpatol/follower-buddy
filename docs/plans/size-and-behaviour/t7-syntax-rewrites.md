# T7 Two more safe public-build rewrites

Same kind as the existing `export_rewrites` in `make_public.py`: applied to the
generated public tree only, so the full source keeps them and javac still
checks the full build.
- Drop `final` on parameters and locals: 312 in the public tree, about -330
  tokens. Java 8+ treats them as effectively final, so lambdas and inner
  classes still compile; compiled classes identical. `static final`
  constants stay (switch labels and annotations need them).
- Drop `@Override`: 66, about -141 tokens. Only a compile-time check, and the
  full build keeps it.
**Effect:** about -470. **Done when:** public tests pass and the count drops.
