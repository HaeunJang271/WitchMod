package net.haeun.witchward.entity;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.advancement.WitchAdvancements;
import net.haeun.witchward.config.WitchWardConfig;
import net.haeun.witchward.broom.BroomFlight;
import net.haeun.witchward.broom.BroomFuel;
import net.haeun.witchward.gear.WitchGearEffects;
import net.haeun.witchward.mixin.LivingEntityJumpAccessor;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.vfx.WitchVfx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 플레이어가 타고 나는 비행 빗자루 엔티티입니다.
 */
public class BroomEntity extends Entity {
	private static final EntityDataAccessor<Integer> FUEL = SynchedEntityData.defineId(BroomEntity.class, EntityDataSerializers.INT);

	private int riddenTicks;

	/**
	 * 빗자루 엔티티를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public BroomEntity(EntityType<? extends BroomEntity> type, Level world) {
		super(type, world);
		this.blocksBuilding = true;
	}

	/**
	 * 현재 연료를 반환합니다.
	 *
	 * @return 0~100 연료
	 */
	public int getFuel() {
		return this.entityData.get(FUEL);
	}

	/**
	 * 연료를 설정합니다.
	 *
	 * @param fuel 연료
	 */
	public void setFuel(int fuel) {
		this.entityData.set(FUEL, BroomFuel.clamp(fuel));
	}

	@Override
	protected void defineSynchedData() {
		this.entityData.define(FUEL, BroomFuel.DEFAULT);
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {
		setFuel(nbt.contains(BroomFuel.NBT_KEY) ? nbt.getInt(BroomFuel.NBT_KEY) : BroomFuel.DEFAULT);
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {
		nbt.putInt(BroomFuel.NBT_KEY, getFuel());
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (isFuelItem(stack)) {
			return tryRecharge(player, stack);
		}
		if (player.isShiftKeyDown() && stack.isEmpty()) {
			if (!this.level().isClientSide) {
				pickUp(player);
			}
			return InteractionResult.sidedSuccess(this.level().isClientSide);
		}
		if (!this.isVehicle() && !player.isShiftKeyDown()) {
			if (!this.level().isClientSide) {
				player.startRiding(this);
				if (player instanceof ServerPlayer serverPlayer) {
					WitchAdvancements.grant(serverPlayer, "broom_ride");
				}
			}
			return InteractionResult.sidedSuccess(this.level().isClientSide);
		}
		return InteractionResult.PASS;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (this.level().isClientSide || this.isRemoved()) {
			return false;
		}
		Entity attacker = source.getEntity();
		if (attacker instanceof Player player) {
			pickUp(player);
			return true;
		}
		return false;
	}

	@Override
	public void tick() {
		super.tick();
		LivingEntity rider = getControllingPassenger();
		this.setNoGravity(rider != null);
		if (rider != null) {
			tickRidden(rider);
		} else {
			this.riddenTicks = 0;
			this.setDeltaMovement(this.getDeltaMovement().scale(0.8D).add(0.0D, this.isNoGravity() ? 0.0D : -0.04D, 0.0D));
		}
		this.move(MoverType.SELF, this.getDeltaMovement());
		clearFallDistance();
		spawnTrailParticles();
		WitchVfx.playBroomTick(this.level(), this);
	}

	@Nullable
	@Override
	public LivingEntity getControllingPassenger() {
		return this.getFirstPassenger() instanceof LivingEntity living ? living : null;
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return this.getPassengers().isEmpty();
	}

	@Override
	public double getPassengersRidingOffset() {
		return 0.15D;
	}

	@Override
	public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
		return false;
	}

	@Override
	public boolean isPickable() {
		return !this.isRemoved();
	}

	@Override
	public boolean canBeCollidedWith() {
		return true;
	}

	@Override
	public boolean isPushable() {
		return true;
	}

	/**
	 * 현재 연료를 담은 빗자루 아이템을 만듭니다.
	 *
	 * @return 빗자루 아이템
	 */
	public ItemStack createItemStack() {
		ItemStack stack = new ItemStack(ModItems.WITCH_BROOM);
		stack.getOrCreateTag().putInt(BroomFuel.NBT_KEY, getFuel());
		return stack;
	}

	private void tickRidden(LivingEntity rider) {
		this.setYRot(rider.getYRot());
		this.yRotO = this.getYRot();
		if (rider.isShiftKeyDown()) {
			rider.stopRiding();
			return;
		}
		boolean jumping = rider instanceof LivingEntityJumpAccessor accessor && accessor.witch_ward$isJumping();
		double[] next = BroomFlight.nextVelocity(
				rider.getYRot(),
				rider.zza,
				rider.xxa,
				jumping,
				getFuel(),
				this.getDeltaMovement().x,
				this.getDeltaMovement().y,
				this.getDeltaMovement().z
		);
		this.setDeltaMovement(next[0], next[1], next[2]);
		if (!this.level().isClientSide) {
			this.riddenTicks++;
			int consumeInterval = WitchGearEffects.broomConsumeInterval(rider, BroomFuel.CONSUME_INTERVAL_TICKS);
			if (BroomFuel.shouldConsume(this.riddenTicks, consumeInterval) && getFuel() > 0) {
				setFuel(BroomFuel.consume(getFuel()));
			}
			if (rider instanceof Player player && this.riddenTicks % 40 == 0) {
				player.displayClientMessage(Component.translatable("message.witch_ward.broom.fuel", getFuel()), true);
			}
		}
	}

	private InteractionResult tryRecharge(Player player, ItemStack stack) {
		if (this.level().isClientSide) {
			return InteractionResult.SUCCESS;
		}
		if (getFuel() >= BroomFuel.MAX) {
			player.displayClientMessage(Component.translatable("message.witch_ward.broom.fuel_full"), true);
			return InteractionResult.CONSUME;
		}
		boolean moonDew = stack.is(ModItems.MOON_DEW);
		setFuel(BroomFuel.recharge(getFuel(), moonDew ? BroomFuel.MOON_DEW_RECHARGE : WitchWardConfig.get().broomFuelPerShard));
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		if (this.level() instanceof ServerLevel serverWorld) {
			WitchVfx.playBroomBoost(serverWorld, this);
			if (moonDew) {
				serverWorld.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.4D, getZ(), 16, 0.35D, 0.25D, 0.35D, 0.02D);
				serverWorld.sendParticles(ParticleTypes.WITCH, getX(), getY() + 0.4D, getZ(), 10, 0.3D, 0.2D, 0.3D, 0.01D);
			}
		}
		player.displayClientMessage(Component.translatable("message.witch_ward.broom.fuel", getFuel()), true);
		WitchWardMod.LOGGER.info("Recharged broom fuel to {}", getFuel());
		return InteractionResult.CONSUME;
	}

	private void pickUp(Player player) {
		this.ejectPassengers();
		ItemStack stack = createItemStack();
		if (!player.getInventory().add(stack)) {
			player.drop(stack, false);
		}
		this.discard();
		WitchWardMod.LOGGER.info("Picked up broom with fuel {}", stack.getOrCreateTag().getInt(BroomFuel.NBT_KEY));
	}

	private void clearFallDistance() {
		this.fallDistance = 0.0F;
		for (Entity passenger : this.getPassengers()) {
			passenger.fallDistance = 0.0F;
		}
	}

	private void spawnTrailParticles() {
		if (!(this.level() instanceof ServerLevel serverWorld) || !this.isVehicle()) {
			return;
		}
		Vec3 tail = this.position().add(Vec3.directionFromRotation(0.0F, this.getYRot() + 180.0F).scale(0.7D));
		serverWorld.sendParticles(ParticleTypes.END_ROD, tail.x, tail.y + 0.15D, tail.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
		if (this.tickCount % 4 == 0) {
			serverWorld.sendParticles(ParticleTypes.WITCH, tail.x, tail.y + 0.15D, tail.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
		}
	}

	private static boolean isFuelItem(ItemStack stack) {
		return stack.is(ModItems.AIR_SHARD) || stack.is(ModItems.FIRE_SHARD) || stack.is(ModItems.MOON_DEW);
	}
}
