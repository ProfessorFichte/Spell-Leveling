package com.spell_leveling.xp;

import com.spell_leveling.config.ServerConfigWrapper;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import me.shedaniel.autoconfig.serializer.PartitioningSerializer;

public final class XpSettings {
    private static ServerConfigWrapper cachedWrapper;
    private static XpConfig cached;

    public static void load() {
        AutoConfig.register(ServerConfigWrapper.class, PartitioningSerializer.wrap(JanksonConfigSerializer::new));
    }

    public static XpConfig get() {
        ServerConfigWrapper wrapper = AutoConfig.getConfigHolder(ServerConfigWrapper.class).getConfig();
        XpConfig config = cached;
        if (wrapper != cachedWrapper || config == null || config.server != wrapper.server || config.delivery != wrapper.delivery || config.impact != wrapper.impact) {
            config = new XpConfig(wrapper.server, wrapper.delivery, wrapper.impact);
            cached = config;
            cachedWrapper = wrapper;
        }
        return config;
    }
}
