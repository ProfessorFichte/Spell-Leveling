package com.spell_leveling.network;

import com.spell_leveling.SpellLeveling;
import com.spell_leveling.client.ClientSettings;
import com.spell_leveling.config.ClientConfig;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

public record LevelUpPayload(Component message, boolean spellLevelUp, boolean messageDefault, boolean soundDefault) implements CustomPacketPayload {
    public static final Type<LevelUpPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID, "level_up"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LevelUpPayload> CODEC = StreamCodec.composite(
            ComponentSerialization.TRUSTED_STREAM_CODEC, LevelUpPayload::message,
            ByteBufCodecs.BOOL, LevelUpPayload::spellLevelUp,
            ByteBufCodecs.BOOL, LevelUpPayload::messageDefault,
            ByteBufCodecs.BOOL, LevelUpPayload::soundDefault,
            LevelUpPayload::new);

    public void handle(Player player) {
        if (player == null) {
            return;
        }
        ClientConfig.LevelUp choice = ClientSettings.get().level_up;
        if (choice.message.resolve(messageDefault)) {
            player.displayClientMessage(message, spellLevelUp);
        }
        if (spellLevelUp && choice.sound.resolve(soundDefault)) {
            player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.4f, 1.4f);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
