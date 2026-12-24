package com.spell_leveling.xp;

import java.util.List;
import java.util.UUID;

import com.spell_leveling.group.LevelingGroups;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.internals.SpellModifiers;

public final class ImpactXp {
    public static void beforeImpact(Entity target, Spell.Impact impact) {
        XpScope.Frame frame = XpScope.current();
        if (frame != null && impact != null && impact.action != null && impact.action.status_effect != null) {
            frame.recordAmplifier(amplifierOf(target, impact.action.status_effect));
        }
    }

    private static int amplifierOf(Entity target, Spell.Impact.Action.StatusEffect effect) {
        ResourceLocation id = effect.effect_id == null ? null : ResourceLocation.tryParse(effect.effect_id);
        Holder<MobEffect> holder = id == null ? null : BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
        MobEffectInstance instance = holder == null || !(target instanceof LivingEntity living) ? null : living.getEffect(holder);
        return instance == null ? -1 : instance.getAmplifier();
    }

    private static boolean isStash(Holder<Spell> spell) {
        Spell.Delivery delivery = spell == null ? null : spell.value().deliver;
        return delivery != null && delivery.type == Spell.Delivery.Type.STASH_EFFECT;
    }

    public static void onImpact(LivingEntity caster, Entity target, Holder<Spell> spell, Spell.Impact impact) {
        XpScope.Frame frame = XpScope.current();
        XpConfig config = XpSettings.get();
        if (frame == null || !config.impact.enabled || impact == null || impact.action == null || impact.action.type == null) {
            return;
        }
        Spell.Impact.Action action = impact.action;
        ImmunityXp.onImpact(frame, target, action);
        String tag;
        double base;
        switch (action.type) {
            case STATUS_EFFECT -> {
                tag = "status_effect";
                base = statusEffect(action.status_effect, target, config);
            }
            case FIRE -> {
                tag = "fire";
                base = config.impact.fire.xp;
            }
            case SPAWN -> {
                tag = "spawn";
                base = action.spawns == null ? 0 : decaying(config.impact.spawn.entity_xp, action.spawns.size(), config.impact.spawn.max_counted, config.impact.spawn.count_decay);
            }
            case SUMMON -> {
                tag = "summon_extra";
                base = action.summon == null ? 0 : decaying(config.impact.summon.extra_entity_xp, summonCount(frame, spell, action.summon) - 1, config.impact.summon.max_counted, config.impact.summon.count_decay);
            }
            case TELEPORT -> {
                tag = "teleport";
                base = teleport(frame, caster, target, config);
            }
            case COOLDOWN -> {
                tag = "cooldown";
                base = cooldown(action.cooldown, config);
            }
            case AGGRO -> {
                tag = "aggro";
                base = config.impact.aggro.xp;
            }
            case DISRUPT -> {
                tag = "disrupt";
                base = config.impact.disrupt.xp;
            }
            case VELOCITY -> {
                tag = "velocity";
                base = config.impact.velocity.xp;
            }
            case CUSTOM -> {
                tag = "custom";
                base = config.impact.custom.xp;
            }
            default -> {
                return;
            }
        }
        if (base <= 0) {
            return;
        }
        if (action.type == Spell.Impact.Action.Type.STATUS_EFFECT && !frame.summon() && target == frame.caster()) {
            ResourceLocation spellId = frame.spellId();
            if (isStash(spell)) {
                if (amplifierOf(target, action.status_effect) <= frame.amplifierBefore()) {
                    return;
                }
                double paid = StashXp.limit(frame.caster().getUUID(), spellId, base * config.impact.status_effect.self_buff_factor,
                        config.impact.status_effect.stash_max_xp, frame.caster().level().getGameTime());
                if (paid > 0) {
                    XpEngine.award(frame.caster(), spellId, paid, XpDebug.on() ? "stash_effect, base " + String.format("%.2f", base) : null);
                }
                return;
            }
            if (!ChannelXp.stack(frame.caster(), spellId, base)) {
                XpEngine.award(frame.caster(), spellId, base * config.impact.status_effect.self_buff_factor, XpDebug.on() ? "self_status_effect, base " + String.format("%.2f", base) : null);
            }
            return;
        }
        Entity subject = target != null ? target : caster;
        UUID subjectId = subject == null ? frame.caster().getUUID() : subject.getUUID();
        XpThrottle.DamageResult result = XpThrottle.impact(frame.caster().getUUID(), frame.spellId(), tag, subjectId, frame.caster().level().getGameTime(), config);
        double xp = base * result.hit();
        if (frame.summon()) {
            xp *= config.delivery.summon.damage_xp_factor;
            xp = SummonCast.limit(frame.caster().getUUID(), LevelingGroups.canonical(frame.spellId()), xp, config.delivery.summon.max_xp_per_cast, frame.caster().level().getGameTime());
        }
        String label = null;
        if (XpDebug.on()) {
            label = (frame.summon() ? "summon_" : "") + tag + ", base " + String.format("%.2f", base) + ", hit x" + String.format("%.3f", result.hit()) + " target x" + String.format("%.3f", result.target());
        }
        XpEngine.award(frame.caster(), frame.spellId(), xp, label);
    }

    public static double singleTargetXp(List<Spell.Impact> impacts, XpConfig config) {
        if (impacts == null) {
            return 0;
        }
        double total = 0;
        for (Spell.Impact impact : impacts) {
            if (impact == null || impact.action == null || impact.action.type == null) {
                continue;
            }
            Spell.Impact.Action action = impact.action;
            if (action.type == Spell.Impact.Action.Type.DAMAGE) {
                total += config.impact.damage.xp;
            } else if (action.type == Spell.Impact.Action.Type.HEAL) {
                total += config.impact.heal.xp;
            } else if (config.impact.enabled) {
                total += switch (action.type) {
                    case STATUS_EFFECT -> action.status_effect == null || action.status_effect.remove != null ? 0
                            : config.impact.status_effect.xp + config.impact.status_effect.amplifier_xp * Math.min(action.status_effect.amplifier, config.impact.status_effect.amplifier_max);
                    case FIRE -> config.impact.fire.xp;
                    case TELEPORT -> config.impact.teleport.xp;
                    case COOLDOWN -> config.impact.cooldown.xp;
                    case AGGRO -> config.impact.aggro.xp;
                    case DISRUPT -> config.impact.disrupt.xp;
                    case VELOCITY -> config.impact.velocity.xp;
                    case CUSTOM -> config.impact.custom.xp;
                    default -> 0;
                };
            }
        }
        return total;
    }

    private static int summonCount(XpScope.Frame frame, Holder<Spell> spell, Spell.Impact.Action.Summon summon) {
        int spawns = summon.spawn_count;
        int groups = summon.group_count;
        if (spell != null && frame.caster() != null) {
            for (Spell.Modifier modifier : SpellModifiers.of(frame.caster(), spell)) {
                spawns += modifier.summon_spawn_count_add;
                groups += modifier.summon_group_count_add;
            }
        }
        return Math.max(1, spawns) * Math.max(1, groups);
    }

    private static double statusEffect(Spell.Impact.Action.StatusEffect effect, Entity target, XpConfig config) {
        if (effect == null || effect.remove != null || effect.effect_id == null || effect.effect_id.isEmpty()) {
            return 0;
        }
        double xp = config.impact.status_effect.xp;
        if (!(target instanceof LivingEntity living)) {
            return xp;
        }
        ResourceLocation id = ResourceLocation.tryParse(effect.effect_id);
        if (id == null) {
            return xp;
        }
        Holder<MobEffect> holder = BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
        MobEffectInstance instance = holder == null ? null : living.getEffect(holder);
        if (instance == null) {
            return xp;
        }
        int amplifier = instance.getAmplifier();
        xp += config.impact.status_effect.amplifier_xp * Math.min(amplifier, config.impact.status_effect.amplifier_max);
        if (effect.apply_mode != null && effect.apply_mode.name().equals("ADD") && effect.amplifier_cap > 0 && amplifier >= effect.amplifier_cap) {
            xp += config.impact.status_effect.max_stack_xp;
        }
        return xp;
    }

    private static double teleport(XpScope.Frame frame, LivingEntity caster, Entity target, XpConfig config) {
        double moved = 0;
        if (caster != null && frame.casterStart() != null) {
            moved = Math.max(moved, distance(frame.casterStart(), caster.position()));
        }
        if (target != null && frame.targetStart() != null) {
            moved = Math.max(moved, distance(frame.targetStart(), target.position()));
        }
        if (moved < 1) {
            return 0;
        }
        double steps = Math.floor(moved / Math.max(0.1, config.impact.teleport.blocks_per_step));
        return Math.min(config.impact.teleport.max_xp, config.impact.teleport.xp * (1 + steps));
    }

    private static double cooldown(Spell.Impact.Action.Cooldown cooldown, XpConfig config) {
        if (cooldown == null) {
            return 0;
        }
        double seconds = Math.max(amount(cooldown.actives), amount(cooldown.passives));
        double steps = seconds / Math.max(0.1, config.impact.cooldown.seconds_per_step);
        return Math.min(config.impact.cooldown.max_xp, config.impact.cooldown.xp * (1 + steps));
    }

    private static double amount(Spell.Impact.Action.Cooldown.Modify modify) {
        if (modify == null) {
            return 0;
        }
        return Math.abs(modify.duration_add) + Math.abs(modify.duration_multiplier) * 5;
    }

    private static double decaying(double base, int count, int max, double decay) {
        double total = 0;
        for (int i = 0; i < count && i < max; i++) {
            total += base * Math.pow(decay, i);
        }
        return total;
    }

    private static double distance(Vec3 from, Vec3 to) {
        return from.distanceTo(to);
    }
}
