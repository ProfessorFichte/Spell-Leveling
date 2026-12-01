package com.spell_leveling.level;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.spell_leveling.SpellLeveling;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public final class LevelingSavedData extends SavedData {
    private static final String ID = "spell_leveling";
    private static final Codec<Map<UUID, PlayerSpellProgress>> CODEC =
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, PlayerSpellProgress.CODEC);

    private final Map<UUID, PlayerSpellProgress> players = new HashMap<>();

    public static LevelingSavedData of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(LevelingSavedData::new, LevelingSavedData::load, null), ID);
    }

    private static LevelingSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        LevelingSavedData data = new LevelingSavedData();
        Tag players = tag.get("players");
        if (players != null) {
            CODEC.parse(NbtOps.INSTANCE, players)
                    .resultOrPartial(error -> SpellLeveling.LOGGER.error("Some spell progress could not be read and was skipped: {}", error))
                    .ifPresent(parsed -> data.players.putAll(parsed));
        }
        return data;
    }

    public PlayerSpellProgress of(UUID player) {
        setDirty();
        return players.computeIfAbsent(player, id -> new PlayerSpellProgress());
    }

    public PlayerSpellProgress peek(UUID player) {
        return players.get(player);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CODEC.encodeStart(NbtOps.INSTANCE, players).resultOrPartial(SpellLeveling.LOGGER::error).ifPresent(encoded -> tag.put("players", encoded));
        return tag;
    }
}
