package com.spell_leveling.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;

@Config(name = "client")
public class ClientConfig implements ConfigData {
    @Comment("The spell level screen.")
    @ConfigEntry.Gui.CollapsibleObject
    public Gui gui = new Gui();

    @Comment("Spell Engine spell tooltips.")
    @ConfigEntry.Gui.CollapsibleObject
    public Tooltip tooltip = new Tooltip();

    @Comment("Badges on the HUD that show a spell while it gains XP.")
    @ConfigEntry.Gui.CollapsibleObject
    public Hud hud = new Hud();

    @Override
    public void validatePostLoad() {
        gui.refresh_ticks = Math.max(0, gui.refresh_ticks);
        if (hud.size == null) {
            hud.size = Hud.Size.MEDIUM;
        }
        if (hud.anchor == null) {
            hud.anchor = Hud.Anchor.TOP_LEFT;
        }
        hud.offset_x = Math.max(0, hud.offset_x);
        hud.offset_y = Math.max(0, hud.offset_y);
        hud.max_count = Math.max(1, Math.min(10, hud.max_count));
        hud.fade_delay_ticks = Math.max(0, hud.fade_delay_ticks);
        hud.fade_ticks = Math.max(1, hud.fade_ticks);
    }

    public static class Gui {
        @Comment("Ticks between progress refreshes while the screen is open.")
        public int refresh_ticks = 20;
    }

    public static class Tooltip {
        @Comment("Show the spell level under the spell name in Spell Engine tooltips.")
        public boolean show_level = true;
    }

    public static class Hud {
        public enum Size {
            SMALL(0.75f), MEDIUM(1f), BIG(1.5f);

            public final float scale;

            Size(float scale) {
                this.scale = scale;
            }
        }

        public enum Anchor {
            TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT;

            public boolean left() {
                return this == TOP_LEFT || this == BOTTOM_LEFT;
            }

            public boolean top() {
                return this == TOP_LEFT || this == TOP_RIGHT;
            }
        }

        @Comment("Show the badges.")
        public boolean enabled = true;

        @Comment("Badge size: SMALL, MEDIUM or BIG.")
        public Size size = Size.MEDIUM;

        @Comment("Screen corner the badges are placed from. Easier to change by dragging in the Move HUD screen.")
        public Anchor anchor = Anchor.TOP_LEFT;

        @Comment("Distance from the left or right screen edge.")
        public int offset_x = 4;

        @Comment("Distance from the top or bottom screen edge.")
        public int offset_y = 4;

        @Comment("Most badges shown at once. The spell that gained XP last replaces the oldest one.")
        public int max_count = 3;

        @Comment("Ticks a badge stays fully visible after the last XP gain.")
        public int fade_delay_ticks = 60;

        @Comment("Ticks the fade out takes.")
        public int fade_ticks = 20;
    }
}
