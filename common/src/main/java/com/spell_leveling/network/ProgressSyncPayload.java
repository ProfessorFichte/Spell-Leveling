package com.spell_leveling.network;

import com.spell_leveling.SpellLeveling;
import com.spell_leveling.level.PlayerSpellProgress;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public record ProgressSyncPayload(boolean full, PlayerSpellProgress progress) implements CustomPacketPayload {
    public static final Type<ProgressSyncPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID, "progress_sync"));
    public static final StreamCodec<ByteBuf, ProgressSyncPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ProgressSyncPayload::full,
            ByteBufCodecs.fromCodec(PlayerSpellProgress.CODEC), ProgressSyncPayload::progress,
            ProgressSyncPayload::new);

    public void handle(Player player) {
        ClientState.apply(full, progress, player == null ? null : player.getUUID());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
