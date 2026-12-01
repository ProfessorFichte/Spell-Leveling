package com.spell_leveling.level;

import com.spell_leveling.SpellLeveling;
import com.spell_leveling.group.LevelingGroups;
import com.spell_leveling.group.ModifierField;
import com.spell_leveling.xp.XpScope;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

// Vanilla builds the attribute modifiers of an effect from its amplifier only, so a level can't change them.
// A second modifier next to each vanilla one carries the bonus, and it's removed together with the effect.
public final class EffectScaling {
    public static void onApplied(LivingEntity target, MobEffectInstance instance) {
        XpScope.Frame frame = XpScope.current();
        if (target.level().isClientSide) {
            return;
        }
        if (frame == null || frame.summon()) {
            onRemoved(target, instance);
            return;
        }
        ResourceLocation spell = LevelingGroups.canonical(frame.spellId());
        double scale = LevelingGroups.forSpell(spell)
                .map(LevelingGroups.Resolved::entry)
                .map(entry -> entry.modifiers().get(ModifierField.EFFECT_ATTRIBUTE_MULTIPLIER))
                .map(curve -> curve.valueAt(ProgressAccess.levelOf(frame.caster(), spell)))
                .orElse(0.0);
        instance.getEffect().value().createModifiers(instance.getAmplifier(), (attribute, modifier) -> {
            AttributeInstance attributeInstance = target.getAttributes().getInstance(attribute);
            if (attributeInstance == null) {
                return;
            }
            ResourceLocation id = idOf(modifier.id());
            attributeInstance.removeModifier(id);
            if (scale != 0) {
                attributeInstance.addPermanentModifier(new AttributeModifier(id, modifier.amount() * scale, modifier.operation()));
            }
        });
    }

    public static void onRemoved(LivingEntity target, MobEffectInstance instance) {
        if (target.level().isClientSide) {
            return;
        }
        instance.getEffect().value().createModifiers(instance.getAmplifier(), (attribute, modifier) -> {
            AttributeInstance attributeInstance = target.getAttributes().getInstance(attribute);
            if (attributeInstance != null) {
                attributeInstance.removeModifier(idOf(modifier.id()));
            }
        });
    }

    private static ResourceLocation idOf(ResourceLocation vanillaId) {
        return ResourceLocation.fromNamespaceAndPath(SpellLeveling.MOD_ID, "effect_scale/" + vanillaId.getNamespace() + "/" + vanillaId.getPath());
    }
}
