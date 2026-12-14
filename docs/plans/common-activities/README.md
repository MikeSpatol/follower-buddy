# Lines for the things players do most (tier 1)

**Goal:** stop the follower being silent during common play. Clue scrolls,
Slayer, 39 bosses, Varlamore and six minigames have no lines today.
Data files only: no Java in the plugin, so 0 Hub tokens, and both builds get it.

Decisions: D15 to D26 in `docs/DECISIONS.md`.

| # | Spec | New lines (about) | Needs first |
|---|------|------------------:|-------------|
| C1 | [Clue scrolls](c1-clue-scrolls.md) | 40, in | nothing |
| C2 | [Slayer](c2-slayer.md) | 28, in | nothing |
| C3 | [Bosses](c3-bosses.md) | 225 | nothing |
| C4 | [Deeper area lines](c4-area-depth.md) | 121 | nothing |
| C5 | [New places](c5-new-places.md) | 80 | nothing |
| C6 | [Talk-to](c6-talk-to.md) | 59, in | old test retired (in the same spec) |

About 553 lines. Order: C1, C2, C6, C3, C5, C4.

## How the lines sound (D22)
Three voices, mixed: the friend on the road for urgent moments, someone who
lives in Gielinor for most of the rest, the quiet observer now and then.
Limits per set, enforced by `review/check.py`:
- at most 33% are a statement then a quip, and at most 25% turn on ", and"
- at least 33% name something real from the game, checked on the wiki first
- at most 10% mention the notebook
- every line: at most 80 characters and 480 pixels wide over the head
- by hand: a line that would fit a different moment just as well is cut
These rules are in `docs/voice.md` on the work branch.

**What Mike dropped in C1 and C2 (15 of 85):** 6 of the 7 lines that name a
slayer master or Burthorpe's were dropped and the seventh reworded; place
gossip about clues (Ardougne, Draynor, Catherby, Falador) mostly stayed. So
[guess]: gossip about places and strangers lands, jokes about slayer masters
don't. (Uri and Watson, also named, were kept.) C6 has a planned topic on slayer
masters: ask before writing it.

## Every spec, the same way
1. Draft the lines by the section above, then `docs/voice.md`.
2. Add them to `review/lines.json`, run `review/check.py`, and republish the one
   private review page, which has a tab per spec (D17):
   https://claude.ai/artifact/C6bnkiQEa5ucK87MqW8Mjs
3. Only approved lines go into the data files, one commit per spec. If approved
   wording has to change, put options on the page with `review/pick.py` (it reads
   `pick.json`); never change it without asking.
4. Checks:
   - the spec's own test, fed the game's real wording, names and regions
   - `runTargetAudit` and `runAudit` (tools/cache-dumper) show nothing new dead
   - `python tools/lines.py`, then both builds' tests pass
   - `hub_count` is unchanged
5. The README's test counts and `docs/lines.md` are updated in the same commit.

After the last spec: re-measure the talk rate and play one idle and one combat
session (testing-strategy.md, corpus change row).

**Branch:** `feat/common-activities`, cut from `feat/quiet-and-mute` (5f3de7d).
Nothing is pushed.

## Out of scope
Tier 2 and 3 of the brainstorm, B1 and B4, new settings or groups, chronicle
pages for the new bosses, and the 40 or so other places with verified ids
(listed at the end of C5).
