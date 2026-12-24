package com.spell_leveling.neoforge.client;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

import com.spell_leveling.SpellLeveling;
import com.spell_leveling.client.ClientSettings;
import com.spell_leveling.client.SpellBadges;
import com.spell_leveling.client.ConfigScreens;
import com.spell_leveling.client.LevelingKeys;
import com.spell_leveling.client.TooltipCompatCheck;
import com.spell_leveling.network.ClientRequests;
import com.spell_leveling.network.ClientState;

@Mod(value = SpellLeveling.MOD_ID, dist = Dist.CLIENT)
public final class SpellLevelingNeoForgeClient {
    public SpellLevelingNeoForgeClient(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory) (mod, parent) -> ConfigScreens.create(parent));
        SpellBadges.register();
        ClientState.setGainListener(SpellBadges::onGain);
        ClientSettings.get();
        TooltipCompatCheck.run();
        modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(LevelingKeys.OPEN));
        LevelingKeys.registerHub();
        ClientRequests.setSender(payload -> PacketDistributor.sendToServer(payload));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> LevelingKeys.tick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> {
            // NeoForge also fires this while a singleplayer world is loading, before any connection exists.
            // Clearing then would wipe the groups the integrated server just loaded.
            if (event.getPlayer() == null) {
                return;
            }
            ClientState.clear(Minecraft.getInstance().isLocalServer());
        });
    }
}
