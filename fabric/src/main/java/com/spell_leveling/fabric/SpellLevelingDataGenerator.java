package com.spell_leveling.fabric;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import com.spell_leveling.config.ConfigLang;
import com.spell_leveling.datagen.LevelingGroupEntries;
import com.spell_leveling.datagen.LevelingGroupProvider;
import com.spell_leveling.datagen.RewardSpellProvider;
import com.spell_leveling.group.LevelingGroup;

public final class SpellLevelingDataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();
        pack.addProvider((FabricDataOutput output) -> new LevelingGroupProvider(output));
        pack.addProvider(LangProvider::new);
        pack.addProvider((FabricDataOutput output) -> new RewardSpellProvider(output));
    }

    private static final class LangProvider extends FabricLanguageProvider {
        private LangProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder builder) {
            builder.add("spell_leveling.level_up", "%s reached level %s");
            builder.add("key.categories.spell_leveling", "Spell Leveling");
            builder.add("key.spell_leveling.open", "Open Spell Leveling");
            builder.add("spell_leveling.screen.title", "Spell Leveling");
            builder.add("spell_leveling.screen.empty", "No spells discovered yet. Use a spell that can be leveled and it will show up here.");
            builder.add("spell_leveling.screen.level", "Level %s / %s");
            builder.add("spell_leveling.screen.level_unbounded", "Level %s");
            builder.add("spell_leveling.screen.xp", "%s / %s");
            builder.add("spell_leveling.screen.xp_detail", "%s / %s XP to level %s");
            builder.add("spell_leveling.screen.max", "MAX");
            builder.add("spell_leveling.screen.max_reached", "Maximum level reached");
            builder.add("spell_leveling.screen.group_spells", "%s spells discovered");
            builder.add("spell_leveling.screen.modifiers", "Level bonuses");
            builder.add("spell_leveling.screen.at_max", "at max");
            builder.add("spell_leveling.unit.blocks", "blocks");
            builder.add("spell_leveling.reward_unlocked", "%s level %s: unlocked %s");
            builder.add("spell_leveling.group_level_up", "%s reached group level %s");
            builder.add("spell_leveling.screen.group_row_level", "Group level %s / %s");
            builder.add("spell_leveling.screen.group_row_level_unbounded", "Group level %s");
            builder.add("spell_leveling.screen.group_xp_source", "Gets %s%% of the XP of every spell in this group");
            builder.add("spell_leveling.screen.group_passives", "Passives feeding this group:");
            builder.add("spell_leveling.group_reward_unlocked", "%s group level %s: unlocked %s");
            builder.add("spell_leveling.screen.rewards", "Level rewards");
            builder.add("spell_leveling.screen.reward", "Level %s: %s");
            builder.add("spell_leveling.screen.options", "Options");
            builder.add("spell_leveling.tooltip.level", "Spell Level %s / %s");
            builder.add("spell_leveling.tooltip.level_unbounded", "Spell Level %s");
            builder.add("spell_leveling.hud.level", "Lv %s");
            builder.add("spell_leveling.hud.sample.short", "Fireball");
            builder.add("spell_leveling.hud.sample.medium", "Frost Shield");
            builder.add("spell_leveling.hud.sample.long", "Arcane Missile Barrage");
            builder.add("spell_leveling.hud_screen.title", "Move the Spell Leveling HUD");
            builder.add("spell_leveling.hud_screen.hint", "Drag the badges to where you want them");
            builder.add("spell_leveling.hud_screen.size", "Size: %s");
            builder.add("spell_leveling.hud_screen.size.small", "Small");
            builder.add("spell_leveling.hud_screen.size.medium", "Medium");
            builder.add("spell_leveling.hud_screen.size.big", "Big");
            builder.add("spell_leveling.hud_screen.reset", "Reset");
            builder.add("spell_leveling.settings.config", "Settings");
            builder.add("spell_leveling.settings.hud", "Move HUD");
            builder.add("spell_leveling.config.title", "Spell Leveling");
            builder.add("spell_leveling.config.server_note", "XP settings belong to the server. Changing them here only matters in singleplayer or on the machine that hosts the world.");
            builder.add("spell_leveling.modifier.effect_attribute_multiplier", "Effect strength");
            builder.add("spell." + LevelingGroupEntries.FIREBALL_MASTERY.getNamespace() + "." + LevelingGroupEntries.FIREBALL_MASTERY.getPath() + ".name", "Fireball Mastery");
            builder.add("spell." + LevelingGroupEntries.FIREBALL_MASTERY.getNamespace() + "." + LevelingGroupEntries.FIREBALL_MASTERY.getPath() + ".description", "Fireball jumps to one more target.");
            builder.add("spell." + LevelingGroupEntries.BLAST_MASTERY.getNamespace() + "." + LevelingGroupEntries.BLAST_MASTERY.getPath() + ".name", "Blast Mastery");
            builder.add("spell." + LevelingGroupEntries.BLAST_MASTERY.getNamespace() + "." + LevelingGroupEntries.BLAST_MASTERY.getPath() + ".description", "Fire Blast jumps to one more target.");
            builder.add("spell_leveling.screen.group_level", "Group level %s");
            builder.add("spell_leveling.screen.group_modifiers", "Group level bonuses");
            builder.add("spell_leveling.screen.shared_with", "Shared with %s");
            builder.add("spell_leveling.screen.values_from", "Values from %s");
            ConfigLang.collect(builder::add);
            builder.add("spell_leveling.modifier.power_multiplier", "Spell power");
            builder.add("spell_leveling.modifier.critical_chance_bonus", "Critical chance");
            builder.add("spell_leveling.modifier.critical_damage_bonus", "Critical damage");
            builder.add("spell_leveling.modifier.cooldown_duration_deduct", "Cooldown");
            builder.add("spell_leveling.modifier.range_add", "Range");
            builder.add("spell_leveling.modifier.effect_amplifier_add", "Effect amplifier");
            builder.add("spell_leveling.modifier.effect_duration_add", "Effect duration");
            builder.add("spell_leveling.modifier.spawn_duration_add", "Spawn duration");
            builder.add("spell_leveling.modifier.teleport_distance_add", "Teleport distance");
            builder.add("spell_leveling.modifier.melee_damage_multiplier", "Melee damage");
            builder.add("spell_leveling.modifier.projectile_scale_multiply", "Projectile size");
            builder.add("spell_leveling.modifier.effect_amplifier_cap_add", "Effect stack limit");
            builder.add("spell_leveling.modifier.summon_active_seconds_add", "Summon duration");
            builder.add("spell_leveling.modifier.summon_spawn_count_add", "Summon count");
            builder.add("spell_leveling.modifier.summon_group_count_add", "Summon groups");
            builder.add("spell_leveling.modifier.channel_ticks_add", "Channel ticks");
            builder.add("spell_leveling.modifier.knockback_multiply_base", "Knockback");
            builder.add("spell_leveling.modifier.meteor_launch_radius_add", "Meteor radius");
            builder.add("spell_leveling.modifier.cloud_radius_add", "Area radius");
            builder.add("spell_leveling.modifier.melee_momentum_add", "Melee momentum");
            for (LevelingGroupEntries.Entry entry : LevelingGroupEntries.ENTRIES) {
                builder.add(LevelingGroup.translationKey(entry.id()), entry.displayName());
            }
        }
    }
}
