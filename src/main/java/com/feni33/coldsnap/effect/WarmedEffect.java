package com.feni33.coldsnap.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * The warmth effect. Cancels the cold and slowly gives back what it took.
 *
 * TODO(26.3): confirm applyEffectTick signature against the 26.3 sources.
 */
public class WarmedEffect extends MobEffect {

    public WarmedEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
        // Heal once every three seconds; slower than the cold damages, so warming up takes effort.
        return tickCount % 60 == 0;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.getHealth() < entity.getMaxHealth()) {
            entity.heal(1.0F);
        }
        return true;
    }
}
