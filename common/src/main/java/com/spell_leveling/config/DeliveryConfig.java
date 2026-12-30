package com.spell_leveling.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;

@Config(name = "delivery")
public class DeliveryConfig implements ConfigData {
    @Comment("Projectiles and arrows launched by a spell.")
    @ConfigEntry.Gui.CollapsibleObject
    public Projectile projectile = new Projectile();

    @Comment("Area clouds and zones left behind by a spell.")
    @ConfigEntry.Gui.CollapsibleObject
    public Cloud cloud = new Cloud();

    @Comment("Melee strikes delivered by a spell.")
    @ConfigEntry.Gui.CollapsibleObject
    public Melee melee = new Melee();

    @Comment("Summoned entities and the spells they cast or hit with.")
    @ConfigEntry.Gui.CollapsibleObject
    public Summon summon = new Summon();

    @Comment("Channeled spells pay once when the channel ends.")
    @ConfigEntry.Gui.CollapsibleObject
    public Channel channel = new Channel();

    @Override
    public void validatePostLoad() {
        projectile.miss_bonus_xp = Math.max(0, projectile.miss_bonus_xp);
        projectile.miss_throttle_ticks = Math.max(0, projectile.miss_throttle_ticks);
        projectile.extra_hit_xp = Math.max(0, projectile.extra_hit_xp);
        projectile.extra_hit_max = Math.max(0, projectile.extra_hit_max);
        cloud.target_xp = Math.max(0, cloud.target_xp);
        cloud.max_targets = Math.max(0, cloud.max_targets);
        cloud.cap_multiplier = Math.max(0, cloud.cap_multiplier);
        melee.extra_target_bonus_xp = Math.max(0, melee.extra_target_bonus_xp);
        melee.max_extra_targets = Math.max(0, melee.max_extra_targets);
        melee.damage_xp_factor = Math.max(0, melee.damage_xp_factor);
        melee.throttle_ticks = Math.max(0, melee.throttle_ticks);
        summon.damage_xp_factor = Math.max(0, summon.damage_xp_factor);
        summon.melee_xp_factor = Math.max(0, summon.melee_xp_factor);
        summon.max_xp_per_cast = Math.max(0, summon.max_xp_per_cast);
        channel.max_xp = Math.max(0, channel.max_xp);
        channel.cap_multiplier = Math.max(0, channel.cap_multiplier);
        channel.sustain_xp = Math.max(0, channel.sustain_xp);
        channel.timeout_ticks = Math.max(0, channel.timeout_ticks);
    }

    public static class Projectile {
        @Comment("XP when a projectile or arrow ends without hitting anything. 0 means misses pay nothing.")
        public double miss_bonus_xp = 0;

        @Comment("Minimum ticks between two miss awards for the same spell.")
        public int miss_throttle_ticks = 20;

        @Comment("XP for each additional target hit by the same projectile or arrow.")
        public double extra_hit_xp = 1;

        @Comment("Most additional targets that are counted per projectile or arrow.")
        public int extra_hit_max = 5;
    }

    public static class Cloud {
        @Comment("XP for each target the cloud affected during its lifetime.")
        public double target_xp = 1;

        @Comment("Most targets counted per cloud.")
        public int max_targets = 10;

        @Comment("The clouds of one cast pay once when they end, at most this many times the XP one hit pays on a single target, not counting cast XP. 0 turns the limit off.")
        public double cap_multiplier = 3;
    }

    public static class Melee {
        @Comment("XP for each additional target hit by one melee strike.")
        public double extra_target_bonus_xp = 0;

        @Comment("Most additional targets counted per strike.")
        public int max_extra_targets = 5;

        @Comment("Multiplier on damage XP earned by melee strikes.")
        public double damage_xp_factor = 1.0;

        @Comment("Minimum ticks between two extra target awards for the same spell.")
        public int throttle_ticks = 10;
    }

    public static class Summon {
        @Comment("Credit damage dealt by summoned entities to the spell that summoned them.")
        public boolean enabled = true;

        @Comment("Multiplier on XP earned from spells cast by summons.")
        public double damage_xp_factor = 1.0;

        @Comment("Multiplier on XP earned from melee hits by summons.")
        public double melee_xp_factor = 1.0;

        @Comment("Most XP, before any multiplier, that the summons of one cast can earn through damage, fire and other impacts. Kills are not counted. Resets when the spell is cast again. 0 turns the limit off.")
        public double max_xp_per_cast = 10;
    }

    public static class Channel {
        @Comment("A channel can pay at most this many times the XP one of its ticks pays on a single target, not counting cast XP. 0 uses max_xp for every channel.")
        public double cap_multiplier = 3;

        @Comment("Flat cap per channel. Only used when cap_multiplier is 0 or the spell has no impact that pays XP.")
        public double max_xp = 12;

        @Comment("XP for every further second the channel kept affecting something.")
        public double sustain_xp = 1;

        @Comment("Ticks without activity after which an interrupted channel is paid out.")
        public int timeout_ticks = 40;
    }
}
