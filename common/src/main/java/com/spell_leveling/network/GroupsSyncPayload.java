package com.spell_leveling.network;

import java.util.Map;

import com.spell_leveling.SpellLeveling;
import com.spell_leveling.group.LevelingCodecs;
import com.spell_leveling.group.LevelingGroup;
import com.spell_leveling.group.LevelingGroups;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record GroupsSyncPayload(Map<ResourceLocation, LevelingGroup> groups) implements CustomPacketPayload {
    public static final Type<GroupsSyncPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID, "groups_sync"));
    public static final StreamCodec<ByteBuf, GroupsSyncPayload> CODEC =
            ByteBufCodecs.fromCodec(LevelingCodecs.GROUPS).map(GroupsSyncPayload::new, GroupsSyncPayload::groups);

    public void handle() {
        LevelingGroups.replace(groups);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
