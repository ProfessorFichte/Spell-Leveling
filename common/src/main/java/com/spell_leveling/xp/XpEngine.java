package com.spell_leveling.xp;

import java.util.Optional;

import com.spell_leveling.group.LevelingGroup;
import com.spell_leveling.group.LevelingGroups;
import com.spell_leveling.level.GroupLevel;
import com.spell_leveling.level.LevelingSavedData;
import com.spell_leveling.level.SpellProgress;
import com.spell_leveling.network.LevelingSync;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.spell_engine.api.spell.Spell;

public final class XpEngine {
    public static void award(ServerPlayer player, ResourceLocation requestedId, double baseXp, String source) {
        ResourceLocation spellId = LevelingGroups.canonical(requestedId);
        if (baseXp > 0 && ChannelXp.collect(player, spellId, baseXp)) {
            return;
        }
        pay(player, spellId, baseXp, source, true);
    }

    public static void awardDirect(ServerPlayer player, ResourceLocation requestedId, double baseXp, String source) {
        pay(player, LevelingGroups.canonical(requestedId), baseXp, source, false);
    }

    static void pay(ServerPlayer player, ResourceLocation spellId, double baseXp, String source, boolean weighted) {
        if (FakePlayers.is(player)) {
            return;
        }
        if (baseXp <= 0 || player.isSpectator()) {
            if (XpDebug.on()) {
                XpDebug.log(player.getName().getString() + " " + spellId.getPath() + " +0 (" + source + ", base " + baseXp + (player.isSpectator() ? ", spectator" : ", nothing to award") + ")");
            }
            return;
        }
        Optional<LevelingGroups.Resolved> resolved = LevelingGroups.forSpell(spellId);
        if (resolved.isEmpty() || resolved.get().entry() == null) {
            Optional<ResourceLocation> passiveGroup = LevelingGroups.groupOfPassive(spellId);
            if (passiveGroup.isPresent()) {
                payPassive(player, spellId, passiveGroup.get(), baseXp, source);
                return;
            }
            if (XpDebug.on()) {
                XpDebug.log(player.getName().getString() + " " + spellId + " +0 (" + source + ", base " + baseXp + ", spell is in no loaded group)");
            }
            return;
        }
        XpConfig config = XpSettings.get();
        LevelingGroups.Resolved found = resolved.get();
        double cooldownFactor = weighted ? CooldownWeight.factor(player, spellId, config.server.cooldown_weight) : 1;
        double scaled = baseXp * cooldownFactor * config.server.general.global_multiplier * found.group().xpMultiplierOf(found.entry());
        if (scaled <= 0) {
            if (XpDebug.on()) {
                XpDebug.log(player.getName().getString() + " " + spellId.getPath() + " +0 (" + source + ", base " + baseXp + ", multipliers zero it)");
            }
            return;
        }
        long amount = Math.max(1, Math.round(scaled));
        int maxLevel = found.group().maxLevelOf(found.entry());
        SpellProgress progress = LevelingSavedData.of(player.server).of(player.getUUID()).of(spellId);
        int before = progress.level();
        ResourceLocation groupId = LevelingGroups.groupsOf(spellId).isEmpty() ? null : LevelingGroups.groupsOf(spellId).get(0);
        int groupBefore = groupId == null ? 0 : GroupLevel.of(player, groupId);
        int gained = progress.addXp(amount, found.group().xpCurveOf(found.entry()), maxLevel);
        if (XpDebug.on()) {
            String needed = progress.atMax(maxLevel) ? "MAX" : String.valueOf(found.group().xpCurveOf(found.entry()).xpToReach(progress.level() + 1));
            XpDebug.log(player.getName().getString() + " " + spellId.getPath() + " +" + amount + " (" + source + ", base " + String.format("%.2f", baseXp) + " x" + String.format("%.2f", cooldownFactor) + " cooldown x" + config.server.general.global_multiplier + " global x" + found.group().xpMultiplierOf(found.entry()) + " group) -> lvl " + progress.level() + " xp " + progress.xp() + "/" + needed);
        }
        LevelingSync.queue(player, spellId);
        LevelingGroup primaryGroup = groupId == null ? null : LevelingGroups.all().get(groupId);
        if (GroupLevel.pooled(primaryGroup)) {
            long shared = Math.round(amount * primaryGroup.groupLevel().get().xpShare());
            GroupLevel.addPoolXp(player, groupId, primaryGroup, shared);
        }
        int groupNow = groupId == null ? 0 : GroupLevel.of(player, groupId);
        if (gained > 0 || groupNow != groupBefore) {
            GroupLevel.refreshAttributes(player);
        }
        if (gained > 0) {
            notifyLevelUp(player, spellId, progress.level(), config);
            notifyRewards(player, spellId, found.entry(), before, progress.level(), config);
        }
        if (groupId != null) {
            notifyGroupLevel(player, groupId, groupBefore, groupNow, config);
        }
    }

    private static void payPassive(ServerPlayer player, ResourceLocation spellId, ResourceLocation groupId, double baseXp, String source) {
        LevelingGroup group = LevelingGroups.all().get(groupId);
        if (!GroupLevel.pooled(group)) {
            return;
        }
        XpConfig config = XpSettings.get();
        double scaled = baseXp * config.server.general.global_multiplier * group.xpMultiplier() * group.groupLevel().get().passiveXpMultiplier();
        if (scaled <= 0) {
            return;
        }
        long amount = Math.max(1, Math.round(scaled));
        int before = GroupLevel.of(player, groupId, group);
        GroupLevel.addPoolXp(player, groupId, group, amount);
        int now = GroupLevel.of(player, groupId, group);
        if (XpDebug.on()) {
            XpDebug.log(player.getName().getString() + " passive " + spellId + " +" + amount + " to group " + groupId + " (" + source + ") -> group lvl " + now);
        }
        if (now != before) {
            GroupLevel.refreshAttributes(player);
            notifyGroupLevel(player, groupId, before, now, config);
        }
    }

    private static void notifyGroupLevel(ServerPlayer player, ResourceLocation groupId, int before, int now, XpConfig config) {
        LevelingGroup group = LevelingGroups.all().get(groupId);
        if (now <= before || group == null || group.groupLevel().isEmpty() || !config.server.general.level_up_message) {
            return;
        }
        Component name = Component.translatable(LevelingGroup.translationKey(groupId));
        player.sendSystemMessage(Component.translatable("spell_leveling.group_level_up", name, now));
        for (LevelingGroup.LevelReward reward : group.groupLevel().get().rewards()) {
            if (reward.level() > before && reward.level() <= now) {
                for (ResourceLocation unlocked : reward.spells()) {
                    Component rewardName = Component.translatable("spell." + unlocked.getNamespace() + "." + unlocked.getPath() + ".name");
                    player.sendSystemMessage(Component.translatable("spell_leveling.group_reward_unlocked", name, reward.level(), rewardName));
                }
            }
        }
    }

    public static Optional<ResourceLocation> idOf(Holder<Spell> spell) {
        return spell.unwrapKey().map(key -> LevelingGroups.canonical(key.location()));
    }

    private static void notifyRewards(ServerPlayer player, ResourceLocation spellId, LevelingGroup.SpellEntry entry, int before, int now, XpConfig config) {
        if (!config.server.general.level_up_message) {
            return;
        }
        Component name = Component.translatable("spell." + spellId.getNamespace() + "." + spellId.getPath() + ".name");
        for (LevelingGroup.LevelReward reward : entry.levelRewards()) {
            if (reward.level() > before && reward.level() <= now) {
                for (ResourceLocation unlocked : reward.spells()) {
                    Component rewardName = Component.translatable("spell." + unlocked.getNamespace() + "." + unlocked.getPath() + ".name");
                    player.sendSystemMessage(Component.translatable("spell_leveling.reward_unlocked", name, reward.level(), rewardName));
                }
            }
        }
    }

    private static void notifyLevelUp(ServerPlayer player, ResourceLocation spellId, int level, XpConfig config) {
        if (config.server.general.level_up_message) {
            Component name = Component.translatable("spell." + spellId.getNamespace() + "." + spellId.getPath() + ".name");
            player.displayClientMessage(Component.translatable("spell_leveling.level_up", name, level), true);
        }
        if (config.server.general.level_up_sound) {
            player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.4f, 1.4f);
        }
    }
}
