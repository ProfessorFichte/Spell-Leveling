package com.spell_leveling.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.spell_leveling.level.EstimationContext;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.internals.SpellExecution;
import net.spell_engine.internals.impact.SpellEstimation;
import net.spell_power.api.SpellPower;

@Mixin(value = SpellEstimation.class, remap = false)
public class SpellEstimationMixin {
    @Inject(method = "estimate", at = @At("HEAD"), require = 0)
    private static void spell_leveling$open(Spell spell, Player player, ItemStack stack, CallbackInfoReturnable<SpellEstimation.EstimatedOutput> cir) {
        EstimationContext.open(spell, player);
    }

    @Inject(method = "estimate", at = @At("RETURN"), require = 0)
    private static void spell_leveling$close(Spell spell, Player player, ItemStack stack, CallbackInfoReturnable<SpellEstimation.EstimatedOutput> cir) {
        EstimationContext.close();
    }

    @WrapOperation(method = "estimate", at = @At(value = "INVOKE", target = "Lnet/spell_engine/internals/SpellExecution$Power;clamped(Lnet/spell_power/api/SpellPower$Result;Lnet/spell_engine/api/spell/Spell$Impact$Action;)Lnet/spell_power/api/SpellPower$Result;"), require = 0)
    private static SpellPower.Result spell_leveling$applyLevel(SpellPower.Result result, Spell.Impact.Action action, Operation<SpellPower.Result> original) {
        return original.call(EstimationContext.apply(result), action);
    }
}
