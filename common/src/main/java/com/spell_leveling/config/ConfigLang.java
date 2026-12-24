package com.spell_leveling.config;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;

import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;

public final class ConfigLang {
    public static final String ROOT = "spell_leveling.config";

    public static Map<String, Object> files(ClientConfig client, ServerConfig server, DeliveryConfig delivery, ImpactConfig impact) {
        Map<String, Object> files = new LinkedHashMap<>();
        files.put("client", client);
        files.put("server", server);
        files.put("delivery", delivery);
        files.put("impact", impact);
        return files;
    }

    public static boolean isSection(Field field) {
        Class<?> type = field.getType();
        return !type.isPrimitive() && !type.isEnum() && type != String.class;
    }

    public static boolean isSetting(Field field) {
        return Modifier.isPublic(field.getModifiers()) && !Modifier.isStatic(field.getModifiers());
    }

    public static String tooltipKey(String key) {
        return key + ".tooltip";
    }

    public static void collect(BiConsumer<String, String> translations) {
        files(new ClientConfig(), new ServerConfig(), new DeliveryConfig(), new ImpactConfig()).forEach((name, config) -> {
            String key = ROOT + "." + name;
            translations.accept(key, title(name));
            collect(config.getClass(), key, translations);
        });
    }

    private static void collect(Class<?> type, String parentKey, BiConsumer<String, String> translations) {
        for (Field field : type.getFields()) {
            if (!isSetting(field) || field.getType() == String.class) {
                continue;
            }
            String key = parentKey + "." + field.getName();
            translations.accept(key, title(field.getName()));
            Comment comment = field.getAnnotation(Comment.class);
            if (comment != null) {
                translations.accept(tooltipKey(key), comment.value());
            }
            if (isSection(field)) {
                collect(field.getType(), key, translations);
            }
        }
    }

    private static String title(String name) {
        StringBuilder title = new StringBuilder();
        for (String word : name.split("_")) {
            if (word.isEmpty()) {
                continue;
            }
            if (!title.isEmpty()) {
                title.append(' ');
            }
            title.append(word.equals("xp") ? "XP" : word.equals("gui") ? "Screen" : word.equals("hud") ? "HUD" : Character.toUpperCase(word.charAt(0)) + word.substring(1));
        }
        return title.toString();
    }
}
