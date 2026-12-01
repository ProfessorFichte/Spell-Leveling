package com.spell_leveling.level;

import java.util.HashMap;
import java.util.Map;

import com.mojang.serialization.Codec;

import net.minecraft.resources.ResourceLocation;

public final class PlayerSpellProgress {
    public static final Codec<PlayerSpellProgress> CODEC = Codec.unboundedMap(ResourceLocation.CODEC, SpellProgress.CODEC)
            .xmap(PlayerSpellProgress::new, PlayerSpellProgress::spells);

    private final Map<ResourceLocation, SpellProgress> spells;

    public PlayerSpellProgress() {
        this(new HashMap<>());
    }

    private PlayerSpellProgress(Map<ResourceLocation, SpellProgress> spells) {
        this.spells = new HashMap<>(spells);
    }

    public Map<ResourceLocation, SpellProgress> spells() {
        return spells;
    }

    public SpellProgress of(ResourceLocation spellId) {
        return spells.computeIfAbsent(spellId, id -> new SpellProgress());
    }

    public int levelOf(ResourceLocation spellId) {
        SpellProgress progress = spells.get(spellId);
        return progress == null ? 0 : progress.level();
    }

    public PlayerSpellProgress copy() {
        PlayerSpellProgress copy = new PlayerSpellProgress();
        spells.forEach((id, progress) -> copy.spells.put(id, new SpellProgress(progress.level(), progress.xp())));
        return copy;
    }

    public void resetAll() {
        spells.clear();
    }
}
