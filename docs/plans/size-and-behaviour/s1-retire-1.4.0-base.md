# S1 Retire the 1.4.0 merge base

**Now:** `seen/1.4.0-phrases.json` (362 KB raw, 78 KB gzip) and
`seen/1.4.0-dialogs.json` ship in every jar. They are used only by
`unrecordedBase` (`RuleLoader.java:246`, `DialogLoader.java:89`) for a player
file that has no recorded base: one written by 1.3.0 or 1.4.0 on a single start
and never merged since. Without it, the merge guesses, and lines that player
deleted can come back.

**Decided: option B (D4).** Options considered:
- A. Delete both files and the two `unrecordedBase` bodies (return null). Risk:
  only players whose file has sat unmerged since 1.4.0 (September) [guess: very
  few] see deleted lines return once.
- B. Keep the safety, shrink the file: store per rule only `id`, `say`, and a
  short hash of the rest, which is all `sameOutsideLines` needs. Estimated half
  the size [guess].

**Done when:** jar no longer carries the file (A) or carries the smaller one
(B); `MergingLoader` tests still pass; a test covers a file with no record.
**Out of scope:** changing how recorded files merge.
