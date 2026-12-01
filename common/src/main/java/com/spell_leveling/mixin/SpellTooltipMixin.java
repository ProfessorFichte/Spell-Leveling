package com.spell_leveling.mixin;

import java.util.ArrayList;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.spell_leveling.level.EstimationContext;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.client.gui.SpellTooltip;

@Mixin(value = SpellTooltip.class, remap = false)
public class SpellTooltipMixin {
    @Inject(method = "addSpellDetails", at = @At("HEAD"), require = 0)
    private static void spell_leveling$open(Holder<Spell> spell, Player player, ItemStack stack, int indent, ArrayList<Component> lines, CallbackInfo ci) {
        EstimationContext.openTooltip(player);
    }

    @Inject(method = "addSpellDetails", at = @At("RETURN"), require = 0)
    private static void spell_leveling$close(Holder<Spell> spell, Player player, ItemStack stack, int indent, ArrayList<Component> lines, CallbackInfo ci) {
        EstimationContext.closeTooltip();
    }

    @WrapOperation(method = "addSpellDetails", at = @At(value = "FIELD", target = "Lnet/spell_engine/api/spell/Spell;range:F", opcode = 180), require = 0)
    private static float spell_leveling$range(Spell spell, Operation<Float> original) {
        return EstimationContext.rangeOf(spell, original.call(spell));
    }
}
