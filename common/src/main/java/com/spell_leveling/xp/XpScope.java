package com.spell_leveling.xp;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class XpScope {
    public static final class Frame {
        private final ServerPlayer caster;
        private final ResourceLocation spellId;
        private final Frame previous;
        private final boolean summon;
        private final boolean melee;
        private boolean critical;
        private Vec3 casterStart;
        private Vec3 targetStart;
        private float targetHealth = -1;
        private int amplifierBefore = -1;
        private final Set<UUID> damaged = new HashSet<>();

        private Frame(ServerPlayer caster, ResourceLocation spellId, boolean summon, boolean melee, Frame previous) {
            this.caster = caster;
            this.spellId = spellId;
            this.summon = summon;
            this.melee = melee;
            this.previous = previous;
        }

        public ServerPlayer caster() {
            return caster;
        }

        public ResourceLocation spellId() {
            return spellId;
        }

        public boolean summon() {
            return summon;
        }

        public boolean melee() {
            return melee;
        }

        public Vec3 casterStart() {
            return casterStart;
        }

        public Vec3 targetStart() {
            return targetStart;
        }

        public float targetHealth() {
            return targetHealth;
        }

        public int amplifierBefore() {
            return amplifierBefore;
        }

        void recordAmplifier(int amplifier) {
            amplifierBefore = amplifier;
        }

        public void recordDamaged(UUID target) {
            damaged.add(target);
        }

        public int damagedCount() {
            return damaged.size();
        }

        public void markCritical(boolean value) {
            critical = value;
        }

        public boolean consumeCritical() {
            boolean value = critical;
            critical = false;
            return value;
        }
    }

    private static final ThreadLocal<Frame> CURRENT = new ThreadLocal<>();

    public static void open(ServerPlayer caster, ResourceLocation spellId) {
        open(caster, spellId, false);
    }

    public static void open(ServerPlayer caster, ResourceLocation spellId, boolean summon) {
        CURRENT.set(new Frame(caster, spellId, summon, false, CURRENT.get()));
    }

    public static Frame openMelee(ServerPlayer caster, ResourceLocation spellId) {
        Frame frame = new Frame(caster, spellId, false, true, CURRENT.get());
        CURRENT.set(frame);
        return frame;
    }

    public static void capture(LivingEntity caster, Entity target) {
        Frame frame = CURRENT.get();
        if (frame == null || frame.caster == null) {
            return;
        }
        frame.casterStart = caster == null ? null : caster.position();
        frame.targetStart = target == null ? null : target.position();
        frame.targetHealth = target instanceof LivingEntity living ? living.getHealth() : -1;
    }

    public static void close() {
        Frame frame = CURRENT.get();
        if (frame == null || frame.previous == null) {
            CURRENT.remove();
        } else {
            CURRENT.set(frame.previous);
        }
    }

    public static void reset() {
        CURRENT.remove();
    }

    public static Frame current() {
        Frame frame = CURRENT.get();
        return frame == null || frame.caster == null ? null : frame;
    }
}
