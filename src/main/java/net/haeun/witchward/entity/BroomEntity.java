package net.haeun.witchward.entity;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.advancement.WitchAdvancements;
import net.haeun.witchward.broom.BroomFlight;
import net.haeun.witchward.config.WitchWardConfig;
import net.haeun.witchward.broom.BroomFuel;
import net.haeun.witchward.gear.WitchGearEffects;
import net.haeun.witchward.mixin.LivingEntityJumpAccessor;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.vfx.WitchVfx;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 플레이어가 타고 나는 비행 빗자루 엔티티입니다.
 */
public class BroomEntity extends Entity {
	private static final TrackedData<Integer> FUEL = DataTracker.registerData(BroomEntity.class, TrackedDataHandlerRegistry.INTEGER);

	private int riddenTicks;

	/**
	 * 빗자루 엔티티를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public BroomEntity(EntityType<? extends BroomEntity> type, World world) {
		super(type, world);
		this.intersectionChecked = true;
	}

	/**
	 * 현재 연료를 반환합니다.
	 *
	 * @return 0~100 연료
	 */
	public int getFuel() {
		return this.dataTracker.get(FUEL);
	}

	/**
	 * 연료를 설정합니다.
	 *
	 * @param fuel 연료
	 */
	public void setFuel(int fuel) {
		this.dataTracker.set(FUEL, BroomFuel.clamp(fuel));
	}

	@Override
	protected void initDataTracker() {
		this.dataTracker.startTracking(FUEL, BroomFuel.DEFAULT);
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {
		setFuel(nbt.contains(BroomFuel.NBT_KEY) ? nbt.getInt(BroomFuel.NBT_KEY) : BroomFuel.DEFAULT);
	}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {
		nbt.putInt(BroomFuel.NBT_KEY, getFuel());
	}

	@Override
	public ActionResult interact(PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (isFuelItem(stack)) {
			return tryRecharge(player, stack);
		}
		if (player.isSneaking() && stack.isEmpty()) {
			if (!this.getWorld().isClient) {
				pickUp(player);
			}
			return ActionResult.success(this.getWorld().isClient);
		}
		if (!this.hasPassengers() && !player.isSneaking()) {
			if (!this.getWorld().isClient) {
				player.startRiding(this);
				if (player instanceof net.minecraft.server.network.ServerPlayerEntity serverPlayer) {
					WitchAdvancements.grant(serverPlayer, "broom_ride");
				}
			}
			return ActionResult.success(this.getWorld().isClient);
		}
		return ActionResult.PASS;
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		if (this.getWorld().isClient || this.isRemoved()) {
			return false;
		}
		Entity attacker = source.getAttacker();
		if (attacker instanceof PlayerEntity player) {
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
			this.setVelocity(this.getVelocity().multiply(0.8D).add(0.0D, this.hasNoGravity() ? 0.0D : -0.04D, 0.0D));
		}
		this.move(MovementType.SELF, this.getVelocity());
		resetFallDistance();
		spawnTrailParticles();
		WitchVfx.playBroomTick(this.getWorld(), this);
	}

	@Nullable
	@Override
	public LivingEntity getControllingPassenger() {
		return this.getFirstPassenger() instanceof LivingEntity living ? living : null;
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return this.getPassengerList().isEmpty();
	}

	@Override
	public double getMountedHeightOffset() {
		return 0.15D;
	}

	@Override
	public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
		return false;
	}

	@Override
	public boolean canHit() {
		return !this.isRemoved();
	}

	@Override
	public boolean isCollidable() {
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
		stack.getOrCreateNbt().putInt(BroomFuel.NBT_KEY, getFuel());
		return stack;
	}

	private void tickRidden(LivingEntity rider) {
		this.setYaw(rider.getYaw());
		this.prevYaw = this.getYaw();
		if (rider.isSneaking()) {
			rider.stopRiding();
			return;
		}
		boolean jumping = rider instanceof LivingEntityJumpAccessor accessor && accessor.witch_ward$isJumping();
		double[] next = BroomFlight.nextVelocity(
				rider.getYaw(),
				rider.forwardSpeed,
				rider.sidewaysSpeed,
				jumping,
				getFuel(),
				this.getVelocity().x,
				this.getVelocity().y,
				this.getVelocity().z
		);
		this.setVelocity(next[0], next[1], next[2]);
		if (!this.getWorld().isClient) {
			this.riddenTicks++;
			int consumeInterval = WitchGearEffects.broomConsumeInterval(rider, BroomFuel.CONSUME_INTERVAL_TICKS);
			if (BroomFuel.shouldConsume(this.riddenTicks, consumeInterval) && getFuel() > 0) {
				setFuel(BroomFuel.consume(getFuel()));
			}
			if (rider instanceof PlayerEntity player && this.riddenTicks % 40 == 0) {
				player.sendMessage(Text.translatable("message.witch_ward.broom.fuel", getFuel()), true);
			}
		}
	}

	private ActionResult tryRecharge(PlayerEntity player, ItemStack stack) {
		if (this.getWorld().isClient) {
			return ActionResult.SUCCESS;
		}
		if (getFuel() >= BroomFuel.MAX) {
			player.sendMessage(Text.translatable("message.witch_ward.broom.fuel_full"), true);
			return ActionResult.CONSUME;
		}
		boolean moonDew = stack.isOf(ModItems.MOON_DEW);
		setFuel(BroomFuel.recharge(getFuel(), moonDew ? BroomFuel.MOON_DEW_RECHARGE : WitchWardConfig.get().broomFuelPerShard));
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		if (this.getWorld() instanceof ServerWorld serverWorld) {
			WitchVfx.playBroomBoost(serverWorld, this);
			if (moonDew) {
				serverWorld.spawnParticles(ParticleTypes.END_ROD, getX(), getY() + 0.4D, getZ(), 16, 0.35D, 0.25D, 0.35D, 0.02D);
				serverWorld.spawnParticles(ParticleTypes.WITCH, getX(), getY() + 0.4D, getZ(), 10, 0.3D, 0.2D, 0.3D, 0.01D);
			}
		}
		player.sendMessage(Text.translatable("message.witch_ward.broom.fuel", getFuel()), true);
		WitchWardMod.LOGGER.info("Recharged broom fuel to {}", getFuel());
		return ActionResult.CONSUME;
	}

	private void pickUp(PlayerEntity player) {
		this.removeAllPassengers();
		ItemStack stack = createItemStack();
		if (!player.getInventory().insertStack(stack)) {
			player.dropItem(stack, false);
		}
		this.discard();
		WitchWardMod.LOGGER.info("Picked up broom with fuel {}", stack.getOrCreateNbt().getInt(BroomFuel.NBT_KEY));
	}

	private void resetFallDistance() {
		this.fallDistance = 0.0F;
		for (Entity passenger : this.getPassengerList()) {
			passenger.fallDistance = 0.0F;
		}
	}

	private void spawnTrailParticles() {
		if (!(this.getWorld() instanceof ServerWorld serverWorld) || !this.hasPassengers()) {
			return;
		}
		Vec3d tail = this.getPos().add(Vec3d.fromPolar(0.0F, this.getYaw() + 180.0F).multiply(0.7D));
		serverWorld.spawnParticles(ParticleTypes.END_ROD, tail.x, tail.y + 0.15D, tail.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
		if (this.age % 4 == 0) {
			serverWorld.spawnParticles(ParticleTypes.WITCH, tail.x, tail.y + 0.15D, tail.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
		}
	}

	private static boolean isFuelItem(ItemStack stack) {
		return stack.isOf(ModItems.AIR_SHARD) || stack.isOf(ModItems.FIRE_SHARD) || stack.isOf(ModItems.MOON_DEW);
	}
}
