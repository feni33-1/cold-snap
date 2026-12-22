package com.feni33.coldsnap.effect;

import com.feni33.coldsnap.ColdSnap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Mob effects for Cold Snap.
 *
 * TODO(26.3): verify the MobEffect constructor and the attribute-modifier API against the 26.3
 * sources. In 1.21+ the effect's attribute modifiers moved to a holder-based
 * addAttributeModifier(Holder<Attribute>, ...) - confirm this is still the shape in 26.3.
 */
public final class ModEffects {

    private ModEffects() {
    }

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, ColdSnap.MOD_ID);

    /**
     * The cold itself. Slows movement and, at higher amplifiers, saps health.
     */
    public static final Holder<MobEffect> COLD_SNAP = EFFECTS.register("cold_snap",
            () -> new ColdSnapEffect(MobEffectCategory.HARMFUL, 0x7FA8D4)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED,
                            ColdSnap.id("effect.cold_snap.speed"),
                            -0.15F,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    /**
     * Granted when the player is near fire, in a warm biome, or wearing leather.
     */
    public static final Holder<MobEffect> WARMED = EFFECTS.register("warmed",
            () -> new WarmedEffect(MobEffectCategory.BENEFICIAL, 0xE8A85C));
}
