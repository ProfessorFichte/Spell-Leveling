package com.spell_leveling.level;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.spell_leveling.group.ModifierField;
import com.spell_leveling.group.LevelingGroups;
import com.spell_leveling.xp.XpScope;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.spell_engine.api.spell.Spell;

public final class SpellLevelModifiers {
    private record Key(ResourceLocation spell, int level, int groupLevel) {
    }

    private static final Map<Key, List<Spell.Modifier>> CACHE = new ConcurrentHashMap<>();

    public static List<Spell.Modifier> of(Player player, Holder<Spell> spell) {
        return spell.unwrapKey()
                .map(key -> resolve(player, levelingSpell(player, key.location())))
                .orElse(List.of());
    }

    public static void clearCache() {
        CACHE.clear();
    }

    // Helpers count as their main spell. Spells cast by a summon aren't in a group themselves,
    // so they use the spell that summoned it, which is what makes its power bonus do something.
    private static ResourceLocation levelingSpell(Player player, ResourceLocation spellId) {
        ResourceLocation canonical = LevelingGroups.canonical(spellId);
        if (LevelingGroups.contains(canonical)) {
            return canonical;
        }
        XpScope.Frame frame = XpScope.current();
        return frame != null && frame.summon() && frame.caster() == player
                ? LevelingGroups.canonical(frame.spellId())
                : canonical;
    }

    private static List<Spell.Modifier> resolve(Player player, ResourceLocation spellId) {
        LevelingGroups.Resolved found = LevelingGroups.forSpell(spellId).filter(resolved -> resolved.entry() != null).orElse(null);
        if (found == null) {
            return List.of();
        }
        int level = ProgressAccess.levelOf(player, spellId);
        int groupLevel = GroupLevel.of(player, found.groupId(), found.group());
        return CACHE.computeIfAbsent(new Key(spellId, level, groupLevel), key -> {
            Map<ModifierField, Double> totals = new EnumMap<>(ModifierField.class);
            found.entry().modifiers().forEach((field, curve) -> totals.merge(field, curve.valueAt(key.level()), Double::sum));
            found.group().groupLevel().ifPresent(settings ->
                    settings.modifiers().forEach((field, curve) -> totals.merge(field, curve.valueAt(key.groupLevel()), Double::sum)));
            Spell.Modifier modifier = new Spell.Modifier();
            totals.forEach((field, value) -> field.apply(modifier, value));
            return List.of(modifier);
        });
    }
}
