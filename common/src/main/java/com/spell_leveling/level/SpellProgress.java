package com.spell_leveling.level;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public final class SpellProgress {
    public static final Codec<SpellProgress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("level").forGetter(SpellProgress::level),
            Codec.LONG.fieldOf("xp").forGetter(SpellProgress::xp)
    ).apply(instance, SpellProgress::new));

    public static final int MAX_LEVEL = 1_000_000;
    private static final int MAX_LEVELS_PER_ADD = 10_000;

    private int level;
    private long xp;

    public SpellProgress() {
        this(0, 0);
    }

    public SpellProgress(int level, long xp) {
        this.level = level;
        this.xp = xp;
    }

    public int level() {
        return level;
    }

    public long xp() {
        return xp;
    }

    public boolean discovered() {
        return level > 0 || xp > 0;
    }

    public int addXp(long amount, XpCurve curve, int maxLevel) {
        if (amount <= 0 || atMax(maxLevel)) {
            return 0;
        }
        int before = level;
        xp = xp > Long.MAX_VALUE - amount ? Long.MAX_VALUE : xp + amount;
        int steps = 0;
        while (!atMax(maxLevel) && level < MAX_LEVEL && steps++ < MAX_LEVELS_PER_ADD && xp >= curve.xpToReach(level + 1)) {
            xp -= curve.xpToReach(level + 1);
            level++;
        }
        if (atMax(maxLevel)) {
            xp = 0;
        }
        return level - before;
    }

    public void setLevel(int newLevel, int maxLevel) {
        int capped = Math.min(newLevel, MAX_LEVEL);
        level = Math.max(0, maxLevel >= 0 ? Math.min(capped, maxLevel) : capped);
        xp = 0;
    }

    public void addLevels(int levels, XpCurve curve, int maxLevel) {
        long target = Math.min(SpellProgress.MAX_LEVEL, (long) level + levels);
        level = (int) (maxLevel >= 0 ? Math.min(target, maxLevel) : target);
        if (atMax(maxLevel)) {
            xp = 0;
        } else {
            xp = Math.min(xp, Math.max(0, curve.xpToReach(level + 1) - 1));
        }
    }

    public void reset() {
        level = 0;
        xp = 0;
    }

    public boolean atMax(int maxLevel) {
        return maxLevel >= 0 && level >= maxLevel;
    }
}
