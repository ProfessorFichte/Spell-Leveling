package com.spell_leveling.level;

import java.util.Optional;
import java.util.function.ToDoubleFunction;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.player.Player;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.registry.SpellRegistry;
import net.spell_power.api.SpellPower;

public final class EstimationContext {
    private record Context(Spell spell, Player player) {
    }

    private static final ThreadLocal<Context> CURRENT = new ThreadLocal<>();

    public static void open(Spell spell, Player player) {
        CURRENT.set(new Context(spell, player));
    }

    public static void close() {
        CURRENT.remove();
    }

    private record Description(Holder<Spell> spell, Player player) {
    }

    private static final ThreadLocal<Description> DESCRIPTION = new ThreadLocal<>();

    public static void openDescription(Holder<Spell> spell, Player player) {
        DESCRIPTION.set(new Description(spell, player));
    }

    public static void closeDescription() {
        DESCRIPTION.remove();
    }

    public static float descriptionSum(ToDoubleFunction<Spell.Modifier> getter) {
        Description description = DESCRIPTION.get();
        if (description == null) {
            return 0;
        }
        double total = 0;
        for (Spell.Modifier modifier : SpellLevelModifiers.of(description.player(), description.spell())) {
            total += getter.applyAsDouble(modifier);
        }
        return (float) total;
    }

    private static final ThreadLocal<Player> TOOLTIP = new ThreadLocal<>();

    public static void openTooltip(Player player) {
        TOOLTIP.set(player);
    }

    public static void closeTooltip() {
        TOOLTIP.remove();
    }

    public static float rangeOf(Spell spell, float base) {
        Player player = TOOLTIP.get();
        if (player == null) {
            return base;
        }
        Registry<Spell> registry = SpellRegistry.from(player.level());
        Optional<Holder.Reference<Spell>> holder = registry.getResourceKey(spell).flatMap(registry::getHolder);
        if (holder.isEmpty()) {
            return base;
        }
        float range = base;
        for (Spell.Modifier modifier : SpellLevelModifiers.of(player, holder.get())) {
            range += modifier.range_add;
        }
        return range;
    }

    public static SpellPower.Result apply(SpellPower.Result result) {
        Context context = CURRENT.get();
        if (context == null) {
            return result;
        }
        Registry<Spell> registry = SpellRegistry.from(context.player().level());
        Optional<Holder.Reference<Spell>> holder = registry.getResourceKey(context.spell()).flatMap(registry::getHolder);
        if (holder.isEmpty()) {
            return result;
        }
        float power = 1;
        float criticalChance = 0;
        float criticalDamage = 0;
        for (Spell.Modifier modifier : SpellLevelModifiers.of(context.player(), holder.get())) {
            if (modifier.power_modifier != null) {
                power += modifier.power_modifier.power_multiplier;
                criticalChance += modifier.power_modifier.critical_chance_bonus;
                criticalDamage += modifier.power_modifier.critical_damage_bonus;
            }
        }
        return new SpellPower.Result(result.school(), result.baseValue() * power,
                result.criticalChance() + criticalChance, result.criticalDamage() + criticalDamage);
    }
}
