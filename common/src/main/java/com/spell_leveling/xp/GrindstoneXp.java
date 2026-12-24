package com.spell_leveling.xp;

import com.spell_leveling.config.ServerConfig;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.container.SpellContainer;
import net.spell_engine.api.spell.container.SpellContainerHelper;
import net.spell_engine.api.spell.registry.SpellRegistry;
import net.spell_engine.api.tags.SpellEngineItemTags;

public final class GrindstoneXp {
    public static void award(ServerPlayer player, ItemStack stack) {
        ServerConfig.Grindstone config = XpSettings.get().server.grindstone;
        if (!config.enabled || !stack.is(SpellEngineItemTags.GRINDABLE)) {
            return;
        }
        SpellContainer container = SpellContainerHelper.containerFromItemStack(stack);
        if (container == null) {
            return;
        }
        var registry = SpellRegistry.from(player.level());
        for (String name : container.spell_ids()) {
            ResourceLocation id = ResourceLocation.tryParse(name);
            Spell spell = id == null ? null : registry.get(id);
            if (spell != null) {
                XpEngine.awardDirect(player, id, config.xp_per_tier * Math.max(1, spell.tier), "grindstone");
            }
        }
    }
}
