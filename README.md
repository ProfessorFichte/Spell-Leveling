<div align="center" style="text-align:center">
<!-- IMAGE: .media/images/spell_leveling_banner.png | Spell Leveling banner -->
<h1>Level up your spells and make them stronger with every cast!</h1>
<a href="https://discord.com/invite/AShKd5XrTu"><img src="https://img.shields.io/discord/1209063880790376468?style=for-the-badge&amp;logo=discord&amp;label=discord&amp;labelColor=black&amp;color=grey" alt="Discord"></a>
<a href="https://ko-fi.com/fichteee"><img src="https://img.shields.io/badge/donations-black?style=for-the-badge&amp;logo=kofi&amp;labelColor=black&amp;color=grey" alt="Ko-fi"></a>
<a href="https://github.com/ProfessorFichte/Spell-Leveling"><img src="https://img.shields.io/badge/github-black?style=for-the-badge&amp;logo=github&amp;labelColor=black&amp;color=grey" alt="GitHub"></a>
</div>

---

## 📂 Installation

### Required Mods

<table>
<thead><tr><th>Mod</th><th>Download</th></tr></thead>
<tbody>
<tr><td><b>Spell Engine</b></td><td><a href="https://www.curseforge.com/minecraft/mc-mods/spell-engine"><img src="https://img.shields.io/badge/-CurseForge-F16436?style=flat-square&logo=curseforge&logoColor=white" alt="CurseForge"></a> <a href="https://modrinth.com/mod/spell-engine"><img src="https://img.shields.io/badge/-Modrinth-00AF5C?style=flat-square&logo=modrinth&logoColor=white" alt="Modrinth"></a></td></tr>
<tr><td><b>Spell Power</b></td><td><a href="https://www.curseforge.com/minecraft/mc-mods/spell-power"><img src="https://img.shields.io/badge/-CurseForge-F16436?style=flat-square&logo=curseforge&logoColor=white" alt="CurseForge"></a> <a href="https://modrinth.com/mod/spell-power"><img src="https://img.shields.io/badge/-Modrinth-00AF5C?style=flat-square&logo=modrinth&logoColor=white" alt="Modrinth"></a></td></tr>
<tr><td><b>More RPG Library</b></td><td><a href="https://www.curseforge.com/minecraft/mc-mods/more-rpg-library"><img src="https://img.shields.io/badge/-CurseForge-F16436?style=flat-square&logo=curseforge&logoColor=white" alt="CurseForge"></a> <a href="https://modrinth.com/mod/more-rpg-library"><img src="https://img.shields.io/badge/-Modrinth-00AF5C?style=flat-square&logo=modrinth&logoColor=white" alt="Modrinth"></a></td></tr>
<tr><td><b>Cloth Config</b></td><td><a href="https://www.curseforge.com/minecraft/mc-mods/cloth-config"><img src="https://img.shields.io/badge/-CurseForge-F16436?style=flat-square&logo=curseforge&logoColor=white" alt="CurseForge"></a> <a href="https://modrinth.com/mod/cloth-config"><img src="https://img.shields.io/badge/-Modrinth-00AF5C?style=flat-square&logo=modrinth&logoColor=white" alt="Modrinth"></a></td></tr>
<tr><td><b>Fabric API (Fabric only)</b></td><td><a href="https://www.curseforge.com/minecraft/mc-mods/fabric-api"><img src="https://img.shields.io/badge/-CurseForge-F16436?style=flat-square&logo=curseforge&logoColor=white" alt="CurseForge"></a> <a href="https://modrinth.com/mod/fabric-api"><img src="https://img.shields.io/badge/-Modrinth-00AF5C?style=flat-square&logo=modrinth&logoColor=white" alt="Modrinth"></a></td></tr>
</tbody></table>

### Highly Recommended / Compatibility Mods

<details>
<summary><b>Show recommended &amp; compatible mods</b></summary>

<table>
<thead><tr><th>Mod</th><th>Compatibility Info</th><th>Download</th></tr></thead>
<tbody>
<tr><td><b>Mod Menu</b></td><td>Fabric only: opens the Spell Leveling settings from the mod list</td><td><a href="https://www.curseforge.com/minecraft/mc-mods/modmenu"><img src="https://img.shields.io/badge/-CurseForge-F16436?style=flat-square&logo=curseforge&logoColor=white" alt="CurseForge"></a> <a href="https://modrinth.com/mod/modmenu"><img src="https://img.shields.io/badge/-Modrinth-00AF5C?style=flat-square&logo=modrinth&logoColor=white" alt="Modrinth"></a></td></tr>
</tbody></table>

</details>

---

## 🕹️ Features

I wanted spells to feel like something you grow with, so every Spell Engine spell gets its own level. Cast it, hit things with it, kill with it, heal with it, and it levels up. A higher level makes that one spell stronger. Everyone has their own progress, and only players level up. Mobs and summons don't get any XP.

<!-- IMAGE: .media/images/spell_leveling_showcase.png | Spell Leveling showcase -->

### XP for what you do

Casting, damage, kills, healing, buffs, summons, channeling and shields all give XP. Spells with a long cooldown pay more than spam-able ones. Hitting many targets at once, or the same target over and over, pays less, so farming isn't worth much. See [XP Sources](https://github.com/ProfessorFichte/Spell-Leveling/wiki/XP-Sources).

<!-- IMAGE: .media/images/spell_leveling_xp.png | XP gain on the HUD -->

### Stronger with every level

Each level moves bonuses like power, crit chance, cooldown, range or summon time along a curve. Some groups start a spell with a penalty that wears off as you level it. See [Level Bonuses](https://github.com/ProfessorFichte/Spell-Leveling/wiki/Level-Bonuses) and [XP Curves](https://github.com/ProfessorFichte/Spell-Leveling/wiki/XP-Curves).

### Level rewards &amp; group level

A spell can unlock an extra spell at a set level, for example Fireball Mastery at Fireball level 50. A group also has a level of its own, calculated from its spells. That level brings bonuses, rewards and attribute bonuses. See [Level Rewards](https://github.com/ProfessorFichte/Spell-Leveling/wiki/Level-Rewards) and [Leveling Groups](https://github.com/ProfessorFichte/Spell-Leveling/wiki/Leveling-Groups).

<!-- IMAGE: .media/images/spell_leveling_rewards.png | Level reward in the tooltip -->

### Make your own groups

A leveling group is a single json file, in a datapack or a mod. You pick the spells, the XP curve and what each level gives. A spell can sit in more than one group. The nine example groups cover Wizards, Paladins, Priests, Archers, Rogues, Warriors and the RPG Series weapon skills. Commands for setting levels and XP are in [Commands](https://github.com/ProfessorFichte/Spell-Leveling/wiki/Commands).

---

## ⚙️ Configuration

<details>
<summary><b>Show config files</b></summary>

<table>
<thead><tr><th>Setting</th><th>File</th></tr></thead>
<tbody>
<tr><td>Global XP multiplier, level up message and sound, cast XP, grindstone XP, cooldown scaling, anti-farm limits, debug log</td><td><code>config/spell_leveling/server.json5</code></td></tr>
<tr><td>XP for projectiles, arrows, clouds, melee, summons and channels</td><td><code>config/spell_leveling/delivery.json5</code></td></tr>
<tr><td>XP for damage, heals, status effects, fire, spawns, teleports, shields and other impacts</td><td><code>config/spell_leveling/impact.json5</code></td></tr>
<tr><td>Level screen, tooltip line and HUD badges on/off</td><td><code>config/spell_leveling/client.json5</code></td></tr>
<tr><td>Badge position, size and timing (shared)</td><td><code>config/mrpg_lib/hud_client.json</code></td></tr>
</tbody></table>

Every setting has a comment in its file. If a spell isn't giving XP and you want to know why, turn on <code>debug_log</code> in <code>server.json5</code>. The log then tells you what happened. Every line starts with <code>[SL-XP]</code>.

</details>

---

## 🙌 Credits

<details>
<summary><b>Show credits</b></summary>

<table>
<thead><tr><th>Who</th><th>Contribution</th></tr></thead>
<tbody>
<tr><td>Daedelus</td><td>Created the amazing Spell Engine API</td></tr>

</tbody></table>

</details>

---

<div align="center" style="text-align:center">
<h3>Check out my other RPG-themed mods!</h3>
<!-- BANNERS:own -->
<table>
<tbody>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/additional-rpg-jewelry"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/additional_jewelry_banner_275x220.png" alt="Additional RPG Jewelry"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/archers-expansion"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/archers_expansion_banner_275x220.png" alt="Archers Expansion"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/bard-more-rpg-classes"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/bard_banner_275x220.png" alt="Bard"></a></td></tr>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/berserker-rpg-class"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/berserker_banner_275x220.png" alt="Berserker"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/elemental-wizards-rpg"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/elemental_wizards_banner_275x220.png" alt="Elemental Wizards"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/forcemaster-rpg-class"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/forcemaster_banner_275x220.png" alt="Forcemaster"></a></td></tr>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/loot-n-explore"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/loot_n_explore_banner_275x220.png" alt="Loot &amp; Explore"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/witcher-rpg-class"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/witcher_banner_275x220.png" alt="Witcher"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/more-rpg-classes-skill-tree"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/mrpgc_skilltree_banner_275x220.png" alt="MRPGC Skill Tree Add-On"></a></td></tr>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/more-relics-rpg"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/more_relics_banner_275x220.png" alt="More Relics"></a></td></tr>
</tbody>
</table>
<!-- /BANNERS:own -->
</div>

<div align="center" style="text-align:center">
<h3>Discover more of the RPG Series by Daedelus</h3>
<!-- BANNERS:series -->
<table>
<tbody>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/archers"><img src="https://media.forgecdn.net/attachments/755/169/archers_full_275.png" alt="Archers"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/paladins-and-priests"><img src="https://media.forgecdn.net/attachments/755/170/paladins_full_275.png" alt="Paladins"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/wizards"><img src="https://media.forgecdn.net/attachments/755/171/wizards_full_275.png" alt="Wizards"></a></td></tr>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/rogues-and-warriors"><img src="https://media.forgecdn.net/attachments/899/332/rogues_full_bg_275.png" alt="Rogues"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/jewelry"><img src="https://media.forgecdn.net/attachments/760/387/jewelry_full_275.png" alt="Jewelry"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/relics-rpg"><img src="https://media.forgecdn.net/attachments/1103/296/relics_275-png.png" alt="Relics"></a></td></tr>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/arsenal-rpg-series"><img src="https://media.forgecdn.net/attachments/1103/295/arsenal_full_275-png.png" alt="Arsenal"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/armory-rpg-series"><img src="https://media.forgecdn.net/attachments/1311/866/armory_275-png.png" alt="Armory"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/skill-tree"><img src="https://media.forgecdn.net/attachments/1311/865/skilltree_275-png.png" alt="Skill Tree"></a></td></tr>
</tbody>
</table>
<!-- /BANNERS:series -->
</div>

<div align="center" style="text-align:center">
<h3>More RPG content by other Spell Engine devs</h3>
<!-- BANNERS:others -->
<table>
<tbody>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/anarchy-rpg"><img src="https://media.forgecdn.net/attachments/1358/177/anarchy-png.png" alt="Anarchy"></a></td><td align="center" style="text-align:center"><a href="https://www.curseforge.com/minecraft/mc-mods/mercenaries-and-artificers"><img src="https://media.forgecdn.net/attachments/1346/857/merc_275-png.png" alt="Mercenaries and Artificers"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/death-knights"><img src="https://media.forgecdn.net/attachments/953/998/death_knights_275_2.png" alt="Death Knights"></a></td></tr>
</tbody>
</table>
<!-- /BANNERS:others -->
</div>

---

<div align="center" style="text-align:center">
<p>Found a bug or have an idea? Let me know on the <a href="https://discord.com/invite/AShKd5XrTu">Discord</a> or open an issue on <a href="https://github.com/ProfessorFichte/Spell-Leveling/issues">GitHub</a>.</p>
</div>
