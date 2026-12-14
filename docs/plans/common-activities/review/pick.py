"""Builds the "pick a wording" page: the approved line, then options that fit.
Usage: python pick.py <default-phrases.json> <out.html>"""
import json, os, re, sys
here = os.path.dirname(os.path.abspath(__file__))
load = lambda p: json.load(open(p, encoding="utf-8"))
data, book = load(os.path.join(here, "pick.json")), load(os.path.join(here, "lines.json"))
fonts = load(os.path.join(os.path.dirname(sys.argv[1]), "fonts.json"))["fonts"]
ADV = next(f for f in fonts if f["id"] == 496)["advances"]
px = lambda s: sum(ADV[ord(c) & 0xFF] for c in s)
sentences = lambda s: [re.sub(r"[^a-z0-9 ]", "", x.lower()).strip() for x in re.split(r"(?<=[.!?])\s+", s)]
used = {}
for r in load(sys.argv[1])["rules"]:
    for s in r.get("say") or []:
        for x in sentences(s): used.setdefault(x, set()).add((r["id"], s))
rules = {r["id"]: (sp["title"], r["title"]) for sp in book["specs"] for r in sp["rules"]}
bad, n = [], 0
for i, l in enumerate(data["lines"]):
    l["id"], l["wasPx"] = "r%d-%02d" % (data["round"], i + 1), px(l["was"])
    l["spec"], l["title"] = rules[l["rule"]]
    if l["wasPx"] <= 480 and len(l["was"]) <= 80: bad.append("already fits: " + l["was"])
    for s in l["options"]:
        n += 1
        if px(s) > 480 or len(s) > 80: bad.append("%d px, %d chars: %s" % (px(s), len(s), s))
        if not all(32 <= ord(c) < 127 for c in s): bad.append("not ASCII: " + s)
        if len(sentences(s)) > 2: bad.append("more than two sentences: " + s)
        for x in sentences(s):
            if any(t not in l["options"] for _, t in used.get(x, ())): bad.append("sentence already used: " + s)
print("%d lines, %d options, %d problems" % (len(data["lines"]), n, len(bad)), *bad, sep="\n")
check = "Self-check: %d options for %d lines, %d problems. Every option is within 80 characters and 480 pixels, plain characters only, with no sentence the plugin already uses." % (n, len(data["lines"]), len(bad))
page = open(os.path.join(here, "pick.html"), encoding="utf-8").read()
page = page.replace("__CHECK__", check).replace("__ADV__", json.dumps(ADV[:127])).replace("__DATA__", json.dumps(data).replace("<", "\\u003c"))
if not bad: open(sys.argv[2], "w", encoding="utf-8", newline="\n").write(page)
sys.exit(bool(bad))
