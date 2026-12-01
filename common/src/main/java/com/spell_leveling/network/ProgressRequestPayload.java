package com.spell_leveling.network;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.spell_leveling.SpellLeveling;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record ProgressRequestPayload() implements CustomPacketPayload {
    public static final Type<ProgressRequestPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID, "progress_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ProgressRequestPayload> CODEC = StreamCodec.unit(new ProgressRequestPayload());
    private static final int MIN_INTERVAL_TICKS = 10;
    private static final Map<UUID, Long> LAST_REQUEST = new HashMap<>();

    public void handle(ServerPlayer player) {
        long now = player.serverLevel().getGameTime();
        Long last = LAST_REQUEST.get(player.getUUID());
        if (last != null && now - last < MIN_INTERVAL_TICKS) {
            return;
        }
        LAST_REQUEST.put(player.getUUID(), now);
        LevelingSync.syncProgress(player);
    }

    public static void forget(UUID player) {
        LAST_REQUEST.remove(player);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
