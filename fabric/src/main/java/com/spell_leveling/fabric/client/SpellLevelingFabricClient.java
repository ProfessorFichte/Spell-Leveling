package com.spell_leveling.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import com.spell_leveling.client.ClientSettings;
import com.spell_leveling.client.SpellBadges;
import com.spell_leveling.client.LevelingKeys;
import com.spell_leveling.client.TooltipCompatCheck;
import com.spell_leveling.network.ClientRequests;
import com.spell_leveling.network.ClientState;
import com.spell_leveling.network.GroupsSyncPayload;
import com.spell_leveling.network.LevelUpPayload;
import com.spell_leveling.network.ProgressSyncPayload;

public final class SpellLevelingFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientSettings.get();
        TooltipCompatCheck.run();
        KeyBindingHelper.registerKeyBinding(LevelingKeys.OPEN);
        LevelingKeys.registerHub();
        ClientTickEvents.END_CLIENT_TICK.register(LevelingKeys::tick);
        ClientPlayNetworking.registerGlobalReceiver(GroupsSyncPayload.TYPE, (payload, context) -> payload.handle());
        ClientPlayNetworking.registerGlobalReceiver(LevelUpPayload.TYPE, (payload, context) -> payload.handle(context.player()));
        ClientPlayNetworking.registerGlobalReceiver(ProgressSyncPayload.TYPE, (payload, context) -> payload.handle(context.player()));
        ClientRequests.setSender(ClientPlayNetworking::send);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientState.clear(client.isLocalServer()));
        SpellBadges.register();
        ClientState.setGainListener(SpellBadges::onGain);
    }
}
