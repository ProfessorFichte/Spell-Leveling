package com.spell_leveling.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.spell_engine.entity.SpellCloud;
import net.spell_engine.internals.SpellExecution;

@Mixin(SpellCloud.class)
public interface SpellCloudAccess {
    @Accessor("context")
    SpellExecution.ImpactContext spell_leveling$context();
}
