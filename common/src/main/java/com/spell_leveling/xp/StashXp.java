package com.spell_leveling.xp;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;

final class StashXp {
    private record Key(UUID player, ResourceLocation spell) {
    }

    private record Spent(double xp, long started) {
    }

    // Passive spells never fire a cast event, so their limit has to run out on its own.
    private static final long MAX_AGE_TICKS = 1200;
    private static final Map<Key, Spent> SPENT = new HashMap<>();

    static double limit(UUID player, ResourceLocation spell, double xp, double max, long now) {
        if (max <= 0) {
            return xp;
        }
        SPENT.values().removeIf(spent -> now - spent.started() > MAX_AGE_TICKS);
        Key key = new Key(player, spell);
        Spent spent = SPENT.getOrDefault(key, new Spent(0, now));
        double allowed = Math.max(0, Math.min(xp, max - spent.xp()));
        SPENT.put(key, new Spent(spent.xp() + allowed, spent.started()));
        return allowed;
    }

    static void reset(UUID player, ResourceLocation spell) {
        SPENT.remove(new Key(player, spell));
    }

    static void clear() {
        SPENT.clear();
    }
}
