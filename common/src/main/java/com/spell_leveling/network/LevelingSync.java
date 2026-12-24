package com.spell_leveling.network;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.spell_leveling.group.LevelingGroups;
import com.spell_leveling.level.LevelingSavedData;
import com.spell_leveling.level.PlayerSpellProgress;
import com.spell_leveling.level.SpellProgress;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class LevelingSync {
    public interface Sender {
        void send(ServerPlayer player, CustomPacketPayload payload);
    }

    private static Sender sender = (player, payload) -> {
    };
    private static final Map<UUID, Set<ResourceLocation>> QUEUED = new HashMap<>();

    public static void setSender(Sender platformSender) {
        sender = platformSender;
    }

    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        sender.send(player, payload);
    }

    public static void syncGroups(ServerPlayer player) {
        sender.send(player, new GroupsSyncPayload(LevelingGroups.all()));
    }

    public static void syncProgress(ServerPlayer player) {
        PlayerSpellProgress progress = LevelingSavedData.of(player.server).peek(player.getUUID());
        sender.send(player, new ProgressSyncPayload(true, progress == null ? new PlayerSpellProgress() : progress.copy()));
    }

    public static void queue(ServerPlayer player, ResourceLocation spellId) {
        QUEUED.computeIfAbsent(player.getUUID(), id -> new HashSet<>()).add(spellId);
    }

    public static void flush(ServerPlayer player) {
        if (QUEUED.isEmpty()) {
            return;
        }
        Set<ResourceLocation> spells = QUEUED.remove(player.getUUID());
        PlayerSpellProgress stored = spells == null ? null : LevelingSavedData.of(player.server).peek(player.getUUID());
        if (stored == null) {
            return;
        }
        PlayerSpellProgress changed = new PlayerSpellProgress();
        for (ResourceLocation spellId : spells) {
            SpellProgress progress = stored.spells().get(spellId);
            if (progress != null) {
                changed.spells().put(spellId, new SpellProgress(progress.level(), progress.xp()));
            }
        }
        sender.send(player, new ProgressSyncPayload(false, changed));
    }

    public static void forget(UUID player) {
        QUEUED.remove(player);
    }

    public static void clear() {
        QUEUED.clear();
    }

    public static void syncAll(ServerPlayer player) {
        syncGroups(player);
        syncProgress(player);
    }
}
