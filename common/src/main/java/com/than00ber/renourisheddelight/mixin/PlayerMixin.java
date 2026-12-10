package com.than00ber.renourisheddelight.mixin;

import com.than00ber.renourisheddelight.config.ServerConfiguration;
import com.than00ber.renourisheddelight.data.level.FoodConfigSavedData;
import com.than00ber.renourisheddelight.food.Diet;
import com.than00ber.renourisheddelight.food.DietHolder;
import com.than00ber.renourisheddelight.food.DietRestrictions;
import com.than00ber.renourisheddelight.network.NoSprintPayload;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity implements DietHolder {

    @Unique private static final EntityDataAccessor<Diet> DIET_ACCESSOR = SynchedEntityData.defineId(Player.class, Diet.DATA_SERIALIZER);
    @Unique private static final int NIGHT_DURATION_TICKS = 10917;
    @Unique private static final int MIN_HEARTS = 2;
    @Unique private static final int MAX_HEARTS = 40;

    @Unique private static long renourisheddelight$lastSleepDrainTime = -1L;

    @Unique private long renourisheddelight$sleepStartDayTime = -1L;
    @Unique private long renourisheddelight$sleepStartGameTime = -1L;
    @Unique private double renourisheddelight$appliedBaseHealth = Double.NaN;

    protected PlayerMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public Diet getDiet() {
        return entityData.get(DIET_ACCESSOR);
    }

    @Override
    public void updateDiet() {
        entityData.set(DIET_ACCESSOR, getDiet(), true);
    }

    @Override
    public void startSleeping(BlockPos pos) {
        super.startSleeping(pos);

        if ((Object) this instanceof ServerPlayer player) {
            renourisheddelight$sleepStartDayTime = player.level().getDayTime();
            renourisheddelight$sleepStartGameTime = player.level().getGameTime();
        }
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void renourisheddelight$defineSynchedData(SynchedEntityData.Builder builder, CallbackInfo callback) {
        builder.define(DIET_ACCESSOR, new Diet());
    }

    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void renourisheddelight$actuallyHurt(CallbackInfo callback) {
        getDiet().onDamaged();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    public void renourisheddelight$tick(CallbackInfo callback) {
        if ((Object) this instanceof ServerPlayer player) {
            AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);

            if (maxHealth != null) {
                double target = Math.clamp(ServerConfiguration.getInstance().playerStartingHealth, MIN_HEARTS, MAX_HEARTS);
                double current = maxHealth.getBaseValue();

                if (current != target && (current == Attributes.MAX_HEALTH.value().getDefaultValue() || current == renourisheddelight$appliedBaseHealth)) {
                    maxHealth.setBaseValue(target);
                    renourisheddelight$appliedBaseHealth = target;
                }
            }
            Diet diet = getDiet();

            if (isDeadOrDying()) {
                diet.clearModifiers(player);
                updateDiet();
            } else if (diet.tick(player)) {
                updateDiet();
            }
            if (ServerConfiguration.getInstance().doPreventSprint && player.gameMode.isSurvival() && diet.getSlots().isEmpty()) {
                NetworkManager.sendToPlayer(player, new NoSprintPayload(false));
                player.setSprinting(false);
            } else {
                NetworkManager.sendToPlayer(player, new NoSprintPayload(true));
            }
        }
    }

    @Inject(method = "canEat", at = @At("HEAD"), cancellable = true)
    private void renourisheddelight$canEat(boolean canAlwaysEat, CallbackInfoReturnable<Boolean> callback) {
        if (!getMainHandItem().has(DataComponents.FOOD) && !getOffhandItem().has(DataComponents.FOOD)) {
            if (pick(5.0D, 0.0F, false) instanceof BlockHitResult result && result.getType() == HitResult.Type.BLOCK) {
                Item item = level().getBlockState(result.getBlockPos()).getBlock().asItem();

                if ((DietRestrictions.isEdible(item)
                        || level() instanceof ServerLevel server
                        && FoodConfigSavedData.get(server.getServer()).getFoodConfig().entry(item) != null) 
                        && Diet.blocksEating((Player) (Object) this, item)) {
                    callback.setReturnValue(false);
                }
            }
        }
    }

    @Inject(method = "stopSleepInBed", at = @At("HEAD"))
    private void renourisheddelight$stopSleepInBed(boolean wakeImmediately, boolean updateLevelForSleepingPlayers, CallbackInfo callback) {
        if ((Object) this instanceof ServerPlayer player && renourisheddelight$sleepStartDayTime != -1L) {
            long gameTime = player.level().getGameTime();
            long slept = gameTime - renourisheddelight$sleepStartGameTime;
            long skipped = (player.level().getDayTime() - renourisheddelight$sleepStartDayTime) - slept;
            renourisheddelight$sleepStartDayTime = -1L;
            renourisheddelight$sleepStartGameTime = -1L;

            MinecraftServer server = player.getServer();
            if (skipped <= 0 || server == null) return;
            if (!ServerConfiguration.getInstance().doSleepFoodDrain) return;
            if (renourisheddelight$lastSleepDrainTime == gameTime) return;
            renourisheddelight$lastSleepDrainTime = gameTime;
            double fraction = Math.min(1.0, skipped / (double) NIGHT_DURATION_TICKS);
            int drain = (int) Math.round(Diet.SLEEP_DRAIN * fraction);

            for (ServerPlayer other : server.getPlayerList().getPlayers()) {
                if (other.gameMode.isSurvival() && other instanceof DietHolder holder && holder.getDiet().drain(other, drain)) {
                    holder.updateDiet();
                }
            }
        }
    }

    @Inject(method = "addAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueOutput;)V", at = @At("TAIL"))
    private void renourisheddelight$addAdditionalSaveData(ValueOutput output, CallbackInfo callback) {
        output.store("Diet", CompoundTag.CODEC, Diet.save(getDiet()));
        
        if (!Double.isNaN(renourisheddelight$appliedBaseHealth)) {
            output.putDouble("AppliedBaseHealth", renourisheddelight$appliedBaseHealth);
        }
    }

    @Inject(method = "readAdditionalSaveData(Lnet/minecraft/world/level/storage/ValueInput;)V", at = @At("TAIL"))
    private void renourisheddelight$readAdditionalSaveData(ValueInput input, CallbackInfo callback) {
        entityData.set(DIET_ACCESSOR, Diet.load(input.read("Diet", CompoundTag.CODEC).orElseGet(CompoundTag::new)), true);
        renourisheddelight$appliedBaseHealth = input.getDoubleOr("AppliedBaseHealth", renourisheddelight$appliedBaseHealth);
    }
}
