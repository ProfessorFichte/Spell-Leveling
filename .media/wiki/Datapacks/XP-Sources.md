# XP Sources

All numbers on this page are the defaults. Every one of them is a setting, see [Config](Config).

## How one XP award is put together

```mermaid
flowchart LR
    A[Base XP of the action] --> B[Anti-farm factors]
    B --> C[Cooldown weight]
    C --> D[Global multiplier]
    D --> E[Group or spell multiplier]
    E --> F[Whole XP, at least 1]
```

Cast XP and grindstone XP skip the cooldown weight.

XP is paid in whole points. What is left over is remembered and counts toward the next award, for each spell and each group bar. Leftovers are not saved, they are gone after logging out.

## Casting

| Action | XP |
| --- | --- |
| A successful cast | 1 |

At most one cast award per spell every 10 ticks. The first cast is what makes a spell show up in the level screen.

## Damage and kills

| Action | XP |
| --- | --- |
| First damaging hit on a target | 3 |
| That hit kills the target | +5 |
| The hit is a critical hit | +1 |
| A critical hit kills the target | +2 on top |

Example: a Fireball that crits and kills a zombie pays 3 + 1 + 5 + 2 = 11 base XP, plus 1 for the cast.

## Healing

| Action | XP |
| --- | --- |
| A heal | 2 |
| Critical heal | +1 |
| The heal brings a wounded target to full health | +5 |
| A critical heal does that | +2 on top |

At most one heal award per spell every 20 ticks.

## Other impacts

| Impact | XP |
| --- | --- |
| Status effect applied | 1, plus 1 per amplifier level (up to 5), plus 3 when a stacking effect reaches its maximum |
| Effect on yourself | half of the above |
| Effect that stacks on you with every hit, like Slice and Dice | the same, but only for hits that raise the effect, up to 10 per cast |
| Fire | 2 |
| Spawned entity (traps, walls) | 1 each, every further one pays 80 percent of the one before, up to 5 |
| Extra summoned entity | 1 each beyond the first, same falloff |
| Teleport | 1, plus 1 per 4 blocks moved, up to 5 |
| Cooldown change | 2, plus more for bigger changes, up to 6 |
| Taunt | 2 |
| Disrupt | 3 |
| Push or pull | 1 |
| Custom impact from another mod | 1 |

## Shields

When a spell protects its target, the damage and harmful effects the shield keeps away are counted, and the XP is paid once when the protection ends.

| Action | XP |
| --- | --- |
| A hit the shield blocked | 1, plus 1 per 5 points of blocked damage, up to 3 per hit |
| A harmful effect the shield kept away | 1, plus 1 per amplifier level |
| Most XP one shield can pay | 10 |

- This works for spells that use Spell Engine's protection effects, like Divine Protection, and for spells with an immunity impact. Nothing has to be set up in the group file.
- Effects that block hits in their own way, like Frost Shield, are listed in the effect tag `spell_leveling:shields` (`data/spell_leveling/tags/mob_effect/shields.json`). Add the shield effects of other mods there.
- Only hits from another living entity count, so standing in a campfire with your shield up pays nothing.
- At most one blocked hit every 10 ticks counts.

## Deliveries

| Delivery | XP |
| --- | --- |
| Projectile or arrow hits more than one target | +1 per additional target, up to 5 |
| Projectile or arrow hits nothing | 0 (can be set to pay a small miss XP) |
| Cloud | 1 per target it affected during its life, up to 10, paid when the cloud ends |
| Melee skill | damage XP per target as usual |
| Summon | what the summon hits or casts counts for the spell that summoned it, up to 10 XP per cast. Kills are not limited |

## Channeled spells

A channel ticks many times, so paying every tick would level these spells far too fast. Instead the XP is collected while you channel and paid once at the end.

What gets collected:

- the first hit on each target (with the normal multi-target falloff)
- the highest stack of a self buff
- 1 XP for every further second the channel was doing something

The total is capped. The cap is 3 times what one tick of that spell pays on a single target. Fire Breath does damage (3) and fire (2) per tick, so its cap is 15. A group file can set its own cap for a spell with `channel_max_xp`.

If you let go early or get interrupted, the channel is paid out 2 seconds later with what it collected until then.

## Grindstone

Grinding a spell scroll or spell book in a grindstone gives 10 XP per spell tier for every spell on it, so a tier 3 spell gets 30 XP. A spell without a tier counts as tier 1. Like a scroll, a spell book turns into paper when you grind it. Can be turned off.

## Cooldown weight

A spell you can cast every second would level much faster than one with a 30 second cooldown. So all XP except cast XP is scaled by the spell's cooldown:

```
factor = (cooldown / 8 seconds) ^ 0.5, kept between 0.25 and 2.0
```

| Cooldown | 0 s | 1 s | 2 s | 4 s | 8 s | 12 s | 16 s | 24 s | 32 s and more |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Factor | 0.25 | 0.35 | 0.5 | 0.71 | 1.0 | 1.22 | 1.41 | 1.73 | 2.0 |

```mermaid
xychart-beta
    title "Cooldown weight"
    x-axis "Cooldown in seconds" [0, 1, 2, 4, 8, 12, 16, 24, 32, 45, 60]
    y-axis "XP factor" 0 --> 2.2
    line [0.25, 0.35, 0.5, 0.71, 1.0, 1.22, 1.41, 1.73, 2.0, 2.0, 2.0]
```

## Anti-farm

Two things keep area spells and punching bags in check.

**Many targets at once.** Inside one burst of hits, every target pays once, and each further target pays 60 percent of the one before. Five targets pay about 2.3 times a single hit, not 5 times.

| Target | 1st | 2nd | 3rd | 4th | 5th | 6th and later |
| --- | --- | --- | --- | --- | --- | --- |
| Factor | 1.0 | 0.6 | 0.36 | 0.22 | 0.13 | 0.1 |

**The same target again and again.** Hitting the same target again within 30 seconds pays 85 percent of the time before, down to 10 percent. Leave it alone for 30 seconds and it's back to full.

A new burst starts after 30 ticks without a hit.

## What does not give XP

- Anything a mob or another player's summon does. Only real players level spells.
- Fake players from automation mods.
- A melee skill that hits nothing. Spell Engine only tells the server about swings that hit.
- Spells that aren't in any leveling group.

## Finding out why a spell gave no XP

Turn on `debug_log` in `server.json5`. Every XP decision is then written to the log with the `[SL-XP]` tag, including the reason when nothing was paid.
