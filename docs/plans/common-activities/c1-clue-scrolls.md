# C1 Clue scrolls

**Now:** no rule mentions Treasure Trails.

**Trigger (verified):** RuneLite's own test holds the game's message:
`<col=3300ff>You have completed 2,823 medium Treasure Trails</col>`.
Colour tags reach our rules unstripped, so match with a regex, GAMEMESSAGE or
accept it only from the game's own chat types
(GAMEMESSAGE or SPAM; which one is not confirmed yet).

**Rules** (group `reactions`)
| id | when | lines |
|----|------|------:|
| clue-done | `You have completed [\d,]+ (beginner\|easy\|medium)` | 10 |
| clue-done-hard | same, `(hard\|elite)` | 8 |
| clue-done-master | same, `master` | 6 |
| clue-first | count is exactly 1 | 4 |
| clue-round | count is 50, 100, 250, 500 or 1,000 | 6 |
| clue-casket | inventoryHas 23245, 20546, 20545, 20544, 20543, 19836 (unopened caskets), 60 min cooldown, 1% a tick | 10 |

First and round beat the plain ones (higher priority). Lines can't name the
number: a chat rule has no `{count}`.

**Done when:** a test feeds the tagged message for every tier and for 1, 100
and 2,823, and the right rule answers each time; ordinary chat that mentions
Treasure Trails from another player does not set it off.
**Out of scope:** reacting to what the casket held, or helping with a step.

**Status 2026-12-11:** 44 lines drafted (`review/lines.json`), waiting on the
review page. The message comes when the casket is opened [guess], so no line
talks about what was in it.

**Status 2026-12-12:** round 2, all lines rewritten in the mixed voice (D22).

**Status 2026-12-12:** approved and committed as 6ffd3ef (D23, D24): 40 lines in 6 rules.
Still to do: confirm the message wording and chat type once in the real game.
