# C3 Bosses with no lines

**Trigger:** `npcSpawn` by exact name, as the 50 existing bosses do. All 39
names below are in the game cache (checked 2026-12-11 with `runTargetAudit`).

| Batch | Names |
|-------|-------|
| World (17) | Tempoross, Hespori, Branda the Fire Queen, Eldric the Ice King, Blood Moon, Blue Moon, Eclipse Moon, Doom of Mokhaiotl, Dagannoth Rex, Dagannoth Prime, Dagannoth Supreme, Tormented Demon, Gemstone Crab, Shellbane Gryphon, Maggot King, The Mimic, Deranged Archaeologist |
| Barrows (6) | Ahrim the Blighted, Dharok the Wretched, Guthan the Infested, Karil the Tainted, Torag the Corrupted, Verac the Defiled |
| Chambers of Xeric (7) | Tekton, Vasa Nistirio, Vanguard, Vespula, Muttadile, Ice demon, Skeletal Mystic |
| Theatre of Blood (5) | The Maiden of Sugadinti, Pestilent Bloat, Nylocas Vasilias, Sotetseg, Xarpus |
| Tombs of Amascut (4) | Akkha, Ba-Ba, Kephri, Zebak |

**Do**
- Group `boss`, priority 90, 60 min cooldown, like the others. Lines per boss:
  see Three moments below (D27).
- Bosses that appear together share one rule, or they would all speak at once:
  Branda with Eldric, and the three Dagannoth Kings. 12 lines each (D30).
  36 bosses or boss groups, 4 rules each (sight is two: never seen one die,
  seen one die): 144 rules, 296 lines.
- Facts in a line are checked against the wiki first. Anything that can't be
  checked is cut. Advice stays at the level of the existing lines.

**Done when:** the target audit shows 0 dead names; a test spawns each name and
the right rule answers; the three Kings spawning in one tick give one line.
**Check in game:** one Barrows run and one raid, for how often it talks. Done
2026-12-13, Barrows and Tombs of Amascut (D33).
**Out of scope:** chronicle pages, portraits, boss names in `lists.properties`.

## Three moments (D27 to D30, 2026-12-12)

Why: round 2 said everything at the spawn, so every line had to be a remark
about a boss that has not done anything yet. Mike asked how to make it "feel
more natural and human". A person reacts to what happens and remembers what
happened last time.

Each boss gets up to three rules instead of one. All use conditions the plugin
already has, and all are in the public build (checked against the
`public:cut` markers in `Condition.java`).

| Moment | Trigger | Lines | Cooldown |
|--------|---------|-------|----------|
| On sight | `npcSpawn` names [boss] | 4 (shared: 6) | 60 min |
| In the fight | `all`: `damageTaken` minimum 15, `npcNearby` names [boss] within 12 visible, `chance` 50 (D28) | 2 (shared: 3) | 60 min |
| After the kill | `npcKill` names [boss] | 2 (shared: 3) | 60 min |

**Remembering the boss.** The follower already keeps its own lifetime count of
every NPC killed in front of it, `kill:<name in lower case>`
(`FollowerPlugin.java:10233`), not split by session. So:
- On sight, `tally` of `kill:<name>` maximum 0 means it has never seen this one
  die: 2 first-meeting lines. Minimum 1 means it has seen this one die
  before: 2 lines (D27, D31).
- After the kill, the `npcKill` count is that same number, so count 1 is the
  first one it saw.

The game's own kill count (`killCount`) is not used: the raid bosses and the
Barrows brothers have none of their own (the game counts the raid or the
chest), and the follower's count covers all 39.

**How it sits with the lines already there**
- A rule in group `boss` makes its names count as named bosses, so the generic
  `kill-boss-celebrate` ("YES! You did it!", priority 70) starts covering these
  39 too. The after-kill rule (90) outranks it; while that rests for its hour,
  the generic line speaks. Same for `big-hit-taken` (60) in the fight.
- `combat-start-boss`, `combat-cheer-boss` and the `kill-count-*` lines carry
  on as they do for the 50 bosses that already have lines.
- Shared rules stay shared in every moment (Titans, Kings). A King dying fires
  the Kings' after-kill rule; the hour's cooldown keeps it to one line.

**May not fire** (checked in game 2026-12-15, looks good per Mike, D45): Tempoross is subdued rather than
killed, so `npcKill` may never fire for it; the same may hold for the Gemstone
Crab and Hespori. If so, that boss's after-kill line moves to `killCount` with
its name, or it keeps sight lines only. As built (D32): Tempoross answers its
"subdued" count; the Gemstone Crab, which burrows rather than dies, answers
`npcKill` or its burrow message (no despawn listeners allowed). Neither dies in
front of the follower, so their first-meeting pair is `once` and their seen
pair counts from the next day (`daysSinceSaid` minimum 1).

**Lines.** All written fresh; round 2's 224 are a reference only (D29). Every
line passes `check.py` (talk-don't-guide set
limits, facts on the wiki). New checks: each rule's moment matches its
trigger, the line counts per moment, and no after-kill line before a kill.

**Done when (adds to the above):** a test drives each boss through sight, a
15 hit beside it and its death, and the right rule answers each; tally 0 and
tally 1 pick the right sight lines; the Kings in one tick still give one line.
