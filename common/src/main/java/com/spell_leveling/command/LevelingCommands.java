package com.spell_leveling.command;

import java.util.Collection;
import java.util.List;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import com.spell_leveling.group.LevelingGroup;
import com.spell_leveling.group.LevelingGroups;
import com.spell_leveling.level.GroupLevel;
import com.spell_leveling.level.LevelingSavedData;
import com.spell_leveling.level.PlayerSpellProgress;
import com.spell_leveling.level.SpellProgress;
import com.spell_leveling.network.LevelingSync;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class LevelingCommands {
    private interface Change {
        void apply(SpellProgress progress, LevelingGroup group, LevelingGroup.SpellEntry entry);
    }

    private static final long MAX_XP = 1_000_000_000L;

    private static final SuggestionProvider<CommandSourceStack> SPELLS = (context, builder) -> SharedSuggestionProvider.suggestResource(
            LevelingGroups.all().values().stream().flatMap(group -> group.spells().keySet().stream()).toList(), builder);
    private static final SuggestionProvider<CommandSourceStack> GROUPS = (context, builder) -> SharedSuggestionProvider.suggestResource(
            LevelingGroups.all().keySet(), builder);

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("spell_leveling")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("level")
                        .then(Commands.literal("set").then(spellTarget(IntegerArgumentType.integer(0, SpellProgress.MAX_LEVEL), "level", (context, level) -> spellChange(context, "level set",
                                (progress, group, entry) -> progress.setLevel(level, group.maxLevelOf(entry))))))
                        .then(Commands.literal("add").then(spellTarget(IntegerArgumentType.integer(1, SpellProgress.MAX_LEVEL), "level", (context, level) -> spellChange(context, "level add",
                                (progress, group, entry) -> progress.addLevels(level, group.xpCurveOf(entry), group.maxLevelOf(entry)))))))
                .then(Commands.literal("xp")
                        .then(Commands.literal("add").then(spellTarget(LongArgumentType.longArg(1, MAX_XP), "amount", (context, amount) -> spellChange(context, "xp add",
                                (progress, group, entry) -> progress.addXp(amount, group.xpCurveOf(entry), group.maxLevelOf(entry)))))))
                .then(Commands.literal("reset")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(context -> resetAll(context))
                                .then(Commands.literal("spell").then(Commands.argument("spell", ResourceLocationArgument.id()).suggests(SPELLS)
                                        .executes(context -> spellChange(context, "reset", (progress, group, entry) -> progress.reset()))))
                                .then(Commands.literal("group").then(Commands.argument("group", ResourceLocationArgument.id()).suggests(GROUPS)
                                        .executes(context -> groupChange(context, "reset", (progress, group, entry) -> progress.reset()))))))
                .then(Commands.literal("group")
                        .then(Commands.literal("pool")
                                .then(Commands.literal("level")
                                        .then(Commands.literal("set").then(groupTarget(IntegerArgumentType.integer(0, SpellProgress.MAX_LEVEL), "level", (context, level) -> poolChange(context, "level set",
                                                (progress, group, entry) -> progress.setLevel(level, group.maxLevelOf(entry))))))
                                        .then(Commands.literal("add").then(groupTarget(IntegerArgumentType.integer(1, SpellProgress.MAX_LEVEL), "level", (context, level) -> poolChange(context, "level add",
                                                (progress, group, entry) -> progress.addLevels(level, group.xpCurveOf(entry), group.maxLevelOf(entry)))))))
                                .then(Commands.literal("xp")
                                        .then(Commands.literal("add").then(groupTarget(LongArgumentType.longArg(1, MAX_XP), "amount", (context, amount) -> poolChange(context, "xp add",
                                                (progress, group, entry) -> progress.addXp(amount, group.xpCurveOf(entry), group.maxLevelOf(entry))))))))
                        .then(Commands.literal("level")
                                .then(Commands.literal("set").then(groupTarget(IntegerArgumentType.integer(0, SpellProgress.MAX_LEVEL), "level", (context, level) -> groupChange(context, "level set",
                                        (progress, group, entry) -> progress.setLevel(level, group.maxLevelOf(entry))))))
                                .then(Commands.literal("add").then(groupTarget(IntegerArgumentType.integer(1, SpellProgress.MAX_LEVEL), "level", (context, level) -> groupChange(context, "level add",
                                        (progress, group, entry) -> progress.addLevels(level, group.xpCurveOf(entry), group.maxLevelOf(entry)))))))
                        .then(Commands.literal("xp")
                                .then(Commands.literal("add").then(groupTarget(LongArgumentType.longArg(1, MAX_XP), "amount", (context, amount) -> groupChange(context, "xp add",
                                        (progress, group, entry) -> progress.addXp(amount, group.xpCurveOf(entry), group.maxLevelOf(entry))))))))
                .then(Commands.literal("query")
                        .then(Commands.argument("target", EntityArgument.player())
                                .then(Commands.argument("spell", ResourceLocationArgument.id()).suggests(SPELLS)
                                        .executes(LevelingCommands::query)))));
    }

    private interface Execute<T> {
        int run(CommandContext<CommandSourceStack> context, T value) throws CommandSyntaxException;
    }

    private static <T> ArgumentBuilder<CommandSourceStack, ?> spellTarget(com.mojang.brigadier.arguments.ArgumentType<T> type, String name, Execute<T> execute) {
        return Commands.argument("targets", EntityArgument.players())
                .then(Commands.argument("spell", ResourceLocationArgument.id()).suggests(SPELLS)
                        .then(Commands.argument(name, type).executes(context -> execute.run(context, context.getArgument(name, valueClass(type))))));
    }

    private static <T> ArgumentBuilder<CommandSourceStack, ?> groupTarget(com.mojang.brigadier.arguments.ArgumentType<T> type, String name, Execute<T> execute) {
        return Commands.argument("targets", EntityArgument.players())
                .then(Commands.argument("group", ResourceLocationArgument.id()).suggests(GROUPS)
                        .then(Commands.argument(name, type).executes(context -> execute.run(context, context.getArgument(name, valueClass(type))))));
    }

    @SuppressWarnings("unchecked")
    private static <T> Class<T> valueClass(com.mojang.brigadier.arguments.ArgumentType<T> type) {
        return (Class<T>) (type instanceof IntegerArgumentType ? Integer.class : Long.class);
    }

    private static int spellChange(CommandContext<CommandSourceStack> context, String action, Change change) throws CommandSyntaxException {
        ResourceLocation spell = ResourceLocationArgument.getId(context, "spell");
        LevelingGroups.Resolved resolved = LevelingGroups.forSpell(spell).filter(found -> found.entry() != null)
                .orElseThrow(() -> new SimpleCommandExceptionType(Component.literal(spell + " is not in any leveling group")).create());
        return apply(context, List.of(spell), resolved.group(), change, action, spell.toString());
    }

    private static LevelingGroup requireGroup(ResourceLocation id) throws CommandSyntaxException {
        LevelingGroup group = LevelingGroups.all().get(id);
        if (group == null) {
            throw new SimpleCommandExceptionType(Component.literal("Unknown leveling group " + id)).create();
        }
        return group;
    }

    private static int poolChange(CommandContext<CommandSourceStack> context, String action, Change change) throws CommandSyntaxException {
        ResourceLocation id = ResourceLocationArgument.getId(context, "group");
        LevelingGroup group = requireGroup(id);
        if (!GroupLevel.pooled(group)) {
            throw new SimpleCommandExceptionType(Component.literal("Leveling group " + id + " has no XP bar of its own")).create();
        }
        changePool(context, id, group, change);
        return apply(context, List.of(), group, change, action, "the bar of group " + id);
    }

    private static void changePool(CommandContext<CommandSourceStack> context, ResourceLocation id, LevelingGroup group, Change change) throws CommandSyntaxException {
        LevelingSavedData data = LevelingSavedData.of(context.getSource().getServer());
        for (ServerPlayer player : EntityArgument.getPlayers(context, "targets")) {
            change.apply(data.of(player.getUUID()).of(GroupLevel.poolKey(id)), group, GroupLevel.poolEntry(group));
        }
    }

    private static int groupChange(CommandContext<CommandSourceStack> context, String action, Change change) throws CommandSyntaxException {
        ResourceLocation id = ResourceLocationArgument.getId(context, "group");
        LevelingGroup group = requireGroup(id);
        List<ResourceLocation> spells = group.spells().keySet().stream()
                .filter(spell -> LevelingGroups.forSpell(spell).map(resolved -> resolved.groupId().equals(id)).orElse(false))
                .toList();
        if (GroupLevel.pooled(group)) {
            changePool(context, id, group, change);
        }
        return apply(context, spells, group, change, action, "group " + id);
    }

    private static int apply(CommandContext<CommandSourceStack> context, List<ResourceLocation> spells, LevelingGroup group, Change change, String action, String subject) throws CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "targets");
        LevelingSavedData data = LevelingSavedData.of(context.getSource().getServer());
        for (ServerPlayer player : targets) {
            for (ResourceLocation spell : spells) {
                change.apply(data.of(player.getUUID()).of(spell), group, group.spells().get(spell));
            }
            GroupLevel.refreshAttributes(player);
            LevelingSync.syncProgress(player);
        }
        context.getSource().sendSuccess(() -> Component.literal("Spell Leveling " + action + " on " + subject + " for " + targets.size() + " player(s)"), true);
        return targets.size();
    }

    private static int resetAll(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "targets");
        LevelingSavedData data = LevelingSavedData.of(context.getSource().getServer());
        for (ServerPlayer player : targets) {
            data.of(player.getUUID()).resetAll();
            GroupLevel.refreshAttributes(player);
            LevelingSync.syncProgress(player);
        }
        context.getSource().sendSuccess(() -> Component.literal("Reset all spell progress for " + targets.size() + " player(s)"), true);
        return targets.size();
    }

    private static int query(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(context, "target");
        ResourceLocation spell = ResourceLocationArgument.getId(context, "spell");
        PlayerSpellProgress stored = LevelingSavedData.of(context.getSource().getServer()).peek(player.getUUID());
        SpellProgress saved = stored == null ? null : stored.spells().get(spell);
        SpellProgress progress = saved == null ? new SpellProgress() : saved;
        String needed = LevelingGroups.forSpell(spell).filter(found -> found.entry() != null)
                .map(found -> progress.atMax(found.group().maxLevelOf(found.entry())) ? "MAX" : String.valueOf(found.group().xpCurveOf(found.entry()).xpToReach(progress.level() + 1)))
                .orElse("no group");
        String groupInfo = LevelingGroups.forSpell(spell).filter(found -> found.group().groupLevel().isPresent())
                .map(found -> ", group level " + GroupLevel.of(player, found.groupId(), found.group()))
                .orElse("");
        context.getSource().sendSuccess(() -> Component.literal(player.getName().getString() + " " + spell + ": level " + progress.level() + ", xp " + progress.xp() + "/" + needed + groupInfo), false);
        return progress.level();
    }
}
