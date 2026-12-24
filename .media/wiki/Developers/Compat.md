# Compat

## Required mods

Spell Leveling needs Spell Engine (1.10.9 or newer, below 1.11), Spell Power (1.6.0 or newer, below 1.7), More RPG Library (2.9.0 or newer) and Cloth Config. Fabric also needs Fabric API. Mod Menu is optional on Fabric.

## Spells from other mods

Any Spell Engine spell can level, as soon as it is in a leveling group. A spell that is in no group gives no XP and has no level. The example groups cover spells from these mods:

| Group | Spells from |
| --- | --- |
| `wizards_fire`, `wizards_arcane`, `wizards_frost` | Wizards |
| `paladins`, `priests` | Paladins and Priests |
| `archers` | Archers |
| `rogues`, `warriors` | Rogues and Warriors |
| `rpg_series_weapons` | the RPG Series weapon skills |

Put your own spells into your own group file, see [Leveling Groups](Leveling-Groups).

## Spells that work through other spells

- **Helper spells:** an entity that casts a second spell (the Priest's Lightwell) lists that spell as a helper, see [Leveling Groups](Leveling-Groups#helper-spells).
- **Summons:** they don't need any setup. A summon remembers which spell created it, so what it does counts for that spell and uses that spell's bonuses.
- **Channeled spells:** the XP cap can be set per spell with `channel_max_xp`, see [XP Sources](XP-Sources#channeled-spells).
- **Custom impacts from another mod:** pay the XP of the `custom` impact, see [Config](Config).

## Spell Engine changes

The level line in Spell Engine's spell tooltip is added with an optional mixin, so it doesn't crash the game when Spell Engine renames something. The damage, healing, range and duration in that tooltip already include the level bonuses, More RPG Library takes care of that part.

On the client both mods check the Spell Engine classes they rely on when the game starts and write a warning to the log if something is missing. If the numbers in a tooltip look wrong after a Spell Engine update, look for that warning.
