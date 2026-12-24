package com.spell_leveling.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import com.mrpg_lib.api.client.hub.HubEntry;
import com.mrpg_lib.api.client.hub.RpgHub;
import com.spell_leveling.SpellLeveling;

public final class LevelingKeys {
    public static final KeyMapping OPEN = new KeyMapping("key.spell_leveling.open", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), "key.categories.spell_leveling");

    public static void registerHub() {
        RpgHub.register(HubEntry.builder(ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID, "spell_levels"))
                .name(Component.translatable("hub.spell_leveling.name"))
                .description(Component.translatable("hub.spell_leveling.description"))
                .icon(() -> new ItemStack(Items.ENCHANTED_BOOK))
                .screen(LevelingScreen::new)
                .build());
    }

    public static void tick(Minecraft client) {
        while (OPEN.consumeClick()) {
            if (client.player != null && client.screen == null) {
                client.setScreen(new LevelingScreen());
            }
        }
    }
}
