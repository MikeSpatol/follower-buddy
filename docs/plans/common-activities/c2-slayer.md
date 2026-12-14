# C2 Slayer

**Now:** nothing for a finished task, a streak or a superior.

**Triggers (verified in RuneLite's Slayer plugin and its tests):**
- `<col=ef1020>You've completed </col>9 tasks <col=ef1020>and received </col>10 points...`
- variants: `1 task` (singular), `9 Wilderness tasks`, `at least </col>16,000 tasks`
- `A superior foe has appeared...` (exact)

The wording is from the 1.8.0 version of that plugin; today's version reads
the task from game variables instead. Confirm once in game with
`::follower chatwatch` before merging.

**Trap:** the colour tag sits between "completed" and the number. A plain
`contains` never fires. "You've completed an easy combat task" must not match.

**Rules** (group `reactions`)
| id | when | lines |
|----|------|------:|
| slayer-task-done | any completed task | 12 |
| slayer-task-done-wild | Wilderness variant | 5 |
| slayer-streak | count is 50, 100, 250, 500 or 1,000 | 8 |
| slayer-first | count is 1 (also after a streak reset, so never "your first") | 4 |
| slayer-superior | superior message, high priority, 5 min cooldown | 12 |

The superior line only repeats what the game just said, so it gives no
information the player lacks.

**Done when:** a test feeds every variant above and the right rule answers; the
combat task message sets off none of them.
**Out of scope:** naming the monster, points advice, reminders to get a task.

**Status 2026-12-11:** 41 lines drafted (`review/lines.json`), waiting on the
review page. Task 10 gets the ordinary line: the streak jokes are too big for it.

**Status 2026-12-12:** round 2, all lines rewritten in the mixed voice (D22).

**Status 2026-12-12:** approved and committed as 6ffd3ef (D23, D24): 28 lines in 4 rules; slayer-first was dropped.
Still to do: confirm the message wording and chat type once in the real game.
