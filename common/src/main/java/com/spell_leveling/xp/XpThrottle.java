package com.spell_leveling.xp;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class XpThrottle {
    private enum Kind {
        CAST, HEAL, DAMAGE, MISS, MELEE, IMPACT
    }

    private record Key(UUID player, Object spell, UUID target, Kind kind, String tag) {
    }

    private record Entry(long lastTick, int repeats) {
    }

    private record BurstKey(UUID player, Object spell, String tag) {
    }

    private static final class Burst {
        long lastTick;
        final Map<UUID, Double> targets = new HashMap<>();
    }

    private static final Map<BurstKey, Burst> BURSTS = new HashMap<>();
    private static final Map<Key, Entry> ENTRIES = new HashMap<>();
    private static long lastPrune;

    public static boolean allowCast(UUID player, Object spell, long now, int cooldown) {
        return allowFlat(new Key(player, spell, null, Kind.CAST, null), now, cooldown);
    }

    public static boolean allowHeal(UUID player, Object spell, long now, int cooldown) {
        return allowFlat(new Key(player, spell, null, Kind.HEAL, null), now, cooldown);
    }

    public static boolean allowMiss(UUID player, Object spell, long now, int cooldown) {
        return allowFlat(new Key(player, spell, null, Kind.MISS, null), now, cooldown);
    }

    public static boolean allowMelee(UUID player, Object spell, long now, int cooldown) {
        return allowFlat(new Key(player, spell, null, Kind.MELEE, null), now, cooldown);
    }

    public record DamageResult(double hit, double target) {
    }

    public static DamageResult damage(UUID player, Object spell, UUID target, long now, XpConfig config) {
        return burst(player, spell, "damage", target, now, config);
    }

    public static DamageResult impact(UUID player, Object spell, String type, UUID target, long now, XpConfig config) {
        return burst(player, spell, type, target, now, config);
    }

    private static DamageResult burst(UUID player, Object spell, String tag, UUID target, long now, XpConfig config) {
        prune(now, config.server.anti_farm.repeat_window_ticks);
        BurstKey burstKey = new BurstKey(player, spell, tag);
        Burst burst = BURSTS.get(burstKey);
        if (burst == null || now - burst.lastTick > config.server.anti_farm.burst_gap_ticks) {
            burst = new Burst();
            BURSTS.put(burstKey, burst);
        }
        burst.lastTick = now;
        Double known = burst.targets.get(target);
        if (known != null) {
            ChannelXp.contact(player, spell, now);
            if (XpDebug.on()) {
                XpDebug.log(XpDebug.who(player) + " " + spell + " +0 (" + tag + " burst: target " + XpDebug.who(target) + " already hit this cast, " + burst.targets.size() + " targets in burst)");
            }
            return new DamageResult(0, known);
        }
        double targetFactor = Math.max(config.server.anti_farm.repeat_min_factor, Math.pow(config.server.anti_farm.multi_target_decay, burst.targets.size()));
        burst.targets.put(target, targetFactor);
        Key key = new Key(player, spell, target, tag.equals("damage") ? Kind.DAMAGE : Kind.IMPACT, tag);
        Entry entry = ENTRIES.get(key);
        int repeats = entry != null && now - entry.lastTick() <= config.server.anti_farm.repeat_window_ticks ? entry.repeats() + 1 : 0;
        ENTRIES.put(key, new Entry(now, repeats));
        double repeatFactor = Math.max(config.server.anti_farm.repeat_min_factor, Math.pow(config.server.anti_farm.repeat_decay, repeats));
        if (XpDebug.on()) {
            XpDebug.log(XpDebug.who(player) + " " + spell + " " + tag + " factors: target #" + burst.targets.size() + " x" + String.format("%.3f", targetFactor) + " multi-target, " + repeats + " repeats x" + String.format("%.3f", repeatFactor) + " repeat decay");
        }
        return new DamageResult(repeatFactor * targetFactor, targetFactor);
    }

    private static boolean allowFlat(Key key, long now, int cooldown) {
        prune(now, XpSettings.get().server.anti_farm.repeat_window_ticks);
        Entry entry = ENTRIES.get(key);
        if (entry != null && now - entry.lastTick() < cooldown) {
            if (XpDebug.on()) {
                XpDebug.log(XpDebug.who(key.player()) + " " + key.spell() + " +0 (" + key.kind().name().toLowerCase() + " throttled " + (now - entry.lastTick()) + "/" + cooldown + " ticks)");
            }
            return false;
        }
        ENTRIES.put(key, new Entry(now, 0));
        return true;
    }

    private static void prune(long now, int window) {
        if (now - lastPrune < 1200) {
            return;
        }
        lastPrune = now;
        long maxAge = Math.max(window, 1200);
        ENTRIES.values().removeIf(entry -> now - entry.lastTick() > maxAge);
        BURSTS.values().removeIf(burst -> now - burst.lastTick > maxAge);
    }

    public static void clear() {
        ENTRIES.clear();
        BURSTS.clear();
        lastPrune = 0;
    }
}
