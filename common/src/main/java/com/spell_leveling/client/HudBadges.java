package com.spell_leveling.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.systems.RenderSystem;
import com.spell_leveling.config.ClientConfig;
import com.spell_leveling.group.LevelingGroups;
import com.spell_leveling.level.SpellProgress;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.spell_engine.client.util.SpellRender;

public final class HudBadges {
    public static final int MIN_WIDTH = 70;
    public static final int HEIGHT = 18;
    private static final int SPACING = 2;
    private static final int PADDING = 3;
    private static final int TEXT_X = 1 + 16 + 4;
    private static final int NAME_GAP = 6;
    private static final int MAX_NAME_WIDTH = 120;
    private static final int BAR_Y = 12;
    private static final int BAR_HEIGHT = 3;
    // Optional nine-slice sprite: assets/spell_leveling/textures/gui/sprites/hud/badge.png (+ .png.mcmeta)
    private static final ResourceLocation BADGE_SPRITE = ResourceLocation.fromNamespaceAndPath("spell_leveling", "hud/badge");
    private static final String[] SAMPLE_KEYS = {"spell_leveling.hud.sample.short", "spell_leveling.hud.sample.medium", "spell_leveling.hud.sample.long"};

    private record Badge(ResourceLocation spell, Component name, int level, double progress, int color, boolean leveledUp, long shownAt) {
    }

    public record Bounds(int x, int y, int width, int height) {
        public boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        }
    }

    private static final List<Badge> BADGES = new ArrayList<>();

    public static void onGain(ResourceLocation spell, SpellProgress before, SpellProgress after) {
        LevelingGroups.Resolved resolved = LevelingGroups.forSpell(spell).orElse(null);
        if (resolved == null || resolved.entry() == null) {
            return;
        }
        if (before != null && before.level() == after.level() && before.xp() == after.xp()) {
            return;
        }
        int max = resolved.group().maxLevelOf(resolved.entry());
        boolean atMax = max >= 0 && after.level() >= max;
        long needed = resolved.group().xpCurveOf(resolved.entry()).xpToReach(after.level() + 1);
        double progress = atMax ? 1 : Mth.clamp(after.xp() / (double) Math.max(1, needed), 0, 1);
        boolean leveledUp = before != null && after.level() > before.level();
        Component name = Component.translatable("spell." + spell.getNamespace() + "." + spell.getPath() + ".name");
        BADGES.removeIf(badge -> badge.spell().equals(spell));
        BADGES.add(0, new Badge(spell, name, after.level(), progress, resolved.group().color(), leveledUp, Util.getMillis()));
        int limit = ClientSettings.get().hud.max_count;
        while (BADGES.size() > limit) {
            BADGES.remove(BADGES.size() - 1);
        }
    }

    public static void clear() {
        BADGES.clear();
    }

    public static void render(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        ClientConfig.Hud config = ClientSettings.get().hud;
        if (!config.enabled || BADGES.isEmpty() || client.options.hideGui || client.screen instanceof HudPositionScreen) {
            return;
        }
        long now = Util.getMillis();
        long visible = config.fade_delay_ticks * 50L;
        long fade = config.fade_ticks * 50L;
        BADGES.removeIf(badge -> now - badge.shownAt() > visible + fade);
        List<Float> alphas = new ArrayList<>();
        for (Badge badge : BADGES) {
            long age = now - badge.shownAt();
            alphas.add(age <= visible ? 1f : 1f - (age - visible) / (float) fade);
        }
        draw(graphics, client.font, config, BADGES, alphas);
    }

    public static void renderSamples(GuiGraphics graphics, Font font, ClientConfig.Hud config) {
        List<Float> alphas = new ArrayList<>();
        for (int i = 0; i < config.max_count; i++) {
            alphas.add(1f);
        }
        draw(graphics, font, config, samples(config.max_count), alphas);
    }

    public static Bounds bounds(ClientConfig.Hud config, int count) {
        return bounds(config, Minecraft.getInstance().font, samples(count));
    }

    private static List<Badge> samples(int count) {
        List<Badge> samples = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            samples.add(new Badge(null, Component.translatable(SAMPLE_KEYS[i % SAMPLE_KEYS.length]), 7 + i * 5,
                    (0.25 + 0.3 * i) % 1.0, i % 2 == 0 ? 0xFF8020 : 0x80C8F0, false, 0));
        }
        return samples;
    }

    private static Bounds bounds(ClientConfig.Hud config, Font font, List<Badge> badges) {
        Minecraft client = Minecraft.getInstance();
        float scale = config.size.scale;
        int maxWidth = MIN_WIDTH;
        for (Badge badge : badges) {
            maxWidth = Math.max(maxWidth, widthOf(font, badge));
        }
        int count = badges.size();
        int width = Math.round(maxWidth * scale);
        int height = Math.round((count * HEIGHT + Math.max(0, count - 1) * SPACING) * scale);
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        int x = config.anchor.left() ? config.offset_x : screenWidth - config.offset_x - width;
        int y = config.anchor.top() ? config.offset_y : screenHeight - config.offset_y - height;
        return new Bounds(x, y, width, height);
    }

    private static Component levelText(Badge badge) {
        return Component.translatable("spell_leveling.hud.level", badge.level());
    }

    private static int nameWidth(Font font, Badge badge) {
        return Math.min(font.width(badge.name()), MAX_NAME_WIDTH);
    }

    private static int widthOf(Font font, Badge badge) {
        return Math.max(MIN_WIDTH, TEXT_X + nameWidth(font, badge) + NAME_GAP + font.width(levelText(badge)) + PADDING);
    }

    private static void draw(GuiGraphics graphics, Font font, ClientConfig.Hud config, List<Badge> badges, List<Float> alphas) {
        int maxWidth = MIN_WIDTH;
        for (Badge badge : badges) {
            maxWidth = Math.max(maxWidth, widthOf(font, badge));
        }
        Bounds bounds = bounds(config, font, badges);
        float scale = config.size.scale;
        graphics.pose().pushPose();
        graphics.pose().translate(bounds.x(), bounds.y(), 0);
        graphics.pose().scale(scale, scale, 1);
        RenderSystem.enableBlend();
        for (int i = 0; i < badges.size(); i++) {
            int row = config.anchor.top() ? i : badges.size() - 1 - i;
            Badge badge = badges.get(i);
            int width = widthOf(font, badge);
            int x = config.anchor.left() ? 0 : maxWidth - width;
            drawBadge(graphics, font, badge, x, row * (HEIGHT + SPACING), width, alphas.get(i));
        }
        RenderSystem.disableBlend();
        graphics.pose().popPose();
    }

    private static boolean hasSprite() {
        return !Minecraft.getInstance().getGuiSprites().getSprite(BADGE_SPRITE).contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }

    private static void drawBackground(GuiGraphics graphics, int x, int y, int width, int color, int a) {
        if (hasSprite()) {
            graphics.setColor(1f, 1f, 1f, a / 255f);
            graphics.blitSprite(BADGE_SPRITE, x, y, width, HEIGHT);
            graphics.setColor(1f, 1f, 1f, 1f);
            return;
        }
        int border = (a * 3 / 4) << 24 | 0x505050;
        graphics.fill(x, y, x + width, y + HEIGHT, (a * 5 / 8) << 24 | 0x101010);
        graphics.fill(x, y, x + width, y + 1, border);
        graphics.fill(x, y + HEIGHT - 1, x + width, y + HEIGHT, border);
        graphics.fill(x + width - 1, y + 1, x + width, y + HEIGHT - 1, border);
        graphics.fill(x, y + 1, x + 1, y + HEIGHT - 1, a << 24 | color);
    }

    private static void drawBadge(GuiGraphics graphics, Font font, Badge badge, int x, int y, int width, float alpha) {
        int a = Math.round(Mth.clamp(alpha, 0, 1) * 255);
        if (a < 8) {
            return;
        }
        drawBackground(graphics, x, y, width, badge.color(), a);
        if (badge.spell() == null) {
            graphics.fill(x + 1, y + 1, x + 17, y + 17, a << 24 | 0x606060);
        } else {
            graphics.setColor(1f, 1f, 1f, a / 255f);
            graphics.blit(SpellRender.iconTexture(badge.spell()), x + 1, y + 1, 0f, 0f, 16, 16, 16, 16);
            graphics.setColor(1f, 1f, 1f, 1f);
        }
        int textX = x + TEXT_X;
        int nameColor = a << 24 | 0xFFFFFF;
        if (font.width(badge.name()) > MAX_NAME_WIDTH) {
            String ellipsis = "...";
            String cut = font.plainSubstrByWidth(badge.name().getString(), MAX_NAME_WIDTH - font.width(ellipsis)) + ellipsis;
            graphics.drawString(font, cut, textX, y + 2, nameColor, true);
        } else {
            graphics.drawString(font, badge.name(), textX, y + 2, nameColor, true);
        }
        Component level = levelText(badge);
        int levelX = x + width - PADDING - font.width(level);
        graphics.drawString(font, level, levelX, y + 2, a << 24 | (badge.leveledUp() ? 0xFFE060 : 0xFFFFFF), true);
        int barRight = x + width - PADDING;
        graphics.fill(textX, y + BAR_Y, barRight, y + BAR_Y + BAR_HEIGHT, a << 24 | 0x202020);
        int filled = (int) Math.round((barRight - textX) * badge.progress());
        if (filled > 0) {
            graphics.fill(textX, y + BAR_Y, textX + filled, y + BAR_Y + BAR_HEIGHT, a << 24 | badge.color());
        }
    }
}
