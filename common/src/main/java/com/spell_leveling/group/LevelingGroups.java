package com.spell_leveling.group;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.spell_leveling.SpellLeveling;
import com.spell_leveling.level.SpellLevelModifiers;

import net.minecraft.resources.ResourceLocation;

public final class LevelingGroups {
    public record Resolved(ResourceLocation groupId, LevelingGroup group, LevelingGroup.SpellEntry entry) {
    }

    private static volatile Map<ResourceLocation, LevelingGroup> groups = Map.of();
    private static volatile Map<ResourceLocation, List<ResourceLocation>> primarySpells = Map.of();
    private static volatile Map<ResourceLocation, List<ResourceLocation>> groupsOfSpell = Map.of();
    private static volatile Map<ResourceLocation, ResourceLocation> groupOfSpell = Map.of();

    private static volatile Map<ResourceLocation, ResourceLocation> mainOfHelper = Map.of();
    private static volatile Map<ResourceLocation, List<LevelingGroup.LevelReward>> rewards = Map.of();
    private static volatile Map<ResourceLocation, ResourceLocation> groupOfPassive = Map.of();

    public static void replace(Map<ResourceLocation, LevelingGroup> loaded) {
        Map<ResourceLocation, ResourceLocation> bySpell = new HashMap<>();
        Map<ResourceLocation, ResourceLocation> byHelper = new HashMap<>();
        Map<ResourceLocation, List<LevelingGroup.LevelReward>> rewarded = new HashMap<>();
        Map<ResourceLocation, List<ResourceLocation>> primary = new HashMap<>();
        Map<ResourceLocation, List<ResourceLocation>> all = new HashMap<>();
        loaded.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(group -> group.getValue().spells().forEach((spell, entry) -> {
            all.computeIfAbsent(spell, id -> new ArrayList<>()).add(group.getKey());
            ResourceLocation previous = bySpell.putIfAbsent(spell, group.getKey());
            if (previous != null) {
                SpellLeveling.LOGGER.info("Spell {} is in leveling groups {} and {}, its levels and bonuses come from {}", spell, previous, group.getKey(), previous);
                return;
            }
            primary.computeIfAbsent(group.getKey(), id -> new ArrayList<>()).add(spell);
            if (!entry.levelRewards().isEmpty()) {
                rewarded.put(spell, entry.levelRewards());
            }
            entry.helperSpells().forEach(helper -> byHelper.putIfAbsent(helper, spell));
        }));
        Map<ResourceLocation, ResourceLocation> byPassive = new HashMap<>();
        loaded.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(group -> group.getValue().groupLevel()
                .filter(LevelingGroup.GroupLevelSettings::pooled)
                .ifPresent(settings -> settings.passiveSpells().forEach(passive -> {
                    if (bySpell.containsKey(passive)) {
                        SpellLeveling.LOGGER.warn("Passive spell {} of group {} is also a leveled spell and is ignored as a passive", passive, group.getKey());
                    } else {
                        byPassive.putIfAbsent(passive, group.getKey());
                    }
                })));
        groups = Map.copyOf(loaded);
        groupOfSpell = Map.copyOf(bySpell);
        groupOfPassive = Map.copyOf(byPassive);
        mainOfHelper = Map.copyOf(byHelper);
        rewards = Map.copyOf(rewarded);
        primarySpells = Map.copyOf(primary);
        groupsOfSpell = Map.copyOf(all);
        SpellLevelModifiers.clearCache();
    }

    /** Spells whose primary group is the given one. */
    public static List<ResourceLocation> primarySpells(ResourceLocation groupId) {
        return primarySpells.getOrDefault(groupId, List.of());
    }

    /** Every group the spell is listed in, alphabetically; the first one is the primary group. */
    public static List<ResourceLocation> groupsOf(ResourceLocation spellId) {
        return groupsOfSpell.getOrDefault(spellId, List.of());
    }

    /** The group whose XP pool a passive spell feeds, if any. */
    public static Optional<ResourceLocation> groupOfPassive(ResourceLocation spellId) {
        return Optional.ofNullable(groupOfPassive.get(spellId));
    }

    public static boolean contains(ResourceLocation spellId) {
        return groupOfSpell.containsKey(spellId);
    }

    public static ResourceLocation canonical(ResourceLocation spellId) {
        return groupOfSpell.containsKey(spellId) ? spellId : mainOfHelper.getOrDefault(spellId, spellId);
    }

    public static Map<ResourceLocation, List<LevelingGroup.LevelReward>> rewards() {
        return rewards;
    }

    public static Map<ResourceLocation, LevelingGroup> all() {
        return groups;
    }

    public static Optional<Resolved> forSpell(ResourceLocation spellId) {
        ResourceLocation groupId = groupOfSpell.get(spellId);
        if (groupId == null) {
            return Optional.empty();
        }
        LevelingGroup group = groups.get(groupId);
        return Optional.ofNullable(group).map(found -> new Resolved(groupId, found, found.spells().get(spellId)));
    }
}
