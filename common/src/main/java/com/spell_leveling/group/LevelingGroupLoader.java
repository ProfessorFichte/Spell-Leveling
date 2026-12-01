package com.spell_leveling.group;

import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import com.spell_leveling.SpellLeveling;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

public final class LevelingGroupLoader extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().create();
    public static final String DIRECTORY = "leveling_group";

    public LevelingGroupLoader() {
        super(GSON, DIRECTORY);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, LevelingGroup> loaded = new HashMap<>();
        files.forEach((id, json) -> {
            try {
                LevelingCodecs.GROUP.parse(JsonOps.INSTANCE, json)
                        .resultOrPartial(error -> SpellLeveling.LOGGER.error("Could not load leveling group {}: {}", id, error))
                        .ifPresent(group -> loaded.put(id, group));
            } catch (RuntimeException exception) {
                SpellLeveling.LOGGER.error("Could not load leveling group {}", id, exception);
            }
        });
        LevelingGroups.replace(loaded);
        SpellLeveling.LOGGER.info("Loaded {} leveling groups", loaded.size());
    }
}
