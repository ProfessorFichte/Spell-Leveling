package com.spell_leveling.client;

import java.util.Arrays;

import com.spell_leveling.SpellLeveling;

import net.spell_engine.client.gui.SpellTooltip;

// The mixin for the level line is optional, so without this a renamed method would only make the line disappear.
public final class TooltipCompatCheck {
    private static final String METHOD = "addSpellDescription";

    public static void run() {
        if (Arrays.stream(SpellTooltip.class.getDeclaredMethods()).noneMatch(method -> method.getName().equals(METHOD))) {
            SpellLeveling.LOGGER.warn("Spell Engine no longer has SpellTooltip.{}, spell tooltips won't show the spell level", METHOD);
        }
    }
}
