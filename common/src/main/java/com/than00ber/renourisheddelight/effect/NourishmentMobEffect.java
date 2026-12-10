package com.than00ber.renourisheddelight.effect;

import com.than00ber.renourisheddelight.registry.EffectRegistry;
import net.minecraft.server.level.ServerLevel;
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
        return new Potion("nourishment", new MobEffectInstance(EffectRegistry.nourishment(), 9600, 0));
    }

    public NourishmentMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xE8A33D);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.getHealth() == entity.getMaxHealth()) return false; // reaching max health ends the effect

        if (entity.tickCount % healInterval(level.getDifficulty()) == 0) {
            entity.heal(1.0F);
        }
        return entity.getHealth() < entity.getMaxHealth();
    }

    private static int healInterval(Difficulty difficulty) {
        return switch (difficulty) {
            case PEACEFUL, EASY -> EASY_HEAL_INTERVAL;
            case NORMAL -> NORMAL_HEAL_INTERVAL;
            case HARD -> HARD_HEAL_INTERVAL;
        };
    }
}
