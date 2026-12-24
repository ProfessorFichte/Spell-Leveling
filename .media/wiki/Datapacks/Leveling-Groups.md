# Leveling Groups

A leveling group is one json file. It says which spells can level, how much XP a level costs and what a level gives. Each group is a tab in the level screen.

The file goes into `data/<namespace>/leveling_group/<name>.json`, in a datapack or in a mod. `/reload` picks up changes.

A spell can be listed in more than one group. It then shows up in the tab of each of them, but only one group counts: the one whose id comes first alphabetically is its main group. Level, XP curve, max level, multiplier, bonuses and rewards all come from the main group, never mixed from several. XP bars are the exception: every group in `xp` mode that lists the spell gets its share. In the other tabs the spell shows the same level and the tooltip says which group the values come from. The log mentions it once on loading. Group commands (`group level`, `group xp`, `reset ... group`) skip spells whose main group is a different one.

## A full example

```json
{
  "icon": "minecraft:blaze_powder",
  "color": 16744480,
  "max_level": 50,
  "xp_multiplier": 1.0,
  "xp_curve": { "mode": "percentage", "base": 5, "factor": 0.2 },
  "spells": {
    "wizards:fireball": {
      "modifiers": {
        "power_multiplier": { "start": -0.2, "max": 0.5, "rate": 0.04, "breakeven_level": 10 },
        "critical_chance_bonus": { "mode": "linear", "max": 0.15, "reference_level": 50 }
      },
      "level_rewards": [
        { "level": 50, "spells": ["spell_leveling:fireball_mastery"] }
      ]
    },
    "wizards:fire_breath": {
      "channel_max_xp": 15,
      "modifiers": {
        "range_add": { "mode": "stepped", "per_level": 1, "interval": 10, "max": 3 }
      }
    }
  }
}
```

The tab name comes from the language key `spell_leveling.group.<namespace>.<name>`.

If you leave out `max_level` or set it to `-1`, the group levels endlessly. The level screen then shows no maximum, and the modifier curves keep working: `diminishing` slowly approaches its `max`, `linear` and `stepped` stop growing at their `max`. A `linear` or `stepped` modifier without a `max` grows forever.

## Group fields

| Field | Required | Meaning |
| --- | --- | --- |
| `spells` | yes | the spells of the group, spell id to spell entry |
| `group_level` | no | optional bonuses from the level of the whole group, see [Group level](#group-level) |
| `icon` | no | item shown on the tab, default `minecraft:book` |
| `spell_icon` | no | a spell id whose icon is shown on the tab instead of the item |
| `icon_texture` | no | path of any square texture for the tab, e.g. `my_pack:textures/gui/fire.png`. Goes before `spell_icon` and `icon` |
| `color` | no | color of the XP bar and the tab accents, as a decimal number |
| `max_level` | no | highest level, leave it out or use `-1` for no limit |
| `xp_multiplier` | no | scales all XP gained in this group, default 1 |
| `xp_curve` | no | cost per level, see [XP Curves](XP-Curves) |

For `color`, convert the hex color to decimal. `#FF8020` is `16744480`.

## Spell entry fields

| Field | Required | Meaning |
| --- | --- | --- |
| `modifiers` | no | the bonuses, modifier name to curve, see [Level Bonuses](Level-Bonuses) |
| `max_level` | no | own max level for this spell |
| `xp_multiplier` | no | own XP multiplier for this spell |
| `xp_curve` | no | own XP curve for this spell |
| `helper_spells` | no | spells whose XP counts for this spell |
| `channel_max_xp` | no | own XP cap per channel for a channeled spell |
| `level_rewards` | no | spells handed out at set levels, see [Level Rewards](Level-Rewards) |

An entry can be empty (`{}`). The spell then levels without any bonus, which is fine if you only want the rewards or the number.

## XP curve fields

| Field | Default | Used by |
| --- | --- | --- |
| `mode` | `percentage` | all |
| `base` | 5 | all except `table` |
| `step` | 0 | `linear`, `stepped`, `soft_cap` |
| `factor` | 0.25 | `percentage`, `soft_cap` |
| `exponent` | 1.5 | `polynomial` |
| `interval` | 5 | `stepped` |
| `soft_cap_level` | 20 | `soft_cap` |
| `table` | empty | `table` |

## Modifier curve fields

| Field | Default | Meaning |
| --- | --- | --- |
| `mode` | `diminishing` | `diminishing`, `linear` or `stepped` |
| `max` | 0 | where the curve ends, or the cap |
| `rate` | 0.05 | how fast `diminishing` gets there, between 0 and 1 |
| `per_level` | 0 | gain per level for `linear` without `reference_level`, gain per step for `stepped` |
| `interval` | 1 | levels per step for `stepped` |
| `reference_level` | 0 | the level where `linear` reaches `max` |
| `start` | 0 | penalty at level 0 |
| `breakeven_level` | 0 | the level where the penalty is gone |

## Group level

With a `group_level` block the group gets a level of its own. The block is off when you leave it out. There are three modes:

- `xp`: the group has its own XP bar. Every XP a spell of the group earns also goes to the group, scaled by `xp_share`. Passive spells listed in `passive_spells` feed only the group bar. The level screen shows the bar as the first row of the tab, with the group icon.
- `average` (default): the average level of all spells whose main group this is. Spells that were never used count as level 0. Nothing extra is saved. The tab header shows "Group level X".
- `sum`: like `average`, but the sum of the levels.

```json
"group_level": {
  "mode": "xp",
  "xp_share": 0.5,
  "passive_spells": [
    "skill_tree_rpgs:fire_tier_1_passive_1",
    "skill_tree_rpgs:fire_tier_3_passive_2"
  ],
  "modifiers": {
    "critical_chance_bonus": { "mode": "linear", "max": 0.1, "reference_level": 50 }
  },
  "rewards": [
    { "level": 20, "spells": ["spell_leveling:blast_mastery"] }
  ],
  "attributes": [
    { "attribute": "minecraft:generic.max_health", "per_level": 0.2, "operation": "add_value" }
  ]
}
```

| Field | Meaning |
| --- | --- |
| `mode` | `xp`, `average` (default) or `sum` |
| `xp_share` | `xp` only. Part of each spell XP gain that also goes to the group, default 1.0. It also counts when the spell is at its max level |
| `passive_spells` | `xp` only. Spell ids, e.g. passives from a skill tree, whose XP goes to the group bar. They are not leveled themselves. A spell that is already in a group is ignored here |
| `passive_xp_multiplier` | `xp` only. Multiplier for passive XP, default 1.0. The group's `xp_multiplier` and the global multiplier apply too |
| `xp_curve` | `xp` only. XP curve of the group bar, default is the group's `xp_curve` |
| `max_level` | `xp` only. Max group level, default -1 (endless) |
| `modifiers` | spell modifiers for every spell of the group, same curves as [Level Bonuses](Level-Bonuses) but over the group level. They are added to the spell's own modifiers |
| `rewards` | spells handed out at a group level, same format as `level_rewards`, see [Level Rewards](Level-Rewards) |
| `attributes` | `attribute` id, `per_level` value and `operation` (`add_value`, `add_multiplied_base` or `add_multiplied_total`, default `add_value`). The bonus is `per_level` times the group level |

Attribute bonuses are normal permanent modifiers with the id `spell_leveling:group/<group>/<attribute>`. They are updated when a level changes, on login, respawn, reset and after `/reload`, and removed when the value is 0 or the group or block is gone.

The example group `spell_leveling:wizards_fire` uses it. To test it:

```
/spell_leveling level set @s wizards:fireball 50
/spell_leveling query @s wizards:fireball
/spell_leveling group level set @s spell_leveling:wizards_fire 20
```

The example uses `xp` mode with half the spell XP and the six fire passives of Skill Tree. The group command sets the group bar and every spell to level 20, the group gives +4 max health and unlocks Blast Mastery. A passive that procs shows up in the debug log as `passive ... to group ...`.

## Helper spells

Some spells do their work through an entity that casts a second spell. The Priest's Lightwell is one, the well heals with `paladins:lightwell_heal`. List that spell as a helper and its XP goes to the main spell, and it uses the main spell's bonuses.

```json
"paladins:lightwell": {
  "helper_spells": ["paladins:lightwell_heal"]
}
```

Summons don't need this. A summon remembers which spell created it.

## The example groups

| Group | Spells |
| --- | --- |
| `spell_leveling:wizards_fire` | 9 fire spells |
| `spell_leveling:wizards_arcane` | 7 arcane spells |
| `spell_leveling:wizards_frost` | 7 frost spells |
| `spell_leveling:paladins` | 6 Paladin spells |
| `spell_leveling:priests` | 8 Priest spells |
| `spell_leveling:archers` | 6 Archer skills |
| `spell_leveling:rogues` | 6 Rogue skills |
| `spell_leveling:warriors` | 6 Warrior skills |
| `spell_leveling:rpg_series_weapons` | 10 weapon skills |

If you build a mod on top of this, the groups can also come from code, see [Datagen](Datagen).

To change one, put a file with the same name in your datapack under `data/spell_leveling/leveling_group/`. It replaces the built-in one.
