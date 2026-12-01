# Level Bonuses

A level changes the spell through Spell Engine's own modifier system. The bonuses are added next to whatever other modifiers you have from gear or skill trees, they don't replace anything.

Each bonus is a curve over the level. You pick what it changes, how it grows and where it ends.

```json
"wizards:fireball": {
  "modifiers": {
    "power_multiplier": { "start": -0.2, "max": 0.5, "rate": 0.04, "breakeven_level": 10 },
    "critical_chance_bonus": { "mode": "linear", "max": 0.15, "reference_level": 50 }
  }
}
```

You can try these with sliders in the [curve explorer](curve-explorer.html).

## What a bonus can change

| Modifier | Changes | Unit |
| --- | --- | --- |
| `power_multiplier` | spell power of the spell's impacts | 0.1 is 10 percent |
| `critical_chance_bonus` | critical chance | 0.1 is 10 percent |
| `critical_damage_bonus` | critical damage | 0.1 is 10 percent |
| `cooldown_duration_deduct` | cooldown, positive makes it shorter | seconds |
| `range_add` | range | blocks |
| `effect_duration_add` | duration of applied effects | seconds |
| `effect_amplifier_add` | amplifier of applied effects | whole levels |
| `effect_amplifier_cap_add` | how far a stacking effect can stack | whole levels |
| `effect_attribute_multiplier` | strength of the effect's attribute bonuses, see below | 0.15 is 15 percent |
| `spawn_duration_add` | lifetime of clouds and placed entities | seconds |
| `summon_active_seconds_add` | lifetime of summons | whole seconds |
| `summon_spawn_count_add` | number of summons | whole number |
| `summon_group_count_add` | number of summon groups | whole number |
| `teleport_distance_add` | teleport distance | blocks |
| `melee_damage_multiplier` | damage of melee skills | 0.1 is 10 percent |
| `melee_momentum_add` | forward momentum of melee skills | number |
| `projectile_scale_multiply` | projectile size | 0.1 is 10 percent |
| `knockback_multiply_base` | knockback | 0.1 is 10 percent |
| `meteor_launch_radius_add` | meteor radius | blocks |
| `cloud_radius_add` | cloud radius | blocks |
| `channel_ticks_add` | channel ticks | whole number |

Helper spells use the bonuses of their main spell. Spells cast by a summon use the bonuses of the spell that summoned it. For a longer summon life use `summon_active_seconds_add`, because `spawn_duration_add` only changes clouds and placed entities.

Bonuses can also come from the level of the whole group, see [Group level](Leveling-Groups#group-level).

## The three curve modes

### diminishing (default)

Big steps early, smaller ones later. It gets closer and closer to `max` and never passes it, so it's safe for endless leveling.

```
value = max * (1 - (1 - rate) ^ level)
```

A higher `rate` gets to the max faster. With `max` 0.5:

| Level | 5 | 10 | 20 | 30 | 40 | 50 |
| --- | --- | --- | --- | --- | --- | --- |
| rate 0.04 | 9.2% | 16.8% | 27.9% | 35.3% | 40.2% | 43.5% |
| rate 0.1 | 20.5% | 32.6% | 43.9% | 47.9% | 49.3% | 49.7% |

```mermaid
xychart-beta
    title "diminishing: max 50%, rate 0.04 (lower line) and 0.1 (upper line)"
    x-axis "Level" [0, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50]
    y-axis "Bonus in percent" 0 --> 50
    line [0, 9.2, 16.8, 22.9, 27.9, 32.0, 35.3, 38.0, 40.2, 42.0, 43.5]
    line [0, 20.5, 32.6, 39.7, 43.9, 46.4, 47.9, 48.7, 49.3, 49.6, 49.7]
```

### linear

The same gain every level. With `reference_level` it reaches `max` exactly at that level and stays there. Without it, use `per_level`, and `max` as an optional cap. A linear bonus without a `max` grows forever.

```json
"critical_chance_bonus": { "mode": "linear", "max": 0.15, "reference_level": 50 }
```

That's 0.3 percent crit chance per level, 15 percent at level 50.

### stepped

Adds `per_level` every `interval` levels, capped at `max`. This is the one for whole numbers.

```json
"range_add": { "mode": "stepped", "per_level": 1, "interval": 10, "max": 4 }
```

| Level | 0 to 9 | 10 to 19 | 20 to 29 | 30 to 39 | 40 and up |
| --- | --- | --- | --- | --- | --- |
| Extra range | 0 | 1 | 2 | 3 | 4 |

## Starting with a penalty

`start` is a penalty at level 0 and `breakeven_level` is where it's gone. The penalty fades out evenly, and the normal curve runs on top of it the whole time.

The example groups give most damage spells this power curve:

```json
"power_multiplier": { "start": -0.2, "max": 0.5, "rate": 0.04, "breakeven_level": 10 }
```

| Level | 0 | 5 | 10 | 15 | 20 | 30 | 40 | 50 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Power | -20% | -0.8% | +16.8% | +22.9% | +27.9% | +35.3% | +40.2% | +43.5% |

```mermaid
xychart-beta
    title "Spell power with a starting penalty"
    x-axis "Level" [0, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50]
    y-axis "Power in percent" -20 --> 50
    line [-20, -0.8, 16.8, 22.9, 27.9, 32.0, 35.3, 38.0, 40.2, 42.0, 43.5]
```

So a fresh spell hits 20 percent weaker, it's back to normal at about level 5, and from there it only gets better.

For cooldowns it's the same idea. On a spell with an 8 second cooldown the example groups use `start` -0.8, `max` 2.4: the cooldown is 0.8 seconds longer at level 0 and about 2.2 seconds shorter at level 50.

## Stronger effects

`effect_attribute_multiplier` makes the attribute bonuses of the effects a spell applies stronger. With a value of 0.15, an effect that gives +5 percent attack damage gives +5.75 percent. A harmful effect gets stronger the same way, -5 percent becomes -5.75 percent.

- It works on every effect the spell applies, on you, your allies or your enemies.
- The extra part is removed together with the effect.
- The numbers in the effect's own tooltip don't change, they always show the base value.

In the example groups Shout and Battle Banner use it.

## Level rewards

A spell can also hand out other spells at set levels, like the nodes of a skill tree. That has its own page: [Level Rewards](Level-Rewards).
