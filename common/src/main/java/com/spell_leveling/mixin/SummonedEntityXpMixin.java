package com.spell_leveling.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.spell_leveling.xp.SummonSpellAccess;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.spell_engine.entity.SummonedEntity;

@Mixin(SummonedEntity.class)
public class SummonedEntityXpMixin implements SummonSpellAccess {
    @Unique
    private ResourceLocation spell_leveling$spell;

    @Override
    public ResourceLocation spell_leveling$summonSpell() {
        return spell_leveling$spell;
    }

    @Override
    public void spell_leveling$setSummonSpell(ResourceLocation spell) {
        spell_leveling$spell = spell;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void spell_leveling$save(CompoundTag tag, CallbackInfo ci) {
        if (spell_leveling$spell != null) {
            tag.putString("spell_leveling_spell", spell_leveling$spell.toString());
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void spell_leveling$load(CompoundTag tag, CallbackInfo ci) {
        spell_leveling$spell = tag.contains("spell_leveling_spell") ? ResourceLocation.tryParse(tag.getString("spell_leveling_spell")) : null;
    }
}
