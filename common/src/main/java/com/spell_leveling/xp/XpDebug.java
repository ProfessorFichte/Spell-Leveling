package com.spell_leveling.xp;

import java.util.UUID;

import com.spell_leveling.SpellLeveling;

public final class XpDebug {
    public static boolean on() {
        return XpSettings.get().server.general.debug_log;
    }

    public static void log(String message) {
        SpellLeveling.LOGGER.info("[SL-XP] {}", message);
    }

    public static String who(UUID id) {
        return id.toString().substring(0, 8);
    }
}
