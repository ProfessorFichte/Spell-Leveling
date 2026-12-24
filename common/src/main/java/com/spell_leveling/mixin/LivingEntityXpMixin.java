package com.spell_leveling.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.spell_leveling.level.EffectScaling;
import com.spell_leveling.xp.ImmunityXp;
import com.spell_leveling.xp.XpEvents;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@Mixin(LivingEntity.class)
public class LivingEntityXpMixin {
    @Inject(method = "hurt", at = @At("RETURN"))
    private void spell_leveling$xp(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        XpEvents.onHurt((LivingEntity) (Object) this, source, cir.getReturnValueZ());
    }

    @WrapMethod(method = "hurt")
    private boolean spell_leveling$shield(DamageSource source, float amount, Operation<Boolean> original) {
        LivingEntity self = (LivingEntity) (Object) this;
        boolean blocks = !(self instanceof ServerPlayer) && ImmunityXp.blocks(self, source, amount);
        boolean applied = original.call(source, amount);
        if (blocks && !applied) {
            ImmunityXp.onBlocked(self, source, amount);
        }
        return applied;
    }

    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"))
    private void spell_leveling$effectBlocked(MobEffectInstance instance, Entity source, CallbackInfoReturnable<Boolean> cir) {
        ImmunityXp.onEffect((LivingEntity) (Object) this, instance);
    }

    @Inject(method = "onEffectAdded", at = @At("TAIL"))
    private void spell_leveling$effectAdded(MobEffectInstance instance, Entity source, CallbackInfo ci) {
        EffectScaling.onApplied((LivingEntity) (Object) this, instance);
    }

    @Inject(method = "onEffectUpdated", at = @At("TAIL"))
    private void spell_leveling$effectUpdated(MobEffectInstance instance, boolean forced, Entity source, CallbackInfo ci) {
        // Vanilla also calls this with forced = false every 600 ticks just to resync the duration.
        if (forced) {
            EffectScaling.onApplied((LivingEntity) (Object) this, instance);
        }
    }

    @Inject(method = "onEffectRemoved", at = @At("TAIL"))
    private void spell_leveling$effectRemoved(MobEffectInstance instance, CallbackInfo ci) {
        EffectScaling.onRemoved((LivingEntity) (Object) this, instance);
    }
}
