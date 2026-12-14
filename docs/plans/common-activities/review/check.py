"""Checks the draft lines the way the plugin's own lints will, then writes the
review page. Usage: python check.py <default-phrases.json> <out.html> [draft.json] [wiki-dir]
wiki-dir holds <page>.txt wikitext; each rule's "facts" [page, regex] must match it."""
import html, json, re, sys, os
here = os.path.dirname(os.path.abspath(__file__))
data = json.load(open(sys.argv[3] if len(sys.argv) > 3 else os.path.join(here, "lines.json"), encoding="utf-8"))
shipped = json.load(open(sys.argv[1], encoding="utf-8"))["rules"]
norm = lambda s: re.sub(r"[^a-z0-9 ]", "", s.lower()).strip()
used = {norm(s): r["id"] for r in shipped for s in r.get("say") or []}
ids = {r["id"]: r for r in shipped}
named = {n for r in shipped if r.get("when", {}).get("type") == "npcSpawn" for n in r["when"].get("names", [])}
def regions_of(w):  # every region an area rule listens on, however deep in all/any
    if w.get("type") in ("inRegion", "regionEnter"): yield from w.get("regions", [])
    for c in w.get("conditions", []): yield from regions_of(c)
claimed = {g: r["id"] for r in shipped if r.get("group") == "area" for g in regions_of(r.get("when", {}))}
# Boss lines, round 3 (D27 to D31): a boss written as new/seen/fight/kill becomes
# four rules, one per moment. Facts ride on the first so each is counted once.
MOMENTS = [("new", "first meeting", "When %s appears and the follower has never seen one die."),
           ("seen", "seen it before", "When %s appears and the follower has seen one die before."),
           ("fight", "big hit", "When you take a hit of 15 or more with %s in view, about half the time."),
           ("kill", "after the kill", "When %s dies.")]
for spec in data["specs"]:
    rules = []
    for r in spec["rules"]:
        if "new" not in r: rules.append(r); continue
        for key, label, when in MOMENTS:
            note = r.get("notes", {}).get(key)
            rules.append({"id": "%s-%s" % (r["id"], key), "title": "%s: %s" % (r["title"], label), "names": r["names"],
                          "moment": key, "when": when % r["title"] + (" " + note if note else ""), "say": r[key],
                          "facts": r.get("facts", []) if key == "new" else []})
    spec["rules"] = rules
# A first meeting can't remember, nothing before the kill can claim it, and a
# callback names what happened rather than "the way that went" (specific-callbacks).
AGAIN = r"\bagain\b|\blast time\b|\bevery time\b|\bremember|\bthis time\b|\bused to\b"
KILLED = r"\b(it's dead|dead now|we did it|you did it|it's over|(beat|killed|got) (it|him|her|them))\b"
VAGUE = r"the way that went|you know how (it|this) goes|same as (always|ever|before)|here we go again"
def clean(t):  # wikitext to rough prose, so a fact can match across links and bold
    t = re.sub(r"<ref[^>]*/>|<ref.*?</ref>", "", t, flags=re.S)
    for _ in range(6): t = re.sub(r"\{\{[^{}]*\}\}", "", t)
    t = re.sub(r"\[\[[^\]|]*\|([^\]]*)\]\]", r"\1", t)
    return re.sub(r"\[\[([^\]]*)\]\]", r"\1", t).replace("'''", "").replace("''", "").replace("\n", " ")
wiki, facts = {}, 0
DET = ("a|an|the|no|some|any|my|your|his|her|its|our|their|this|that|these|those|one|two|three|four|five|"
       "several|enough|plenty|nothing|something|anything|everything|none|both|half")
# Overhead text: 80 characters and 480 px in the game's bold font, the limits in
# OverheadLineLengthTest. fonts.json sits beside the rule file.
fonts = json.load(open(os.path.join(os.path.dirname(sys.argv[1]), "fonts.json"), encoding="utf-8"))["fonts"]
ADV = next(f for f in fonts if f["id"] == 496)["advances"]
px = lambda s: sum(ADV[ord(ch) & 0xFF] for ch in s)
bad, seen, total = [], {}, 0
for spec in data["specs"]:
    for rule in spec["rules"]:
        if rule.get("adds"):  # C4: more lines for a shipped rule, which must reach 5; the page shows what it says now
            old = ids.get(rule["id"])
            if not old: bad.append("adds to a rule that isn't shipped: " + rule["id"])
            else:
                if len(old["say"]) + len(rule["say"]) < 5: bad.append("%s: %d lines after this" % (rule["id"], len(old["say"]) + len(rule["say"])))
                rule["when"] += " It says now: " + " / ".join(old["say"])
        elif rule["id"] in ids: bad.append("id already used: " + rule["id"])
        for n in rule.get("names", []):
            if n in named: bad.append("%s: %s already has a rule" % (rule["id"], n))
        shared = len(rule.get("names", [])) > 1
        want = rule.get("want") or ((3 if shared else 2) if "moment" in rule else (10 if shared else 6))
        if ("names" in rule or "want" in rule) and len(rule["say"]) != want:
            bad.append("%s: %d lines" % (rule["id"], len(rule["say"])))
        for g in rule.get("regions", []):  # C5: no region answered by two place rules
            if g in claimed: bad.append("%s: region %d already belongs to %s" % (rule["id"], g, claimed[g]))
            claimed[g] = rule["id"]
        for page, rx in rule.get("facts", []) if len(sys.argv) > 4 else []:
            if page not in wiki:
                raw = open(os.path.join(sys.argv[4], page + ".txt"), encoding="utf-8").read()
                wiki[page] = raw + "\n" + clean(raw)
            facts += 1
            if not re.search(rx, wiki[page], re.I): bad.append("%s: not on wiki page %s: %s" % (rule["id"], page, rx))
        for s in rule["say"]:
            total += 1
            why = []
            if len(s) > 80: why.append("%d characters" % len(s))
            if px(s) > 480: why.append("%d px wide" % px(s))
            if not all(32 <= ord(c) < 127 for c in s): why.append("not ASCII")
            if re.search(r"\b\w+'ve\s+(?:%s)\b" % DET, s, re.I): why.append("'ve used as a verb")
            if len(re.findall(r"[.!?]+(?=\s|$)", s)) > 2: why.append("more than two sentences")
            if re.search(r"\b(I am|I will|I have|do not|does not|did not|cannot|it is|that is|you are|you have|is not)\b", s, re.I): why.append("not contracted")
            m = rule.get("moment")
            if m == "new" and re.search(AGAIN, s, re.I): why.append("first meeting remembers")
            if m in ("new", "seen", "fight") and re.search(KILLED, s, re.I): why.append("claims the kill early")
            if re.search(VAGUE, s, re.I): why.append("vague callback")
            if norm(s) in used: why.append("already in " + used[norm(s)])
            if norm(s) in seen: why.append("repeated in " + seen[norm(s)])
            seen[norm(s)] = rule["id"]
            if why: bad.append("%s: %s [%s]" % (rule["id"], s, ", ".join(why)))
rules = [r for sp in data["specs"] for r in sp["rules"] if "regex" in r]
for msg, want in data["samples"]:
    hit = sorted((r for r in rules if re.search(r["regex"], msg, re.I)), key=lambda r: -r["priority"])
    got = hit[0]["id"] if hit else None
    if got != want: bad.append("trigger: %r answered by %s, wanted %s" % (msg[:60], got, want))
# Limits on the whole set, from Mike's "feels very AI" note (2026-12-11). A single
# line may break any of these; a set that does reads as written by a machine.
every = [s for sp in data["specs"] for r in sp["rules"] for s in r["say"]]
def quip(s):
    parts = re.split(r"(?<=[.!?])\s+", s)
    return len(parts) == 2 and len(parts[1].split()) <= 8
NAMES = r"Ardougne|Turael|Vannaka|Konar|Chaeldar|Krystilia|Watson|Uri|(?<=[a-z,] )(?!I\b)[A-Z][a-z]+|[Ff]lared trousers"
BOOK = r"\b(page|pages|notes?|notebook|ledger|tally|pen|ink|column|margin|binding|written down|underlined)\b"
limits = [("statement then quip", quip, "max", 33), ("names something real", lambda s: re.search(NAMES, s), "min", 33),
          ("notebook", lambda s: re.search(BOOK, s), "max", 10), ("turns on ', and'", lambda s: ", and " in s, "max", 25),
          ("starts with That", lambda s: s.startswith("That"), "max", 10)]
# Mike's "these lines feel too AI" (boss lines, 2026-12-12). The approved clue and Slayer
# lines are someone talking (51% say I, 15% ask, 6% give orders); the rejected boss
# lines were a guide (24% I, 5% ask, 29% orders), with backstory recited from the wiki
# and two sentences glued with ", so" to dodge the quip limit above.
ORDER = r"^(When|If|Keep|Stay|Pray|Hit|Use|Don't|Get|Kill|Feed|Freeze|Clear|Watch|Stand|Move|Leave|Cook|Tie|Start|Step|Chop|Mind|Turn|Break|Go)\b"
LORE = r"\b(promised|built|served|made him|was once|used to be|fled|caught|turned (in)?to|did (this|that) to|last \w+ there is|last of)\b"
HEARD = r"\b(heard|apparently|told me|said|says?|someone|somebody|I read|they call)\b"
limits += [("says I, me or my", lambda s: re.search(r"\b(I|I'm|I'd|I've|I'll|me|my)\b", s), "min", 40),
           ("asks something", lambda s: "?" in s, "min", 12), ("gives an order", lambda s: re.search(ORDER, s), "max", 15),
           ("joined with ', so' or 'because'", lambda s: re.search(r", so |\bbecause\b", s), "max", 5),
           ("passes a verdict", lambda s: re.search(r"\b(that's|which is|must be|so) (sad|cruel|sweet|hard to)\b|poor thing|lucky for some|some reward", s, re.I), "max", 2),
           ("backstory nobody told it", lambda s: re.search(LORE, s) and not re.search(HEARD, s), "max", 5)]
# Round 3 draft: a third of the first meetings opened "I heard" and a quarter of the
# seen-it lines "I remember", which reads as a template. Cap any two-word opening at
# a tenth of a moment's lines.
opening = lambda s: " ".join(re.findall(r"[\w'{}]+", s)[:2]).lower()
moments = {}
for sp in data["specs"]:
    for r in sp["rules"]:
        moments.setdefault(r.get("moment", "place"), []).extend(r["say"])
for m, says in moments.items():
    counts = {}
    for s in says: counts[opening(s)] = counts.get(opening(s), 0) + 1
    for o, c in counts.items():
        if c > max(3, len(says) // 10): bad.append("set: %d of %d %s lines open with '%s'" % (c, len(says), m, o))
shape = []
for name, test, way, pct in limits:
    got = round(100 * sum(1 for s in every if test(s)) / len(every))
    shape.append("%s %d%%" % (name, got))
    if (got > pct) if way == "max" else (got < pct): bad.append("set: %s is %d%%, %s %d%%" % (name, got, way, pct))
print("Shape:", ", ".join(shape))
for b in bad: print("FAIL", b)
result = "Self-check: %d lines, %d problems. Length (80 characters, 480 px), characters, repeats, contractions, %d sample game messages and %d facts found on their OSRS wiki pages. Shape: %s." % (total, len(bad), len(data["samples"]), facts, ", ".join(shape))
print(result)
for sp in data["specs"]: print(sp["title"], sum(len(r["say"]) for r in sp["rules"]))
if bad: sys.exit(1)
if len(sys.argv) > 2:
    page = open(os.path.join(here, "page.html"), encoding="utf-8").read()
    view = [{"id": sp["id"], "title": sp["title"], "rules": [{k: r[k] for k in ("id", "title", "when", "say")} for r in sp["rules"]]} for sp in data["specs"]]
    page = page.replace("__INTRO__", data.get("intro", "Keep, change or drop each line. Only the ones you keep or rewrite go into the plugin. Choices save as you tap.")).replace("__MAX__", "80").replace("__SELFCHECK__", result).replace("__NOTES__", html.escape("Open notes: " + " ".join(data["openNotes"]))).replace("__ROUND__", str(data["round"])).replace("__DATA__", json.dumps(view).replace("<", "\\u003c"))
    open(sys.argv[2], "w", encoding="utf-8", newline="\n").write(page)
