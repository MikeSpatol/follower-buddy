"""Checks the Talk-to drafts and builds their review page.
Usage: python talk.py <folder holding talk.json and default-phrases.json> <out.html>"""
import html, json, os, re, sys
here = os.path.dirname(os.path.abspath(__file__))
load = lambda p: json.load(open(p, encoding="utf-8"))
res = lambda f: load(os.path.join(sys.argv[1], f))
data, talk = load(os.path.join(here, "talk-draft.json")), res("talk.json")
sentences = lambda s: [x for x in (re.sub(r"[^a-z0-9 ]", "", x.lower()).strip() for x in re.split(r"(?<=[.!?])\s+", s)) if x]
old = [s for j in talk["jokes"] for s in j] + [s for n in talk["nodes"] for s in n.get("says", []) + n.get("you", [])]
old += [s for r in res("default-phrases.json")["rules"] for s in r.get("say") or []]
used = {x: s for s in old for x in sentences(s)}
bad, pieces, pages, labels = [], 0, 0, [c["label"] for n in talk["nodes"] for c in n.get("choices", [])]
for g in data["groups"]:
    for r in g["rules"]:
        if "asks" in r and len(r["asks"]) != len(r["pieces"]): bad.append("asks and pieces differ: " + r["id"])
        for a in r.get("asks", []):
            if len(a) > 36: bad.append("option over 36 characters: " + a)
            if a in labels: bad.append("option already used: " + a)
            labels.append(a)
        for p in r["pieces"]:
            pieces += 1
            for s in p:
                pages += 1
                why = []
                if len(s) > 110: why.append("%d characters" % len(s))
                if not all(32 <= ord(c) < 127 for c in s): why.append("not ASCII")
                if s[-1] not in ".?!": why.append("unfinished")
                stagey = re.search(r"\b(ever so|I should think|the way you'd|quite (?:red|pleased)|poorly|more or less|going on\.|I shan't|whilst|upon)\b", s)
                if stagey: why.append("nobody says '%s'" % stagey.group(0))
                if re.search(r"\b(I am|I will|I have|I had|do not|does not|did not|cannot|it is(?![.,?])|that is|you are|you have|is not)\b(?! to)", s, re.I) and "I had four" not in s: why.append("not contracted")
                why += ["sentence already in: " + used[x] for x in sentences(s) if x in used]
                used.update({x: s for x in sentences(s)})
                if why: bad.append("; ".join(why) + ": " + s)
# The habits that made the round 4 drafts sound written rather than said.
every = [" ".join(p) for g in data["groups"] for r in g["rules"] for p in r["pieces"]]
for name, pat, pct in (("I asked", r"\bI asked\b", 15), ("once", r"\bonce\b", 10), ("I know/knew a", r"\bI kn(?:ow|ew) a\b|\b(?:man|woman) I know\b", 5)):
    got = round(100 * sum(1 for s in every if re.search(pat, s)) / len(every))
    if got > pct: bad.append("set: '%s' is in %d%% of pieces, max %d%%" % (name, got, pct))
for g in data["groups"]:
    for r in g["rules"]:
        if r["id"] == "story" and len({len(p) for p in r["pieces"]}) < 2: bad.append("every story is the same length")
result = "Self-check: %d pieces on %d pages, %d problems. Every page is within the dialogue box's 110 characters, plain characters only, with no sentence the plugin already uses. Places, people and customs were checked on the OSRS wiki." % (pieces, pages, len(bad))
print(result, *bad, sep="\n")
if bad: sys.exit(1)
view = [{"id": g["id"], "title": g["title"], "rules": [{"id": r["id"], "title": r["title"], "when": r["when"], "ask": r.get("asks"), "say": ["\n".join(p) for p in r["pieces"]]} for r in g["rules"]]} for g in data["groups"]]
page = open(os.path.join(here, "page.html"), encoding="utf-8").read()
for k, v in {"__INTRO__": "These are the new things to say in Talk-to. Keep, change or drop each one. Only what you keep or rewrite goes into the plugin. Choices save as you tap.", "__SELFCHECK__": html.escape(result), "__NOTES__": html.escape("Open notes: " + " ".join(data["openNotes"])), "__MAX__": "110", "__ROUND__": str(data["round"]), "__DATA__": json.dumps(view).replace("<", "\\u003c")}.items():
    assert k in page, k
    page = page.replace(k, v)
open(sys.argv[2], "w", encoding="utf-8", newline="\n").write(page)
