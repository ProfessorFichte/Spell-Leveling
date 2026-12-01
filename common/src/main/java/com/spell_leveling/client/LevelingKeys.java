package com.spell_leveling.client;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class LevelingKeys {
    public static final KeyMapping OPEN = new KeyMapping("key.spell_leveling.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.spell_leveling");

    public static void tick(Minecraft client) {
        while (OPEN.consumeClick()) {
            if (client.player != null && client.screen == null) {
                client.setScreen(new LevelingScreen());
            }
        }
    }
}
