package com.spell_leveling.level;

import java.util.List;

public record XpCurve(Mode mode, double base, double step, double factor, double exponent, int interval, int softCapLevel, List<Long> table) {
    public enum Mode {
        LINEAR,
        DOUBLE,
        PERCENTAGE,
        POLYNOMIAL,
        STEPPED,
        TABLE,
        SOFT_CAP
    }

    public XpCurve {
        base = Math.max(1, base);
        step = Math.max(0, step);
        factor = Math.max(0, factor);
        exponent = Math.max(0, exponent);
        interval = Math.max(1, interval);
        softCapLevel = Math.max(1, softCapLevel);
        table = table == null ? List.of() : table.stream().map(cost -> Math.max(1L, cost)).toList();
    }

    public static final XpCurve DEFAULT = new XpCurve(Mode.PERCENTAGE, 5, 0, 0.25, 1.5, 5, 20, List.of());

    public long xpToReach(int level) {
        if (level <= 1) {
            return 1;
        }
        int n = level - 1;
        double value = switch (mode) {
            case LINEAR -> base + step * (n - 1);
            case DOUBLE -> base * Math.pow(2, n - 1);
            case PERCENTAGE -> base * Math.pow(1 + factor, n - 1);
            case POLYNOMIAL -> base * Math.pow(n, exponent);
            case STEPPED -> base + step * Math.floor((n - 1) / (double) Math.max(1, interval));
            case TABLE -> table.isEmpty() ? base : table.get(Math.min(n, table.size()) - 1);
            case SOFT_CAP -> {
                double beforeCap = base + step * (Math.min(n, softCapLevel) - 1);
                yield n <= softCapLevel ? beforeCap : beforeCap * Math.pow(1 + factor, n - softCapLevel);
            }
        };
        return Math.max(1, Math.round(value));
    }
}
