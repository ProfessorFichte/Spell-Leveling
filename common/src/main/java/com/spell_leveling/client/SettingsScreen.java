package com.spell_leveling.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SettingsScreen extends Screen {
    private final Screen parent;

    public SettingsScreen(Screen parent) {
        super(Component.translatable("spell_leveling.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 34;
        addRenderableWidget(Button.builder(Component.translatable("spell_leveling.settings.config"), button -> minecraft.setScreen(ConfigScreens.create(this))).bounds(x, y, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("spell_leveling.settings.hud"), button -> minecraft.setScreen(new HudPositionScreen(this))).bounds(x, y + 24, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose()).bounds(x, y + 56, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 56, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }
}
