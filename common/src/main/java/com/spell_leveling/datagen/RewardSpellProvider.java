package com.spell_leveling.datagen;

import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

public final class RewardSpellProvider implements DataProvider {
    private final PackOutput.PathProvider paths;

    public RewardSpellProvider(PackOutput output) {
        this.paths = output.createPathProvider(PackOutput.Target.DATA_PACK, "spell");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        JsonObject perks = new JsonObject();
        perks.addProperty("ricochet", 1);
        JsonObject modifier = new JsonObject();
        modifier.addProperty("spell_pattern", "wizards:fireball");
        modifier.add("projectile_perks", perks);
        JsonObject blastPerks = new JsonObject();
        blastPerks.addProperty("ricochet", 1);
        JsonObject blastModifier = new JsonObject();
        blastModifier.addProperty("spell_pattern", "wizards:fire_blast");
        blastModifier.add("projectile_perks", blastPerks);
        return CompletableFuture.allOf(
                save(cache, LevelingGroupEntries.FIREBALL_MASTERY, "spell_power:fire", 4, modifier),
                save(cache, LevelingGroupEntries.BLAST_MASTERY, "spell_power:fire", 3, blastModifier));
    }

    private CompletableFuture<?> save(CachedOutput cache, ResourceLocation id, String school, int tier, JsonObject modifier) {
        JsonArray modifiers = new JsonArray();
        modifiers.add(modifier);
        JsonObject spell = new JsonObject();
        spell.addProperty("school", school);
        spell.addProperty("range", 0.0);
        spell.addProperty("tier", tier);
        spell.addProperty("type", "MODIFIER");
        spell.add("modifiers", modifiers);
        return DataProvider.saveStable(cache, spell, paths.json(id));
    }

    @Override
    public String getName() {
        return "Spell Leveling Reward Spells";
    }
}
