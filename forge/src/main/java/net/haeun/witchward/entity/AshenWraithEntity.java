package net.haeun.witchward.entity;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 2웨이브에 나오는 중간 보스 잿빛 망령입니다.
 */
public class AshenWraithEntity extends Monster {
	/**
	 * 잿빛 망령을 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public AshenWraithEntity(EntityType<? extends AshenWraithEntity> type, Level world) {
		super(type, world);
		this.xpReward = 30;
	}

	/**
	 * 잿빛 망령의 기본 능력치를 만듭니다.
	 *
	 * @return 체력 90, 공격력 6, 이동속도 0.28
	 */
	public static AttributeSupplier.Builder createWraithAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, MidBossRules.WRAITH_HEALTH)
				.add(Attributes.ATTACK_DAMAGE, MidBossRules.WRAITH_DAMAGE)
				.add(Attributes.MOVEMENT_SPEED, MidBossRules.WRAITH_SPEED)
				.add(Attributes.FOLLOW_RANGE, 40.0D);
	}

	/**
	 * 근접 전투와 플레이어 추적 행동을 등록합니다.
	 */
	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	/**
	 * 100틱마다 가장 가까운 플레이어에게 작은 불꽃 탄을 쏩니다.
	 */
	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide || !(this.level() instanceof ServerLevel world)) {
			return;
		}
		if (MidBossRules.isAbilityTick(this.tickCount, MidBossRules.WRAITH_FIREBALL_TICKS)) {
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
	public boolean causeFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
		return false;
	}

	/**
	 * 사망 시 불의 파편 1~2개와 잿불의 핵 1개를 떨어뜨립니다.
	 *
	 * @param source 사망 원인
	 * @param looting 약탈 레벨
	 * @param hitByPlayer 플레이어가 처치했는지
	 */
	@Override
	protected void dropCustomDeathLoot(DamageSource source, int looting, boolean hitByPlayer) {
		super.dropCustomDeathLoot(source, looting, hitByPlayer);
		int count = MidBossRules.shardDropCount(this.random.nextBoolean());
		this.spawnAtLocation(new ItemStack(ModItems.FIRE_SHARD, count));
		this.spawnAtLocation(new ItemStack(ModItems.EMBER_CORE));
		WitchWardMod.LOGGER.info("Ashen wraith dropped {} fire shards and an ember core", count);
	}

	/**
	 * 멀리 있어도 사라지지 않게 합니다.
	 *
	 * @param distanceSquared 플레이어와의 거리 제곱
	 * @return 항상 false
	 */
	@Override
	public boolean removeWhenFarAway(double distanceSquared) {
		return false;
	}

	private void shootAtNearestPlayer(ServerLevel world) {
		Player target = world.getNearestPlayer(this, 40.0D);
		if (target == null || !target.isAlive() || target.isSpectator()) {
			return;
		}
		double dx = target.getX() - this.getX();
		double dy = target.getY(0.5D) - (this.getY() + 1.4D);
		double dz = target.getZ() - this.getZ();
		SmallFireball fireball = new SmallFireball(world, this, dx, dy, dz);
		fireball.setPos(this.getX(), this.getY() + 1.4D, this.getZ());
		world.addFreshEntity(fireball);
		world.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 1.4D, this.getZ(), 12, 0.3D, 0.3D, 0.3D, 0.02D);
		world.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 1.4D, this.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.02D);
		WitchWardMod.LOGGER.info("Ashen wraith fired a small fireball at {}", target.getName().getString());
	}
}
