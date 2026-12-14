# B1 Remember recent lines across restarts

**Now:** the engine avoids the last 12 lines said (`noteRecentLine`,
`SpeechEngine.java:272-304`) and keeps per-rule shuffle bags and cooldowns.
These survive logout and hop, but live only in memory [guess: lost when
RuneLite restarts], so a fresh start can repeat yesterday's last lines.

**Do:** save the 12-line window (and, if cheap, the cooldown times) to the
profile config on shutdown/logout, restore on login for the same account;
cleared by Forget everything and on another account, as today.
**Done when:** a test restarts the engine from saved state and the window is
honoured; the persisted field is covered per the testing-strategy table.
**Out of scope:** changing how lines are picked.

**Token cost (D8):** see the plan README; it lands only once savings cover it.
