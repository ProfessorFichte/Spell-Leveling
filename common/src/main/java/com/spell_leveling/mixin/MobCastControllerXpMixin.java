package com.spell_leveling.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.spell_leveling.xp.SummonCast;

import net.minecraft.core.Holder;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.entity.SummonedEntity;
import net.spell_engine.internals.casting.MobCastController;

@Mixin(value = MobCastController.class, remap = false)
public class MobCastControllerXpMixin {
    @Shadow
    @Final
    private SummonedEntity entity;

    @WrapMethod(method = "performSpell")
    private void spell_leveling$perform(Holder<Spell> spell, Operation<Void> original) {
        SummonCast.open(entity);
        try {
            original.call(spell);
        } finally {
            SummonCast.close();
        }
    }

    @WrapMethod(method = "fireChannelTick")
    private void spell_leveling$channel(Holder<Spell> holder, Spell spell, Operation<Void> original) {
        SummonCast.open(entity);
        try {
            original.call(holder, spell);
        } finally {
            SummonCast.close();
        }
    }
}
