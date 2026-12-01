package com.spell_leveling.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.spell_leveling.xp.SummonCast;
import com.spell_leveling.xp.SummonLaunchAccess;
import com.spell_leveling.xp.SummonSpellAccess;
import com.spell_leveling.xp.XpDebug;

import net.minecraft.resources.ResourceLocation;
import net.spell_engine.entity.SpellProjectile;

@Mixin(SpellProjectile.class)
public class SpellProjectileSummonMixin implements SummonLaunchAccess {
    @Unique
    private ResourceLocation spell_leveling$launchSpell;

    @Override
    public ResourceLocation spell_leveling$launchSpell() {
        return spell_leveling$launchSpell;
    }

    @Override
    public void spell_leveling$setLaunchSpell(ResourceLocation spell) {
        spell_leveling$launchSpell = spell;
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void spell_leveling$tag(CallbackInfo ci) {
        if (SummonCast.current() instanceof SummonSpellAccess access && access.spell_leveling$summonSpell() != null) {
            spell_leveling$launchSpell = access.spell_leveling$summonSpell();
        }
        if (XpDebug.on()) {
            XpDebug.log("projectile constructed: casting summon=" + (SummonCast.current() == null ? "none" : SummonCast.current().getClass().getSimpleName()) + ", tagged=" + spell_leveling$launchSpell);
        }
    }
}
