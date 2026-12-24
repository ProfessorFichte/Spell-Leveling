# GUI and HUD

## The level screen

Press **K** to open the RPG Hub from More RPG Library and pick Spell Leveling. Esc takes you back to the hub. If you want a direct key, bind "Open Spell Leveling" in the controls.

- Every leveling group is a tab, for example Fire Magic or Archery.
- A spell only shows up after you cast it once, and a tab only shows up once it has a spell in it.
- Each row has the spell icon, the level, and an XP bar in the group's color.
- Hover a spell to see its active modifiers. Each line shows the value now, the value at the next level, and the value at max level.
- A spell that is in several groups appears in each of their tabs, with the level and bonuses of its main group, and the tooltip says so.
- If a spell has level rewards, they're listed at the bottom of that tooltip. Green means you have it, gray means you don't yet.
- If the group has its own XP bar, it is the first row of the tab, with the group icon, group level and XP. Its tooltip lists the group bonuses, rewards and the passives that feed it.
- A group level without its own bar shows in the tab header as "Group level X".
- With more than six tabs you get arrows to scroll through them.

The screen opens on the tab you looked at last, even after restarting the game.

## Spell level in the tooltip

Once a spell has a level, its Spell Engine tooltip shows a line like `Spell Level 7 / 50` under the spell name, in the group's color. You can turn it off in the client settings.

## HUD badges

While a spell gains XP, a small badge shows up on your HUD with the spell icon, its level and a mini XP bar. When the spell levels up, the level number turns yellow and a "Level Up!" line pops up. A badge fades out a few seconds after the last XP.

The badges use the shared HUD of More RPG Library, so they sit in the same stack as badges from my other mods.

- Position and size are set in the More RPG Library settings (Mod Menu on Fabric, mod list on NeoForge). Pick a screen corner or edge as anchor and an offset from it, so they stay in place when you resize the window.
- How many show at once (3 by default) and how long they stay are set in `config/mrpg_lib/hud_client.json`. If more spells gain XP than fit, the oldest badge makes room.
- Turning the Spell Leveling badges off is still in the Spell Leveling settings.

## Level up messages

Level up messages and the level up sound follow the server by default. Under Level Up in the client settings you can turn each of them on or off for yourself.

## Settings

Open them through Mod Menu on Fabric, or through the mod list on NeoForge. All config values show with a description on each one. Without Mod Menu or Cloth Config, edit the config files.

The XP settings (the Server, Delivery and Impact tabs) belong to the server. Changing them in your own game only matters in singleplayer, or if you host the world. All files are listed in [Config](Config).
