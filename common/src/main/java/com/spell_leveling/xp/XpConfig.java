package com.spell_leveling.xp;

import com.spell_leveling.config.DeliveryConfig;
import com.spell_leveling.config.ImpactConfig;
import com.spell_leveling.config.ServerConfig;

public final class XpConfig {
    public final ServerConfig server;
    public final DeliveryConfig delivery;
    public final ImpactConfig impact;

    XpConfig(ServerConfig server, DeliveryConfig delivery, ImpactConfig impact) {
        this.server = server;
        this.delivery = delivery;
        this.impact = impact;
    }
}
