# B4 Only check rules that can fire

**Now:** every tick and event, `dispatch` asks every enabled rule (623 in
`default-phrases.json`) whether it matches (`SpeechEngine.java:~975-1010`); no
index by event type seen [guess].

**Do:** first measure (time `dispatch` over a 10-minute session in the dev
client). Only if it is a real cost, group rules by the event types their
conditions can match and check just that group.
**Done when:** same lines fire in the soak/fuzzer tests before and after;
measured time per tick drops.
**Out of scope:** changing rule semantics.

**Token cost (D8):** see the plan README; it lands only once savings cover it.
