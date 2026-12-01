package com.spell_leveling.client;

import java.util.Arrays;

import com.spell_leveling.SpellLeveling;

import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.summon.SummonBehaviour;
import net.spell_engine.client.gui.SpellTooltip;
import net.spell_engine.internals.impact.SpellEstimation;

// The tooltip mixins are optional, so they don't crash when Spell Engine renames something.
// This logs it instead, because the tooltip numbers would just be wrong without any error.
public final class TooltipCompatCheck {
    public static void run() {
        hasMethod(SpellTooltip.class, "createDescription");
        hasMethod(SpellTooltip.class, "addSpellDescription");
        hasMethod(SpellTooltip.class, "addSpellDetails");
        hasMethod(SpellEstimation.class, "estimate");
        hasField(Spell.class, "range");
        hasField(Spell.Impact.Action.StatusEffect.class, "duration");
        hasField(Spell.Impact.Action.StatusEffect.class, "amplifier");
        hasField(Spell.Impact.Action.StatusEffect.class, "amplifier_cap");
        hasField(Spell.Delivery.Cloud.class, "time_to_live_seconds");
        hasField(Spell.Delivery.Melee.Attack.class, "damage_bonus");
        hasField(SummonBehaviour.Lifespan.class, "active_seconds");
    }

    private static void hasMethod(Class<?> type, String name) {
        if (Arrays.stream(type.getDeclaredMethods()).noneMatch(method -> method.getName().equals(name))) {
            warn(type, name);
        }
    }

    private static void hasField(Class<?> type, String name) {
        try {
            type.getField(name);
        } catch (NoSuchFieldException e) {
            warn(type, name);
        }
    }

    private static void warn(Class<?> type, String name) {
        SpellLeveling.LOGGER.warn("Spell Engine no longer has {}.{}, spell tooltips may show values without level bonuses", type.getSimpleName(), name);
    }
}
