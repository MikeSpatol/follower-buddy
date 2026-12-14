# B3 Hold lines while typing or at a PIN

**Now:** speech waits for cutscenes, an open NPC dialogue, and the Mute
settings (`SpeechEngine.blockedBy`, `java:735-790`). Nothing holds it while the
player types in the chatbox or at the bank PIN [unverified: no grep hits].

**Do:** add those as gates in `blockedBy`, holding (not dropping) occasion
lines like the cutscene gate does.
**Decided (D6):** chat typing, bank PIN, Grand Exchange search, world map
open. How each is detected (varbit, widget) is [unverified] until the spec is
built; check against the RuneLite API, not by guess.
**Done when:** each gate has a test; nothing new appears in the config unless
you want a toggle.

**Token cost (D8):** see the plan README; it lands only once savings cover it.
