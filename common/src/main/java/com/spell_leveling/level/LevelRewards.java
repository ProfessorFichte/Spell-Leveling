package com.spell_leveling.level;

import java.util.ArrayList;
import java.util.List;

import com.spell_leveling.SpellLeveling;
import com.spell_leveling.group.LevelingGroup;
import com.spell_leveling.group.LevelingGroups;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.spell_engine.api.spell.container.SpellContainer;
import net.spell_engine.internals.container.SpellContainerSource;

public final class LevelRewards {
    private static final String SOURCE = SpellLeveling.MOD_ID + ":level_rewards";

    public static void register() {
        SpellContainerSource.addSource(new SpellContainerSource.Entry(SOURCE, LevelRewards::containers, LevelRewards::unlocked));
    }

    public static List<String> unlocked(Player player) {
        List<String> spells = new ArrayList<>();
        LevelingGroups.rewards().forEach((spellId, rewards) -> {
            int level = ProgressAccess.levelOf(player, spellId);
            for (LevelingGroup.LevelReward reward : rewards) {
                if (level >= reward.level()) {
                    reward.spells().forEach(id -> spells.add(id.toString()));
                }
            }
        });
        spells.addAll(GroupLevel.rewardSpells(player));
        return spells;
    }

    private static List<SpellContainerSource.SourcedContainer> containers(Player player, String name) {
        List<String> spells = unlocked(player);
        if (spells.isEmpty()) {
            return List.of();
        }
        SpellContainer container = new SpellContainer(SpellContainer.ContentType.CONTAINED, "", "", "", spells.size(), spells, 0);
        return List.of(new SpellContainerSource.SourcedContainer(SOURCE, null, container));
    }
}
