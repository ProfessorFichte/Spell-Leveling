package com.spell_leveling.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.spell_leveling.xp.DeliveryXp;

import net.minecraft.world.entity.Entity;

@Mixin(Entity.class)
public class EntityRemoveXpMixin {
    @Inject(method = "remove", at = @At("HEAD"))
    private void spell_leveling$removed(Entity.RemovalReason reason, CallbackInfo ci) {
        DeliveryXp.onRemoved((Entity) (Object) this, reason);
    }
}
