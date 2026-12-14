# T1 Bring back the Hub counter

**Now:** `make_public.py` step 9 needs `hub_count.py` (the replica of the Hub
bot's count), which lived in an old session's scratch folder and is gone, so the
budget check fails with "no Hub counter". A rough rebuild exists in this
session's scratchpad (main Java, comments stripped, word-piece tokens, scaled by
1.06815 from the 1.5.0 calibration point).

**Do:** add it as `tools/hub_count.py` (tools are not counted), wire it as the
default for `--hub-count`, and record the calibration in its docstring. Check
it against the next real Hub PR's bot figure and adjust the scale.
**Done when:** `make_public.py` runs its budget check and prints the count.
**Risk:** one calibration point; trust it for differences more than totals.
