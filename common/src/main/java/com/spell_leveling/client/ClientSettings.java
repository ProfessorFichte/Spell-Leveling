package com.spell_leveling.client;

import com.spell_leveling.config.ClientConfig;
import com.spell_leveling.config.ClientConfigWrapper;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import me.shedaniel.autoconfig.serializer.PartitioningSerializer;

public final class ClientSettings {
    private static boolean registered;

    public static synchronized ClientConfig get() {
        if (!registered) {
            AutoConfig.register(ClientConfigWrapper.class, PartitioningSerializer.wrap(JanksonConfigSerializer::new));
            registered = true;
        }
        return AutoConfig.getConfigHolder(ClientConfigWrapper.class).getConfig().client;
    }

    public static void save() {
        get();
        AutoConfig.getConfigHolder(ClientConfigWrapper.class).save();
    }
}
