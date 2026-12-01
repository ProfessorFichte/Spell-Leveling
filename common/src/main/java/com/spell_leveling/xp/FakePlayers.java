package com.spell_leveling.xp;

import java.util.function.Predicate;

import net.minecraft.server.level.ServerPlayer;

public final class FakePlayers {
    private static Predicate<ServerPlayer> check = player -> false;

    public static void setCheck(Predicate<ServerPlayer> platformCheck) {
        check = platformCheck;
    }

    public static boolean is(ServerPlayer player) {
        return check.test(player);
    }
}
