package net.haeun.witchward.entity;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModItems;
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
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

/**
 * 2웨이브에 나오는 중간 보스 잿빛 망령입니다.
 */
public class AshenWraithEntity extends HostileEntity {
	/**
	 * 잿빛 망령을 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public AshenWraithEntity(EntityType<? extends AshenWraithEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 30;
	}

	/**
	 * 잿빛 망령의 기본 능력치를 만듭니다.
	 *
	 * @return 체력 90, 공격력 6, 이동속도 0.28
	 */
	public static DefaultAttributeContainer.Builder createWraithAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, MidBossRules.WRAITH_HEALTH)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, MidBossRules.WRAITH_DAMAGE)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, MidBossRules.WRAITH_SPEED)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0D);
	}

	/**
	 * 근접 전투와 플레이어 추적 행동을 등록합니다.
	 */
	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0D, false));
		this.goalSelector.add(7, new WanderAroundFarGoal(this, 0.8D));
		this.goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
		this.goalSelector.add(8, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	/**
	 * 100틱마다 가장 가까운 플레이어에게 작은 불꽃 탄을 쏩니다.
	 */
	@Override
	public void tick() {
		super.tick();
		if (this.getWorld().isClient || !(this.getWorld() instanceof ServerWorld world)) {
			return;
		}
		if (MidBossRules.isAbilityTick(this.age, MidBossRules.WRAITH_FIREBALL_TICKS)) {
			shootAtNearestPlayer(world);
		}
	}

	/**
	 * 낙하 피해를 무시합니다.
	 *
	 * @param fallDistance 낙하 거리
	 * @param damageMultiplier 피해 배율
	 * @param damageSource 피해 원인
	 * @return 항상 false
	 */
	@Override
	public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
		return false;
	}

	/**
	 * 사망 시 불의 파편 1~2개와 잿불의 핵 1개를 떨어뜨립니다.
	 *
	 * @param source 사망 원인
	 * @param causedByPlayer 플레이어가 처치했는지
	 */
	@Override
	protected void dropLoot(DamageSource source, boolean causedByPlayer) {
		super.dropLoot(source, causedByPlayer);
		int count = MidBossRules.shardDropCount(this.random.nextBoolean());
		this.dropStack(new ItemStack(ModItems.FIRE_SHARD, count));
		this.dropStack(new ItemStack(ModItems.EMBER_CORE));
		WitchWardMod.LOGGER.info("Ashen wraith dropped {} fire shards and an ember core", count);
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

	private void shootAtNearestPlayer(ServerWorld world) {
		PlayerEntity target = world.getClosestPlayer(this, 40.0D);
		if (target == null || !target.isAlive() || target.isSpectator()) {
			return;
		}
		double dx = target.getX() - this.getX();
		double dy = target.getBodyY(0.5D) - (this.getY() + 1.4D);
		double dz = target.getZ() - this.getZ();
		SmallFireballEntity fireball = new SmallFireballEntity(world, this, dx, dy, dz);
		fireball.setPosition(this.getX(), this.getY() + 1.4D, this.getZ());
		world.spawnEntity(fireball);
		world.spawnParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.4D, this.getZ(), 12, 0.3D, 0.3D, 0.3D, 0.02D);
		world.spawnParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.4D, this.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.02D);
		WitchWardMod.LOGGER.info("Ashen wraith fired a small fireball at {}", target.getName().getString());
	}
}
