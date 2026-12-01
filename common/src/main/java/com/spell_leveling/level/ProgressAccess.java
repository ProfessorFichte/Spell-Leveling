package com.spell_leveling.level;

import com.spell_leveling.group.LevelingGroups;
import com.spell_leveling.network.ClientState;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class ProgressAccess {
    public static int levelOf(Player player, ResourceLocation spellId) {
        if (player == null || spellId == null) {
            return 0;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            PlayerSpellProgress progress = LevelingSavedData.of(serverPlayer.server).peek(player.getUUID());
            return progress == null ? 0 : capped(spellId, progress.levelOf(spellId));
        }
        if (player.level().isClientSide && ClientState.isOwner(player.getUUID())) {
            return capped(spellId, ClientState.progress().levelOf(spellId));
        }
        return 0;
    }

    private static int capped(ResourceLocation spellId, int level) {
        return LevelingGroups.forSpell(spellId)
                .filter(found -> found.entry() != null)
                .map(found -> found.group().maxLevelOf(found.entry()))
                .filter(max -> max >= 0)
                .map(max -> Math.min(level, max))
                .orElse(level);
    }
}
