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

    @Comment("Badges on the HUD that show a spell while it gains XP. They use the shared More RPG Library HUD.")
    @ConfigEntry.Gui.CollapsibleObject
    public Hud hud = new Hud();

    @Comment("Your own choice for level up messages and sounds. SERVER follows the server, ON and OFF override it.")
    @ConfigEntry.Gui.CollapsibleObject
    public LevelUp level_up = new LevelUp();

    @Override
    public void validatePostLoad() {
        gui.refresh_ticks = Math.max(0, gui.refresh_ticks);
        gui.last_tab = gui.last_tab == null ? "" : gui.last_tab;
        level_up.message = level_up.message == null ? Choice.SERVER : level_up.message;
        level_up.sound = level_up.sound == null ? Choice.SERVER : level_up.sound;
    }

    public enum Choice {
        SERVER,
        ON,
        OFF;

        public boolean resolve(boolean serverDefault) {
            return this == SERVER ? serverDefault : this == ON;
        }
    }

    public static class LevelUp {
        @Comment("Level up messages: spell level ups above the hotbar, group level ups and unlocked rewards in chat.")
        public Choice message = Choice.SERVER;

        @Comment("Sound when one of your spells levels up.")
        public Choice sound = Choice.SERVER;
    }

    public static class Gui {
        @Comment("Ticks between progress refreshes while the screen is open.")
        public int refresh_ticks = 20;

        @Comment("The tab that was open last. Saved by the screen itself.")
        public String last_tab = "";
    }

    public static class Tooltip {
        @Comment("Show the spell level under the spell name in Spell Engine tooltips.")
        public boolean show_level = true;
    }

    public static class Hud {
        @Comment("Show the badges. Position, size and timing are set in the More RPG Library config.")
        public boolean enabled = true;
    }
}
