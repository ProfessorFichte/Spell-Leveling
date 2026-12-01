package com.spell_leveling.xp;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import java.util.Comparator;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.spell_engine.entity.SummonedEntity;

public final class SummonCast {
    private static final ThreadLocal<Deque<SummonedEntity>> STACK = ThreadLocal.withInitial(ArrayDeque::new);

    private record Key(UUID player, ResourceLocation spell) {
    }

    private record Spent(double xp, long tick) {
    }

    private static final Map<Key, Spent> SPENT = new HashMap<>();
    private static final double SEARCH_RADIUS = 48;
    private static final int SPENT_PRUNE_SIZE = 256;
    private static final long SPENT_MAX_AGE_TICKS = 72000;

    public static double limit(UUID player, ResourceLocation spell, double xp, double max, long now) {
        if (max <= 0) {
            return xp;
        }
        if (SPENT.size() > SPENT_PRUNE_SIZE) {
            SPENT.values().removeIf(entry -> now - entry.tick() > SPENT_MAX_AGE_TICKS);
        }
        Key key = new Key(player, spell);
        Spent spent = SPENT.get(key);
        double total = spent == null ? 0 : spent.xp();
        double allowed = Math.max(0, Math.min(xp, max - total));
        SPENT.put(key, new Spent(total + allowed, now));
        return allowed;
    }

    public static void reset(UUID player, ResourceLocation spell) {
        SPENT.remove(new Key(player, spell));
    }

    public static void clear() {
        SPENT.clear();
        STACK.get().clear();
    }

    public static void resetStack() {
        STACK.get().clear();
    }

    public static void open(SummonedEntity summon) {
        STACK.get().push(summon);
    }

    public static void close() {
        Deque<SummonedEntity> stack = STACK.get();
        if (!stack.isEmpty()) {
            stack.pop();
        }
    }

    public static SummonedEntity current() {
        return STACK.get().peek();
    }

    public static ResourceLocation nearestOwnedSummonSpell(ServerPlayer owner, Entity target) {
        Entity anchor = target != null ? target : owner;
        return owner.level().getEntitiesOfClass(SummonedEntity.class, anchor.getBoundingBox().inflate(SEARCH_RADIUS), summon -> summon.isAlive()
                        && owner.getUUID().equals(summon.getOwnerUUID())
                        && summon instanceof SummonSpellAccess access && access.spell_leveling$summonSpell() != null)
                .stream()
                .min(Comparator.comparingDouble(summon -> summon.distanceToSqr(anchor)))
                .map(summon -> ((SummonSpellAccess) summon).spell_leveling$summonSpell())
                .orElse(null);
    }
}
