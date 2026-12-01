# Level Rewards

A spell can hand out other spells at set levels. Usually that's a modifier spell, a standalone upgrade like the nodes of a skill tree. Passive spells work too.

```json
"wizards:fireball": {
  "level_rewards": [
    { "level": 50, "spells": ["spell_leveling:fireball_mastery"] }
  ]
}
```

- You have the reward as long as the spell is at that level or higher. If the level is reset with a command, the reward is gone again until you're back.
- The player gets a chat message when a reward unlocks (can be turned off with `level_up_message`, see [Config](Config)), and the level screen lists the rewards of a spell in its tooltip.
- The reward is any Spell Engine spell json, usually one with `"type": "MODIFIER"`. It can come from your own datapack or from any mod.
- A whole group can hand out rewards too, at a group level. See [Group level](Leveling-Groups#group-level).

## Included examples

The mod ships two reward spells for the Wizards' fire spells:

- **Fireball Mastery** unlocks at Fireball level 50. The Fireball jumps to one more target.
- **Blast Mastery** unlocks at group level 20 of `spell_leveling:wizards_fire`. Fire Blast jumps to one more target.

Fireball Mastery looks like this:

```json
{
  "school": "spell_power:fire",
  "range": 0.0,
  "tier": 4,
  "type": "MODIFIER",
  "modifiers": [
    {
      "spell_pattern": "wizards:fireball",
      "projectile_perks": { "ricochet": 1 }
    }
  ]
}
```

Setting Fireball to 50 with `/spell_leveling level set @s wizards:fireball 50` is the quick way to see a reward unlock, see [Commands](Commands).
