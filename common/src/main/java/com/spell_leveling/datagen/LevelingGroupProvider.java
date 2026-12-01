package com.spell_leveling.datagen;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import com.spell_leveling.group.LevelingCodecs;
import com.spell_leveling.group.LevelingGroupLoader;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

public final class LevelingGroupProvider implements DataProvider {
    private final PackOutput output;

    public LevelingGroupProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path root = output.getOutputFolder(PackOutput.Target.DATA_PACK);
        List<CompletableFuture<?>> writes = new ArrayList<>();
        for (LevelingGroupEntries.Entry entry : LevelingGroupEntries.ENTRIES) {
            JsonElement json = LevelingCodecs.GROUP.encodeStart(JsonOps.INSTANCE, entry.group()).getOrThrow();
            Path path = root.resolve(entry.id().getNamespace()).resolve(LevelingGroupLoader.DIRECTORY).resolve(entry.id().getPath() + ".json");
            writes.add(DataProvider.saveStable(cache, json, path));
        }
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Spell Leveling Groups";
    }
}
