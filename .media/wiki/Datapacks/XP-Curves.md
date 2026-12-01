# XP Curves

The XP curve of a group decides how much XP each level costs. Level 1 always costs 1 XP, so the first cast gets you there. The curve starts at level 2.

A group sets one curve for all of its spells. A single spell can have its own.

```json
"xp_curve": { "mode": "percentage", "base": 5, "factor": 0.2 }
```

You can try all of this with sliders in the [curve explorer](curve-explorer.html).

## The modes

| Mode | Cost of a level | Fields |
| --- | --- | --- |
| `percentage` (default) | `base`, then `factor` more for each level | `base`, `factor` |
| `linear` | `base`, then `step` more for each level | `base`, `step` |
| `double` | `base`, then twice as much for each level | `base` |
| `polynomial` | `base` times the level number to the power of `exponent` | `base`, `exponent` |
| `stepped` | `base`, plus `step` every `interval` levels | `base`, `step`, `interval` |
| `table` | the listed costs, the last one repeats | `table` |
| `soft_cap` | grows by `step` up to `soft_cap_level`, then by `factor` per level | `base`, `step`, `factor`, `soft_cap_level` |

## Example costs for levels 2 to 8

| Mode | Settings | Cost of levels 2 to 8 |
| --- | --- | --- |
| `percentage` | base 5, factor 0.2 | 5 6 7 9 10 12 15 |
| `linear` | base 5, step 2 | 5 7 9 11 13 15 17 |
| `double` | base 5 | 5 10 20 40 80 160 320 |
| `polynomial` | base 5, exponent 1.5 | 5 14 26 40 56 73 93 |
| `stepped` | base 5, step 3, interval 3 | 5 5 5 8 8 8 11 |
| `table` | table 2, 4, 8 | 2 4 8 8 8 8 8 |
| `soft_cap` | base 5, step 1, factor 0.3, cap 5 | 5 6 7 8 9 12 15 |

## How they compare

XP needed for the level, all with `base` 5:

| Level | 2 | 5 | 10 | 15 | 20 | 25 | 30 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `percentage`, factor 0.2 | 5 | 9 | 21 | 53 | 133 | 331 | 824 |
| `linear`, step 2 | 5 | 11 | 21 | 31 | 41 | 51 | 61 |
| `polynomial`, exponent 1.5 | 5 | 40 | 135 | 262 | 414 | 588 | 781 |
| `stepped`, step 3, interval 3 | 5 | 8 | 11 | 17 | 23 | 26 | 32 |
| `soft_cap`, step 1, factor 0.3, cap 10 | 5 | 8 | 13 | 40 | 148 | 551 | 2047 |

`double` isn't in the table because it runs away: 5, 10, 20, 40, 80, 160, 320, 640, 1280 for levels 2 to 10. It's only useful for groups with a handful of levels.

### percentage

Slow start, then it climbs faster and faster. Good for a fixed max level where the last levels should feel earned.

```mermaid
xychart-beta
    title "percentage: base 5, factor 0.2"
    x-axis "Level" [2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20]
    y-axis "XP for this level" 0 --> 140
    line [5, 6, 7, 9, 10, 12, 15, 18, 21, 26, 31, 37, 45, 53, 64, 77, 92, 111, 133]
```

### linear

Every level costs the same amount more. Easy to reason about and works fine without a max level.

```mermaid
xychart-beta
    title "linear: base 5, step 2"
    x-axis "Level" [2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20]
    y-axis "XP for this level" 0 --> 140
    line [5, 7, 9, 11, 13, 15, 17, 19, 21, 23, 25, 27, 29, 31, 33, 35, 37, 39, 41]
```

### polynomial

Steep early, then it flattens compared to percentage. The usual RPG curve. An exponent between 1.5 and 2 feels good.

```mermaid
xychart-beta
    title "polynomial: base 5, exponent 1.5"
    x-axis "Level" [2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20]
    y-axis "XP for this level" 0 --> 420
    line [5, 14, 26, 40, 56, 73, 93, 113, 135, 158, 182, 208, 234, 262, 290, 320, 350, 382, 414]
```

### stepped

The cost stays the same for a few levels and then jumps. Feels like tiers.

```mermaid
xychart-beta
    title "stepped: base 5, step 3, interval 3"
    x-axis "Level" [2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20]
    y-axis "XP for this level" 0 --> 30
    line [5, 5, 5, 8, 8, 8, 11, 11, 11, 14, 14, 14, 17, 17, 17, 20, 20, 20, 23]
```

### soft_cap

Cheap and linear up to a level you pick, then a wall. Players reach the soft cap quickly and everything after that is for the dedicated.

```mermaid
xychart-beta
    title "soft_cap: base 5, step 1, factor 0.3, soft_cap_level 10"
    x-axis "Level" [2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20]
    y-axis "XP for this level" 0 --> 150
    line [5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 18, 24, 31, 40, 52, 68, 88, 114, 148]
```

### table

You write every cost yourself. The last number repeats for all later levels.

```json
"xp_curve": { "mode": "table", "table": [2, 4, 8, 15, 30] }
```

Level 2 costs 2, level 3 costs 4, level 4 costs 8, level 5 costs 15, and level 6 and every level after it cost 30.

## The example groups in numbers

All nine example groups use `percentage` with base 5 and factor 0.2, and go to level 50.

| Level | 5 | 10 | 15 | 20 | 25 | 30 | 35 | 40 | 45 | 50 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| XP for this level | 9 | 21 | 53 | 133 | 331 | 824 | 2,051 | 5,103 | 12,699 | 31,599 |
| XP in total | 28 | 104 | 296 | 773 | 1,962 | 4,919 | 12,279 | 30,593 | 76,166 | 189,566 |

To put that in casts: a spell with an 8 second cooldown that hits and kills one target pays about 9 XP (cast 1, hit 3, kill 5). That's level 10 after about 12 kills and level 20 after about 86. Level 50 takes about 21,000. A spell without a cooldown earns less per kill, see the cooldown weight in [XP Sources](XP-Sources). If the late levels are too much for your pack, lower `factor`, or raise `xp_multiplier` on the group.

## Endless leveling

Leave out `max_level` or set it to `-1`. The level screen then shows no maximum. Pick a curve that doesn't explode: `linear`, `stepped`, or `polynomial` with a small exponent. `percentage` and `double` get out of reach quickly.
