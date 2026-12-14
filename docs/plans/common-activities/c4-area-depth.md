# C4 Deeper area lines

**Status:** parked for a later release (D43). Lines approved (D42) and built on
branch `feat/area-depth`; not in this release.

**Now:** 55 main area rules hold 156 lines. 48 of them have only 2 or 3 lines
and can come back every 30 minutes. (The busy towns already have 4 to 6.)

**Do:** bring each to at least 5 lines: 121 new lines. Triggers, cooldowns and
existing lines stay as they are.

**Done when:** a lint fails the build if a main `area-` rule has fewer than 5
lines; no sentence is shared between rules (existing lint).
**Why last:** it fixes repetition rather than silence, and C5's new places
follow the same 5-line floor from the start.
**Out of scope:** the 24 other rules in the area group (one-off quest moments).
