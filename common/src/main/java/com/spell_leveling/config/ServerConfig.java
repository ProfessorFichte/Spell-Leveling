package com.spell_leveling.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;

@Config(name = "server")
public class ServerConfig implements ConfigData {
    @Comment("Settings that apply to the whole mod.")
    @ConfigEntry.Gui.CollapsibleObject
    public General general = new General();

    @Comment("XP for casting a spell.")
    @ConfigEntry.Gui.CollapsibleObject
    public Cast cast = new Cast();

    @Comment("XP for disenchanting spell scrolls and spell books in a grindstone.")
    @ConfigEntry.Gui.CollapsibleObject
    public Grindstone grindstone = new Grindstone();

    @Comment("Scales all XP of a spell by its cooldown, so spells with a short cooldown earn less and spells with a long cooldown earn more. Cast XP is never scaled.")
    @ConfigEntry.Gui.CollapsibleObject
    public CooldownWeight cooldown_weight = new CooldownWeight();

    @Comment("Limits that keep damage and impact XP from being farmed.")
    @ConfigEntry.Gui.CollapsibleObject
    public AntiFarm anti_farm = new AntiFarm();

    @Override
    public void validatePostLoad() {
        general.global_multiplier = Math.max(0, general.global_multiplier);
        cast.xp = Math.max(0, cast.xp);
        cast.throttle_ticks = Math.max(0, cast.throttle_ticks);
        grindstone.xp_per_tier = Math.max(0, grindstone.xp_per_tier);
        cooldown_weight.reference_seconds = Math.max(0, cooldown_weight.reference_seconds);
        cooldown_weight.exponent = Math.max(0, cooldown_weight.exponent);
        cooldown_weight.min_factor = Math.max(0, cooldown_weight.min_factor);
        cooldown_weight.max_factor = Math.max(0, cooldown_weight.max_factor);
        anti_farm.burst_gap_ticks = Math.max(0, anti_farm.burst_gap_ticks);
        anti_farm.multi_target_decay = Math.max(0, Math.min(1, anti_farm.multi_target_decay));
        anti_farm.repeat_window_ticks = Math.max(0, anti_farm.repeat_window_ticks);
        anti_farm.repeat_decay = Math.max(0, Math.min(1, anti_farm.repeat_decay));
        anti_farm.repeat_min_factor = Math.max(0, Math.min(1, anti_farm.repeat_min_factor));
    }

    public static class General {
        @Comment("Multiplier applied to all XP gained from every source. 1.0 means no change.")
        public double global_multiplier = 1.0;

        @Comment("Show level up messages: spell level ups above the hotbar, group level ups and unlocked rewards in chat. Players can override this for themselves in client.json5.")
        public boolean level_up_message = true;

        @Comment("Play a sound when a spell levels up. Players can override this for themselves in client.json5.")
        public boolean level_up_sound = true;

        @Comment("Log every XP decision with the [SL-XP] tag. Useful for finding why a spell gave no XP.")
        public boolean debug_log = false;
    }

    public static class Cast {
        @Comment("XP for every successful cast. A cast is what makes a spell appear in the level screen.")
        public double xp = 1;

        @Comment("Minimum ticks between two cast awards for the same spell.")
        public int throttle_ticks = 10;
    }

    public static class Grindstone {
        @Comment("Turn grindstone XP on or off.")
        public boolean enabled = true;

        @Comment("XP per spell tier for every spell on the grinded item. A spell without a tier counts as tier 1.")
        public double xp_per_tier = 10;
    }

    public static class CooldownWeight {
        @Comment("Turn the cooldown scaling on or off.")
        public boolean enabled = true;

        @Comment("A spell with this cooldown in seconds earns exactly the listed XP.")
        public double reference_seconds = 8;

        @Comment("How strongly the cooldown matters. 1.0 makes XP per second equal for every spell, 0 turns the scaling off.")
        public double exponent = 0.5;

        @Comment("Lowest multiplier, used by spells with a very short or no cooldown.")
        public double min_factor = 0.25;

        @Comment("Highest multiplier, used by spells with a very long cooldown.")
        public double max_factor = 2.0;
    }

    public static class AntiFarm {
        @Comment("Ticks without a hit after which a new burst starts. Inside one burst every target pays once.")
        public int burst_gap_ticks = 30;

        @Comment("Each further target in a burst pays this fraction of the previous one.")
        public double multi_target_decay = 0.6;

        @Comment("Ticks during which hitting the same target again counts as a repeat.")
        public int repeat_window_ticks = 600;

        @Comment("Each repeat on the same target pays this fraction of the previous one.")
        public double repeat_decay = 0.85;

        @Comment("Lowest fraction that decay can reduce an award to.")
        public double repeat_min_factor = 0.1;
    }
}
