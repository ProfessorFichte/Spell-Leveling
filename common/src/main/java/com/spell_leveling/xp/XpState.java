package com.spell_leveling.xp;

import com.spell_leveling.level.GroupLevel;
import com.spell_leveling.network.LevelingSync;
import com.spell_leveling.network.ProgressRequestPayload;

import net.minecraft.server.level.ServerPlayer;

public final class XpState {
    public static void clearAll() {
        XpThrottle.clear();
        ChannelXp.clear();
        SummonCast.clear();
        StashXp.clear();
        DeliveryXp.clear();
        ImmunityXp.clear();
        XpRemainder.clear();
        LevelingSync.clear();
        XpScope.reset();
    }

    public static void onLogout(ServerPlayer player) {
        ChannelXp.closeAll(player);
        ImmunityXp.closeAll(player);
        XpRemainder.forget(player.getUUID());
        LevelingSync.flush(player);
        LevelingSync.forget(player.getUUID());
        ProgressRequestPayload.forget(player.getUUID());
    }

    public static void tick(ServerPlayer player) {
        ChannelXp.tick(player);
        ImmunityXp.tick(player);
        LevelingSync.flush(player);
        if (player.tickCount % 20 == 0) {
            GroupLevel.refreshAttributes(player);
        }
    }

    public static void resetFrames() {
        XpScope.reset();
        SummonCast.resetStack();
        DeliveryXp.resetStack();
    }
}
