package com.feni33.coldsnap.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * The cold effect: applies a slow and, at higher amplifiers, a steady trickle of damage.
 *
 * TODO(26.3): confirm applyEffectTick and shouldApplyEffectTickThisTick signatures against the
 * 26.3 sources - the ServerLevel/amplifier shape is from 1.21.
 */
public class ColdSnapEffect extends MobEffect {

    public ColdSnapEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
        // Run once a second.
        return tickCount % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        // Freezing damage only at amplifier 2 and above, so a mild chill is a warning, not a death sentence.
        if (amplifier >= 2) {
            entity.hurtServer(level, entity.damageSources().freeze(), 1.0F);
        }
        return true;
    }
}
