package com.spell_leveling.group;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.spell_leveling.level.RewardCurve;
import com.spell_leveling.level.XpCurve;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public final class LevelingCodecs {
    public static <E extends Enum<E>> Codec<E> enumOf(Class<E> type) {
        return Codec.STRING.comapFlatMap(name -> {
            for (E value : type.getEnumConstants()) {
                if (value.name().equalsIgnoreCase(name)) {
                    return DataResult.success(value);
                }
            }
            return DataResult.error(() -> "Unknown " + type.getSimpleName() + " '" + name + "'");
        }, value -> value.name().toLowerCase(Locale.ROOT));
    }

    public static final Codec<XpCurve> XP_CURVE = RecordCodecBuilder.create(instance -> instance.group(
            enumOf(XpCurve.Mode.class).optionalFieldOf("mode", XpCurve.DEFAULT.mode()).forGetter(XpCurve::mode),
            Codec.DOUBLE.optionalFieldOf("base", XpCurve.DEFAULT.base()).forGetter(XpCurve::base),
            Codec.DOUBLE.optionalFieldOf("step", XpCurve.DEFAULT.step()).forGetter(XpCurve::step),
            Codec.DOUBLE.optionalFieldOf("factor", XpCurve.DEFAULT.factor()).forGetter(XpCurve::factor),
            Codec.DOUBLE.optionalFieldOf("exponent", XpCurve.DEFAULT.exponent()).forGetter(XpCurve::exponent),
            Codec.INT.optionalFieldOf("interval", XpCurve.DEFAULT.interval()).forGetter(XpCurve::interval),
            Codec.INT.optionalFieldOf("soft_cap_level", XpCurve.DEFAULT.softCapLevel()).forGetter(XpCurve::softCapLevel),
            Codec.LONG.listOf().optionalFieldOf("table", List.of()).forGetter(XpCurve::table)
    ).apply(instance, XpCurve::new));

    public static final Codec<RewardCurve> REWARD_CURVE = RecordCodecBuilder.create(instance -> instance.group(
            enumOf(RewardCurve.Mode.class).optionalFieldOf("mode", RewardCurve.Mode.DIMINISHING).forGetter(RewardCurve::mode),
            Codec.DOUBLE.optionalFieldOf("start", 0.0).forGetter(RewardCurve::start),
            Codec.DOUBLE.optionalFieldOf("max", 0.0).forGetter(RewardCurve::max),
            Codec.DOUBLE.optionalFieldOf("rate", 0.05).forGetter(RewardCurve::rate),
            Codec.DOUBLE.optionalFieldOf("per_level", 0.0).forGetter(RewardCurve::perLevel),
            Codec.INT.optionalFieldOf("interval", 1).forGetter(RewardCurve::interval),
            Codec.INT.optionalFieldOf("breakeven_level", 0).forGetter(RewardCurve::breakevenLevel),
            Codec.INT.optionalFieldOf("reference_level", 0).forGetter(RewardCurve::referenceLevel)
    ).apply(instance, RewardCurve::new));

    public static final Codec<LevelingGroup.LevelReward> LEVEL_REWARD = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("level").forGetter(LevelingGroup.LevelReward::level),
            ResourceLocation.CODEC.listOf().fieldOf("spells").forGetter(LevelingGroup.LevelReward::spells)
    ).apply(instance, LevelingGroup.LevelReward::new));

    public static final Codec<LevelingGroup.SpellEntry> SPELL_ENTRY = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(ModifierField.CODEC, REWARD_CURVE).optionalFieldOf("modifiers", Map.of()).forGetter(LevelingGroup.SpellEntry::modifiers),
            Codec.INT.optionalFieldOf("max_level").forGetter(LevelingGroup.SpellEntry::maxLevel),
            Codec.DOUBLE.optionalFieldOf("xp_multiplier").forGetter(LevelingGroup.SpellEntry::xpMultiplier),
            XP_CURVE.optionalFieldOf("xp_curve").forGetter(LevelingGroup.SpellEntry::xpCurve),
            ResourceLocation.CODEC.listOf().optionalFieldOf("helper_spells", List.of()).forGetter(LevelingGroup.SpellEntry::helperSpells),
            Codec.DOUBLE.optionalFieldOf("channel_max_xp").forGetter(LevelingGroup.SpellEntry::channelMaxXp),
            LEVEL_REWARD.listOf().optionalFieldOf("level_rewards", List.of()).forGetter(LevelingGroup.SpellEntry::levelRewards)
    ).apply(instance, LevelingGroup.SpellEntry::new));

    public static final Codec<LevelingGroup.AttributeBonus> ATTRIBUTE_BONUS = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("attribute").forGetter(LevelingGroup.AttributeBonus::attribute),
            Codec.DOUBLE.fieldOf("per_level").forGetter(LevelingGroup.AttributeBonus::perLevel),
            AttributeModifier.Operation.CODEC.optionalFieldOf("operation", AttributeModifier.Operation.ADD_VALUE).forGetter(LevelingGroup.AttributeBonus::operation)
    ).apply(instance, LevelingGroup.AttributeBonus::new));

    public static final Codec<LevelingGroup.GroupLevelSettings> GROUP_LEVEL = RecordCodecBuilder.create(instance -> instance.group(
            enumOf(LevelingGroup.GroupLevelMode.class).optionalFieldOf("mode", LevelingGroup.GroupLevelMode.AVERAGE).forGetter(LevelingGroup.GroupLevelSettings::mode),
            Codec.unboundedMap(ModifierField.CODEC, REWARD_CURVE).optionalFieldOf("modifiers", Map.of()).forGetter(LevelingGroup.GroupLevelSettings::modifiers),
            LEVEL_REWARD.listOf().optionalFieldOf("rewards", List.of()).forGetter(LevelingGroup.GroupLevelSettings::rewards),
            ATTRIBUTE_BONUS.listOf().optionalFieldOf("attributes", List.of()).forGetter(LevelingGroup.GroupLevelSettings::attributes),
            XP_CURVE.optionalFieldOf("xp_curve").forGetter(LevelingGroup.GroupLevelSettings::xpCurve),
            Codec.INT.optionalFieldOf("max_level", -1).forGetter(LevelingGroup.GroupLevelSettings::maxLevel),
            Codec.doubleRange(0, Double.MAX_VALUE).optionalFieldOf("xp_share", 1.0).forGetter(LevelingGroup.GroupLevelSettings::xpShare),
            ResourceLocation.CODEC.listOf().optionalFieldOf("passive_spells", List.of()).forGetter(LevelingGroup.GroupLevelSettings::passiveSpells),
            Codec.doubleRange(0, Double.MAX_VALUE).optionalFieldOf("passive_xp_multiplier", 1.0).forGetter(LevelingGroup.GroupLevelSettings::passiveXpMultiplier)
    ).apply(instance, LevelingGroup.GroupLevelSettings::new));

    public static final Codec<LevelingGroup> GROUP = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.optionalFieldOf("icon", ResourceLocation.withDefaultNamespace("book")).forGetter(LevelingGroup::icon),
            ResourceLocation.CODEC.optionalFieldOf("spell_icon").forGetter(LevelingGroup::spellIcon),
            ResourceLocation.CODEC.optionalFieldOf("icon_texture").forGetter(LevelingGroup::iconTexture),
            Codec.INT.optionalFieldOf("color", 0x80FF20).forGetter(LevelingGroup::color),
            Codec.INT.optionalFieldOf("max_level", -1).forGetter(LevelingGroup::maxLevel),
            Codec.DOUBLE.optionalFieldOf("xp_multiplier", 1.0).forGetter(LevelingGroup::xpMultiplier),
            XP_CURVE.optionalFieldOf("xp_curve", XpCurve.DEFAULT).forGetter(LevelingGroup::xpCurve),
            Codec.unboundedMap(ResourceLocation.CODEC, SPELL_ENTRY).fieldOf("spells").forGetter(LevelingGroup::spells),
            GROUP_LEVEL.optionalFieldOf("group_level").forGetter(LevelingGroup::groupLevel)
    ).apply(instance, LevelingGroup::new));

    public static final Codec<Map<ResourceLocation, LevelingGroup>> GROUPS = Codec.unboundedMap(ResourceLocation.CODEC, GROUP);
}
