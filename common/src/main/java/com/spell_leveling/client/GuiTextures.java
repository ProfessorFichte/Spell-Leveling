package com.spell_leveling.client;

import com.spell_leveling.SpellLeveling;

import net.minecraft.resources.ResourceLocation;

public final class GuiTextures {
    public static final ResourceLocation BACKGROUND = texture("background");
    public static final ResourceLocation TAB = texture("tab");
    public static final ResourceLocation TAB_SELECTED = texture("tab_selected");
    public static final ResourceLocation BAR_EMPTY = texture("bar_empty");
    public static final ResourceLocation BAR_FILL = texture("bar_fill");
    public static final ResourceLocation SCROLLER = texture("scroller");
    public static final ResourceLocation SPELL_FRAME = texture("spell_frame");

    public static final int ATLAS_SIZE = 256;
    public static final int WINDOW_WIDTH = 192;
    public static final int WINDOW_HEIGHT = 192;
    public static final int LIST_X = 8;
    public static final int LIST_Y = 21;
    public static final int LIST_WIDTH = 168;
    public static final int LIST_HEIGHT = 163;
    public static final int FRAME_SIZE = 26;
    public static final int TRACK_X = 176;
    public static final int TAB_WIDTH = 28;
    public static final int TAB_HEIGHT = 32;
    public static final int TAB_VISIBLE_HEIGHT = 28;
    public static final int ENTRY_HEIGHT = 32;
    public static final int BAR_WIDTH = 120;
    public static final int BAR_HEIGHT = 5;
    public static final int SCROLLER_WIDTH = 7;
    public static final int SCROLLER_HEIGHT = 15;
    public static final int TRACK_LINE_U = 195;
    public static final int TRACK_LINE_V = 23;
    public static final int TRACK_LINE_WIDTH = 3;
    public static final int TRACK_LINE_HEIGHT = 159;
    public static final int TRACK_LINE_X = 2;

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID, "textures/gui/" + name + ".png");
    }
}
