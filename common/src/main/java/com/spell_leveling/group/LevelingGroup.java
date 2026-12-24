package com.spell_leveling.group;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.spell_leveling.level.RewardCurve;
import com.spell_leveling.level.XpCurve;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public record LevelingGroup(
        ResourceLocation icon,
        Optional<ResourceLocation> spellIcon,
        Optional<ResourceLocation> iconTexture,
        int color,
        int maxLevel,
        double xpMultiplier,
        XpCurve xpCurve,
        Map<ResourceLocation, SpellEntry> spells,
        Optional<GroupLevelSettings> groupLevel
) {
    public LevelingGroup(ResourceLocation icon, int color, int maxLevel, double xpMultiplier, XpCurve xpCurve, Map<ResourceLocation, SpellEntry> spells) {
        this(icon, Optional.empty(), Optional.empty(), color, maxLevel, xpMultiplier, xpCurve, spells, Optional.empty());
    }

    public LevelingGroup withGroupLevel(GroupLevelSettings settings) {
        return new LevelingGroup(icon, spellIcon, iconTexture, color, maxLevel, xpMultiplier, xpCurve, spells, Optional.of(settings));
    }

    public LevelingGroup withSpellIcon(ResourceLocation spell) {
        return new LevelingGroup(icon, Optional.of(spell), iconTexture, color, maxLevel, xpMultiplier, xpCurve, spells, groupLevel);
    }

    public enum GroupLevelMode {
        AVERAGE,
        SUM,
        XP
    }

    public record AttributeBonus(ResourceLocation attribute, double perLevel, AttributeModifier.Operation operation) {
    }

    public record GroupLevelSettings(
            GroupLevelMode mode,
            Map<ModifierField, RewardCurve> modifiers,
            List<LevelReward> rewards,
            List<AttributeBonus> attributes,
            Optional<XpCurve> xpCurve,
            int maxLevel,
            double xpShare,
            List<ResourceLocation> passiveSpells,
            double passiveXpMultiplier
    ) {
        public GroupLevelSettings(GroupLevelMode mode, Map<ModifierField, RewardCurve> modifiers, List<LevelReward> rewards, List<AttributeBonus> attributes) {
            this(mode, modifiers, rewards, attributes, Optional.empty(), -1, 1.0, List.of(), 1.0);
        }

        public boolean pooled() {
            return mode == GroupLevelMode.XP;
        }
    }

    public record SpellEntry(
            Map<ModifierField, RewardCurve> modifiers,
            Optional<Integer> maxLevel,
            Optional<Double> xpMultiplier,
            Optional<XpCurve> xpCurve,
            List<ResourceLocation> helperSpells,
            Optional<Double> channelMaxXp,
            List<LevelReward> levelRewards
    ) {
        public SpellEntry(Map<ModifierField, RewardCurve> modifiers, List<ResourceLocation> helperSpells, Optional<Double> channelMaxXp, List<LevelReward> levelRewards) {
            this(modifiers, Optional.empty(), Optional.empty(), Optional.empty(), helperSpells, channelMaxXp, levelRewards);
        }
    }

    public record LevelReward(int level, List<ResourceLocation> spells) {
    }

    public int maxLevelOf(SpellEntry entry) {
        return entry.maxLevel().orElse(maxLevel);
    }

    public double xpMultiplierOf(SpellEntry entry) {
        return entry.xpMultiplier().orElse(xpMultiplier);
    }

    public XpCurve xpCurveOf(SpellEntry entry) {
        return entry.xpCurve().orElse(xpCurve);
    }

    public static String translationKey(ResourceLocation id) {
        return "spell_leveling.group." + id.getNamespace() + "." + id.getPath();
    }
}
