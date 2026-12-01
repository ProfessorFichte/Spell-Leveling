package com.spell_leveling.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.spell_leveling.xp.DeliveryXp;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

@Mixin(AbstractArrow.class)
public class ArrowXpMixin {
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

    @WrapMethod(method = "onHitEntity")
    private void spell_leveling$hit(EntityHitResult result, Operation<Void> original) {
        AbstractArrow self = (AbstractArrow) (Object) this;
        DeliveryXp.openArrowHit(self, result.getEntity());
        boolean completed = false;
        try {
            original.call(result);
            completed = true;
        } finally {
            DeliveryXp.closeArrowHit(self, result.getEntity(), completed);
        }
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"))
    private void spell_leveling$block(BlockHitResult result, CallbackInfo ci) {
        DeliveryXp.onArrowBlockHit((AbstractArrow) (Object) this);
    }
}
