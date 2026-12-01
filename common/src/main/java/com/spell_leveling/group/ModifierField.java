package com.spell_leveling.group;

import com.mojang.serialization.Codec;

import net.spell_engine.api.spell.Spell;

public enum ModifierField {
    POWER_MULTIPLIER((modifier, value) -> impact(modifier).power_multiplier = (float) value),
    CRITICAL_CHANCE_BONUS((modifier, value) -> impact(modifier).critical_chance_bonus = (float) value),
    CRITICAL_DAMAGE_BONUS((modifier, value) -> impact(modifier).critical_damage_bonus = (float) value),
    COOLDOWN_DURATION_DEDUCT((modifier, value) -> modifier.cooldown_duration_deduct = (float) value),
    RANGE_ADD((modifier, value) -> modifier.range_add = (float) value),
    EFFECT_AMPLIFIER_ADD((modifier, value) -> modifier.effect_amplifier_add = (int) Math.floor(value)),
    EFFECT_DURATION_ADD((modifier, value) -> modifier.effect_duration_add = (float) value),
    SPAWN_DURATION_ADD((modifier, value) -> modifier.spawn_duration_add = (float) value),
    TELEPORT_DISTANCE_ADD((modifier, value) -> modifier.teleport_distance_add = (float) value),
    MELEE_DAMAGE_MULTIPLIER((modifier, value) -> modifier.melee_damage_multiplier = (float) value),
    PROJECTILE_SCALE_MULTIPLY((modifier, value) -> modifier.projectile_scale_multiply = (float) value),
    EFFECT_AMPLIFIER_CAP_ADD((modifier, value) -> modifier.effect_amplifier_cap_add = (int) Math.floor(value)),
    SUMMON_ACTIVE_SECONDS_ADD((modifier, value) -> modifier.summon_behaviour.lifespan.active_seconds_add = (int) Math.floor(value)),
    SUMMON_SPAWN_COUNT_ADD((modifier, value) -> modifier.summon_spawn_count_add = (int) Math.floor(value)),
    SUMMON_GROUP_COUNT_ADD((modifier, value) -> modifier.summon_group_count_add = (int) Math.floor(value)),
    CHANNEL_TICKS_ADD((modifier, value) -> modifier.channel_ticks_add = (int) Math.floor(value)),
    KNOCKBACK_MULTIPLY_BASE((modifier, value) -> modifier.knockback_multiply_base = (float) value),
    METEOR_LAUNCH_RADIUS_ADD((modifier, value) -> modifier.meteor_launch_radius_add = (float) value),
    CLOUD_RADIUS_ADD((modifier, value) -> modifier.cloud.radius_add = (float) value),
    MELEE_MOMENTUM_ADD((modifier, value) -> modifier.melee_momentum_add = (float) value),
    EFFECT_ATTRIBUTE_MULTIPLIER((modifier, value) -> {
    });

    public static final Codec<ModifierField> CODEC = LevelingCodecs.enumOf(ModifierField.class);

    private final Applier applier;

    ModifierField(Applier applier) {
        this.applier = applier;
    }

    public void apply(Spell.Modifier modifier, double value) {
        applier.apply(modifier, value);
    }

    private interface Applier {
        void apply(Spell.Modifier modifier, double value);
    }

    private static Spell.Impact.Modifier impact(Spell.Modifier modifier) {
        if (modifier.power_modifier == null) {
            modifier.power_modifier = new Spell.Impact.Modifier();
        }
        return modifier.power_modifier;
    }
}
