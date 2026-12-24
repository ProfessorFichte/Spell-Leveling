package com.spell_leveling.client;

import com.mrpg_lib.api.client.hud.HudSource;
import com.mrpg_lib.api.client.hud.RpgHud;
import com.mrpg_lib.api.hud.Badge;
import com.mrpg_lib.api.hud.BadgeIcon;
import com.spell_leveling.SpellLeveling;
import com.spell_leveling.group.LevelingGroups;
import com.spell_leveling.level.SpellProgress;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.spell_engine.client.util.SpellRender;

/** Turns spell XP gains into badges on the shared More RPG Library HUD. */
public final class SpellBadges {
    // Namespace spell_leveling, so the library picks up assets/spell_leveling/textures/gui/sprites/hud/badge.png
    public static final ResourceLocation SOURCE = ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID, "spell_xp");

    private SpellBadges() {
    }

    public static void register() {
        RpgHud.registerSource(HudSource.builder(SOURCE)
                .name(Component.translatable("spell_leveling.hud.source"))
                .badgesWhen(() -> ClientSettings.get().hud.enabled)
                .build());
    }

    public static void onGain(ResourceLocation spell, SpellProgress before, SpellProgress after) {
        LevelingGroups.Resolved resolved = LevelingGroups.forSpell(spell).orElse(null);
        if (resolved == null || resolved.entry() == null) {
            return;
        }
        if (before != null && before.level() == after.level() && before.xp() == after.xp()) {
            return;
        }
        int max = resolved.group().maxLevelOf(resolved.entry());
        boolean atMax = max >= 0 && after.level() >= max;
        long needed = resolved.group().xpCurveOf(resolved.entry()).xpToReach(after.level() + 1);
        float progress = atMax ? 1f : (float) Mth.clamp(after.xp() / (double) Math.max(1, needed), 0, 1);
        boolean leveledUp = before != null && after.level() > before.level();
        RpgHud.pushBadge(Badge.builder(SOURCE, spell.toString())
                .icon(BadgeIcon.texture(SpellRender.iconTexture(spell)))
                .title(Component.translatable("spell." + spell.getNamespace() + "." + spell.getPath() + ".name"))
                .value(Component.translatable("spell_leveling.hud.level", after.level()))
                .progress(progress)
                .color(resolved.group().color())
                .levelUp(leveledUp)
                .build());
    }
}
