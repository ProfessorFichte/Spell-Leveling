package com.spell_leveling.xp;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;

final class XpRemainder {
    private static final Map<UUID, Map<ResourceLocation, Double>> REMAINDERS = new HashMap<>();

    static long whole(UUID player, ResourceLocation target, double xp) {
        return take(player, target, xp, 0);
    }

    static long atLeastOne(UUID player, ResourceLocation target, double xp) {
        return take(player, target, xp, 1);
    }

    private static long take(UUID player, ResourceLocation target, double xp, long minimum) {
        Map<ResourceLocation, Double> remainders = REMAINDERS.computeIfAbsent(player, id -> new HashMap<>());
        double total = xp + remainders.getOrDefault(target, 0.0);
        long paid = Math.max(minimum, (long) Math.floor(total + 1.0E-6));
        remainders.put(target, Math.min(1, Math.max(0, total - paid)));
        return paid;
    }

    static void forget(UUID player) {
        REMAINDERS.remove(player);
    }

    static void clear() {
        REMAINDERS.clear();
    }
}
