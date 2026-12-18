package com.example.feetsniff;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

public class ChudEffect extends StatusEffect {
    public ChudEffect() {
        super(StatusEffectCategory.HARMFUL, 0x5A6B4C);
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return duration % 10 == 0;
    }

    @Override
    public void applyUpdateEffect(LivingEntity entity, int amplifier) {
        FeetSniffMod.scareMobsAway(entity);
    }
}
