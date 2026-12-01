package com.spell_leveling.client;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.spell_leveling.SpellLeveling;
import com.spell_leveling.config.ClientConfig;
import com.spell_leveling.config.ConfigLang;
import com.spell_leveling.config.DeliveryConfig;
import com.spell_leveling.config.ImpactConfig;
import com.spell_leveling.config.ServerConfig;
import com.spell_leveling.config.ServerConfigWrapper;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigHolder;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

public final class ConfigScreens {
    private static final int TOOLTIP_WIDTH = 48;

    public static Screen create(Screen parent) {
        ConfigHolder<ServerConfigWrapper> serverHolder = AutoConfig.getConfigHolder(ServerConfigWrapper.class);
        ServerConfigWrapper server = serverHolder.getConfig();
        ClientConfig client = ClientSettings.get();
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("spell_leveling.config.title"));
        ConfigEntryBuilder entries = builder.entryBuilder();
        var defaults = ConfigLang.files(new ClientConfig(), new ServerConfig(), new DeliveryConfig(), new ImpactConfig());
        ConfigLang.files(client, server.server, server.delivery, server.impact).forEach((name, config) -> {
            String key = ConfigLang.ROOT + "." + name;
            ConfigCategory category = builder.getOrCreateCategory(Component.translatable(key));
            if (config != client) {
                category.addEntry(entries.startTextDescription(Component.translatable("spell_leveling.config.server_note")).build());
            }
            addEntries(entries, category::addEntry, config, defaults.get(name), key);
        });
        builder.setSavingRunnable(() -> {
            client.validatePostLoad();
            server.server.validatePostLoad();
            server.delivery.validatePostLoad();
            server.impact.validatePostLoad();
            ClientSettings.save();
            serverHolder.save();
        });
        return builder.build();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void addEntries(ConfigEntryBuilder entries, Consumer<AbstractConfigListEntry> out, Object config, Object defaults, String parentKey) {
        for (Field field : config.getClass().getFields()) {
            if (!ConfigLang.isSetting(field)) {
                continue;
            }
            String key = parentKey + "." + field.getName();
            Component name = Component.translatable(key);
            Component[] tooltip = tooltip(key);
            try {
                Object value = field.get(config);
                Object fallback = field.get(defaults);
                Class<?> type = field.getType();
                if (type == boolean.class) {
                    out.accept(entries.startBooleanToggle(name, (Boolean) value).setDefaultValue((Boolean) fallback).setTooltip(tooltip)
                            .setSaveConsumer(saved -> set(field, config, saved)).build());
                } else if (type == int.class) {
                    out.accept(entries.startIntField(name, (Integer) value).setDefaultValue((Integer) fallback).setTooltip(tooltip)
                            .setSaveConsumer(saved -> set(field, config, saved)).build());
                } else if (type == double.class) {
                    out.accept(entries.startDoubleField(name, (Double) value).setDefaultValue((Double) fallback).setTooltip(tooltip)
                            .setSaveConsumer(saved -> set(field, config, saved)).build());
                } else if (type.isEnum()) {
                    out.accept(entries.startEnumSelector(name, (Class<Enum>) type, (Enum) value).setDefaultValue((Enum) fallback).setTooltip(tooltip)
                            .setSaveConsumer(saved -> set(field, config, saved)).build());
                } else if (ConfigLang.isSection(field)) {
                    SubCategoryBuilder section = entries.startSubCategory(name).setTooltip(tooltip);
                    addEntries(entries, section::add, value, fallback, key);
                    out.accept(section.build());
                }
            } catch (IllegalAccessException exception) {
                SpellLeveling.LOGGER.error("Could not read config setting {}", key, exception);
            }
        }
    }

    private static void set(Field field, Object config, Object value) {
        try {
            field.set(config, value);
        } catch (IllegalAccessException exception) {
            SpellLeveling.LOGGER.error("Could not save config setting {}", field.getName(), exception);
        }
    }

    private static Component[] tooltip(String key) {
        String tooltipKey = ConfigLang.tooltipKey(key);
        if (!I18n.exists(tooltipKey)) {
            return new Component[0];
        }
        List<Component> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : I18n.get(tooltipKey).split(" ")) {
            if (!line.isEmpty() && line.length() + word.length() + 1 > TOOLTIP_WIDTH) {
                lines.add(Component.literal(line.toString()));
                line.setLength(0);
            }
            if (!line.isEmpty()) {
                line.append(' ');
            }
            line.append(word);
        }
        if (!line.isEmpty()) {
            lines.add(Component.literal(line.toString()));
        }
        return lines.toArray(Component[]::new);
    }
}
