# B5 Trim the settings (token saver)

**Now:** 78 settings in 10 sections (`FollowerConfig.java`). Chattiness already
works as a preset for pacing. Candidates that look rarely needed [guess, by
name]: `reachAnimation` (raw animation id), `disabledGroups` (free text, now
duplicated by the Messages window), `speechDurationMs` + `readingSpeed`.

**Do:** you pick which to hide or remove; removed keys keep working if already
set (read once, then ignored).
**Done when:** settings list shorter; old configs load without errors (test).
**Note:** Voiced Dialogue reads `customOutfit` and `mirrorToChat`; keep those.

**Token effect (D8):** about -67 tokens per setting removed from the public
build (5,254 tokens / 78 settings in FollowerConfig, average). A setting can
also be kept in the full build and cut from the public one with a marker.
