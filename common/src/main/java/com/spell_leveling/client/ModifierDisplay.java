package com.spell_leveling.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.spell_leveling.group.LevelingGroup;
import com.spell_leveling.group.ModifierField;
import com.spell_leveling.level.RewardCurve;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class ModifierDisplay {
    private enum Unit {
        PERCENT, SECONDS, BLOCKS, COUNT
    }

    public static List<Component> lines(LevelingGroup.SpellEntry entry, int level, int maxLevel) {
        return lines(entry.modifiers(), level, maxLevel);
    }

    public static List<Component> lines(Map<ModifierField, RewardCurve> modifiers, int level, int maxLevel) {
        List<Component> lines = new ArrayList<>();
        modifiers.entrySet().stream()
                .sorted(Comparator.comparingInt(modifier -> modifier.getKey().ordinal()))
                .forEach(modifier -> lines.add(line(modifier.getKey(), modifier.getValue(), level, maxLevel)));
        return lines;
    }

    public static List<Component> attributeLines(List<LevelingGroup.AttributeBonus> bonuses, int level, int maxLevel) {
        List<Component> lines = new ArrayList<>();
        for (LevelingGroup.AttributeBonus bonus : bonuses) {
            Attribute attribute = BuiltInRegistries.ATTRIBUTE.getOptional(bonus.attribute()).orElse(null);
            if (attribute == null || bonus.perLevel() == 0) {
                continue;
            }
            MutableComponent line = Component.translatable(attribute.getDescriptionId()).withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                    .append(attributeValue(bonus, level));
            if (maxLevel < 0 || level < maxLevel) {
                line.append(Component.literal(" > ").withStyle(ChatFormatting.DARK_GRAY)).append(attributeValue(bonus, level + 1));
            }
            lines.add(line);
        }
        return lines;
    }

    private static Component attributeValue(LevelingGroup.AttributeBonus bonus, int level) {
        double value = bonus.perLevel() * level;
        boolean multiplied = bonus.operation() != AttributeModifier.Operation.ADD_VALUE;
        String number = format(multiplied ? value * 100 : value);
        if (value > 0) {
            number = "+" + number;
        }
        ChatFormatting color = Math.abs(value) < 0.005 ? ChatFormatting.GRAY : value > 0 ? ChatFormatting.GREEN : ChatFormatting.RED;
        return Component.literal(multiplied ? number + "%" : number).withStyle(color);
    }

    private static Component line(ModifierField field, RewardCurve curve, int level, int maxLevel) {
        MutableComponent line = Component.translatable("spell_leveling.modifier." + field.name().toLowerCase(Locale.ROOT)).withStyle(ChatFormatting.GRAY)
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(value(field, curve.valueAt(level)));
        boolean canLevel = maxLevel < 0 || level < maxLevel;
        if (canLevel) {
            line.append(Component.literal(" > ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(value(field, curve.valueAt(level + 1)));
        }
        if (maxLevel >= 0 && level + 1 < maxLevel) {
            line.append(Component.literal(" (").withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.translatable("spell_leveling.screen.at_max").withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.literal(" ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(value(field, curve.valueAt(maxLevel)))
                    .append(Component.literal(")").withStyle(ChatFormatting.DARK_GRAY));
        }
        return line;
    }

    private static Component value(ModifierField field, double raw) {
        double shown = switch (field) {
            case COOLDOWN_DURATION_DEDUCT -> -raw;
            case EFFECT_AMPLIFIER_ADD, EFFECT_AMPLIFIER_CAP_ADD, SUMMON_ACTIVE_SECONDS_ADD, SUMMON_SPAWN_COUNT_ADD, SUMMON_GROUP_COUNT_ADD, CHANNEL_TICKS_ADD -> Math.floor(raw);
            default -> raw;
        };
        double beneficial = switch (field) {
            case COOLDOWN_DURATION_DEDUCT -> -shown;
            default -> shown;
        };
        Unit unit = unitOf(field);
        double scaled = unit == Unit.PERCENT ? shown * 100 : shown;
        String number = format(scaled);
        if (scaled > 0 && !number.startsWith("+")) {
            number = "+" + number;
        }
        MutableComponent text = Component.literal(number);
        switch (unit) {
            case PERCENT -> text.append("%");
            case SECONDS -> text.append("s");
            case BLOCKS -> text.append(" ").append(Component.translatable("spell_leveling.unit.blocks"));
            case COUNT -> {
            }
        }
        ChatFormatting color = Math.abs(beneficial) < 0.005 ? ChatFormatting.GRAY : beneficial > 0 ? ChatFormatting.GREEN : ChatFormatting.RED;
        return text.withStyle(color);
    }

    private static Unit unitOf(ModifierField field) {
        return switch (field) {
            case POWER_MULTIPLIER, CRITICAL_CHANCE_BONUS, CRITICAL_DAMAGE_BONUS, MELEE_DAMAGE_MULTIPLIER, PROJECTILE_SCALE_MULTIPLY, KNOCKBACK_MULTIPLY_BASE, EFFECT_ATTRIBUTE_MULTIPLIER -> Unit.PERCENT;
            case COOLDOWN_DURATION_DEDUCT, EFFECT_DURATION_ADD, SPAWN_DURATION_ADD, SUMMON_ACTIVE_SECONDS_ADD -> Unit.SECONDS;
            case RANGE_ADD, TELEPORT_DISTANCE_ADD, METEOR_LAUNCH_RADIUS_ADD, CLOUD_RADIUS_ADD -> Unit.BLOCKS;
            case EFFECT_AMPLIFIER_ADD, EFFECT_AMPLIFIER_CAP_ADD, SUMMON_SPAWN_COUNT_ADD, SUMMON_GROUP_COUNT_ADD, CHANNEL_TICKS_ADD, MELEE_MOMENTUM_ADD -> Unit.COUNT;
        };
    }

    private static String format(double value) {
        double rounded = Math.round(value * 10) / 10.0;
        if (rounded == Math.rint(rounded)) {
            return String.format(Locale.ROOT, "%d", (long) rounded);
        }
        return String.format(Locale.ROOT, "%.1f", rounded);
    }
}
