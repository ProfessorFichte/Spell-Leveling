# GUI and HUD

## The level screen

Press **K** (you can rebind it in the controls) to open the screen.

- Every leveling group is a tab, for example Fire Magic or Archery.
- A spell only shows up after you cast it once, and a tab only shows up once it has a spell in it.
- Each row has the spell icon, the level, and an XP bar in the group's color.
- Hover a spell to see its active modifiers. Each line shows the value now, the value at the next level, and the value at max level.
- A spell that is in several groups appears in each of their tabs, with the level and bonuses of its main group, and the tooltip says so.
- If a spell has level rewards, they're listed at the bottom of that tooltip. Green means you have it, gray means you don't yet.
- If the group has its own XP bar, it is the first row of the tab, with the group icon, group level and XP. Its tooltip lists the group bonuses, rewards and the passives that feed it.
- A group level without its own bar shows in the tab header as "Group level X".
- With more than six tabs you get arrows to scroll through them.
- The **Options** button under the window opens the settings.

## Spell level in the tooltip

Once a spell has a level, its Spell Engine tooltip shows a line like `Spell Level 7 / 50` under the spell name, in the group's color. You can turn it off in the client settings.

## HUD badges

While a spell gains XP, a small badge shows up on your HUD with the spell icon, its level and a mini XP bar. When the spell levels up, the level number turns yellow. A badge fades out a few seconds after the last XP.

- You can turn the badges off, pick one of three sizes, and set how many can show at once (3 by default). If more spells gain XP than fit, the oldest badge makes room.
- To move them, open **Options > Move HUD** and drag the badges where you want them. They stick to the nearest screen corner, so they stay in place when you resize the window.

## Settings

Open them with the **Options** button in the level screen, through Mod Menu on Fabric, or through the mod list on NeoForge.

- **Settings** opens all config values with a description on each one.
- **Move HUD** opens the screen for dragging the badges.

The XP settings (the Server, Delivery and Impact tabs) belong to the server. Changing them in your own game only matters in singleplayer, or if you host the world. All files are listed in [Config](Config).
