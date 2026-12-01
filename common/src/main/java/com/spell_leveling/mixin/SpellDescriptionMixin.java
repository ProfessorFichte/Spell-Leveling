package com.spell_leveling.mixin;

import java.util.ArrayList;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.spell_leveling.client.SpellLevelLine;
import com.spell_leveling.level.EstimationContext;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.summon.SummonBehaviour;
import net.spell_engine.client.gui.SpellTooltip;
import net.spell_power.api.SpellPower;

@Mixin(value = SpellTooltip.class, remap = false)
public class SpellDescriptionMixin {
    @Inject(method = "addSpellDescription", at = @At("HEAD"), require = 0)
    private static void spell_leveling$level(Holder<Spell> holder, Player player, ItemStack stack, boolean details, int indent, ArrayList<Component> lines, CallbackInfo ci) {
        SpellLevelLine.add(holder, player, indent, lines);
    }

    @Inject(method = "createDescription", at = @At("HEAD"), require = 0)
    private static void spell_leveling$open(Holder<Spell> holder, Player player, ItemStack stack, Spell spell, SpellPower.Result result, CallbackInfoReturnable<String> cir) {
        EstimationContext.openDescription(holder, player);
    }

    @Inject(method = "createDescription", at = @At("RETURN"), require = 0)
    private static void spell_leveling$close(Holder<Spell> holder, Player player, ItemStack stack, Spell spell, SpellPower.Result result, CallbackInfoReturnable<String> cir) {
        EstimationContext.closeDescription();
    }

    @WrapOperation(method = "createDescription", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/Spell$Impact$Action$StatusEffect;duration:F", opcode = 180), require = 0)
    private static float spell_leveling$effectDuration(Spell.Impact.Action.StatusEffect effect, Operation<Float> original) {
        return original.call(effect) + EstimationContext.descriptionSum(modifier -> modifier.effect_duration_add);
    }

    @WrapOperation(method = "createDescription", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/Spell$Impact$Action$StatusEffect;amplifier:I", opcode = 180), require = 0)
    private static int spell_leveling$effectAmplifier(Spell.Impact.Action.StatusEffect effect, Operation<Integer> original) {
        return original.call(effect) + (int) EstimationContext.descriptionSum(modifier -> modifier.effect_amplifier_add);
    }

    @WrapOperation(method = "createDescription", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/Spell$Impact$Action$StatusEffect;amplifier_cap:I", opcode = 180), require = 0)
    private static int spell_leveling$effectAmplifierCap(Spell.Impact.Action.StatusEffect effect, Operation<Integer> original) {
        return original.call(effect) + (int) EstimationContext.descriptionSum(modifier -> modifier.effect_amplifier_cap_add);
    }

    @WrapOperation(method = "createDescription", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/summon/SummonBehaviour$Lifespan;active_seconds:I", opcode = 180), require = 0)
    private static int spell_leveling$summonDuration(SummonBehaviour.Lifespan lifespan, Operation<Integer> original) {
        return original.call(lifespan) + (int) EstimationContext.descriptionSum(modifier -> modifier.summon_behaviour.lifespan.active_seconds_add);
    }

    @WrapOperation(method = "createDescription", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/Spell$Delivery$Cloud;time_to_live_seconds:F", opcode = 180), require = 0)
    private static float spell_leveling$cloudDuration(Spell.Delivery.Cloud cloud, Operation<Float> original) {
        return original.call(cloud) + EstimationContext.descriptionSum(modifier -> modifier.spawn_duration_add);
    }

    @WrapOperation(method = "createDescription", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/Spell$Delivery$Melee$Attack;damage_bonus:F", opcode = 180), require = 0)
    private static float spell_leveling$meleeDamage(Spell.Delivery.Melee.Attack attack, Operation<Float> original) {
        return original.call(attack) + EstimationContext.descriptionSum(modifier -> modifier.melee_damage_multiplier);
    }
}
