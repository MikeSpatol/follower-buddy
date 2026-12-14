# T3 Move long user-facing text into strings.properties

**Now:** 80 string literals of 10+ word-pieces sit in Java outside
`FollowerConfig` (config text must stay: annotations need constants). The bot
counts them; `strings.properties` (a resource, not counted) already exists.
**Do:** move each such literal to a key and look it up with the existing
strings helper [unverified: confirm the helper's name before building].
**Effect:** about -650 tokens net (measured: literal tokens minus about 6 for
each lookup).
**Done when:** text unchanged in game; public tests pass; count recorded.
