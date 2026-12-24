package com.spell_leveling.level;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.spell_leveling.SpellLeveling;
import com.spell_leveling.group.LevelingGroup;
import com.spell_leveling.group.LevelingGroups;
import com.spell_leveling.network.LevelingSync;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

/** Group level: the average or sum of the spell levels, or the level of the group's own XP pool. Only the pool is stored. */
public final class GroupLevel {
    private static final String ID_PREFIX = "group/";
    private static final String POOL_PREFIX = "group_xp/";

    public static int of(Player player, ResourceLocation groupId) {
        LevelingGroup group = LevelingGroups.all().get(groupId);
        return group == null ? 0 : of(player, groupId, group);
    }

    public static int of(Player player, ResourceLocation groupId, LevelingGroup group) {
        if (group.groupLevel().isEmpty()) {
            return 0;
        }
        if (group.groupLevel().get().pooled()) {
            int level = ProgressAccess.levelOf(player, poolKey(groupId));
            int max = group.groupLevel().get().maxLevel();
            return max >= 0 ? Math.min(level, max) : level;
        }
        List<ResourceLocation> spells = LevelingGroups.primarySpells(groupId);
        if (spells.isEmpty()) {
            return 0;
        }
        long sum = 0;
        for (ResourceLocation spell : spells) {
            sum += ProgressAccess.levelOf(player, spell);
        }
        long level = group.groupLevel().get().mode() == LevelingGroup.GroupLevelMode.SUM ? sum : sum / spells.size();
        return (int) Math.min(level, Integer.MAX_VALUE);
    }

    /** Key of the group's own XP pool inside the player's progress map. */
    public static ResourceLocation poolKey(ResourceLocation groupId) {
        return ResourceLocation.fromNamespaceAndPath(groupId.getNamespace(), POOL_PREFIX + groupId.getPath());
    }

    public static boolean isPoolKey(ResourceLocation id) {
        return id.getPath().startsWith(POOL_PREFIX);
    }

    public static XpCurve poolCurve(LevelingGroup group) {
        return group.groupLevel().flatMap(LevelingGroup.GroupLevelSettings::xpCurve).orElse(group.xpCurve());
    }

    public static int poolMaxLevel(LevelingGroup group) {
        return group.groupLevel().map(LevelingGroup.GroupLevelSettings::maxLevel).orElse(-1);
    }

    /** Entry with the pool's curve and cap, so the spell-level commands can drive the pool too. */
    public static LevelingGroup.SpellEntry poolEntry(LevelingGroup group) {
        return new LevelingGroup.SpellEntry(Map.of(), Optional.of(poolMaxLevel(group)), Optional.empty(), Optional.of(poolCurve(group)),
                List.of(), Optional.empty(), List.of());
    }

    public static boolean pooled(LevelingGroup group) {
        return group != null && group.groupLevel().map(LevelingGroup.GroupLevelSettings::pooled).orElse(false);
    }

    public static int addPoolXp(ServerPlayer player, ResourceLocation groupId, LevelingGroup group, long amount) {
        if (amount <= 0 || !pooled(group)) {
            return 0;
        }
        ResourceLocation key = poolKey(groupId);
        SpellProgress progress = LevelingSavedData.of(player.server).of(player.getUUID()).of(key);
        int gained = progress.addXp(amount, poolCurve(group), poolMaxLevel(group));
        LevelingSync.queue(player, key);
        return gained;
    }

    public static List<String> rewardSpells(Player player) {
        List<String> spells = new ArrayList<>();
        LevelingGroups.all().forEach((groupId, group) -> group.groupLevel().ifPresent(settings -> {
            if (settings.rewards().isEmpty()) {
                return;
            }
            int level = of(player, groupId, group);
            for (LevelingGroup.LevelReward reward : settings.rewards()) {
                if (level >= reward.level()) {
                    reward.spells().forEach(id -> spells.add(id.toString()));
                }
            }
        }));
        return spells;
    }

    public static void refreshAttributes(ServerPlayer player) {
        Set<ResourceLocation> wanted = new HashSet<>();
        for (Map.Entry<ResourceLocation, LevelingGroup> group : LevelingGroups.all().entrySet()) {
            if (group.getValue().groupLevel().isEmpty() || group.getValue().groupLevel().get().attributes().isEmpty()) {
                continue;
            }
            int level = of(player, group.getKey(), group.getValue());
            for (LevelingGroup.AttributeBonus bonus : group.getValue().groupLevel().get().attributes()) {
                Holder<Attribute> attribute = BuiltInRegistries.ATTRIBUTE.getHolder(bonus.attribute()).orElse(null);
                if (attribute == null) {
                    continue;
                }
                AttributeInstance instance = player.getAttribute(attribute);
                double value = bonus.perLevel() * level;
                if (instance == null || value == 0) {
                    continue;
                }
                ResourceLocation id = modifierId(group.getKey(), bonus.attribute());
                wanted.add(id);
                AttributeModifier current = instance.getModifier(id);
                if (current != null && current.amount() == value && current.operation() == bonus.operation()) {
                    continue;
                }
                instance.removeModifier(id);
                instance.addPermanentModifier(new AttributeModifier(id, value, bonus.operation()));
            }
        }
        removeStale(player, wanted);
    }

    private static void removeStale(ServerPlayer player, Set<ResourceLocation> wanted) {
        for (Holder.Reference<Attribute> attribute : BuiltInRegistries.ATTRIBUTE.holders().toList()) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) {
                continue;
            }
            for (AttributeModifier modifier : List.copyOf(instance.getModifiers())) {
                ResourceLocation id = modifier.id();
                if (id.getNamespace().equals(SpellLeveling.MOD_ID) && id.getPath().startsWith(ID_PREFIX) && !wanted.contains(id)) {
                    instance.removeModifier(id);
                }
            }
        }
    }

    private static ResourceLocation modifierId(ResourceLocation group, ResourceLocation attribute) {
        return ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID,
                ID_PREFIX + group.getNamespace() + "/" + group.getPath() + "/" + attribute.getNamespace() + "/" + attribute.getPath());
    }
}
