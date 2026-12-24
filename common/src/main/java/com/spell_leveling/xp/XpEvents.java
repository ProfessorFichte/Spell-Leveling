package com.spell_leveling.xp;

import com.spell_leveling.group.LevelingGroups;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.spell_engine.api.spell.event.SpellEvents;
import net.spell_engine.entity.SummonedEntity;
import net.spell_engine.internals.casting.SpellCast;

public final class XpEvents {
    public static void register() {
        SpellEvents.SPELL_CAST.register(args -> {
            if (!(args.caster() instanceof ServerPlayer player) || args.action() == SpellCast.Action.CHANNEL) {
                return;
            }
            XpEngine.idOf(args.spell()).ifPresent(id -> {
                SummonCast.reset(player.getUUID(), id);
                StashXp.reset(player.getUUID(), id);
                if (args.action() == SpellCast.Action.RELEASE) {
                    ChannelXp.close(player, id);
                }
                XpConfig config = XpSettings.get();
                if (XpThrottle.allowCast(player.getUUID(), id, player.level().getGameTime(), config.server.cast.throttle_ticks)) {
                    XpEngine.awardDirect(player, id, config.server.cast.xp, XpDebug.on() ? "cast " + args.action() : null);
                }
            });
        });
        SpellEvents.HEAL.register(args -> {
            if (!(args.caster() instanceof ServerPlayer player) || args.amount() <= 0) {
                return;
            }
            XpEngine.idOf(args.spell()).ifPresent(id -> {
                XpConfig config = XpSettings.get();
                if (!XpThrottle.allowHeal(player.getUUID(), id, player.level().getGameTime(), config.impact.heal.throttle_ticks)) {
                    return;
                }
                double xp = config.impact.heal.xp;
                String tag = "heal";
                XpScope.Frame frame = XpScope.current();
                boolean critical = frame != null && frame.consumeCritical();
                if (critical) {
                    xp += config.impact.heal.critical_bonus_xp;
                }
                LivingEntity healed = args.target();
                if (config.impact.enabled && frame != null && healed != null && frame.targetHealth() >= 0
                        && frame.targetHealth() < healed.getMaxHealth() - 0.01f && healed.getHealth() >= healed.getMaxHealth() - 0.01f) {
                    xp += config.impact.heal.full_heal_xp + (critical ? config.impact.heal.critical_full_heal_bonus_xp : 0);
                    tag = "heal_full";
                }
                XpEngine.award(player, id, xp, tag);
            });
        });
    }

    public static void onHurt(LivingEntity target, DamageSource source, boolean applied) {
        XpScope.Frame frame = XpScope.current();
        if (frame == null) {
            onSummonMelee(target, source, applied);
            return;
        }
        if (!applied || target == frame.caster() || target instanceof ArmorStand) {
            if (XpDebug.on()) {
                XpDebug.log(frame.caster().getName().getString() + " " + frame.spellId().getPath() + " +0 (hurt ignored: " + (!applied ? "damage not applied" : target == frame.caster() ? "target is caster" : "armor stand") + ")");
            }
            return;
        }
        boolean critical = frame.consumeCritical();
        if (!frame.summon() && source.getEntity() != frame.caster()) {
            if (XpDebug.on()) {
                XpDebug.log(frame.caster().getName().getString() + " " + frame.spellId().getPath() + " +0 (hurt ignored: damage source entity is " + source.getEntity() + ", not the caster)");
            }
            return;
        }
        XpConfig config = XpSettings.get();
        double factor = frame.summon() ? config.delivery.summon.damage_xp_factor : frame.melee() ? config.delivery.melee.damage_xp_factor : 1.0;
        String tag = frame.summon() ? "summon_damage" : frame.melee() ? "melee_hit" : "damage";
        if (frame.melee()) {
            frame.recordDamaged(target.getUUID());
        }
        credit(frame.caster(), frame.spellId(), target, critical, factor, tag, config);
    }

    private static void onSummonMelee(LivingEntity target, DamageSource source, boolean applied) {
        if (!applied || target.level().isClientSide || target instanceof ArmorStand) {
            return;
        }
        Entity attacker = source.getEntity();
        if (!(attacker instanceof SummonedEntity summon) || source.getDirectEntity() != summon || target == summon) {
            return;
        }
        XpConfig config = XpSettings.get();
        if (!config.delivery.summon.enabled || !(summon.getOwner() instanceof ServerPlayer owner) || target == owner) {
            return;
        }
        ResourceLocation spellId = ((SummonSpellAccess) summon).spell_leveling$summonSpell();
        if (spellId == null) {
            if (XpDebug.on()) {
                XpDebug.log(owner.getName().getString() + " summon melee ignored: summon has no remembered summon spell");
            }
            return;
        }
        credit(owner, spellId, target, false, config.delivery.summon.melee_xp_factor, "summon_melee", config);
    }

    private static void credit(ServerPlayer player, ResourceLocation spellId, LivingEntity target, boolean critical, double factor, String tag, XpConfig config) {
        XpThrottle.DamageResult result = XpThrottle.damage(player.getUUID(), spellId, target.getUUID(), player.level().getGameTime(), config);
        double xp = (config.impact.damage.xp + (critical ? config.impact.damage.critical_bonus_xp : 0)) * result.hit() * factor;
        if (tag.startsWith("summon")) {
            xp = SummonCast.limit(player.getUUID(), LevelingGroups.canonical(spellId), xp, config.delivery.summon.max_xp_per_cast, player.level().getGameTime());
        }
        if (target.isDeadOrDying()) {
            xp += (config.impact.damage.kill_xp + (critical ? config.impact.damage.critical_kill_bonus_xp : 0)) * result.target() * factor;
        }
        String label = null;
        if (XpDebug.on()) {
            label = tag + (critical ? "+crit" : "") + (target.isDeadOrDying() ? "+kill" : "") + ", hit x" + String.format("%.3f", result.hit()) + " target x" + String.format("%.3f", result.target()) + (factor != 1.0 ? " factor x" + factor : "");
        }
        XpEngine.award(player, spellId, xp, label);
    }
}
