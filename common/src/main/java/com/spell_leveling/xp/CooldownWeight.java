package com.spell_leveling.xp;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.registry.SpellRegistry;

import com.spell_leveling.config.ServerConfig;

public final class CooldownWeight {
    public static double factor(ServerPlayer player, ResourceLocation spellId, ServerConfig.CooldownWeight config) {
        if (!config.enabled || config.exponent == 0) {
            return 1;
        }
        Spell spell = SpellRegistry.from(player.level()).get(spellId);
        double seconds = spell == null || spell.cost == null || spell.cost.cooldown == null ? 0 : spell.cost.cooldown.duration;
        double raw = Math.pow(Math.max(seconds, 0) / Math.max(config.reference_seconds, 0.01), config.exponent);
        return Math.max(config.min_factor, Math.min(config.max_factor, raw));
    }
}
