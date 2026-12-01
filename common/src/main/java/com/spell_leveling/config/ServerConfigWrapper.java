package com.spell_leveling.config;

import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.autoconfig.serializer.PartitioningSerializer;

@Config(name = "spell_leveling")
public class ServerConfigWrapper extends PartitioningSerializer.GlobalData {
    @ConfigEntry.Category("server")
    @ConfigEntry.Gui.Excluded
    public ServerConfig server = new ServerConfig();

    @ConfigEntry.Category("delivery")
    @ConfigEntry.Gui.Excluded
    public DeliveryConfig delivery = new DeliveryConfig();

    @ConfigEntry.Category("impact")
    @ConfigEntry.Gui.Excluded
    public ImpactConfig impact = new ImpactConfig();
}
