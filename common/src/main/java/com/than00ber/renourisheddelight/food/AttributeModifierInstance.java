package com.than00ber.renourisheddelight.food;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.jetbrains.annotations.Nullable;

public final class AttributeModifierInstance {

    private final Holder<Attribute> attribute;
    private final AttributeModifier modifier;
    private final int duration;
    private int time;

    public AttributeModifierInstance(Holder<Attribute> attribute, AttributeModifier modifier, int duration, int time) {
        this.attribute = attribute;
        this.modifier = modifier;
        this.duration = duration;
        this.time = time;
    }

    public Holder<Attribute> attribute() {
        return attribute;
    }

    public AttributeModifier modifier() {
        return modifier;
    }

    public int duration() {
        return duration;
    }

    public int time() {
        return time;
    }

    public boolean isExpired() {
        return time >= duration;
    }

    public void tick(int ticks) {
        time = Math.max(0, time + ticks);
    }

    public static CompoundTag save(AttributeModifierInstance instance) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Attribute", BuiltInRegistries.ATTRIBUTE.getKey(instance.attribute.value()).toString());
        compoundTag.store("Modifier", AttributeModifier.CODEC, instance.modifier);
        compoundTag.putInt("Duration", instance.duration);
        compoundTag.putInt("Time", instance.time);
        return compoundTag;
    }

    public static @Nullable AttributeModifierInstance load(CompoundTag compoundTag) {
        Holder<Attribute> holder = ConsumableFoodInstance.resolveAttribute(compoundTag.getStringOr("Attribute", ""));
        if (holder == null) return null;
        AttributeModifier modifier = compoundTag.read("Modifier", AttributeModifier.CODEC).orElse(null);
        if (modifier == null) return null;
        int duration = compoundTag.getIntOr("Duration", 0);
        int time = compoundTag.getIntOr("Time", 0);
        return new AttributeModifierInstance(holder, modifier, duration, time);
    }
}
