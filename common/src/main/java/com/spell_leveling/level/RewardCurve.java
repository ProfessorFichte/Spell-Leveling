package com.spell_leveling.level;

public record RewardCurve(Mode mode, double start, double max, double rate, double perLevel, int interval, int breakevenLevel, int referenceLevel) {
    public enum Mode {
        DIMINISHING,
        LINEAR,
        STEPPED
    }

    public RewardCurve {
        rate = Math.max(0, Math.min(1, rate));
        interval = Math.max(1, interval);
        breakevenLevel = Math.max(0, breakevenLevel);
        referenceLevel = Math.max(0, referenceLevel);
    }

    public double valueAt(int level) {
        double reward = reward(Math.max(0, level));
        if (start != 0 && breakevenLevel > 0 && level < breakevenLevel) {
            reward += start * (1 - Math.max(0, level) / (double) breakevenLevel);
        }
        return reward;
    }

    private double reward(int level) {
        return switch (mode) {
            case DIMINISHING -> max * (1 - Math.pow(1 - rate, level));
            case LINEAR -> referenceLevel > 0
                    ? max * Math.min(level / (double) referenceLevel, 1)
                    : capped(perLevel * level);
            case STEPPED -> capped(perLevel * Math.floor(level / (double) Math.max(1, interval)));
        };
    }

    private double capped(double value) {
        if (max == 0) {
            return value;
        }
        return max > 0 ? Math.min(value, max) : Math.max(value, max);
    }
}
