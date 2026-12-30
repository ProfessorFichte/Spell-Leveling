package com.spell_leveling.datagen;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.spell_leveling.SpellLeveling;
import com.spell_leveling.group.LevelingGroup;
import com.spell_leveling.group.ModifierField;
import com.spell_leveling.level.RewardCurve;
import com.spell_leveling.level.XpCurve;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public final class LevelingGroupEntries {
    public record Entry(ResourceLocation id, String displayName, LevelingGroup group) {
    }

    public static final List<Entry> ENTRIES = new ArrayList<>();
    public static final ResourceLocation FIREBALL_MASTERY = ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID, "fireball_mastery");
    public static final ResourceLocation BLAST_MASTERY = ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID, "blast_mastery");

    public static final Entry WIZARDS_FIRE = add("wizards_fire", "Fire Magic", new LevelingGroup(
            ResourceLocation.withDefaultNamespace("blaze_powder"),
            0xFF8020,
            50,
            1.0,
            new XpCurve(XpCurve.Mode.PERCENTAGE, 5, 0, 0.2, 1.5, 5, 20, List.of()),
            spells("wizards",
                    spell("fireball", mods()
                            .add(ModifierField.POWER_MULTIPLIER, diminishing(-0.2, 0.5, 0.04, 10))
                            .add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.15, 50))
                            .reward(50, FIREBALL_MASTERY)),
                    spell("fire_blast", mods()
                            .add(ModifierField.POWER_MULTIPLIER, diminishing(-0.2, 0.5, 0.04, 10))
                            .add(ModifierField.CRITICAL_DAMAGE_BONUS, linear(0.4, 50))
                            .add(ModifierField.COOLDOWN_DURATION_DEDUCT, diminishing(-2, 1.5, 0.05, 10))),
                    spell("fire_scorch", mods()
                            .add(ModifierField.POWER_MULTIPLIER, diminishing(-0.15, 0.6, 0.04, 10))
                            .add(ModifierField.COOLDOWN_DURATION_DEDUCT, diminishing(-1, 0.5, 0.05, 10))),
                    spell("fire_breath", mods()
                            .add(ModifierField.POWER_MULTIPLIER, diminishing(-0.2, 0.5, 0.04, 10))
                            .add(ModifierField.RANGE_ADD, linear(3, 50))),
                    spell("fire_slash", mods()
                            .add(ModifierField.POWER_MULTIPLIER, diminishing(-0.2, 0.5, 0.04, 10))
                            .add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.2, 50))),
                    spell("fire_meteor", mods()
                            .add(ModifierField.POWER_MULTIPLIER, diminishing(-0.2, 0.5, 0.04, 10))
                            .add(ModifierField.COOLDOWN_DURATION_DEDUCT, diminishing(-4, 5, 0.05, 10))),
                    spell("fire_storm", mods()
                            .add(ModifierField.POWER_MULTIPLIER, diminishing(-0.2, 0.5, 0.04, 10))
                            .add(ModifierField.RANGE_ADD, linear(2, 50))
                            .add(ModifierField.COOLDOWN_DURATION_DEDUCT, diminishing(-3, 4, 0.05, 10))),
                    spell("fire_hydra", mods()
                            .add(ModifierField.POWER_MULTIPLIER, diminishing(-0.2, 0.5, 0.04, 10))
                            .add(ModifierField.SUMMON_ACTIVE_SECONDS_ADD, linear(10, 50))),
                    spell("fire_wall", mods()
                            .add(ModifierField.POWER_MULTIPLIER, diminishing(-0.2, 0.5, 0.04, 10))
                            .add(ModifierField.SPAWN_DURATION_ADD, linear(8, 50)))))
            .withGroupLevel(groupLevel(LevelingGroup.GroupLevelMode.XP)
                    .xpShare(0.5)
                    .passives("skill_tree_rpgs", "fire_tier_1_passive_1", "fire_tier_1_passive_2", "fire_tier_2_passive_1",
                            "fire_tier_2_passive_2", "fire_tier_3_passive_1", "fire_tier_3_passive_2")
                    .modifier(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.1, 50))
                    .attribute("minecraft:generic.max_health", 0.2, AttributeModifier.Operation.ADD_VALUE)
                    .reward(20, BLAST_MASTERY)
                    .build()));

    public static final Entry RPG_SERIES_WEAPONS = add("rpg_series_weapons", "Weapon Skills", new LevelingGroup(
            ResourceLocation.withDefaultNamespace("iron_sword"),
            0xC0C0C8,
            50,
            1.0,
            new XpCurve(XpCurve.Mode.PERCENTAGE, 5, 0, 0.2, 1.5, 5, 20, List.of()),
            spells("rpg_series",
                    spell("cleave", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.15, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(8))),
                    spell("fan_of_knives", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.15, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(8)).add(ModifierField.RANGE_ADD, linear(4, 50))),
                    spell("flurry", mods().add(ModifierField.MELEE_DAMAGE_MULTIPLIER, power()).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(12))),
                    spell("ground_slam", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_DAMAGE_BONUS, linear(0.4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(12))),
                    spell("impale", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.2, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(10)).add(ModifierField.RANGE_ADD, linear(4, 50))),
                    spell("smash", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_DAMAGE_BONUS, linear(0.4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(10))),
                    spell("swift_strikes", mods().add(ModifierField.MELEE_DAMAGE_MULTIPLIER, power()).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(8))),
                    spell("swipe", mods().add(ModifierField.MELEE_DAMAGE_MULTIPLIER, power()).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(8))),
                    spell("thrust", mods().add(ModifierField.MELEE_DAMAGE_MULTIPLIER, power()).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(12))),
                    spell("whirlwind", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.1, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(30))))));

    public static final Entry ARCHERS = add("archers", "Archery", new LevelingGroup(
            ResourceLocation.fromNamespaceAndPath("archers", "ranger_armor_head"),
            0x6BB04A,
            50,
            1.0,
            new XpCurve(XpCurve.Mode.PERCENTAGE, 5, 0, 0.2, 1.5, 5, 20, List.of()),
            spells("archers",
                    spell("barrage", mods().add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(10))),
                    spell("entangling_roots", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.EFFECT_DURATION_ADD, linear(1, 50)).add(ModifierField.SPAWN_DURATION_ADD, linear(4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(18))),
                    spell("magic_arrow", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.2, 50)).add(ModifierField.CRITICAL_DAMAGE_BONUS, linear(0.4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(8)).add(ModifierField.RANGE_ADD, linear(6, 50))),
                    spell("power_shot", mods().add(ModifierField.EFFECT_DURATION_ADD, linear(6, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(8))),
                    spell("rain_of_arrows", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.15, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(15)).add(ModifierField.RANGE_ADD, linear(8, 50))),
                    spell("spirit_wolf", mods().add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(45)).add(ModifierField.RANGE_ADD, linear(4, 50))))));

    public static final Entry ROGUES = add("rogues", "Rogue Skills", new LevelingGroup(
            ResourceLocation.withDefaultNamespace("netherite_sword"),
            0x7A5CC0,
            50,
            1.0,
            new XpCurve(XpCurve.Mode.PERCENTAGE, 5, 0, 0.2, 1.5, 5, 20, List.of()),
            spells("rogues",
                    spell("slice_and_dice", mods().add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(15))),
                    spell("shock_powder", mods().add(ModifierField.EFFECT_DURATION_ADD, linear(2, 50)).add(ModifierField.RANGE_ADD, linear(2, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(16))),
                    spell("shadow_step", mods().add(ModifierField.RANGE_ADD, linear(5, 50)).add(ModifierField.EFFECT_DURATION_ADD, linear(1, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(12))),
                    spell("vanish", mods().add(ModifierField.EFFECT_DURATION_ADD, linear(4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(30))),
                    spell("bear_trap", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.EFFECT_DURATION_ADD, linear(2, 50)).add(ModifierField.SPAWN_DURATION_ADD, linear(4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(15))),
                    spell("mutilate", mods().add(ModifierField.MELEE_DAMAGE_MULTIPLIER, power()).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(12))))));

    public static final Entry WARRIORS = add("warriors", "Warrior Skills", new LevelingGroup(
            ResourceLocation.withDefaultNamespace("iron_axe"),
            0xC04040,
            50,
            1.0,
            new XpCurve(XpCurve.Mode.PERCENTAGE, 5, 0, 0.2, 1.5, 5, 20, List.of()),
            spells("rogues",
                    spell("throw", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.15, 50)).add(ModifierField.EFFECT_DURATION_ADD, linear(4, 50)).add(ModifierField.RANGE_ADD, linear(4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(8))),
                    spell("throw_net", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.EFFECT_DURATION_ADD, linear(2, 50)).add(ModifierField.RANGE_ADD, linear(4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(12))),
                    spell("charge", mods().add(ModifierField.EFFECT_DURATION_ADD, linear(1, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(12))),
                    spell("shout", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.EFFECT_DURATION_ADD, linear(4, 50)).add(ModifierField.EFFECT_ATTRIBUTE_MULTIPLIER, linear(0.25, 50)).add(ModifierField.RANGE_ADD, linear(4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(12))),
                    spell("last_stand", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(60))),
                    spell("mortal_strike", mods().add(ModifierField.MELEE_DAMAGE_MULTIPLIER, power()).add(ModifierField.EFFECT_DURATION_ADD, linear(3, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(15))))));

    public static final Entry PALADINS = add("paladins", "Paladin Magic", new LevelingGroup(
            ResourceLocation.withDefaultNamespace("shield"),
            0xF0D060,
            50,
            1.0,
            new XpCurve(XpCurve.Mode.PERCENTAGE, 5, 0, 0.2, 1.5, 5, 20, List.of()),
            spells("paladins",
                    spell("flash_heal", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.15, 50)).add(ModifierField.RANGE_ADD, linear(4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(6))),
                    spell("blessed_strikes", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(12))),
                    spell("divine_protection", mods().add(ModifierField.EFFECT_DURATION_ADD, linear(4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(30))),
                    spell("judgement", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_DAMAGE_BONUS, linear(0.4, 50)).add(ModifierField.EFFECT_DURATION_ADD, linear(2, 50)).add(ModifierField.RANGE_ADD, linear(4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(15))),
                    spell("battle_banner", mods().add(ModifierField.EFFECT_DURATION_ADD, linear(1, 50)).add(ModifierField.EFFECT_ATTRIBUTE_MULTIPLIER, linear(0.25, 50)).add(ModifierField.SPAWN_DURATION_ADD, linear(8, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(45))),
                    spell("immolation", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.RANGE_ADD, linear(2, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(12))))));

    public static final Entry PRIESTS = add("priests", "Priest Magic", new LevelingGroup(
            ResourceLocation.withDefaultNamespace("glistering_melon_slice"),
            0xF4F0D8,
            50,
            1.0,
            new XpCurve(XpCurve.Mode.PERCENTAGE, 5, 0, 0.2, 1.5, 5, 20, List.of()),
            spells("paladins",
                    spell("heal", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.15, 50)).add(ModifierField.RANGE_ADD, linear(4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(4))),
                    spell("holy_shock", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.15, 50)).add(ModifierField.CRITICAL_DAMAGE_BONUS, linear(0.4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(3))),
                    spell("holy_beam", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.1, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(10))),
                    spell("circle_of_healing", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.RANGE_ADD, linear(3, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(10))),
                    spell("barrier", mods().add(ModifierField.SPAWN_DURATION_ADD, linear(5, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(40))),
                    spell("lightwell", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(45)).helper("paladins:lightwell_heal")),
                    spell("levitate", mods().add(ModifierField.EFFECT_DURATION_ADD, linear(3, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(24))),
                    spell("penance", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.EFFECT_DURATION_ADD, linear(3, 50)).add(ModifierField.RANGE_ADD, linear(5, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(12))))));

    public static final Entry WIZARDS_ARCANE = add("wizards_arcane", "Arcane Magic", new LevelingGroup(
            ResourceLocation.withDefaultNamespace("amethyst_shard"),
            0xB070F0,
            50,
            1.0,
            new XpCurve(XpCurve.Mode.PERCENTAGE, 5, 0, 0.2, 1.5, 5, 20, List.of()),
            spells("wizards",
                    spell("arcane_bolt", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.15, 50))),
                    spell("arcane_missile", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.15, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(2))),
                    spell("arcane_explosion", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_DAMAGE_BONUS, linear(0.4, 50)).add(ModifierField.RANGE_ADD, linear(2, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(10))),
                    spell("arcane_beam", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.RANGE_ADD, linear(6, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(10))),
                    spell("arcane_barrage", mods().add(ModifierField.RANGE_ADD, linear(4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(24))),
                    spell("arcane_blink", mods().add(ModifierField.TELEPORT_DISTANCE_ADD, linear(6, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(12))),
                    spell("arcane_evocation", mods().add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(45))),
                    spell("arcane_blast", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.15, 50))))));

    public static final Entry WIZARDS_FROST = add("wizards_frost", "Frost Magic", new LevelingGroup(
            ResourceLocation.withDefaultNamespace("snowball"),
            0x80C8F0,
            50,
            1.0,
            new XpCurve(XpCurve.Mode.PERCENTAGE, 5, 0, 0.2, 1.5, 5, 20, List.of()),
            spells("wizards",
                    spell("frost_shard", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_CHANCE_BONUS, linear(0.15, 50))),
                    spell("frost_nova", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.EFFECT_DURATION_ADD, linear(3, 50)).add(ModifierField.RANGE_ADD, linear(2, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(10))),
                    spell("frost_spikes", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.EFFECT_DURATION_ADD, linear(3, 50)).add(ModifierField.SPAWN_DURATION_ADD, linear(3, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(8))),
                    spell("frost_shield", mods().add(ModifierField.EFFECT_DURATION_ADD, linear(4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(30))),
                    spell("frost_lance", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.CRITICAL_DAMAGE_BONUS, linear(0.4, 50)).add(ModifierField.EFFECT_DURATION_ADD, linear(3, 50)).add(ModifierField.RANGE_ADD, linear(8, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(8))),
                    spell("frost_blizzard", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.EFFECT_DURATION_ADD, linear(3, 50)).add(ModifierField.RANGE_ADD, linear(6, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(16))),
                    spell("frost_elemental", mods().add(ModifierField.RANGE_ADD, linear(4, 50)).add(ModifierField.COOLDOWN_DURATION_DEDUCT, cooldown(30))),
                    spell("frostbolt", mods().add(ModifierField.POWER_MULTIPLIER, power()).add(ModifierField.EFFECT_DURATION_ADD, linear(3, 50)))))
            .withSpellIcon(ResourceLocation.fromNamespaceAndPath("wizards", "frostbolt")));

    private static final class Mods {
        private final Map<ModifierField, RewardCurve> curves = new LinkedHashMap<>();
        private final List<ResourceLocation> helpers = new ArrayList<>();
        private final List<LevelingGroup.LevelReward> rewards = new ArrayList<>();
        private Optional<Double> channelMaxXp = Optional.empty();

        private Mods reward(int level, ResourceLocation spellId) {
            rewards.add(new LevelingGroup.LevelReward(level, List.of(spellId)));
            return this;
        }

        private Mods channelMaxXp(double xp) {
            channelMaxXp = Optional.of(xp);
            return this;
        }

        private Mods helper(String spellId) {
            helpers.add(ResourceLocation.parse(spellId));
            return this;
        }

        private Mods add(ModifierField field, RewardCurve curve) {
            curves.put(field, curve);
            return this;
        }
    }

    private static final class GroupBonus {
        private final LevelingGroup.GroupLevelMode mode;
        private final Map<ModifierField, RewardCurve> curves = new LinkedHashMap<>();
        private final List<LevelingGroup.LevelReward> rewards = new ArrayList<>();
        private final List<LevelingGroup.AttributeBonus> attributes = new ArrayList<>();
        private final List<ResourceLocation> passives = new ArrayList<>();
        private double xpShare = 1.0;

        private GroupBonus(LevelingGroup.GroupLevelMode mode) {
            this.mode = mode;
        }

        private GroupBonus xpShare(double share) {
            xpShare = share;
            return this;
        }

        private GroupBonus passives(String namespace, String... paths) {
            for (String path : paths) {
                passives.add(ResourceLocation.fromNamespaceAndPath(namespace, path));
            }
            return this;
        }

        private GroupBonus modifier(ModifierField field, RewardCurve curve) {
            curves.put(field, curve);
            return this;
        }

        private GroupBonus reward(int level, ResourceLocation spellId) {
            rewards.add(new LevelingGroup.LevelReward(level, List.of(spellId)));
            return this;
        }

        private GroupBonus attribute(String attributeId, double perLevel, AttributeModifier.Operation operation) {
            attributes.add(new LevelingGroup.AttributeBonus(ResourceLocation.parse(attributeId), perLevel, operation));
            return this;
        }

        private LevelingGroup.GroupLevelSettings build() {
            return new LevelingGroup.GroupLevelSettings(mode, curves, List.copyOf(rewards), List.copyOf(attributes),
                    Optional.empty(), -1, xpShare, List.copyOf(passives), 1.0);
        }
    }

    private static GroupBonus groupLevel(LevelingGroup.GroupLevelMode mode) {
        return new GroupBonus(mode);
    }

    private record Named(String path, LevelingGroup.SpellEntry entry) {
    }

    private static Entry add(String path, String displayName, LevelingGroup group) {
        Entry entry = new Entry(ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID, path), displayName, group);
        ENTRIES.add(entry);
        return entry;
    }

    private static Mods mods() {
        return new Mods();
    }

    private static Named spell(String path, Mods mods) {
        return new Named(path, new LevelingGroup.SpellEntry(mods.curves, List.copyOf(mods.helpers), mods.channelMaxXp, List.copyOf(mods.rewards)));
    }

    private static Map<ResourceLocation, LevelingGroup.SpellEntry> spells(String namespace, Named... named) {
        Map<ResourceLocation, LevelingGroup.SpellEntry> spells = new LinkedHashMap<>();
        for (Named spell : named) {
            spells.put(ResourceLocation.fromNamespaceAndPath(namespace, spell.path()), spell.entry());
        }
        return spells;
    }

    private static RewardCurve power() {
        return diminishing(-0.2, 0.5, 0.04, 10);
    }

    private static RewardCurve cooldown(double seconds) {
        return diminishing(Math.round(-seconds) / 10.0, Math.round(seconds * 3) / 10.0, 0.05, 10);
    }

    private static RewardCurve diminishing(double start, double max, double rate, int breakevenLevel) {
        return new RewardCurve(RewardCurve.Mode.DIMINISHING, start, max, rate, 0, 1, breakevenLevel, 0);
    }

    private static RewardCurve linear(double max, int referenceLevel) {
        return new RewardCurve(RewardCurve.Mode.LINEAR, 0, max, 0, 0, 1, 0, referenceLevel);
    }
}
