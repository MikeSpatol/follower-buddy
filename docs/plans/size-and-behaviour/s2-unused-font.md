# S2 Stop shipping the unused font in the public build

**Now:** `RuneScape-Plain-12.ttf` (17.5 KB raw, 5.6 KB gzip) is the full
build's fallback dialog font, loaded in `FollowerDialog.java:412` only when
`fonts.json` fails to load. That code sits inside `// public:cut devfonts`, so
the public (Hub) build cuts it but still copies the file: dead weight there.
(The first draft of this spec said no code used it; that was a grep of the
public tree only.)

**Do:** add the font to `public/manifest.json` `resources.devfonts.drop`, so
`make_public.py` leaves it out of the public tree. The full build keeps it.
**Done when:** a `make_public.py` run passes its checks and tests, and the
public tree has no `.ttf`.
**Out of scope:** `fonts.json` (in use in both builds).
