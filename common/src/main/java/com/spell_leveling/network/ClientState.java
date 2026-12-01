package com.spell_leveling.network;

import java.util.Map;
import java.util.UUID;

import com.spell_leveling.group.LevelingGroups;
import com.spell_leveling.level.PlayerSpellProgress;
import com.spell_leveling.level.SpellProgress;

import net.minecraft.resources.ResourceLocation;

public final class ClientState {
    private static volatile PlayerSpellProgress progress = new PlayerSpellProgress();
    private static volatile UUID owner;
    private static GainListener gainListener = (spell, before, after) -> {
    };

    public interface GainListener {
        void onGain(ResourceLocation spell, SpellProgress before, SpellProgress after);
    }

    public static void setGainListener(GainListener listener) {
        gainListener = listener;
    }

    public static PlayerSpellProgress progress() {
        return progress;
    }

    public static boolean isOwner(UUID player) {
        return player != null && player.equals(owner);
    }

    public static void apply(boolean full, PlayerSpellProgress synced, UUID player) {
        if (full) {
            progress = synced;
        } else {
            PlayerSpellProgress previous = progress;
            PlayerSpellProgress merged = previous.copy();
            merged.spells().putAll(synced.spells());
            progress = merged;
            synced.spells().forEach((spell, after) -> gainListener.onGain(spell, previous.spells().get(spell), after));
        }
        owner = player;
    }

    public static void clear(boolean localServer) {
        progress = new PlayerSpellProgress();
        owner = null;
        if (!localServer) {
            LevelingGroups.replace(Map.of());
        }
    }
}
