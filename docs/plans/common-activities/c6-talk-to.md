# C6 More to say in Talk-to

**Now:** 84 entries, 4 jokes. Players asking first is the kind of talk the
companion research rates highest.

**Do** (all in `talk.json`)
1. **Jokes:** 4 to 20, two lines each. The code already picks one at random and
   never the same twice running.
2. **Stories:** "Tell me a story." opens a menu of 4 tales, 3 pages each.
3. **Opinions:** "What do you make of the world?" opens a menu: banks, the Wilderness,
   adventurers, the gods. 2 pages each.
4. **Being a scribe:** 3 topics under the existing "Who are you, exactly?"
   branch: the notebook, the rival ledger at the bank, why it writes it all.

**Menus:** the "Let's just talk" menu is full at 5 options. "Seen anything
interesting?", "What do you think of my outfit?" and "Any advice?" move one
level down behind "Ask about something else.", which frees room for Stories and
Opinions. Every menu keeps a way back.

**Old test (D18):** delete `TalkScriptEquivalenceTest` and `OldTalk`. They
prove the script equals the pre-file Java, which any new joke breaks.
`TalkScriptTest` stays: options match what the player says, no dead ends, no
unreachable entries, length, glyphs.

**Limits:** stories are fixed, not random (random needs code). Lines can't react
to days together (that is idea 11, about +25 tokens).

**Done when:** `TalkScriptTest` passes in both builds with a new check that no
menu has more than 5 options and the joke pool has no duplicates; every new
topic is opened once in game.
**Out of scope:** topics that unlock over time, the full build's gift branch.

**Status 2026-12-12:** round 4 of the review page: 20 jokes (16 planned), 6
stories and 6 opinions (4 of each fit a menu), 3 scribe topics and 4 short
answers. Drafts in `review/talk-draft.json`, checked and built by
`review/talk.py`. Adventurers replace Slayer masters because Mike dropped nearly
every Slayer master line (my default). New backstory to approve: the follower's
mother, and the scribe who taught it. Nothing is in `talk.json` yet.

**Status 2026-12-12, round 5:** Mike asked for the set to sound "more human and
literary", before marking any of round 4. All 39 rewritten. What was wrong: every
piece ended on a neat punchline, pages ran to similar lengths, and many leaned on
"I asked him, he said". `review/talk.py` now limits the habits it can
count ("I asked", "once", "a man I know", equal story lengths).

**Status 2026-12-12, round 6:** Mike: "some of these lines dont feel like
something a human would say". Round 5 was written to be admired. All 39 redone in
plain speech, same ideas. The test for a line: would you say it to a friend on a
walk, with no effort to work out what it means? `talk.py` flags a few stagey
phrases, but that test is done by hand.

**Status 2026-12-12:** approved (D25, D26), committed as 2cddf81: 12 new
jokes (16 in all), 4 stories, 4 opinions, 3 scribe topics, 59 new pages. The
old small talk sits behind "Let me ask you something else." `OldTalk` and
`TalkScriptEquivalenceTest` are gone; `TalkScriptTest` gained the five-option
and joke-pool checks. Still to do: open every new topic once in game.
