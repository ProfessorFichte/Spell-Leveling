package com.spell_leveling.xp;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import com.spell_leveling.SpellLeveling;
import com.spell_leveling.config.ImpactConfig;
import com.spell_leveling.group.LevelingGroups;
import com.spell_leveling.mixin.LivingEntityAccess;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.spell_engine.api.effect.Protection;
import net.spell_engine.api.entity.LivingEntityImmunity;
import net.spell_engine.api.spell.Spell;

public final class ImmunityXp {
    /** Effects that stop hits with their own code instead of Spell Engine's Protection. */
    public static final TagKey<MobEffect> SHIELD_EFFECTS = TagKey.create(Registries.MOB_EFFECT, ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID, "shields"));

    private static final class Shield {
        final UUID caster;
        final ResourceLocation spell;
        Holder<MobEffect> effect;
        long expires;
        double xp;
        int hits;
        int effects;
        long lastHit = Long.MIN_VALUE / 2;

        Shield(UUID caster, ResourceLocation spell) {
            this.caster = caster;
            this.spell = spell;
        }
    }

    private static final Map<UUID, Shield> SHIELDS = new HashMap<>();

    public static void onImpact(XpScope.Frame frame, Entity target, Spell.Impact.Action action) {
        if (frame.summon() || !(target instanceof LivingEntity living) || !XpSettings.get().impact.immunity.enabled) {
            return;
        }
        long now = living.level().getGameTime();
        Holder<MobEffect> effect = null;
        long expires;
        if (action.type == Spell.Impact.Action.Type.IMMUNITY && action.immunity != null) {
            expires = now + action.immunity.duration_ticks;
        } else if (action.type == Spell.Impact.Action.Type.STATUS_EFFECT && action.status_effect != null && action.status_effect.remove == null) {
            effect = protection(action.status_effect.effect_id);
            MobEffectInstance instance = effect == null ? null : living.getEffect(effect);
            if (instance == null) {
                return;
            }
            expires = instance.isInfiniteDuration() ? Long.MAX_VALUE : now + instance.getDuration();
        } else {
            return;
        }
        ResourceLocation spell = LevelingGroups.canonical(frame.spellId());
        Shield shield = SHIELDS.get(living.getUUID());
        if (shield == null || !shield.caster.equals(frame.caster().getUUID()) || !shield.spell.equals(spell)) {
            if (shield != null) {
                pay(frame.caster().server.getPlayerList().getPlayer(shield.caster), shield);
            }
            shield = new Shield(frame.caster().getUUID(), spell);
            SHIELDS.put(living.getUUID(), shield);
            if (XpDebug.on()) {
                XpDebug.log(frame.caster().getName().getString() + " " + spell.getPath() + " shield opened on " + XpDebug.who(living.getUUID()));
            }
        }
        shield.effect = effect;
        shield.expires = expires;
    }

    private static Holder<MobEffect> protection(String effectId) {
        ResourceLocation id = effectId == null ? null : ResourceLocation.tryParse(effectId);
        Holder<MobEffect> holder = id == null ? null : BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
        return holder != null && (holder.is(SHIELD_EFFECTS) || holder.unwrapKey().filter(Protection.PROTECTIONS::containsKey).isPresent()) ? holder : null;
    }

    // Has to be asked before the hit runs, a Protection effect can be used up by the hit it blocks.
    public static boolean blocks(LivingEntity target, DamageSource source, float amount) {
        if (SHIELDS.isEmpty() || amount <= 0 || target.level().isClientSide || !SHIELDS.containsKey(target.getUUID())) {
            return false;
        }
        if (target.isDeadOrDying() || target.isInvulnerable() || target instanceof ServerPlayer player && player.getAbilities().invulnerable) {
            return false;
        }
        if (target.invulnerableTime > 10.0F && !source.is(DamageTypeTags.BYPASSES_COOLDOWN) && amount <= ((LivingEntityAccess) target).spell_leveling$lastHurt()) {
            return false;
        }
        if (LivingEntityImmunity.isImmune(target, source)) {
            return true;
        }
        for (Holder<MobEffect> effect : target.getActiveEffectsMap().keySet()) {
            if (effect.is(SHIELD_EFFECTS)) {
                return true;
            }
            Protection.Entry entry = effect.unwrapKey().map(Protection.PROTECTIONS::get).orElse(null);
            if (entry != null && (entry.protects() == null || source.is(entry.protects()))) {
                return true;
            }
        }
        return false;
    }

    public static void onBlocked(LivingEntity target, DamageSource source, float amount) {
        Shield shield = SHIELDS.get(target.getUUID());
        ImpactConfig.Immunity config = XpSettings.get().impact.immunity;
        if (shield == null) {
            return;
        }
        if (config.require_attacker && (!(source.getEntity() instanceof LivingEntity attacker) || attacker == target)) {
            return;
        }
        long now = target.level().getGameTime();
        if (now - shield.lastHit < config.hit_throttle_ticks) {
            return;
        }
        shield.lastHit = now;
        shield.hits++;
        double steps = config.damage_per_step <= 0 ? 0 : Math.floor(amount / config.damage_per_step);
        shield.xp += Math.min(config.damage_max_xp, config.damage_xp * (1 + steps));
    }

    public static void onEffect(LivingEntity target, MobEffectInstance instance) {
        if (SHIELDS.isEmpty() || target.level().isClientSide || instance.getEffect().value().isBeneficial()) {
            return;
        }
        Shield shield = SHIELDS.get(target.getUUID());
        if (shield == null || !(target instanceof LivingEntityImmunity.Owner owner)
                || owner.getImmunities().stream().noneMatch(LivingEntityImmunity.Entry::effectAnyHarmful)) {
            return;
        }
        ImpactConfig.Immunity config = XpSettings.get().impact.immunity;
        shield.effects++;
        shield.xp += config.effect_xp + config.effect_amplifier_xp * instance.getAmplifier();
    }

    public static void tick(ServerPlayer player) {
        if (SHIELDS.isEmpty()) {
            return;
        }
        long now = player.level().getGameTime();
        Iterator<Map.Entry<UUID, Shield>> iterator = SHIELDS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Shield> entry = iterator.next();
            Shield shield = entry.getValue();
            if (shield.caster.equals(player.getUUID()) && ended(player, entry.getKey(), shield, now)) {
                iterator.remove();
                pay(player, shield);
            }
        }
    }

    private static boolean ended(ServerPlayer player, UUID targetId, Shield shield, long now) {
        if (now >= shield.expires) {
            return true;
        }
        if (shield.effect == null) {
            return false;
        }
        Entity target = targetId.equals(player.getUUID()) ? player : player.serverLevel().getEntity(targetId);
        return !(target instanceof LivingEntity living) || !living.isAlive() || !living.hasEffect(shield.effect);
    }

    public static void closeAll(ServerPlayer player) {
        Iterator<Shield> iterator = SHIELDS.values().iterator();
        while (iterator.hasNext()) {
            Shield shield = iterator.next();
            if (shield.caster.equals(player.getUUID())) {
                iterator.remove();
                pay(player, shield);
            }
        }
    }

    public static void clear() {
        SHIELDS.clear();
    }

    private static void pay(ServerPlayer caster, Shield shield) {
        if (caster == null || shield.xp <= 0) {
            return;
        }
        double max = XpSettings.get().impact.immunity.max_xp;
        String label = XpDebug.on() ? String.format("shield summary: %d hits and %d effects blocked, %.2f collected, cap %.1f", shield.hits, shield.effects, shield.xp, max) : null;
        XpEngine.award(caster, shield.spell, Math.min(max, shield.xp), label);
    }
}
