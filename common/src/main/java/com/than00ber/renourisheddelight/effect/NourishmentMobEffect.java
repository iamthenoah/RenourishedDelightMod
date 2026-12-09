package com.than00ber.renourisheddelight.effect;

import com.than00ber.renourisheddelight.registry.EffectRegistry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.Potion;

public final class NourishmentMobEffect extends MobEffect {

    private static final int EASY_HEAL_INTERVAL = 20;
    private static final int NORMAL_HEAL_INTERVAL = 40;
    private static final int HARD_HEAL_INTERVAL = 60;

    public static Potion createPotion() {
        return new Potion(new MobEffectInstance(EffectRegistry.nourishment(), 9600, 0));
    }

    public NourishmentMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xE8A33D);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide()) return;

        if (entity.getHealth() < entity.getMaxHealth() && entity.tickCount % healInterval(entity.level().getDifficulty()) == 0) {
            entity.heal(1.0F);
        }
        if (entity.getHealth() >= entity.getMaxHealth()) {
            entity.removeEffect(this); // reaching max health ends the effect
        }
    }

    private static int healInterval(Difficulty difficulty) {
        return switch (difficulty) {
            case PEACEFUL, EASY -> EASY_HEAL_INTERVAL;
            case NORMAL -> NORMAL_HEAL_INTERVAL;
            case HARD -> HARD_HEAL_INTERVAL;
        };
    }
}
