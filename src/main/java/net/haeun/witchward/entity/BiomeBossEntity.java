package net.haeun.witchward.entity;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.guide.GuideTask;
import net.haeun.witchward.guide.GuideTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.world.World;

/**
 * 바이옴 보스 3종이 함께 쓰는 보스바, 2페이즈 전환, 장판, 부하 관리입니다.
 */
public abstract class BiomeBossEntity extends HostileEntity {
	private static final String PHASE_KEY = "PhaseTwo";
	private static final String ABILITY_KEY = "AbilityTicks";

	private final ServerBossBar bossBar;
	private final List<GroundHazard> hazards = new ArrayList<>();
	private boolean phaseTwo;
	private int abilityTicks;
	private int transitionTicks;

	/**
	 * 바이옴 보스를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 * @param color 보스바 색
	 */
	protected BiomeBossEntity(EntityType<? extends BiomeBossEntity> type, World world, BossBar.Color color) {
		super(type, world);
		this.bossBar = new ServerBossBar(getDisplayName(), color, BossBar.Style.NOTCHED_10);
		this.experiencePoints = BiomeBossRules.BOSS_EXPERIENCE;
		setStepHeight(1.1F);
	}

	/**
	 * 보스 공통 능력치를 만듭니다.
	 *
	 * @param health 체력
	 * @param damage 공격력
	 * @param armor 방어력
	 * @param speed 이동 속도
	 * @return 능력치 빌더
	 */
	protected static DefaultAttributeContainer.Builder createBossAttributes(double health, double damage, double armor, double speed) {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, health)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, damage)
				.add(EntityAttributes.GENERIC_ARMOR, armor)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, speed)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, BiomeBossRules.KNOCKBACK_RESISTANCE)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, BiomeBossRules.FOLLOW_RANGE);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0D, true));
		this.goalSelector.add(7, new WanderAroundFarGoal(this, 0.7D));
		this.goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 12.0F));
		this.goalSelector.add(8, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, false));
	}

	/**
	 * 기술 시계가 한 틱 갈 때마다 호출됩니다. 전투 대상이 있을 때만 흐릅니다.
	 *
	 * @param world 서버 월드
	 * @param ticks 이번 페이즈에서 흐른 전투 틱
	 */
	protected abstract void tickAbilities(ServerWorld world, int ticks);

	/**
	 * 2페이즈 전환 때 터지는 입자입니다.
	 *
	 * @return 보스 고유 입자
	 */
	protected abstract ParticleEffect phaseParticle();

	/**
	 * 전투 대상과 상관없이 매 틱 이어지는 동작을 처리합니다.
	 *
	 * @param world 서버 월드
	 */
	protected void tickOngoing(ServerWorld world) {
	}

	/**
	 * 보스바를 보여 줄지 정합니다.
	 *
	 * @return 분신이 아니면 true
	 */
	protected boolean showsBossBar() {
		return true;
	}

	/**
	 * 2페이즈인지 반환합니다.
	 *
	 * @return 2페이즈이면 true
	 */
	public boolean isPhaseTwo() {
		return phaseTwo;
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		if (!(getWorld() instanceof ServerWorld world)) {
			return;
		}
		if (showsBossBar() && !phaseTwo && BiomeBossRules.isPhaseTwo(getHealth(), getMaxHealth())) {
			enterPhaseTwo(world);
		}
		bossBar.setPercent(getHealth() / getMaxHealth());
		hazards.removeIf(hazard -> hazard.tick(world, this));
		if (transitionTicks > 0) {
			transitionTicks--;
			getNavigation().stop();
			world.spawnParticles(phaseParticle(), getX(), getBodyY(0.5D), getZ(), 12, 1.2D, 1.4D, 1.2D, 0.05D);
			return;
		}
		tickOngoing(world);
		if (getTarget() != null && getTarget().isAlive()) {
			abilityTicks++;
			tickAbilities(world, abilityTicks);
		}
	}

	private void enterPhaseTwo(ServerWorld world) {
		phaseTwo = true;
		abilityTicks = 0;
		transitionTicks = BiomeBossRules.TRANSITION_TICKS;
		hazards.clear();
		scaleBase(EntityAttributes.GENERIC_MOVEMENT_SPEED, BiomeBossRules.PHASE_TWO_SPEED);
		scaleBase(EntityAttributes.GENERIC_ATTACK_DAMAGE, BiomeBossRules.PHASE_TWO_DAMAGE);
		applyPhaseBar();
		playSound(SoundEvents.ENTITY_WITHER_SPAWN, 1.6F, 0.8F);
		playSound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 1.4F, 0.7F);
		world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getBodyY(0.5D), getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
		for (int ring = 2; ring <= 8; ring += 2) {
			spawnRing(world, phaseParticle(), getX(), getY() + 0.3D, getZ(), ring);
		}
		for (ServerPlayerEntity player : playersWithin(world, BiomeBossRules.ARENA_RADIUS)) {
			if (player.squaredDistanceTo(this) <= 64.0D) {
				pushAway(player, 1.5D, 0.5D);
			}
			player.sendMessage(Text.translatable("message.witch_ward.boss.phase_two", getDisplayName()), true);
		}
		WitchWardMod.LOGGER.info("{} entered phase two", getType());
	}

	private void scaleBase(EntityAttribute attribute, double factor) {
		EntityAttributeInstance instance = getAttributeInstance(attribute);
		if (instance != null) {
			instance.setBaseValue(instance.getBaseValue() * factor);
		}
	}

	private void applyPhaseBar() {
		bossBar.setColor(BossBar.Color.RED);
		bossBar.setDarkenSky(true);
	}

	/**
	 * 기술 주기가 돌아왔는지 확인합니다. 1페이즈 기술은 2페이즈에서 더 자주 나옵니다.
	 *
	 * @param ticks 전투 틱
	 * @param interval 기본 주기
	 * @return 이번 틱에 쓰면 true
	 */
	protected boolean ready(int ticks, int interval) {
		return MidBossRules.isAbilityTick(ticks, BiomeBossRules.abilityInterval(interval, phaseTwo));
	}

	/**
	 * 장판을 깝니다.
	 *
	 * @param hazard 장판
	 */
	protected void addHazard(GroundHazard hazard) {
		hazards.add(hazard);
	}

	/**
	 * 기술이 맞힐 수 있는 플레이어를 찾습니다.
	 *
	 * @param world 서버 월드
	 * @param radius 반경
	 * @return 크리에이티브와 관전자를 뺀 생존 플레이어
	 */
	public List<ServerPlayerEntity> playersWithin(ServerWorld world, double radius) {
		return world.getPlayers(player -> player.isAlive()
				&& !player.isSpectator()
				&& !player.isCreative()
				&& MidBossRules.withinRadius(player.squaredDistanceTo(this), radius));
	}

	/**
	 * 근접 공격 직후의 무적 시간에 묻히지 않게 기술 피해를 줍니다.
	 *
	 * @param player 플레이어
	 * @param source 피해 원인
	 * @param amount 피해
	 * @return 피해를 입혔으면 true
	 */
	protected static boolean strike(ServerPlayerEntity player, DamageSource source, float amount) {
		player.timeUntilRegen = 0;
		return player.damage(source, amount);
	}

	/**
	 * 플레이어를 보스 반대편으로 밀어냅니다.
	 *
	 * @param player 플레이어
	 * @param strength 수평 세기
	 * @param lift 수직 세기
	 */
	protected void pushAway(ServerPlayerEntity player, double strength, double lift) {
		double dx = player.getX() - getX();
		double dz = player.getZ() - getZ();
		double length = Math.sqrt(dx * dx + dz * dz);
		if (length < 0.01D) {
			dx = 1.0D;
			dz = 0.0D;
			length = 1.0D;
		}
		player.setVelocity(dx / length * strength, lift, dz / length * strength);
		player.velocityModified = true;
	}

	/**
	 * 수평 원을 따라 입자를 뿌립니다.
	 *
	 * @param world 서버 월드
	 * @param particle 입자
	 * @param x 중심 X
	 * @param y 높이
	 * @param z 중심 Z
	 * @param radius 반경
	 */
	protected static void spawnRing(ServerWorld world, ParticleEffect particle, double x, double y, double z, double radius) {
		int points = Math.max(10, (int) (radius * 7.0D));
		for (int i = 0; i < points; i++) {
			double angle = Math.PI * 2.0D * i / points;
			world.spawnParticles(particle, x + Math.cos(angle) * radius, y, z + Math.sin(angle) * radius, 1, 0.05D, 0.05D, 0.05D, 0.0D);
		}
	}

	/**
	 * 부하에 이 보스 소속 표시를 붙이고 전투에 넣습니다.
	 *
	 * @param world 서버 월드
	 * @param minion 부하
	 */
	protected void joinAsMinion(ServerWorld world, MobEntity minion) {
		minion.addCommandTag(minionTag());
		minion.setTarget(getTarget());
		world.spawnEntity(minion);
	}

	/**
	 * 살아 있는 부하 수를 셉니다.
	 *
	 * @param world 서버 월드
	 * @return 부하 수
	 */
	protected int minionCount(ServerWorld world) {
		return minions(world).size();
	}

	private List<MobEntity> minions(ServerWorld world) {
		return world.getEntitiesByClass(
				MobEntity.class,
				getBoundingBox().expand(BiomeBossRules.FOLLOW_RANGE),
				mob -> mob.isAlive() && mob.getCommandTags().contains(minionTag())
		);
	}

	private String minionTag() {
		return "witch_ward_minion_" + getUuidAsString();
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		if (transitionTicks > 0 && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}
		return super.damage(source, amount);
	}

	/** @return 처치하면 끝나는 가이드 조건 */
	protected abstract GuideTask guideTask();

	@Override
	public void onDeath(DamageSource source) {
		super.onDeath(source);
		if (getWorld() instanceof ServerWorld world) {
			for (ServerPlayerEntity player : playersWithin(world, BiomeBossRules.ARENA_RADIUS)) {
				GuideTracker.complete(player, guideTask());
			}
			for (MobEntity minion : minions(world)) {
				world.spawnParticles(ParticleTypes.POOF, minion.getX(), minion.getBodyY(0.5D), minion.getZ(), 10, 0.3D, 0.4D, 0.3D, 0.02D);
				minion.discard();
			}
		}
		hazards.clear();
	}

	@Override
	public void onStartedTrackingBy(ServerPlayerEntity player) {
		super.onStartedTrackingBy(player);
		if (showsBossBar()) {
			bossBar.addPlayer(player);
		}
	}

	@Override
	public void onStoppedTrackingBy(ServerPlayerEntity player) {
		super.onStoppedTrackingBy(player);
		bossBar.removePlayer(player);
	}

	@Override
	public void setCustomName(@Nullable Text name) {
		super.setCustomName(name);
		bossBar.setName(getDisplayName());
	}

	@Override
	public boolean canImmediatelyDespawn(double distanceSquared) {
		return false;
	}

	@Override
	public boolean canUsePortals() {
		return false;
	}

	@Override
	protected boolean canStartRiding(Entity entity) {
		return false;
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putBoolean(PHASE_KEY, phaseTwo);
		nbt.putInt(ABILITY_KEY, abilityTicks);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		phaseTwo = nbt.getBoolean(PHASE_KEY);
		abilityTicks = nbt.getInt(ABILITY_KEY);
		if (phaseTwo) {
			applyPhaseBar();
		}
		bossBar.setName(getDisplayName());
	}
}
