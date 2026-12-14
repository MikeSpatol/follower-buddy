# T5 Use RuneLite's own code where we wrote our own (CLOSED, D9)

**Now:** some public classes redo work RuneLite may already offer:
`LiveCacheParser` 2,549, `ChatheadRenderer` 1,944, `GameFont` +
`GameFontRepository` 1,540, `GouraudRasterizer` 1,065 tokens.
**Do:** for each, check the RuneLite API (no new dependency) for an
equivalent that gives the same result in game; replace only where it is
pixel-identical or the difference is OK'd by you. Investigate before promising:
these may exist because the API lacks the exact behaviour [guess].
**Effect:** up to about -7,000 if all four went; realistic is unknown.

## Verdict (investigated 2026-12-08, javap of runelite-api/client 1.13.9)

Not viable; recommend closing T5. No API returns the same data or pixels.
- `LiveCacheParser`: `ItemComposition` has no worn-model, head-model,
  wear-position or offset getters, and `Client` has no identkit or spotanim
  definition getter. Raw `getIndexConfig()` reads, which we already do, are
  the only route. Swapping would lose outfits and graphics. Saves 0.
- `GameFont` + `GameFontRepository`: `FontManager` gives only TTF `Font`s,
  which the docs already rule out as not pixel-exact; line breaks fitted to
  480 px would move. Saves 0 without a visible regression.
- `ChatheadRenderer`: widgets take only a cache model id or a live
  player/NPC index (no `setModel(Model)`), and the follower's head is a
  composed model; the real dialog widgets only exist during a server
  conversation. Saves 0.
- `GouraudRasterizer`: `Rasterizer.rasterGouraud` exists but draws into the
  client's own frame buffer on the draw thread, not our off-screen image;
  still needs edge walking and `GameColourTable`. At best about 700-800
  tokens [guess] for a threading rework and pixel-parity risk. Not worth it.
