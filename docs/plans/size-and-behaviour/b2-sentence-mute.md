# B2 Mute a single sentence

**Now:** a whole rule can be silenced (Messages window checkbox,
`PhrasesDialog.java:296`; `disabledGroups` config; `"enabled": false`). One
sentence inside a rule's `say` list cannot.

**Do:** let the player mute the line just said, stored as a list of sentence
hashes in config (no new files); the picker skips muted sentences; a rule with
every line muted stays silent.
**Decided (D5): both.** Considered: a right-click "Don't say that" on the
follower right after it speaks, a button in the Messages window, or both. One
new menu-entry label is the only new text.
**Done when:** muted sentences never repeat, survive restart, and are undone by
an "Unmute all" option; tests cover the picker skip.

**Token cost (D8):** see the plan README; it lands only once savings cover it.
