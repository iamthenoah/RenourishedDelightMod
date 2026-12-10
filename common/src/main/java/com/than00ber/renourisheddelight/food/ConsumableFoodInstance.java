package com.than00ber.renourisheddelight.food;

import com.than00ber.renourisheddelight.RenourishedDelightMod;
import com.than00ber.renourisheddelight.config.data.FoodConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public record ConsumableFoodInstance(Item item, List<AttributeModifierInstance> attributes) {

    public int duration() {
        return attributes.stream().mapToInt(AttributeModifierInstance::duration).max().orElse(0);
    }

    public int time() {
        return attributes.stream()
                .max(Comparator.comparingInt(AttributeModifierInstance::duration))
                .map(AttributeModifierInstance::time)
                .orElse(0);
    }

    public boolean isExpired() {
        return attributes.isEmpty();
    }

    public void tick(int ticks) {
        attributes.forEach(x -> x.tick(ticks));
    }

    public static ConsumableFoodInstance create(Item item, FoodConfig config) {
        return create(item, config, 0);
    }

    public static ConsumableFoodInstance create(Item item, FoodConfig config, int decay) {
        List<AttributeModifierInstance> attributes = new ArrayList<>();
        int value = Math.max(0, Diet.FULL_NUTRITION - decay);

        for (AttributeBonus bonus : config.bonuses(item)) {
            AttributeModifierInstance instance = resolveBonus(bonus, config, value);
            if (instance != null) attributes.add(instance);
        }
        return new ConsumableFoodInstance(item, attributes);
    }

    private static @Nullable AttributeModifierInstance resolveBonus(AttributeBonus bonus, FoodConfig config, int value) {
        Holder<Attribute> attribute = resolveAttribute(bonus.attribute);

        if (attribute != null) {
            ResourceLocation id = RenourishedDelightMod.key(String.valueOf(UUID.randomUUID()));
            AttributeModifier modifier = new AttributeModifier(id, bonus.amount, parseOperation(bonus.operation));
            int duration = Math.max(1, (int) Math.round(config.effectiveDuration(bonus) * value / (double) Diet.FULL_NUTRITION));
            return new AttributeModifierInstance(attribute, modifier, duration, 0);
        } else {
            return null;
        }
    }

    private static final String[] LEGACY_ATTRIBUTE_PREFIXES = { "generic.", "player.", "zombie." };

    public static @Nullable Holder<Attribute> resolveAttribute(String id) {
        Attribute attribute = tryGetAttribute(id);

        if (attribute == null && id != null) {
            int colon = id.indexOf(':');
            String namespace = colon >= 0 ? id.substring(0, colon) : "minecraft";
            String path = colon >= 0 ? id.substring(colon + 1) : id;

            // 1.21.2 dropped the generic./player. prefixes, so ids saved by older versions still resolve
            for (String prefix : LEGACY_ATTRIBUTE_PREFIXES) {
                if (attribute == null && path.startsWith(prefix)) {
                    attribute = tryGetAttribute(namespace + ":" + path.substring(prefix.length()));
                }
            }
        }
        return attribute != null ? BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute) : null;
    }

    private static @Nullable Attribute tryGetAttribute(String id) {
        try {
            return BuiltInRegistries.ATTRIBUTE.getValue(ResourceLocation.parse(id));
        } catch (Exception exception) {
            return null;
        }
    }

    private static AttributeModifier.Operation parseOperation(String value) {
        try {
            return AttributeModifier.Operation.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (Exception exception) {
            return AttributeModifier.Operation.ADD_VALUE;
        }
    }

    public static CompoundTag save(ConsumableFoodInstance instance) {
        CompoundTag tag = new CompoundTag();
        tag.putString("Item", BuiltInRegistries.ITEM.getKey(instance.item).toString());
        ListTag attributes = new ListTag();
        instance.attributes.forEach(x -> attributes.add(AttributeModifierInstance.save(x)));
        tag.put("Attributes", attributes);
        return tag;
    }

    public static ConsumableFoodInstance load(CompoundTag compoundTag) {
        Item item = BuiltInRegistries.ITEM.getValue(ResourceLocation.parse(compoundTag.getString("Item")));
        List<AttributeModifierInstance> attributes = new ArrayList<>();

        for (Tag tag : compoundTag.getList("Attributes", Tag.TAG_COMPOUND)) {
            AttributeModifierInstance bonus = AttributeModifierInstance.load((CompoundTag) tag);
            if (bonus != null) attributes.add(bonus);
        }
        return new ConsumableFoodInstance(item, attributes);
    }
}
