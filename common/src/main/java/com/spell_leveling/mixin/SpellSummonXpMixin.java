package com.spell_leveling.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.spell_leveling.xp.SummonSpellAccess;
import com.spell_leveling.xp.XpDebug;

import net.spell_engine.api.spell.summon.SpellSummoned;
import net.spell_engine.internals.impact.SpellImpacts;

@Mixin(value = SpellImpacts.class, remap = false)
public class SpellSummonXpMixin {
    @WrapOperation(method = "summon", at = @At(value = "INVOKE", target = "Lnet/spell_engine/api/spell/summon/SpellSummoned;onSummonedBySpell(Lnet/spell_engine/api/spell/summon/SpellSummoned$Args;)V"))
    private static void spell_leveling$remember(SpellSummoned summoned, SpellSummoned.Args args, Operation<Void> original) {
        if (summoned instanceof SummonSpellAccess access) {
            args.spell.unwrapKey().ifPresent(key -> access.spell_leveling$setSummonSpell(key.location()));
        }
        if (XpDebug.on()) {
            XpDebug.log("summon spawned: " + summoned.getClass().getName() + " by " + args.spell.unwrapKey().map(key -> key.location().toString()).orElse("no key") + ", taggable=" + (summoned instanceof SummonSpellAccess));
        }
        original.call(summoned, args);
    }
}
