package com.spell_leveling;

import org.slf4j.Logger;

import com.spell_leveling.level.LevelRewards;
import com.spell_leveling.xp.XpEvents;
import com.spell_leveling.xp.XpSettings;

import com.mojang.logging.LogUtils;

public final class SpellLeveling {
    public static final String MOD_ID = "spell_leveling";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void init() {
        XpSettings.load();
        XpEvents.register();
        LevelRewards.register();
    }
}
