# How Leveling Works

Every Spell Engine spell has its own level. You use a spell, it earns XP, it levels up, and that one spell gets stronger: more power, more crit, a shorter cooldown, more range and so on.

Every player has their own progress. Only players level up. Mobs and summons never get any of it.

## Levels

- A spell starts at level 0. The first XP makes it level 1.
- Each level after that costs more XP than the one before. How much is set per group, see [XP Curves](XP-Curves).
- The example groups go up to level 50. A group can also have no maximum at all.
- A spell only shows up in the level screen after you cast it once. See [GUI and HUD](GUI-and-HUD).
- Spells are sorted into leveling groups, for example Fire Magic or Archery. Each group is a tab in the level screen.

## What a level gives you

Each level moves the spell's bonuses along their curves: power, critical chance, cooldown, range and more, whatever the group sets for that spell. The bonuses are added next to the modifiers you already have from gear or skill trees, they don't replace anything.

Some groups start a spell with a penalty, for example 20 percent less power and a longer cooldown. The penalty fades away while you level and turns into a bonus. In the example groups a spell passes its normal strength around level 5 to 10. The details are in [Level Bonuses](Level-Bonuses).

At set levels a spell can also unlock a whole extra spell, see [Level Rewards](Level-Rewards).

## Spells in several groups

A spell can be listed in more than one group. It then shows up in the tab of each of them, with the level and bonuses of its main group. The main group is the one whose id comes first alphabetically. The tooltip says so.

## Where XP comes from

| Action | XP |
| --- | --- |
| Casting a spell | 1 |
| Damaging a target | 3, more for a kill or a critical hit |
| Healing | 2, more for a full heal or a critical heal |
| Status effects, fire, spawns, teleports, taunts and so on | small amounts |
| Projectiles, arrows, clouds and melee strikes that hit several targets | a bit extra per additional target |
| Summons | what a summon hits or casts counts for the spell that summoned it, up to a limit per cast (kills are not limited) |
| Channeled spells | collected while you channel and paid once at the end |
| Shields like Frost Shield or Divine Protection | for every hit the shield blocked and every harmful effect it kept away, paid when the shield ends |
| Grinding a spell scroll or spell book in a grindstone | 5 per spell on it, plus 2 per spell tier |

Spells with a long cooldown earn more XP than spells you can spam. Hitting many targets at once and hitting the same target over and over pay less each time, so farming does not work well.

All numbers are on the [XP Sources](XP-Sources) page, and every one of them can be changed in the [Config](Config).
