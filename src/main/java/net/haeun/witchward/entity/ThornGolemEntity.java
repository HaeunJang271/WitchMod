package net.haeun.witchward.entity;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

/**
 * 3웨이브에 나오는 중간 보스 가시 골렘입니다.
 */
public class ThornGolemEntity extends HostileEntity {
	/**
	 * 가시 골렘을 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public ThornGolemEntity(EntityType<? extends ThornGolemEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 40;
	}

	/**
	 * 가시 골렘의 기본 능력치를 만듭니다.
	 *
	 * @return 체력 130, 방어력 12, 공격력 10, 넉백 저항 0.9, 이동속도 0.21
	 */
	public static DefaultAttributeContainer.Builder createGolemAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, MidBossRules.GOLEM_HEALTH)
				.add(EntityAttributes.GENERIC_ARMOR, MidBossRules.GOLEM_ARMOR)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, MidBossRules.GOLEM_DAMAGE)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, MidBossRules.GOLEM_KNOCKBACK_RESISTANCE)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, MidBossRules.GOLEM_SPEED)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0D);
	}

	/**
	 * 근접 전투와 플레이어 추적 행동을 등록합니다.
	 */
	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0D, false));
		this.goalSelector.add(7, new WanderAroundFarGoal(this, 0.7D));
		this.goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
		this.goalSelector.add(8, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	/**
	 * 160틱마다 주변 플레이어를 밀어내고 구속을 겁니다.
	 */
	@Override
	public void tick() {
		super.tick();
		if (this.getWorld().isClient || !(this.getWorld() instanceof ServerWorld world)) {
			return;
		}
		if (MidBossRules.isAbilityTick(this.age, MidBossRules.GOLEM_SLAM_TICKS)) {
			slamNearbyPlayers(world);
		}
	}

	/**
	 * 사망 시 대지의 파편 1~2개와 숲의 심장 1개를 떨어뜨립니다.
	 *
	 * @param source 사망 원인
	 * @param causedByPlayer 플레이어가 처치했는지
	 */
	@Override
	protected void dropLoot(DamageSource source, boolean causedByPlayer) {
		super.dropLoot(source, causedByPlayer);
		int count = MidBossRules.shardDropCount(this.random.nextBoolean());
		this.dropStack(new ItemStack(ModItems.EARTH_SHARD, count));
		this.dropStack(new ItemStack(ModItems.FOREST_HEART));
		WitchWardMod.LOGGER.info("Thorn golem dropped {} earth shards and a forest heart", count);
	}

	/**
	 * 멀리 있어도 사라지지 않게 합니다.
	 *
	 * @param distanceSquared 플레이어와의 거리 제곱
	 * @return 항상 false
	 */
	@Override
	public boolean canImmediatelyDespawn(double distanceSquared) {
		return false;
	}

	private void slamNearbyPlayers(ServerWorld world) {
		int affected = 0;
		for (ServerPlayerEntity player : world.getPlayers()) {
			if (!player.isAlive() || player.isSpectator()) {
				continue;
			}
			if (!MidBossRules.withinRadius(player.squaredDistanceTo(this), MidBossRules.GOLEM_SLAM_RADIUS)) {
				continue;
			}
			double dx = player.getX() - this.getX();
			double dz = player.getZ() - this.getZ();
			double length = Math.sqrt(dx * dx + dz * dz);
			if (length < 0.01D) {
				dx = 1.0D;
				dz = 0.0D;
				length = 1.0D;
			}
			player.setVelocity(dx / length * 1.2D, 0.45D, dz / length * 1.2D);
			player.velocityModified = true;
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, MidBossRules.GOLEM_SLOWNESS_TICKS, 0));
			affected++;
		}
		BlockStateParticleEffect moss = new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.getDefaultState());
		world.spawnParticles(moss, this.getX(), this.getY() + 0.2D, this.getZ(), 40, 2.0D, 0.2D, 2.0D, 0.1D);
		WitchWardMod.LOGGER.info("Thorn golem slammed {} players", affected);
	}
}
