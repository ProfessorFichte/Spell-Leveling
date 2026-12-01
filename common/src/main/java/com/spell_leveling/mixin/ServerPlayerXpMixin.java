package com.spell_leveling.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.spell_leveling.xp.ImmunityXp;
import com.spell_leveling.xp.XpState;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

@Mixin(ServerPlayer.class)
public class ServerPlayerXpMixin {
    @Inject(method = "tick", at = @At("RETURN"))
    private void spell_leveling$tick(CallbackInfo ci) {
        XpState.tick((ServerPlayer) (Object) this);
    }

    @WrapMethod(method = "hurt")
    private boolean spell_leveling$shield(DamageSource source, float amount, Operation<Boolean> original) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        boolean blocks = ImmunityXp.blocks(self, source, amount);
        boolean applied = original.call(source, amount);
        if (blocks && !applied) {
            ImmunityXp.onBlocked(self, source, amount);
        }
        return applied;
    }
}
