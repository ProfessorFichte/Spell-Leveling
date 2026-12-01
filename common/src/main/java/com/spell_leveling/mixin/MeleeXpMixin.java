package com.spell_leveling.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

import com.spell_leveling.xp.DeliveryXp;
import com.spell_leveling.xp.XpScope;

import net.minecraft.server.level.ServerPlayer;
import net.spell_engine.internals.delivery.melee.Melee;

@Mixin(value = Melee.class, remap = false)
public class MeleeXpMixin {
    @WrapMethod(method = "performAttackAgainstTargets")
    private static void spell_leveling$attack(ServerPlayer player, Melee.AttackContext context, int[] targetIds, Operation<Void> original) {
        if (context == null || context.spellId() == null) {
            XpScope.open(null, null);
            try {
                original.call(player, context, targetIds);
            } finally {
                XpScope.close();
            }
            return;
        }
        XpScope.Frame frame = XpScope.openMelee(player, context.spellId());
        try {
            original.call(player, context, targetIds);
        } finally {
            XpScope.close();
        }
        DeliveryXp.onMelee(player, context.spellId(), frame.damagedCount());
    }
}
