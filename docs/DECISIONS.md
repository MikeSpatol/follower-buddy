# Decisions

- D1 2026-12-08 (REPLACED by D8): "Without adding to the token size" meant no
  growth in what players download.
- D2 2026-12-08: Plan both the size cuts and the behaviour ideas. Why: Mike,
  "both of those ideas should be planned". Plan: docs/plans/size-and-behaviour/.
- D3 2026-12-08: Drop minify JSON, emote reactions and overhead timing from the
  plan. Why: already in the plugin, or about 12 KB saved at the cost of the
  player's readable phrases.json. Mike confirmed.
- D4 2026-12-08: S1 shrinks the 1.4.0 merge base instead of deleting it. Why:
  Mike chose to keep the safety for players with unrecorded files.
- D5 2026-12-08: B2 mute control lives in both places: right-click "Don't say
  that" after a line, and a list in the Messages window to undo.
- D6 2026-12-08: B3 holds lines while typing in chat, at the bank PIN, in the
  Grand Exchange search, and while the world map is open.

- D7 2026-12-08: Skip S1 (the 1.4.0 merge base). Why: its JSON is a resource,
  which the Hub token scan does not count; only ~280 rough code tokens at stake.
- D8 2026-12-08: The goal of the plan is the Plugin Hub bot's token count (main
  code only; comments, resources, tests and README excluded; 200k limit for
  automatic review, our budget 190k), NOT download or disk size. Every spec is
  judged by its effect on that count; behaviour ideas must be paid for by
  savings. Replaces D1. Why: Mike, "the whole goal right now of saving space is
  more so for that github token scan".
- D9 2026-12-08: Close T5 (replace our renderer, fonts and cache parser with
  RuneLite API code). Why: investigated, no API gives the same data or pixels;
  the one partial option (Gouraud fill) risks pixel parity for 700-800 tokens.
  Mike: "close t5".
- D10 2026-12-08: No risky consolidations. T8 (drop this.) and T9 (merge small
  files) are closed; only rewrites that leave compiled behaviour identical or
  are checked by tests go ahead (T7, T4, T3, T2, B5). Mike: "dont do any
  consolidations that are risky".
- D11 2026-12-08: B5 cuts from the public build only: the 13 raw
  animation/graphic id settings (I first said 15; the list has 13: shield
  summon/channel/finish, arrival, rest
  and reach poses) and the free-text disabledGroups box. Hub players get the
  defaults; the full build keeps all. Mike's pick.
- D12 2026-12-08: T6 (features full-build only): no pick given, so no
  features are cut. Ask again only if the count needs more.
- D13 2026-12-09: Build B2 in full: right-click "Don't say that" after a line
  plus a Muted lines list (Unmute, Unmute all) in the Messages window. Mutes
  are stored as the rule's sentence text in profile config and survive Forget
  everything (my default; Mike did not pick). Mike: "do both versions".
- D14 2026-12-09: Build B3 now (hold lines while typing in chat, at the bank
  PIN, in the GE search, with the world map open; D6). Both go on
  feat/quiet-and-mute, cut from release/1.5.5.
- D15 2026-12-11: Plan tier 1 of the feature brainstorm as six specs in
  `docs/plans/common-activities/`: clue scrolls, Slayer, bosses, deeper area
  lines, new places, Talk-to. Data files only, 0 Hub tokens. Mike: "plan tier 1".
- D16 2026-12-11: All missing bosses get lines, 6 each, raid rooms and Barrows
  brothers included. Mike's pick. The exact list is 39 names; bosses that appear
  together share a rule with 10 lines (my default), so 36 rules, about 225 lines.
- D17 2026-12-11: New lines are approved on one private review page per spec
  (keep, change or drop per line) before they go in. Mike's pick.
- D18 2026-12-11: Retire `TalkScriptEquivalenceTest` and `OldTalk`; their job,
  proving the move to talk.json changed nothing, is done. `TalkScriptTest`
  stays. Mike's pick.
- D19 2026-12-11: Talk-to gets more jokes, stories, opinions and being a scribe.
  Mike picked all four.
- D20 2026-12-11 (my default, not asked): clue and Slayer finishes always get a
  line, subject to the normal gaps between lines; an unopened casket is a 30%
  chance, at most hourly.
- D21 2026-12-11 (my default, not asked): work goes on `feat/common-activities`,
  cut from `feat/quiet-and-mute`; nothing is pushed, and which release carries
  it is open.
- D22 2026-12-12: New follower lines use a mix of three voices: the friend on
  the road (plain speech, urgent moments), someone who lives in Gielinor
  (names, places, gossip; most of the rest) and the quiet observer (now and
  then). This gives the follower people it has met or heard about, which is new
  backstory. Replaces the round 1 drafts. Why: Mike, "most of these lines feel
  very AI". Mike: "yes, the mix".
- D23 2026-12-12: Clue scroll and Slayer lines approved on the review page: 69
  kept, 1 reworded, 15 dropped, so 70 go in as 10 rules. All four "task one of
  a streak" lines were dropped, so that rule is gone and task one gets an
  ordinary line. Mike: "yes, both reviewed".
- D24 2026-12-12: 14 of those 70 lines were too wide to show over the follower's
  head. Mike picked the final wording on the review page: 11 shorter versions, 1
  written by Mike and 2 dropped, so 68 lines go in. Mike: "yes, all picked".
  The casket line's 30% in D20 became 1%: the chance is rolled every tick, so
  that is about a minute in the bag, still at most hourly.
- D25 2026-12-12: Talk-to lines approved after three rounds. Round 5 answered
  "more human and literary", round 6 answered "some of these lines dont feel
  like something a human would say" by going to plain speech. Kept: 11 jokes
  (one reworded by Mike), 5 stories, 5 opinions, all 3 scribe topics and the 4
  short answers. Dropped: 9 jokes, the king's trees story, the Wilderness
  opinion. Mike: "Good, all reviewed".
- D26 2026-12-12: A menu holds five options, so the short story (Aris and the
  coin) joins the joke pool (Mike: "Make it a joke") and the gods opinion is left
  out (Mike: "The gods"). Every new menu's way out is "Back to business.", which
  returns to the main menu like the other sub-menus (my default, not asked).
- D27 2026-12-12: C3 boss lines come in three moments instead of all at the
  spawn: when the boss appears, in the fight, and after the kill, each its own
  rule with a 60 min cooldown. 8 lines per boss: 4 on sight (2 for a boss the
  follower has never seen die, 2 once it has seen it die 10 or more times, by
  its own kill count), 2 in the fight, 2 after the kill. About 300 lines.
  Replaces the spec's 6 lines on sight. Why: Mike asked how to make the lines
  "feel more natural and human"; a person reacts to what just happened. Mike:
  "8: 4 / 2 / 2".
- D28 2026-12-12: The fight line's cue is a hit of 15 or more on the player
  while that boss is in view, and it speaks on half of those chances. Mike: "A
  big hit on you", "Half the time".
- D29 2026-12-12: The 224 round 2 boss lines are a reference only. All three
  moments are written fresh. Mike: "Start fresh".
- D30 2026-12-12: The shared rules (Royal Titans, Dagannoth Kings) get 12 lines
  per boss group: 6 on sight (3 and 3), 3 in the fight, 3 after the kill. My
  default, not asked.
- D31 2026-12-12: The "seen it before" sight lines start after the first kill
  the follower has seen, not the tenth, so no kill count leaves the boss
  unremarked. Replaces the "10 or more" in D27. Mike: "From the first kill".
- D32 2026-12-13: All 296 round 3 boss lines approved as written. Mike: "I
  accept all of these lines". Defaults that go in with them, mine, not asked:
  Tempoross is subdued and the Gemstone Crab digs away, so neither dies in
  front of the follower. For those two the first-meeting pair is said once
  ever and the seen pair from the next day on (the rule lints don't let a
  stage share its opener's day). Tempoross's last pair plays on the game's
  "subdued" count message; the crab's on its kill or its burrow message, since
  the lints forbid listening for despawns [unverified which the game sends].
  Fight lines are occasions, like every boss line. The after-kill line takes the generic celebration's
  place for that kill and keeps its memory mark and mood lift, but not the
  dance, since some of the lines are quiet.
- D33 2026-12-13: C3 boss lines checked in game on ZeebosZone, one Barrows run
  and Tombs of Amascut, and kept as built (commit 20ce1a4). Mike: "tested this
  in barrows and TOA and it looks good". Still unseen in game: the Gemstone
  Crab, Tempoross, Vespula and the Doom of Mokhaiotl.
- D34 2026-12-13: C5 open items settled from the game cache and the wiki, my
  defaults, not asked. Auburnvale also takes region 5684: the wiki's map centre
  for the town is there and the map labels nothing else in it. Aldarin keeps
  5421 only (east is Villa Lucens, north is unlabelled) and the Tlati
  Rainforest 5168 only (west is the Crypt of Tonali). Mahogany Homes keeps all
  four contractors: both "Amy" ids are the same NPC on the wiki, and Marlo,
  Ellie and Angelo clash with nothing. The instanced places get
  `anyLoadedRegion` as the spec says, to be tried in game before they ship.
- D35 2026-12-13: C5 round 1 drafted, my defaults, not asked: 77 lines in
  `docs/plans/common-activities/review/places-c5.json`, on the review page
  (version 10). Last Man Standing keeps region 12600 as the spec says, so its
  lines may also play in the east half of Ferox Enclave; flagged on the page.
  Mahogany Homes lines don't assume an earlier job, since a contractor can be
  seen before any. check.py now also counts lines per place (`want`) and fails
  a region that another area rule already answers.
- D36 2026-12-13: Mike accepted all 77 C5 lines ("all of these lines look
  good"). They go in as drafted in `places-c5.json`.
- D37 2026-12-13: How the C5 places listen, my default, not asked.
  `anyLoadedRegion` reads every loaded map region, and outside an instance that
  includes the regions next door. So the Fortis Colosseum uses the tile you
  stand on (its surface region 7216 borders Civitas; you hear it on arrival in
  the lobby, not inside the fight), and Last Man Standing drops 12600, which the
  map also labels Ferox Enclave, keeping only the islands. Soul Wars, Giants'
  Foundry, the Hallowed Sepulchre and the LMS islands keep `anyLoadedRegion`:
  no other place rule is within a region of them, and a test now fails if one
  ever is. Whether they are heard inside the instance is still to try in game.
- D38 2026-12-13: Mike tried the Giants' Foundry in game and the place line
  played ("i tested giant foundry and it passed"), so `anyLoadedRegion` works
  there. Soul Wars, the Hallowed Sepulchre and the LMS islands are not tried
  yet. Whether the Foundry is itself an instance is [guess], so this does not
  yet prove the other three.
- D39 2026-12-14: The plan docs (`docs/plans/`) and this log move to
  `feat/common-activities` and stay out of the public build (Mike: "Yes, keep
  private"). That branch descends from `feat/quiet-and-mute`, so both plans
  belong on it. The public manifest's exclude list now names both paths.
- D40 2026-12-14: C4 recount after C5, my reading, not asked. "Main area rules"
  are the 70 `area-` ids; the other 24 in the group (quest moments, likes and
  dislikes, return visits, the Wilderness crossing) stay out, as the spec says.
  50 are under 5 lines (23 with 2, 25 with 3, 2 with 4), so 121 new lines: the
  spec's numbers still hold, since every C5 place shipped with 5 or more.
- D41 2026-12-14: C4 round 1 drafted, my defaults, not asked: 121 lines in
  `docs/plans/common-activities/review/places-c4.json`, on the review page
  (version 11). Each place gets exactly enough to reach 5; triggers, cooldowns
  and current lines unchanged. check.py now takes `adds` rules: the id must
  already ship, the total must reach 5, and the page shows the current lines.
  The Warriors' Guild line names no door guard (Ghommal is replaced after While
  Guthix Sleeps), and the God Wars lines leave out the dying knight, who dies
  once you take his notes.
- D42 2026-12-14: Mike accepted all 121 C4 lines ("all of those lines look
  good"). They go in as drafted in `places-c4.json`, added after each place's
  current lines, with a lint that keeps every `area-` place rule at 5 or more.
- D43 2026-12-14: C4 is skipped for this release (Mike: "lets skip deeper lines
  for this release"). The approved lines, the 5-line lint, the line book and
  README counts are parked on branch `feat/area-depth`, cut from
  `feat/common-activities`; the release branch keeps only the draft, this log
  and the check.py change, so the plugin ships without C4.
- D44 2026-12-15: LMS tried in game. `area-last-man-standing` matched inside
  the instance (raw region 53743), so `anyLoadedRegion` sees through it, but
  the line was held by the gap 25 s after another line and, having one chance,
  was dropped. Mike: "Leave it as is", so no `waits` flag; it plays when the
  gap allows. Soul Wars and the Sepulchre are still untried.
- D45 2026-12-15: Mike checked everything left untested in game and it looks
  good ("the test for 1 look good"; "All of item 1"): Soul Wars and the
  Hallowed Sepulchre; Gemstone Crab, Tempoross, Vespula and Doom of Mokhaiotl;
  clue and Slayer triggers, "Don't say that", the quiet moments and the
  Talk-to topics. The transcript shows the Soul Wars line (16:03, region
  8748); the rest is Mike's report.
- D46 2026-12-15: Smoke step 5 failed for Mike: walking out of sight of a
  parked follower snapped it back. Cause: the 40-tile stay leash
  (`FollowerEntity.STAY_LEASH`, unchanged since the first commit); with a
  120-tile draw distance the follower stays in view past 40. Mike: "Keep 40,
  reword step", so the step now says walk 15 to 30 tiles away. Stay that holds
  past the loaded map is left for a later release.
- D47 2026-12-15: Step 5 re-run on the full build with the transcript, at
  Minimal chattiness (45 s gap). The reunion was detected (`stay-reunion` held
  18:20:55) but `stay-start`, `stay-reunion` and `comforted` were all held by
  the gap after the login greeting (18:20:21) and, having one chance, dropped.
  Option offered: make the three occasions (8 s gap). Mike: "Leave as is", so
  Minimal stays strict and step 5 now says to leave a quiet minute. Step 2
  passed (Mike's report; mood-low-idle and mood-high-idle matched after the
  mood commands).
- D48 2026-12-15: Boss cheers repeated in Mike's 40-minute boss fight (16:35
  to 17:11, r6556): `combat-cheer-boss` said 54 times, 23 of the session's 24
  repeats within a dozen. Cause: 5 of its 12 lines had reached the wear limit
  (`SpeechRule.TIRED_AFTER`, 20 sayings) and stood aside, so 7 lines cycled;
  the 5 were never said. Probe on the real picker, average repeats in that
  fight: now 14.3; keep 12 in play 0.0; 12 more lines 0.9; cooldown doubled
  3.3. Mike chose doubling the cooldown (45 s to 90 s), in 1.5.5.
  `ShadowedRulesTest.aBossFightHasOneCheerNotTwo` now holds 90 s between
  cheers. The wear shrink itself is unchanged and can do the same to other
  busy rules.
- D49 2026-12-15: Release sessions accepted as they are (Mike: "Good enough,
  move on"): combat baseline at the 45 s cheer, idle away from the keys, no
  clean step 5 pass and no at-the-keys idle session. Next: the 1.5.5 version
  bump, release notes and Hub PR text.
