package com.spell_leveling.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

import com.spell_leveling.xp.GrindstoneXp;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;

@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public class GrindstoneResultMixin {
    @WrapMethod(method = "onTake")
    private void spell_leveling$grind(Player player, ItemStack taken, Operation<Void> original) {
        if (!(player instanceof ServerPlayer serverPlayer) || !(player.containerMenu instanceof GrindstoneMenu menu)) {
            original.call(player, taken);
            return;
        }
        ItemStack first = menu.getSlot(0).getItem().copy();
        ItemStack second = menu.getSlot(1).getItem().copy();
        original.call(player, taken);
        if (!ItemStack.matches(first, menu.getSlot(0).getItem())) {
            GrindstoneXp.award(serverPlayer, first);
        }
        if (!ItemStack.matches(second, menu.getSlot(1).getItem())) {
            GrindstoneXp.award(serverPlayer, second);
        }
    }
}
