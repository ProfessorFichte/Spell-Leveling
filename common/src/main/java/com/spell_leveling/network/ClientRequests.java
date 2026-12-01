package com.spell_leveling.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class ClientRequests {
    public interface Sender {
        void send(CustomPacketPayload payload);
    }

    private static Sender sender = payload -> {
    };

    public static void setSender(Sender platformSender) {
        sender = platformSender;
    }

    public static void requestProgress() {
        sender.send(new ProgressRequestPayload());
    }
}
