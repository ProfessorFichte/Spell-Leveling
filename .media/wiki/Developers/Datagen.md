# Datagen

If you build a mod on top of Spell Leveling, your groups can come from datagen instead of hand-written json. The same way is used for the nine example groups of this mod.

## Where to look

- `LevelingGroupEntries` defines the example groups in code. Each group is a `LevelingGroup` with its icon, color, max level, XP multiplier, XP curve, spells and an optional group level block.
- `LevelingGroupProvider` writes every entry to `data/<namespace>/leveling_group/<name>.json`. It encodes the group with `LevelingCodecs.GROUP`, so the output is exactly what the loader reads back.
- `RewardSpellProvider` writes the reward spells (Fireball Mastery and Blast Mastery) as Spell Engine spell json.

## How a group is built

`LevelingGroupEntries` uses small helpers to keep the entries short. They are private to that class, copy them if you like:

| Helper | What it does |
| --- | --- |
| `spells(namespace, ...)` | builds the spell map of a group from `spell(...)` entries |
| `spell(path, mods)` | one spell entry |
| `mods()` | collects the modifier curves of a spell with `add(field, curve)`, plus `helper(spellId)`, `channelMaxXp(xp)` and `reward(level, spellId)` |
| `diminishing(start, max, rate, breakevenLevel)` | a `diminishing` curve with a starting penalty |
| `linear(max, referenceLevel)` | a `linear` curve |
| `groupLevel(mode)` | the group level block: `xpShare(...)` and `passives(namespace, paths...)` for `XP` mode, `modifier(...)`, `reward(...)`, `attribute(...)`, then `build()` |

A group with its group level looks like this in code:

```java
new LevelingGroup(icon, color, maxLevel, xpMultiplier, xpCurve, spells(...))
        .withGroupLevel(groupLevel(LevelingGroup.GroupLevelMode.XP)
                .xpShare(0.5)
                .passives("skill_tree_rpgs", "fire_tier_1_passive_1", "fire_tier_3_passive_2")
                .modifier(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.1, 50))
                .attribute("minecraft:generic.max_health", 0.2, AttributeModifier.Operation.ADD_VALUE)
                .reward(20, BLAST_MASTERY)
                .build())
```

The format of every field is explained on [Leveling Groups](Leveling-Groups), [XP Curves](XP-Curves) and [Level Bonuses](Level-Bonuses).

## Tab names

The tab name comes from the language key `spell_leveling.group.<namespace>.<name>`. The Fabric datagen of this mod writes the names of the example groups from the `displayName` of each entry.
