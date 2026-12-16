# C5 New places

**Now:** built (D36, D37): 15 area rules, 77 lines, `NewPlacesTest`. Giants' Foundry heard in game (D38); LMS matched inside its instance but lost to the gap, left as is (D44); Soul Wars and the Sepulchre checked in game (D45).

**Regions.** M = label on the game's own map (cache, 2026-12-11).
R = RuneLite's Discord plugin list.

| Place | Regions | Source |
|-------|---------|--------|
| Civitas illa Fortis | 6448, 6449, 6704, 6705, 6960, 6961 | M, R |
| Cam Torum | 5525, 5780, 5781, 6037 | M, R |
| Aldarin | 5421 | M |
| Auburnvale | 5428 | M |
| Tlati Rainforest | 5168 | M |
| Ralos' Rise | 5424, 5425, 5679, 5680, 5681, 5682 | M, R |
| Hunter Guild | 6191, 6291 | M, R |
| Fortis Colosseum | 7216, 7316 | M, R |
| The Stranglewood | 4403, 4404, 4659, 4660, 4661, 4916 | M, R |
| Tithe Farm | 7222 | M, R |
| Soul Wars | 8493, 8748, 8749, 9005 | M, R |
| Giants' Foundry | 13491 | R |
| Hallowed Sepulchre | 8797, 9051-9054, 9309, 9563, 9565, 9821, 10074, 10075, 10077 | R |
| Last Man Standing | islands 13658-13660, 13914-13916, 13918-13920, 14174-14176, 14430-14432 (lobby 12600 dropped, D37) | M, R |
| Mahogany Homes | no region of its own: `npcSpawn` Amy, Marlo, Ellie or Angelo | names in cache |

**Do:** 15 rules, 5 lines each (6 for Civitas and Cam Torum), group `area`,
30 min cooldown, same shape as the existing ones.

**Open:**
- 4917 is in RuneLite's Stranglewood list but the map labels it Custodia
  Mountains, so it is left out.
- A single-region town (Aldarin, Auburnvale, Tlati) may spill into the next
  region. Check the edges on the map before writing.
- Amy, Marlo, Ellie and Angelo may share a name with other NPCs. Check their
  ids, and drop any that clash.
- **Instances:** `inRegion` uses the raw position, which is not the real region
  inside an instance (`TriggerContext.java:97-106`). For Sepulchre, Soul Wars,
  the LMS islands, the Colosseum fight and the Foundry, set
  `"anyLoadedRegion": true`, which reads the loaded map regions instead. No
  shipped rule uses it yet, so whether it sees through an instance is [guess]:
  try one in game first. If it fails, use the place's NPCs (Kovac is in the
  cache for the Foundry) or drop the place. No code change.

**Done when:** `runAudit` confirms every mapped place; a test enters each region
and the right rule answers; no region is claimed by two area rules.

**Verified but not in scope** (say the word): Sunset Coast, Quetzacalli Gorge,
Mistrock, Kastori, Nemus Retreat, Lletya, Isafdar, Mage Arena, Trouble Brewing,
Kebos Swamp, Mount Karuulm, Weiss, Neitiznot, Jatizso, Waterbirth, Mos
Le'Harmless, Corsair Cove, Pollnivneach, Nardah, Menaphos, Darkmeyer, Slepe,
Ver Sinhaza, Port Roberts, The Pandemonium, The Great Conch and the guilds.
