package com.spell_leveling.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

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

public final class SpellLevelingFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        SpellLeveling.init();
        FakePlayers.setCheck(player -> player instanceof FakePlayer);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> LevelingCommands.register(dispatcher));
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new GroupReloadListener());

        PayloadTypeRegistry.playS2C().register(GroupsSyncPayload.TYPE, GroupsSyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ProgressSyncPayload.TYPE, ProgressSyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(LevelUpPayload.TYPE, LevelUpPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ProgressRequestPayload.TYPE, ProgressRequestPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ProgressRequestPayload.TYPE, (payload, context) -> payload.handle(context.player()));
        LevelingSync.setSender(ServerPlayNetworking::send);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> XpState.onLogout(handler.getPlayer()));
        ServerLifecycleEvents.SERVER_STARTING.register(server -> XpState.clearAll());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> XpState.clearAll());
        ServerTickEvents.START_SERVER_TICK.register(server -> XpState.resetFrames());
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> LevelingSync.syncAll(handler.getPlayer()));
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) ->
                server.getPlayerList().getPlayers().forEach(LevelingSync::syncGroups));
    }

    private static final class GroupReloadListener implements IdentifiableResourceReloadListener {
        private final LevelingGroupLoader loader = new LevelingGroupLoader();

        @Override
        public ResourceLocation getFabricId() {
            return ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID, LevelingGroupLoader.DIRECTORY);
        }

        @Override
        public CompletableFuture<Void> reload(PreparableReloadListener.PreparationBarrier barrier, ResourceManager manager,
                                              ProfilerFiller preparationsProfiler, ProfilerFiller reloadProfiler,
                                              Executor backgroundExecutor, Executor gameExecutor) {
            return loader.reload(barrier, manager, preparationsProfiler, reloadProfiler, backgroundExecutor, gameExecutor);
        }
    }
}
