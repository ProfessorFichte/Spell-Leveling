package com.spell_leveling.neoforge;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import com.spell_leveling.SpellLeveling;
import com.spell_leveling.command.LevelingCommands;
import com.spell_leveling.group.LevelingGroupLoader;
import com.spell_leveling.network.GroupsSyncPayload;
import com.spell_leveling.network.LevelUpPayload;
import com.spell_leveling.network.LevelingSync;
import com.spell_leveling.network.ProgressRequestPayload;
import com.spell_leveling.network.ProgressSyncPayload;
import com.spell_leveling.xp.FakePlayers;
import com.spell_leveling.xp.XpState;

@Mod(SpellLeveling.MOD_ID)
public final class SpellLevelingNeoForge {
    public SpellLevelingNeoForge(IEventBus modBus, ModContainer container) {
        SpellLeveling.init();
        FakePlayers.setCheck(player -> player instanceof FakePlayer);
        modBus.addListener(SpellLevelingNeoForge::registerPayloads);
        LevelingSync.setSender(PacketDistributor::sendToPlayer);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                XpState.onLogout(player);
            }
        });
        NeoForge.EVENT_BUS.addListener((ServerStartingEvent event) -> XpState.clearAll());
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> XpState.clearAll());
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Pre event) -> XpState.resetFrames());        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> LevelingCommands.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> event.addListener(new LevelingGroupLoader()));
        NeoForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> event.getRelevantPlayers().forEach(LevelingSync::syncGroups));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                LevelingSync.syncProgress(player);
            }
        });
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(GroupsSyncPayload.TYPE, GroupsSyncPayload.CODEC, (payload, context) -> context.enqueueWork(payload::handle));
        registrar.playToServer(ProgressRequestPayload.TYPE, ProgressRequestPayload.CODEC, (payload, context) -> context.enqueueWork(() -> payload.handle((ServerPlayer) context.player())));
        registrar.playToClient(ProgressSyncPayload.TYPE, ProgressSyncPayload.CODEC, (payload, context) -> context.enqueueWork(() -> payload.handle(context.player())));
        registrar.playToClient(LevelUpPayload.TYPE, LevelUpPayload.CODEC, (payload, context) -> context.enqueueWork(() -> payload.handle(context.player())));
    }
}
