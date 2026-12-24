package com.spell_leveling.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;

@Config(name = "impact")
public class ImpactConfig implements ConfigData {
    @Comment("Pay XP for impacts other than damage and heals. Turn off to keep only cast, damage, kill and heal XP.")
    public boolean enabled = true;

    @Comment("Damage and kills.")
    @ConfigEntry.Gui.CollapsibleObject
    public Damage damage = new Damage();

    @Comment("Healing allies and yourself.")
    @ConfigEntry.Gui.CollapsibleObject
    public Heal heal = new Heal();

    @Comment("Applying status effects.")
    @ConfigEntry.Gui.CollapsibleObject
    public StatusEffect status_effect = new StatusEffect();

    @Comment("Setting targets on fire.")
    @ConfigEntry.Gui.CollapsibleObject
    public Fire fire = new Fire();

    @Comment("Spawning entities such as traps and walls.")
    @ConfigEntry.Gui.CollapsibleObject
    public Spawn spawn = new Spawn();

    @Comment("Summoning more than one entity.")
    @ConfigEntry.Gui.CollapsibleObject
    public Summon summon = new Summon();

    @Comment("Teleporting the caster or a target.")
    @ConfigEntry.Gui.CollapsibleObject
    public Teleport teleport = new Teleport();

    @Comment("Changing cooldowns of other spells.")
    @ConfigEntry.Gui.CollapsibleObject
    public Cooldown cooldown = new Cooldown();

    @Comment("Taunting targets.")
    @ConfigEntry.Gui.CollapsibleObject
    public Aggro aggro = new Aggro();

    @Comment("Interrupting casting.")
    @ConfigEntry.Gui.CollapsibleObject
    public Disrupt disrupt = new Disrupt();

    @Comment("Shields: damage and harmful effects avoided while a spell protects its target. Paid once when the protection ends.")
    @ConfigEntry.Gui.CollapsibleObject
    public Immunity immunity = new Immunity();

    @Comment("Pushing or pulling targets.")
    @ConfigEntry.Gui.CollapsibleObject
    public Velocity velocity = new Velocity();

    @Comment("Custom actions added by other mods.")
    @ConfigEntry.Gui.CollapsibleObject
    public Custom custom = new Custom();

    @Override
    public void validatePostLoad() {
        damage.xp = Math.max(0, damage.xp);
        damage.kill_xp = Math.max(0, damage.kill_xp);
        damage.critical_bonus_xp = Math.max(0, damage.critical_bonus_xp);
        damage.critical_kill_bonus_xp = Math.max(0, damage.critical_kill_bonus_xp);
        heal.xp = Math.max(0, heal.xp);
        heal.critical_bonus_xp = Math.max(0, heal.critical_bonus_xp);
        heal.throttle_ticks = Math.max(0, heal.throttle_ticks);
        heal.full_heal_xp = Math.max(0, heal.full_heal_xp);
        heal.critical_full_heal_bonus_xp = Math.max(0, heal.critical_full_heal_bonus_xp);
        status_effect.xp = Math.max(0, status_effect.xp);
        status_effect.amplifier_xp = Math.max(0, status_effect.amplifier_xp);
        status_effect.amplifier_max = Math.max(0, status_effect.amplifier_max);
        status_effect.max_stack_xp = Math.max(0, status_effect.max_stack_xp);
        status_effect.self_buff_factor = Math.max(0, status_effect.self_buff_factor);
        status_effect.stash_max_xp = Math.max(0, status_effect.stash_max_xp);
        fire.xp = Math.max(0, fire.xp);
        spawn.entity_xp = Math.max(0, spawn.entity_xp);
        spawn.max_counted = Math.max(0, spawn.max_counted);
        spawn.count_decay = Math.max(0, Math.min(1, spawn.count_decay));
        summon.extra_entity_xp = Math.max(0, summon.extra_entity_xp);
        summon.max_counted = Math.max(0, summon.max_counted);
        summon.count_decay = Math.max(0, Math.min(1, summon.count_decay));
        teleport.xp = Math.max(0, teleport.xp);
        teleport.blocks_per_step = Math.max(0, teleport.blocks_per_step);
        teleport.max_xp = Math.max(0, teleport.max_xp);
        cooldown.xp = Math.max(0, cooldown.xp);
        cooldown.seconds_per_step = Math.max(0, cooldown.seconds_per_step);
        cooldown.max_xp = Math.max(0, cooldown.max_xp);
        aggro.xp = Math.max(0, aggro.xp);
        disrupt.xp = Math.max(0, disrupt.xp);
        immunity.damage_xp = Math.max(0, immunity.damage_xp);
        immunity.damage_per_step = Math.max(0, immunity.damage_per_step);
        immunity.damage_max_xp = Math.max(0, immunity.damage_max_xp);
        immunity.hit_throttle_ticks = Math.max(0, immunity.hit_throttle_ticks);
        immunity.effect_xp = Math.max(0, immunity.effect_xp);
        immunity.effect_amplifier_xp = Math.max(0, immunity.effect_amplifier_xp);
        immunity.max_xp = Math.max(0, immunity.max_xp);
        velocity.xp = Math.max(0, velocity.xp);
        custom.xp = Math.max(0, custom.xp);
    }

    public static class Damage {
        @Comment("XP for the first damaging hit on a target.")
        public double xp = 3;

        @Comment("Extra XP when the hit kills the target.")
        public double kill_xp = 5;

        @Comment("Extra XP when the hit is a critical hit.")
        public double critical_bonus_xp = 1;

        @Comment("Extra XP when a critical hit kills the target.")
        public double critical_kill_bonus_xp = 2;
    }

    public static class Heal {
        @Comment("XP for a heal.")
        public double xp = 2;

        @Comment("Extra XP for a critical heal.")
        public double critical_bonus_xp = 1;

        @Comment("Minimum ticks between two heal awards for the same spell.")
        public int throttle_ticks = 20;

        @Comment("Extra XP when the heal brings a wounded target to full health.")
        public double full_heal_xp = 5;

        @Comment("Extra XP when a critical heal brings a wounded target to full health.")
        public double critical_full_heal_bonus_xp = 2;
    }

    public static class StatusEffect {
        @Comment("XP for applying a status effect.")
        public double xp = 1;

        @Comment("XP for each amplifier level the target currently has.")
        public double amplifier_xp = 1;

        @Comment("Highest amplifier level that adds XP.")
        public int amplifier_max = 5;

        @Comment("Extra XP when a stacking effect reaches its maximum.")
        public double max_stack_xp = 3;

        @Comment("Multiplier on XP for effects the caster applies to themselves.")
        public double self_buff_factor = 0.5;

        @Comment("Most XP one cast can earn from an effect that stacks up on the caster with every hit, like Slice and Dice. Only hits that raise the effect count. 0 removes the limit.")
        public double stash_max_xp = 10;
    }

    public static class Fire {
        @Comment("XP for setting a target on fire.")
        public double xp = 2;
    }

    public static class Spawn {
        @Comment("XP for each spawned entity.")
        public double entity_xp = 1;

        @Comment("Most spawned entities counted per impact.")
        public int max_counted = 5;

        @Comment("Each further spawned entity pays this fraction of the previous one.")
        public double count_decay = 0.8;
    }

    public static class Summon {
        @Comment("XP for each summoned entity beyond the first.")
        public double extra_entity_xp = 1;

        @Comment("Most summoned entities counted per impact.")
        public int max_counted = 5;

        @Comment("Each further summoned entity pays this fraction of the previous one.")
        public double count_decay = 0.8;
    }

    public static class Teleport {
        @Comment("XP for a teleport that moves at least one block.")
        public double xp = 1;

        @Comment("Every this many blocks moved adds another step of XP.")
        public double blocks_per_step = 4;

        @Comment("Most XP one teleport can pay.")
        public double max_xp = 5;
    }

    public static class Cooldown {
        @Comment("XP for changing cooldowns.")
        public double xp = 2;

        @Comment("Every this many seconds of cooldown change adds another step of XP.")
        public double seconds_per_step = 5;

        @Comment("Most XP one cooldown change can pay.")
        public double max_xp = 6;
    }

    public static class Aggro {
        @Comment("XP for pulling aggro.")
        public double xp = 2;
    }

    public static class Disrupt {
        @Comment("XP for disrupting a target.")
        public double xp = 3;
    }

    public static class Immunity {
        @Comment("Turn shield XP on or off.")
        public boolean enabled = true;

        @Comment("XP for a hit the shield blocked.")
        public double damage_xp = 1;

        @Comment("Every this many points of blocked damage add damage_xp again. 0 ignores the amount.")
        public double damage_per_step = 5;

        @Comment("Most XP one blocked hit can pay.")
        public double damage_max_xp = 3;

        @Comment("Minimum ticks between two blocked hits that count.")
        public int hit_throttle_ticks = 10;

        @Comment("Only count hits that come from another living entity, so standing in fire or a cactus pays nothing.")
        public boolean require_attacker = true;

        @Comment("XP for a harmful effect the shield kept away.")
        public double effect_xp = 1;

        @Comment("Extra XP per amplifier level of that effect.")
        public double effect_amplifier_xp = 1;

        @Comment("Most XP one shield can pay in total.")
        public double max_xp = 10;
    }

    public static class Velocity {
        @Comment("XP for changing the velocity of a target.")
        public double xp = 1;
    }

    public static class Custom {
        @Comment("XP for a custom impact.")
        public double xp = 1;
    }
}
