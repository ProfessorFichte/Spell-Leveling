package com.spell_leveling.mixin;

import java.util.Collection;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.spell_leveling.xp.DeliveryXp;
import com.spell_leveling.xp.ImpactXp;
import com.spell_leveling.xp.XpDebug;
import com.spell_leveling.xp.XpEngine;
import com.spell_leveling.xp.SummonCast;
import com.spell_leveling.xp.SummonLaunchAccess;
import com.spell_leveling.xp.SummonSpellAccess;
import com.spell_leveling.xp.XpScope;
import com.spell_leveling.xp.XpSettings;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.entity.SummonedEntity;
import net.spell_engine.internals.SpellExecution;
import net.spell_engine.internals.impact.SpellImpacts;
import net.spell_power.api.SpellPower;

@Mixin(value = SpellImpacts.class, remap = false)
public class SpellImpactXpMixin {
    private static boolean summonCast(Level world, SpellExecution.ImpactContext context) {
        return context != null && context.effectiveCaster(world) != null;
    }

    private static String describe(Level world, SpellExecution.ImpactContext context) {
        SummonedEntity casting = SummonCast.current();
        Entity delivery = DeliveryXp.currentDelivery();
        String launch = delivery instanceof SummonLaunchAccess access ? String.valueOf(access.spell_leveling$launchSpell()) : "none";
        String cast = casting == null ? "none" : casting.getClass().getSimpleName() + " remembers " + (casting instanceof SummonSpellAccess access ? access.spell_leveling$summonSpell() : "not taggable");
        return "casting summon: " + cast + ", delivery: " + (delivery == null ? "none" : delivery.getClass().getSimpleName()) + " launched by " + launch;
    }

    private static ResourceLocation summonSpell(Level world, SpellExecution.ImpactContext context, ServerPlayer owner, Entity target) {
        if (context == null || !XpSettings.get().delivery.summon.enabled) {
            return null;
        }
        SummonedEntity casting = SummonCast.current();
        if (casting instanceof SummonSpellAccess access && access.spell_leveling$summonSpell() != null) {
            return access.spell_leveling$summonSpell();
        }
        Entity delivery = DeliveryXp.currentDelivery();
        ResourceLocation launched = delivery instanceof SummonLaunchAccess access ? access.spell_leveling$launchSpell() : null;
        if (launched != null) {
            return launched;
        }
        ResourceLocation nearest = SummonCast.nearestOwnedSummonSpell(owner, target);
        if (nearest != null && XpDebug.on()) {
            XpDebug.log(owner.getName().getString() + " summon impact resolved to nearest owned summon spell " + nearest);
        }
        return nearest;
    }

    @WrapMethod(method = "performImpact")
    private static boolean spell_leveling$impact(Level world, LivingEntity caster, Entity target, Holder<Spell> spell, Spell.Impact impact, SpellExecution.ImpactContext context, Collection<ServerPlayer> trackers, Operation<Boolean> original) {
        boolean summoned = summonCast(world, context);
        ResourceLocation summonSpell = null;
        if (caster instanceof ServerPlayer player && !summoned) {
            XpEngine.idOf(spell).ifPresentOrElse(id -> XpScope.open(player, id), () -> XpScope.open(null, null));
        } else if (caster instanceof ServerPlayer player && (summonSpell = summonSpell(world, context, player, target)) != null) {
            XpScope.open(player, summonSpell, true);
        } else {
            if (caster instanceof ServerPlayer && XpDebug.on()) {
                XpDebug.log(caster.getName().getString() + " " + spell.unwrapKey().map(key -> key.location().getPath()).orElse("?") + " impact ignored: owned summon cast without a resolvable summon spell (" + describe(world, context) + ")");
            }
            XpScope.open(null, null);
        }
        boolean performed;
        try {
            XpScope.capture(caster, target);
            ImpactXp.beforeImpact(target, impact);
            performed = original.call(world, caster, target, spell, impact, context, trackers);
            if (performed && caster instanceof ServerPlayer && target != null && !summoned) {
                DeliveryXp.recordHit(target);
            }
            if (performed) {
                ImpactXp.onImpact(caster, target, spell, impact);
            }
        } finally {
            XpScope.close();
        }
        return performed;
    }

    @WrapOperation(method = "performImpact", at = @At(value = "INVOKE", target = "Lnet/spell_power/api/SpellPower$Result$Value;isCritical()Z"))
    private static boolean spell_leveling$critical(SpellPower.Result.Value value, Operation<Boolean> original) {
        boolean critical = original.call(value);
        XpScope.Frame frame = XpScope.current();
        if (frame != null) {
            frame.markCritical(critical);
        }
        return critical;
    }
}
