# Hub token plan (rewritten 2026-12-08)

Goal (D8): keep the public build under the Plugin Hub bot's token count, so
updates keep getting automatic review. The bot counts main code only;
comments, resources, tests and README are excluded. Limit 200,000; our budget
190,000 (margin for counter error). Download or disk size does not matter.

Where we stand (measured 2026-12-08, rough counter calibrated on the 1.5.0
public commit c452c21 = 188,980 by the old replica, so [guess] within a few %):
- 1.5.4 public (`origin/master`): about **189,800**. About 200 under our
  budget, about 10,200 under the limit.
- Biggest files: FollowerPlugin 33.2k, FollowerEntity 21.7k,
  SkillingController 17.1k, FollowerPanel 9.7k, TriggerContext 9.6k,
  SpeechEngine 8.7k, FollowerConfig 5.3k.
- Text strings are 5.3% (about 10,100); FollowerConfig holds 2,450 of them.
  Hard-coded number tables are already gone (0.2%).

Rule for every spec: state its token effect. A behaviour spec may only land
when savings already landed cover it.

## Token savers (do first)

Result 2026-12-08 on branch `chore/hub-token-savers`: 189,765 -> **188,010**
(-1,755), 1,990 under budget. Public tests 1772 pass, full tests 2446 pass.

| # | Spec | Effect on the count |
|---|------|---------------------|
| T1 | [Bring back the Hub counter](t1-hub-counter.md) | done `a5f3a6a`: budget check runs again |
| T2 | [Sweep dead code from the public build](t2-dead-code.md) | done, nothing safe to cut (one 25-token orphan skipped as risky) |
| B5 | [Trim the settings](b5-settings-trim.md) | done `d59024e`: -1,007 (14 settings, D11) |
| T3 | [Long text into strings.properties](t3-text-to-strings.md) | done `993b91d`: -95 (49 texts; few long literals left) |
| T4 | [Test-only hooks out of the public build](t4-test-hooks.md) | done `967cda6`: -504 |
| T7 | [Drop final on params/locals and @Override (public build)](t7-syntax-rewrites.md) | done `5c9968c`: -149 (earlier rewrites had already removed most finals) |
| T8 | [Drop needless this. (public build)](t8-this-qualifier.md) | closed (D10): risky |
| T9 | [Fewer small files](t9-fewer-files.md) | closed (D10): risky |
| T5 | [Use RuneLite's own code where we wrote our own](t5-runelite-apis.md) | closed (D9): not viable |
| T6 | [More features full-build only (your call)](t6-full-only-features.md) | -2,400 to -18,400 per feature |

Ruled out by the Hub's rules or their spirit ("If it is difficult for us to
ensure the plugin isn't against the rules we will not merge it", plugin-hub
README): squeezing code to be harder to read (one-letter names and similar),
logic moved into script-like resources or loaded at run time, and new
third-party libraries to replace our code (each needs manual hash
verification, which the README says slows review). Duplicate code is already
gone: 3 repeated 8-line blocks, about 26 tokens.

Also checked and kept: settings `position` numbers (RuneLite sorts settings by
position then name, so dropping them reorders the menu), `static final`
constants (switch labels and annotations need them), the remaining warn and
error logs (36; players' bug reports depend on them), and the condition
switch (already compact; pure event types already live in
`event-conditions.properties`).

## Behaviour (paid for by the savers)

| # | Spec | Cost [guess] |
|---|------|--------------|
| B1 | [Remember recent lines across restarts](b1-recent-lines-persist.md) | +150 to 300 |
| B3 | [Hold lines while typing, PIN, GE search, world map](b3-quiet-gates.md) | +150 to 250 |
| B2 | [Mute a single sentence](b2-sentence-mute.md) | +400 to 700 |
| B4 | [Only check rules that can fire](b4-rule-index.md) | +300 to 600; measure CPU first, may be dropped |

## Closed
- S1 1.4.0 merge base: skipped (D7); the file is a resource and does not count.
- S2 font out of the public build: done (`f23d29c`, branch
  `chore/drop-unused-font`); 0 tokens, smaller jar only.
- Dropped (D3): minify JSON, emote reactions, overhead timing.

Order: T1, T7, T4, T3, B5, T2; T6 only on your pick. No risky
consolidations (D10). Behaviour B1, B3, B2, B4 as savings allow.
