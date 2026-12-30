package com.spell_leveling.xp;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.spell_leveling.group.LevelingGroup;
import com.spell_leveling.group.LevelingGroups;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.registry.SpellRegistry;
import net.spell_engine.internals.SpellModifiers;

public final class ChannelXp {
    private record Key(UUID player, ResourceLocation spell) {
    }

    private static final class Session {
        final boolean cloud;
        double hitXp;
        double stackBase;
        long lastActivity;
        final Set<Long> seconds = new HashSet<>();

        Session(boolean cloud) {
            this.cloud = cloud;
        }
    }

    private static final Map<Key, Session> SESSIONS = new HashMap<>();

    private static boolean isChannel(ServerPlayer player, ResourceLocation spell) {
        Spell found = SpellRegistry.from(player.level()).get(spell);
        return found != null && found.active != null && found.active.cast != null && found.active.cast.type == Spell.Active.Cast.Type.CHANNEL;
    }

    private static Session session(ServerPlayer player, ResourceLocation spell) {
        Key key = new Key(player.getUUID(), spell);
        Session session = SESSIONS.get(key);
        if (session != null) {
            return session;
        }
        boolean channel = isChannel(player, spell);
        if (!channel && !DeliveryXp.inCloud()) {
            return null;
        }
        long now = player.level().getGameTime();
        SESSIONS.values().removeIf(old -> now - old.lastActivity > 6000);
        session = new Session(!channel);
        SESSIONS.put(key, session);
        if (XpDebug.on()) {
            XpDebug.log(player.getName().getString() + " " + spell.getPath() + " " + (channel ? "channel" : "cloud") + " session opened");
        }
        return session;
    }

    public static boolean collect(ServerPlayer player, ResourceLocation spell, double baseXp) {
        Session session = session(player, spell);
        if (session == null) {
            return false;
        }
        long now = player.level().getGameTime();
        session.hitXp += baseXp;
        session.seconds.add(now / 20);
        session.lastActivity = now;
        return true;
    }

    public static boolean stack(ServerPlayer player, ResourceLocation spell, double base) {
        Session session = session(player, spell);
        if (session == null) {
            return false;
        }
        long now = player.level().getGameTime();
        session.stackBase = Math.max(session.stackBase, base);
        session.seconds.add(now / 20);
        session.lastActivity = now;
        return true;
    }

    public static void contact(UUID playerId, Object spell, long now) {
        if (!(spell instanceof ResourceLocation id)) {
            return;
        }
        Session session = SESSIONS.get(new Key(playerId, id));
        if (session != null) {
            session.seconds.add(now / 20);
            session.lastActivity = now;
        }
    }

    public static void keepAlive(ServerPlayer player, Holder<Spell> spell) {
        if (SESSIONS.isEmpty()) {
            return;
        }
        XpEngine.idOf(spell).map(id -> SESSIONS.get(new Key(player.getUUID(), id))).ifPresent(session -> session.lastActivity = player.level().getGameTime());
    }

    public static void close(ServerPlayer player, ResourceLocation spell) {
        Session session = SESSIONS.remove(new Key(player.getUUID(), spell));
        if (session != null) {
            pay(player, spell, session);
        }
    }

    public static void tick(ServerPlayer player) {
        if (SESSIONS.isEmpty()) {
            return;
        }
        long now = player.level().getGameTime();
        int timeout = XpSettings.get().delivery.channel.timeout_ticks;
        Iterator<Map.Entry<Key, Session>> iterator = SESSIONS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Key, Session> entry = iterator.next();
            if (entry.getKey().player().equals(player.getUUID()) && now - entry.getValue().lastActivity > timeout) {
                iterator.remove();
                pay(player, entry.getKey().spell(), entry.getValue());
            }
        }
    }

    public static void closeAll(ServerPlayer player) {
        Iterator<Map.Entry<Key, Session>> iterator = SESSIONS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Key, Session> entry = iterator.next();
            if (entry.getKey().player().equals(player.getUUID())) {
                iterator.remove();
                pay(player, entry.getKey().spell(), entry.getValue());
            }
        }
    }

    public static void clear() {
        SESSIONS.clear();
    }

    private static double cap(ServerPlayer player, ResourceLocation spell, boolean cloud, XpConfig config) {
        Optional<Double> override = LevelingGroups.forSpell(spell).map(LevelingGroups.Resolved::entry).flatMap(LevelingGroup.SpellEntry::channelMaxXp);
        if (override.isPresent()) {
            return Math.max(0, override.get());
        }
        double multiplier = cloud ? config.delivery.cloud.cap_multiplier : config.delivery.channel.cap_multiplier;
        double perTick = multiplier <= 0 ? 0 : SpellRegistry.from(player.level()).getHolder(spell)
                .map(holder -> ImpactXp.singleTargetXp(SpellModifiers.extendedImpactsOf(player, holder).impacts(), config))
                .orElse(0.0);
        if (perTick > 0) {
            return perTick * multiplier;
        }
        return cloud ? Double.MAX_VALUE : config.delivery.channel.max_xp;
    }

    private static void pay(ServerPlayer player, ResourceLocation spell, Session session) {
        XpConfig config = XpSettings.get();
        if (session.seconds.isEmpty()) {
            if (XpDebug.on()) {
                XpDebug.log(player.getName().getString() + " " + spell.getPath() + " channel ended without contact, nothing to award");
            }
            return;
        }
        double sustain = session.cloud ? 0 : (session.seconds.size() - 1) * config.delivery.channel.sustain_xp;
        double stack = session.stackBase * config.impact.status_effect.self_buff_factor;
        double cap = cap(player, spell, session.cloud, config);
        double total = Math.min(cap, session.hitXp + stack + sustain);
        String label = XpDebug.on() ? String.format((session.cloud ? "cloud" : "channel") + " summary: hits %.2f + stack %.2f + sustain %.2f over %d s, cap %.1f", session.hitXp, stack, sustain, session.seconds.size(), cap) : null;
        XpEngine.pay(player, spell, total, label, true);
    }
}
