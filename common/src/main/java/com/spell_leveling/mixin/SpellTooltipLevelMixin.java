package com.spell_leveling.mixin;

import java.util.ArrayList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.spell_leveling.client.SpellLevelLine;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.client.gui.SpellTooltip;

@Mixin(value = SpellTooltip.class, remap = false)
public class SpellTooltipLevelMixin {
    @Inject(method = "addSpellDescription", at = @At("HEAD"), require = 0)
    private static void spell_leveling$level(Holder<Spell> holder, Player player, ItemStack stack, boolean details, int indent, ArrayList<Component> lines, CallbackInfo ci) {
        SpellLevelLine.add(holder, player, indent, lines);
    }
}
