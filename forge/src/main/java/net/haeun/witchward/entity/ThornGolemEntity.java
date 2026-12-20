package net.haeun.witchward.entity;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * 3웨이브에 나오는 중간 보스 가시 골렘입니다.
 */
public class ThornGolemEntity extends Monster {
	/**
	 * 가시 골렘을 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public ThornGolemEntity(EntityType<? extends ThornGolemEntity> type, Level world) {
		super(type, world);
		this.xpReward = 40;
	}

	/**
	 * 가시 골렘의 기본 능력치를 만듭니다.
	 *
	 * @return 체력 130, 방어력 12, 공격력 10, 넉백 저항 0.9, 이동속도 0.21
	 */
	public static AttributeSupplier.Builder createGolemAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, MidBossRules.GOLEM_HEALTH)
				.add(Attributes.ARMOR, MidBossRules.GOLEM_ARMOR)
				.add(Attributes.ATTACK_DAMAGE, MidBossRules.GOLEM_DAMAGE)
				.add(Attributes.KNOCKBACK_RESISTANCE, MidBossRules.GOLEM_KNOCKBACK_RESISTANCE)
				.add(Attributes.MOVEMENT_SPEED, MidBossRules.GOLEM_SPEED)
				.add(Attributes.FOLLOW_RANGE, 40.0D);
	}

	/**
	 * 근접 전투와 플레이어 추적 행동을 등록합니다.
	 */
	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.7D));
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	/**
	 * 160틱마다 주변 플레이어를 밀어내고 구속을 겁니다.
	 */
	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide || !(this.level() instanceof ServerLevel world)) {
			return;
		}
		if (MidBossRules.isAbilityTick(this.tickCount, MidBossRules.GOLEM_SLAM_TICKS)) {
			slamNearbyPlayers(world);
		}
	}

	/**
	 * 사망 시 대지의 파편 1~2개와 숲의 심장 1개를 떨어뜨립니다.
	 *
	 * @param source 사망 원인
	 * @param looting 약탈 레벨
	 * @param hitByPlayer 플레이어가 처치했는지
	 */
	@Override
	protected void dropCustomDeathLoot(DamageSource source, int looting, boolean hitByPlayer) {
		super.dropCustomDeathLoot(source, looting, hitByPlayer);
		int count = MidBossRules.shardDropCount(this.random.nextBoolean());
		this.spawnAtLocation(new ItemStack(ModItems.EARTH_SHARD, count));
		this.spawnAtLocation(new ItemStack(ModItems.FOREST_HEART));
		WitchWardMod.LOGGER.info("Thorn golem dropped {} earth shards and a forest heart", count);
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

	private void slamNearbyPlayers(ServerLevel world) {
		int affected = 0;
		for (ServerPlayer player : world.players()) {
			if (!player.isAlive() || player.isSpectator()) {
				continue;
			}
			if (!MidBossRules.withinRadius(player.distanceToSqr(this), MidBossRules.GOLEM_SLAM_RADIUS)) {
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
			player.setDeltaMovement(new Vec3(dx / length * 1.2D, 0.45D, dz / length * 1.2D));
			player.hurtMarked = true;
			player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, MidBossRules.GOLEM_SLOWNESS_TICKS, 0));
			affected++;
		}
		BlockParticleOption moss = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState());
		world.sendParticles(moss, this.getX(), this.getY() + 0.2D, this.getZ(), 40, 2.0D, 0.2D, 2.0D, 0.1D);
		WitchWardMod.LOGGER.info("Thorn golem slammed {} players", affected);
	}
}
