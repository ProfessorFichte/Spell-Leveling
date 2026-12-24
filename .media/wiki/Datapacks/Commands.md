# Commands

All commands need permission level 2. `<targets>` is a player selector like `@s` or `@a`. Spell and group ids have tab completion.

| Command | What it does |
| --- | --- |
| `/spell_leveling level set <targets> <spell> <level>` | set a spell's level |
| `/spell_leveling level add <targets> <spell> <levels>` | add levels, saved XP is kept |
| `/spell_leveling xp add <targets> <spell> <amount>` | add XP, it goes through the real curve |
| `/spell_leveling group level set <targets> <group> <level>` | set the level of every spell in a group |
| `/spell_leveling group level add <targets> <group> <levels>` | add levels to every spell in a group |
| `/spell_leveling group xp add <targets> <group> <amount>` | add XP to every spell in a group |
| `/spell_leveling group pool level set <targets> <group> <level>` | set only the group bar, the spells stay as they are |
| `/spell_leveling group pool level add <targets> <group> <levels>` | add levels to the group bar only |
| `/spell_leveling group pool xp add <targets> <group> <amount>` | add XP to the group bar only |
| `/spell_leveling reset <targets>` | reset everything |
| `/spell_leveling reset <targets> spell <spell>` | reset one spell |
| `/spell_leveling reset <targets> group <group>` | reset one group |
| `/spell_leveling query <target> <spell>` | show level and XP |

Levels never go above the spell's max level. `level add` keeps the XP the spell already has toward the next level, as far as it fits into the new level. `level set` clears it. At max level the XP is 0.

In `average` and `sum` mode the group level (see [Leveling Groups](Leveling-Groups#group-level)) is worked out from the spell levels, so there is nothing to set for it. In `xp` mode the group commands (`group level`, `group xp`, `reset ... group`) also change the group bar. The `group pool` commands change nothing but the bar and only work for groups in `xp` mode. Resetting a single spell leaves the bar alone. `query` shows the group level when the spell's group uses one.

## Examples

```
/spell_leveling level set @s wizards:fireball 50
/spell_leveling group xp add @a spell_leveling:wizards_frost 200
/spell_leveling reset @s group spell_leveling:archers
/spell_leveling query @s paladins:flash_heal
```

Setting Fireball to 50 is also the quick way to see a level reward: Fireball Mastery unlocks right away.
