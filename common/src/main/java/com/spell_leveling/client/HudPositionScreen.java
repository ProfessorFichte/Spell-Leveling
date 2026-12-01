package com.spell_leveling.client;

import com.spell_leveling.config.ClientConfig;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class HudPositionScreen extends Screen {
    private final Screen parent;
    private boolean dragging;
    private double grabX;
    private double grabY;
    private Button sizeButton;

    public HudPositionScreen(Screen parent) {
        super(Component.translatable("spell_leveling.hud_screen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int y = height / 2 + 30;
        sizeButton = addRenderableWidget(Button.builder(sizeLabel(), button -> cycleSize()).bounds(width / 2 - 75, y, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("spell_leveling.hud_screen.reset"), button -> reset()).bounds(width / 2 - 75, y + 24, 73, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose()).bounds(width / 2 + 2, y + 24, 73, 20).build());
    }

    private ClientConfig.Hud config() {
        return ClientSettings.get().hud;
    }

    private Component sizeLabel() {
        return Component.translatable("spell_leveling.hud_screen.size", Component.translatable("spell_leveling.hud_screen.size." + config().size.name().toLowerCase()));
    }

    private void cycleSize() {
        ClientConfig.Hud.Size[] sizes = ClientConfig.Hud.Size.values();
        config().size = sizes[(config().size.ordinal() + 1) % sizes.length];
        sizeButton.setMessage(sizeLabel());
    }

    private void reset() {
        ClientConfig.Hud defaults = new ClientConfig.Hud();
        config().anchor = defaults.anchor;
        config().offset_x = defaults.offset_x;
        config().offset_y = defaults.offset_y;
        config().size = defaults.size;
        sizeButton.setMessage(sizeLabel());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 10, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("spell_leveling.hud_screen.hint"), width / 2, height / 2 + 6, 0xFFB0B0B0);
        HudBadges.Bounds bounds = HudBadges.bounds(config(), config().max_count);
        graphics.renderOutline(bounds.x() - 1, bounds.y() - 1, bounds.width() + 2, bounds.height() + 2, 0xFFFFFFFF);
        HudBadges.renderSamples(graphics, font, config());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        HudBadges.Bounds bounds = HudBadges.bounds(config(), config().max_count);
        if (button == 0 && bounds.contains(mouseX, mouseY)) {
            dragging = true;
            grabX = mouseX - bounds.x();
            grabY = mouseY - bounds.y();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!dragging) {
            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
        HudBadges.Bounds bounds = HudBadges.bounds(config(), config().max_count);
        int x = Mth.clamp((int) Math.round(mouseX - grabX), 0, Math.max(0, width - bounds.width()));
        int y = Mth.clamp((int) Math.round(mouseY - grabY), 0, Math.max(0, height - bounds.height()));
        boolean left = x + bounds.width() / 2 < width / 2;
        boolean top = y + bounds.height() / 2 < height / 2;
        config().anchor = top
                ? (left ? ClientConfig.Hud.Anchor.TOP_LEFT : ClientConfig.Hud.Anchor.TOP_RIGHT)
                : (left ? ClientConfig.Hud.Anchor.BOTTOM_LEFT : ClientConfig.Hud.Anchor.BOTTOM_RIGHT);
        config().offset_x = left ? x : width - x - bounds.width();
        config().offset_y = top ? y : height - y - bounds.height();
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        ClientSettings.save();
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }
}
