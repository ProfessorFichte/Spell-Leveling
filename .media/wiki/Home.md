<div align="center" style="text-align:center">

<!-- IMAGE: .media/images/spell_leveling_banner.png | Spell Leveling banner -->

<!-- TODO: add CurseForge, Modrinth and GitHub URLs to the badges -->
[![CurseForge](https://img.shields.io/badge/curseforge-black?style=for-the-badge&logo=curseforge&labelColor=black&color=grey)](TODO_CURSEFORGE_URL) [![Modrinth](https://img.shields.io/badge/modrinth-black?style=for-the-badge&logo=modrinth&labelColor=black&color=grey)](TODO_MODRINTH_URL) [![Discord](https://img.shields.io/discord/1209063880790376468?style=for-the-badge&logo=discord&label=discord&labelColor=black&color=grey)](https://discord.com/invite/AShKd5XrTu) [![Ko-fi](https://img.shields.io/badge/donations-black?style=for-the-badge&logo=kofi&labelColor=black&color=grey)](https://ko-fi.com/fichteee) [![GitHub](https://img.shields.io/badge/github-black?style=for-the-badge&logo=github&labelColor=black&color=grey)](TODO_GITHUB_URL)

# Welcome to the Spell Leveling Wiki!

</div>

I wanted spells to grow with you, so every Spell Engine spell gets its own level. You use a spell, it earns XP, it levels up, and that one spell gets stronger: more power, more crit, a shorter cooldown, more range and so on. Everyone has their own progress. Mobs and summons never level anything.

Works with Spell Engine 1.10.9 or newer on Minecraft 1.21.1, Fabric and NeoForge.

## Required mods

[Spell Engine](https://modrinth.com/mod/spell-engine), Spell Power and Cloth Config. Fabric also needs Fabric API. Mod Menu is optional on Fabric.

## The short version

- Press **K** to open the RPG Hub, then pick Spell Leveling.
- A spell shows up there after you cast it once.
- Casting gives 1 XP. Hitting, killing, healing, buffing and so on give more.
- The first XP makes a spell level 1. Each level after that costs more than the one before.
- Each level moves the spell's bonuses along their curves. In the example groups a spell starts a bit weaker than normal and passes its normal strength around level 5 to 10.

## For players and modpack makers

- [How Leveling Works](How-Leveling-Works): levels, XP and what a level gives you.
- [GUI and HUD](GUI-and-HUD): the level screen, the HUD badges, the tooltip line and the settings.
- [Level Rewards](Level-Rewards): extra spells that unlock at a set level.

## For datapack makers

- [Leveling Groups](Leveling-Groups): the group json format, shared spells and the group level.
- [XP Curves](XP-Curves): how much XP a level costs, all seven curve modes with charts.
- [Level Bonuses](Level-Bonuses): modifier curves and starting penalties.
- [XP Sources](XP-Sources): every action that gives XP, with the numbers and the limits.
- [Config](Config): the four config files.
- [Commands](Commands): all `/spell_leveling` commands.

I also made a [curve explorer](curve-explorer.html), a small page with sliders to try out XP and bonus curves before you put them in a group file. GitHub wiki pages can't run scripts, so it's a separate file. Download it and open it in your browser, or host it with GitHub Pages.

## For mod developers

- [Datagen](Datagen): make groups from code.
- [Compat](Compat): other mods, helper spells, summons and Spell Engine changes.
