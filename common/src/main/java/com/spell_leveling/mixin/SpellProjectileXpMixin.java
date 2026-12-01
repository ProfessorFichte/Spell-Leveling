package com.spell_leveling.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

import com.spell_leveling.xp.DeliveryXp;

import net.minecraft.world.entity.Entity;
import net.spell_engine.entity.SpellProjectile;

@Mixin(SpellProjectile.class)
public class SpellProjectileXpMixin {
    @WrapMethod(method = "tick")
    private void spell_leveling$tick(Operation<Void> original) {
        Entity self = (Entity) (Object) this;
        DeliveryXp.enter(self);
        try {
            original.call();
        } finally {
            DeliveryXp.exit(self);
        }
    }
}
