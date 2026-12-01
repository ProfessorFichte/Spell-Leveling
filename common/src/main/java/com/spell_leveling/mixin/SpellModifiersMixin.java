package com.spell_leveling.mixin;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.spell_leveling.level.SpellLevelModifiers;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.internals.SpellModifiers;

@Mixin(value = SpellModifiers.class, remap = false)
public class SpellModifiersMixin {
    @Inject(target = @Desc(value = "of", args = {Player.class, Holder.class}, ret = List.class), at = @At("RETURN"), cancellable = true)
    private static void spell_leveling$addLevelModifiers(Player player, Holder<Spell> spell, CallbackInfoReturnable<List<Spell.Modifier>> cir) {
        List<Spell.Modifier> levelModifiers = SpellLevelModifiers.of(player, spell);
        if (levelModifiers.isEmpty()) {
            return;
        }
        List<Spell.Modifier> merged = new ArrayList<>(cir.getReturnValue());
        merged.addAll(levelModifiers);
        cir.setReturnValue(merged);
    }
}
