package com.spell_leveling.client;

import java.util.List;

import com.spell_leveling.group.LevelingGroups;
import com.spell_leveling.level.ProgressAccess;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.spell_engine.api.spell.Spell;

public final class SpellLevelLine {
    public static void add(Holder<Spell> spell, Player player, int indent, List<Component> lines) {
        if (!ClientSettings.get().tooltip.show_level) {
            return;
        }
        ResourceLocation id = spell.unwrapKey().map(key -> LevelingGroups.canonical(key.location())).orElse(null);
        LevelingGroups.Resolved resolved = id == null ? null : LevelingGroups.forSpell(id).orElse(null);
        if (resolved == null || resolved.entry() == null) {
            return;
        }
        int level = ProgressAccess.levelOf(player, id);
        if (level <= 0) {
            return;
        }
        int max = resolved.group().maxLevelOf(resolved.entry());
        Component text = max >= 0
                ? Component.translatable("spell_leveling.tooltip.level", level, max)
                : Component.translatable("spell_leveling.tooltip.level_unbounded", level);
        lines.add(Component.literal(" ".repeat(Math.max(0, indent))).append(text.copy().withStyle(style -> style.withColor(resolved.group().color()))));
    }
}
