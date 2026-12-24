# Config

Four files in `config/spell_leveling/`. Every setting has a comment in the file, and the same text shows as a tooltip in the settings screen.

You can edit the files by hand, or use the settings screen: Mod Menu on Fabric, or the mod list on NeoForge.

`server.json5`, `delivery.json5` and `impact.json5` belong to the server. On a multiplayer server only the server's files count.

## server.json5

| Section | Setting | Default | Meaning |
| --- | --- | --- | --- |
| `general` | `global_multiplier` | 1.0 | scales all XP from every source |
| | `level_up_message` | true | level up message above the hotbar, and the chat messages for group levels and rewards. Players can override it in `client.json5` |
| | `level_up_sound` | true | sound on level up, only the player who leveled hears it. Players can override it in `client.json5` |
| | `debug_log` | false | log every XP decision with the `[SL-XP]` tag |
| `cast` | `xp` | 1 | XP per successful cast |
| | `throttle_ticks` | 10 | minimum ticks between two cast awards for the same spell |
| `grindstone` | `enabled` | true | XP for grinding spell scrolls and spell books |
| | `xp_per_tier` | 10 | XP per spell tier for every spell on the item. A spell without a tier counts as tier 1 |
| `cooldown_weight` | `enabled` | true | scale XP by the spell's cooldown |
| | `reference_seconds` | 8 | a spell with this cooldown earns exactly the listed XP |
| | `exponent` | 0.5 | how strongly the cooldown matters |
| | `min_factor` | 0.25 | lowest multiplier |
| | `max_factor` | 2.0 | highest multiplier |
| `anti_farm` | `burst_gap_ticks` | 30 | ticks without a hit after which a new burst starts |
| | `multi_target_decay` | 0.6 | each further target in a burst pays this fraction of the one before |
| | `repeat_window_ticks` | 600 | how long hitting the same target again counts as a repeat |
| | `repeat_decay` | 0.85 | each repeat pays this fraction of the one before |
| | `repeat_min_factor` | 0.1 | lowest fraction the decays can go to |

## delivery.json5

| Section | Setting | Default | Meaning |
| --- | --- | --- | --- |
| `projectile` | `miss_bonus_xp` | 0 | XP when a projectile or arrow hits nothing |
| | `miss_throttle_ticks` | 20 | minimum ticks between two miss awards |
| | `extra_hit_xp` | 1 | XP per additional target of the same projectile |
| | `extra_hit_max` | 5 | most additional targets counted |
| `cloud` | `target_xp` | 1 | XP per target a cloud affected |
| | `max_targets` | 10 | most targets counted per cloud |
| `melee` | `extra_target_bonus_xp` | 0 | XP per additional target of one strike |
| | `max_extra_targets` | 5 | most additional targets counted |
| | `damage_xp_factor` | 1.0 | multiplier on damage XP from melee skills |
| | `throttle_ticks` | 10 | minimum ticks between two extra target awards |
| `summon` | `enabled` | true | credit what summons do to the spell that summoned them |
| | `damage_xp_factor` | 1.0 | multiplier on XP from spells a summon casts |
| | `melee_xp_factor` | 1.0 | multiplier on XP from a summon's melee hits |
| | `max_xp_per_cast` | 10 | most XP the summons of one cast can earn, kills not counted, 0 for no limit |
| `channel` | `cap_multiplier` | 3 | a channel pays at most this many times the XP of one tick on one target, 0 uses `max_xp` |
| | `max_xp` | 12 | flat cap, used when `cap_multiplier` is 0 |
| | `sustain_xp` | 1 | XP per further second the channel kept doing something |
| | `timeout_ticks` | 40 | ticks after which an interrupted channel is paid out |

## impact.json5

`enabled` at the top turns off everything except cast, damage, kill and heal XP.

| Section | Setting | Default |
| --- | --- | --- |
| `damage` | `xp` | 3 |
| | `kill_xp` | 5 |
| | `critical_bonus_xp` | 1 |
| | `critical_kill_bonus_xp` | 2 |
| `heal` | `xp` | 2 |
| | `critical_bonus_xp` | 1 |
| | `throttle_ticks` | 20 |
| | `full_heal_xp` | 5 |
| | `critical_full_heal_bonus_xp` | 2 |
| `status_effect` | `xp` | 1 |
| | `amplifier_xp` | 1 |
| | `amplifier_max` | 5 |
| | `max_stack_xp` | 3 |
| | `self_buff_factor` | 0.5 |
| | `stash_max_xp` | 10 |
| `fire` | `xp` | 2 |
| `spawn` | `entity_xp` | 1 |
| | `max_counted` | 5 |
| | `count_decay` | 0.8 |
| `summon` | `extra_entity_xp` | 1 |
| | `max_counted` | 5 |
| | `count_decay` | 0.8 |
| `teleport` | `xp` | 1 |
| | `blocks_per_step` | 4 |
| | `max_xp` | 5 |
| `cooldown` | `xp` | 2 |
| | `seconds_per_step` | 5 |
| | `max_xp` | 6 |
| `aggro` | `xp` | 2 |
| `disrupt` | `xp` | 3 |
| `immunity` | `enabled` | true |
| | `damage_xp` | 1 |
| | `damage_per_step` | 5 |
| | `damage_max_xp` | 3 |
| | `hit_throttle_ticks` | 10 |
| | `require_attacker` | true |
| | `effect_xp` | 1 |
| | `effect_amplifier_xp` | 1 |
| | `max_xp` | 10 |
| `velocity` | `xp` | 1 |
| `custom` | `xp` | 1 |

What each of these pays for is explained in [XP Sources](XP-Sources).

## client.json5

| Section | Setting | Default | Meaning |
| --- | --- | --- | --- |
| `gui` | `refresh_ticks` | 20 | ticks between progress refreshes while the level screen is open |
| | `last_tab` | empty | the tab that was open last, saved by the level screen |
| `tooltip` | `show_level` | true | spell level line in Spell Engine tooltips |
| `hud` | `enabled` | true | show the HUD badges |
| `level_up` | `message` | SERVER | your own choice for level up messages: `SERVER` follows the server, `ON` and `OFF` override it |
| | `sound` | SERVER | the same for the level up sound |

Position, size, how many badges show at once and how long they stay are shared with my other mods and live in `config/mrpg_lib/hud_client.json` (More RPG Library). More RPG Library has its own settings screen for them in Mod Menu or the mod list.
