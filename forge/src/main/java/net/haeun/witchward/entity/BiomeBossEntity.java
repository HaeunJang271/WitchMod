package net.haeun.witchward.entity;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.guide.GuideTask;
import net.haeun.witchward.guide.GuideTracker;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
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
import net.minecraft.world.level.Level;

/**
 * 바이옴 보스 3종이 함께 쓰는 보스바, 2페이즈 전환, 장판, 부하 관리입니다.
 */
public abstract class BiomeBossEntity extends Monster {
	private static final String PHASE_KEY = "PhaseTwo";
	private static final String ABILITY_KEY = "AbilityTicks";

	private final ServerBossEvent bossBar;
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
	protected BiomeBossEntity(EntityType<? extends BiomeBossEntity> type, Level world, BossEvent.BossBarColor color) {
		super(type, world);
		this.bossBar = new ServerBossEvent(getDisplayName(), color, BossEvent.BossBarOverlay.NOTCHED_10);
		this.xpReward = BiomeBossRules.BOSS_EXPERIENCE;
		setMaxUpStep(1.1F);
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
	protected static AttributeSupplier.Builder createBossAttributes(double health, double damage, double armor, double speed) {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, health)
				.add(Attributes.ATTACK_DAMAGE, damage)
				.add(Attributes.ARMOR, armor)
				.add(Attributes.MOVEMENT_SPEED, speed)
				.add(Attributes.KNOCKBACK_RESISTANCE, BiomeBossRules.KNOCKBACK_RESISTANCE)
				.add(Attributes.FOLLOW_RANGE, BiomeBossRules.FOLLOW_RANGE);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.7D));
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	/**
	 * 기술 시계가 한 틱 갈 때마다 호출됩니다. 전투 대상이 있을 때만 흐릅니다.
	 *
	 * @param world 서버 월드
	 * @param ticks 이번 페이즈에서 흐른 전투 틱
	 */
	protected abstract void tickAbilities(ServerLevel world, int ticks);

	/**
	 * 2페이즈 전환 때 터지는 입자입니다.
	 *
	 * @return 보스 고유 입자
	 */
	protected abstract ParticleOptions phaseParticle();

	/**
	 * 전투 대상과 상관없이 매 틱 이어지는 동작을 처리합니다.
	 *
	 * @param world 서버 월드
	 */
	protected void tickOngoing(ServerLevel world) {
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
	protected void customServerAiStep() {
		super.customServerAiStep();
		if (!(level() instanceof ServerLevel world)) {
			return;
		}
		if (showsBossBar() && !phaseTwo && BiomeBossRules.isPhaseTwo(getHealth(), getMaxHealth())) {
			enterPhaseTwo(world);
		}
		bossBar.setProgress(getHealth() / getMaxHealth());
		hazards.removeIf(hazard -> hazard.tick(world, this));
		if (transitionTicks > 0) {
			transitionTicks--;
			getNavigation().stop();
			world.sendParticles(phaseParticle(), getX(), getY(0.5D), getZ(), 12, 1.2D, 1.4D, 1.2D, 0.05D);
			return;
		}
		tickOngoing(world);
		if (getTarget() != null && getTarget().isAlive()) {
			abilityTicks++;
			tickAbilities(world, abilityTicks);
		}
	}

	private void enterPhaseTwo(ServerLevel world) {
		phaseTwo = true;
		abilityTicks = 0;
		transitionTicks = BiomeBossRules.TRANSITION_TICKS;
		hazards.clear();
		scaleBase(Attributes.MOVEMENT_SPEED, BiomeBossRules.PHASE_TWO_SPEED);
		scaleBase(Attributes.ATTACK_DAMAGE, BiomeBossRules.PHASE_TWO_DAMAGE);
		applyPhaseBar();
		playSound(SoundEvents.WITHER_SPAWN, 1.6F, 0.8F);
		playSound(SoundEvents.ENDER_DRAGON_GROWL, 1.4F, 0.7F);
		world.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(0.5D), getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
		for (int ring = 2; ring <= 8; ring += 2) {
			spawnRing(world, phaseParticle(), getX(), getY() + 0.3D, getZ(), ring);
		}
		for (ServerPlayer player : playersWithin(world, BiomeBossRules.ARENA_RADIUS)) {
			if (player.distanceToSqr(this) <= 64.0D) {
				pushAway(player, 1.5D, 0.5D);
			}
			player.displayClientMessage(Component.translatable("message.witch_ward.boss.phase_two", getDisplayName()), true);
		}
		WitchWardMod.LOGGER.info("{} entered phase two", getType());
	}

	private void scaleBase(Attribute attribute, double factor) {
		AttributeInstance instance = getAttribute(attribute);
		if (instance != null) {
			instance.setBaseValue(instance.getBaseValue() * factor);
		}
	}

	private void applyPhaseBar() {
		bossBar.setColor(BossEvent.BossBarColor.RED);
		bossBar.setDarkenScreen(true);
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
	public List<ServerPlayer> playersWithin(ServerLevel world, double radius) {
		return world.getPlayers(player -> player.isAlive()
				&& !player.isSpectator()
				&& !player.isCreative()
				&& MidBossRules.withinRadius(player.distanceToSqr(this), radius));
	}

	/**
	 * 근접 공격 직후의 무적 시간에 묻히지 않게 기술 피해를 줍니다.
	 *
	 * @param player 플레이어
	 * @param source 피해 원인
	 * @param amount 피해
	 * @return 피해를 입혔으면 true
	 */
	protected static boolean strike(ServerPlayer player, DamageSource source, float amount) {
		player.invulnerableTime = 0;
		return player.hurt(source, amount);
	}

	/**
	 * 플레이어를 보스 반대편으로 밀어냅니다.
	 *
	 * @param player 플레이어
	 * @param strength 수평 세기
	 * @param lift 수직 세기
	 */
	protected void pushAway(ServerPlayer player, double strength, double lift) {
		double dx = player.getX() - getX();
		double dz = player.getZ() - getZ();
		double length = Math.sqrt(dx * dx + dz * dz);
		if (length < 0.01D) {
			dx = 1.0D;
			dz = 0.0D;
			length = 1.0D;
		}
		player.setDeltaMovement(dx / length * strength, lift, dz / length * strength);
		player.hurtMarked = true;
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
	protected static void spawnRing(ServerLevel world, ParticleOptions particle, double x, double y, double z, double radius) {
		int points = Math.max(10, (int) (radius * 7.0D));
		for (int i = 0; i < points; i++) {
			double angle = Math.PI * 2.0D * i / points;
			world.sendParticles(particle, x + Math.cos(angle) * radius, y, z + Math.sin(angle) * radius, 1, 0.05D, 0.05D, 0.05D, 0.0D);
		}
	}

	/**
	 * 부하에 이 보스 소속 표시를 붙이고 전투에 넣습니다.
	 *
	 * @param world 서버 월드
	 * @param minion 부하
	 */
	protected void joinAsMinion(ServerLevel world, Mob minion) {
		minion.addTag(minionTag());
		minion.setTarget(getTarget());
		world.addFreshEntity(minion);
	}

	/**
	 * 살아 있는 부하 수를 셉니다.
	 *
	 * @param world 서버 월드
	 * @return 부하 수
	 */
	protected int minionCount(ServerLevel world) {
		return minions(world).size();
	}

	private List<Mob> minions(ServerLevel world) {
		return world.getEntitiesOfClass(
				Mob.class,
				getBoundingBox().inflate(BiomeBossRules.FOLLOW_RANGE),
				mob -> mob.isAlive() && mob.getTags().contains(minionTag())
		);
	}

	private String minionTag() {
		return "witch_ward_minion_" + getStringUUID();
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (transitionTicks > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}
		return super.hurt(source, amount);
	}

	/** @return 처치하면 끝나는 가이드 조건 */
	protected abstract GuideTask guideTask();

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (level() instanceof ServerLevel world) {
			for (ServerPlayer player : playersWithin(world, BiomeBossRules.ARENA_RADIUS)) {
				GuideTracker.complete(player, guideTask());
			}
			for (Mob minion : minions(world)) {
				world.sendParticles(ParticleTypes.POOF, minion.getX(), minion.getY(0.5D), minion.getZ(), 10, 0.3D, 0.4D, 0.3D, 0.02D);
				minion.discard();
			}
		}
		hazards.clear();
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		if (showsBossBar()) {
			bossBar.addPlayer(player);
		}
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossBar.removePlayer(player);
	}

	@Override
	public void setCustomName(@Nullable Component name) {
		super.setCustomName(name);
		bossBar.setName(getDisplayName());
	}

	@Override
	public boolean removeWhenFarAway(double distanceSquared) {
		return false;
	}

	@Override
	public boolean canChangeDimensions() {
		return false;
	}

	@Override
	protected boolean canRide(Entity entity) {
		return false;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean(PHASE_KEY, phaseTwo);
		nbt.putInt(ABILITY_KEY, abilityTicks);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		phaseTwo = nbt.getBoolean(PHASE_KEY);
		abilityTicks = nbt.getInt(ABILITY_KEY);
		if (phaseTwo) {
			applyPhaseBar();
		}
		bossBar.setName(getDisplayName());
	}
}
