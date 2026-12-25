package net.haeun.witchward.entity;

import net.haeun.witchward.combat.WitchDamage;
import net.haeun.witchward.guide.GuideTask;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 사막 보스 일식의 파라오입니다.
 * 1페이즈는 태양 광선과 모래 폭풍, 2페이즈는 화염 기둥과 일식 저주를 더합니다.
 */
public class SolarPharaohEntity extends BiomeBossEntity {
	private static final String CLONE_KEY = "EclipseClone";
	private static final String CLONE_AGE_KEY = "CloneTicksLeft";

	private Vec3 beamDirection = Vec3.ZERO;
	private int beamWarmup;
	private boolean clone;
	private int cloneTicksLeft;

	/**
	 * 일식의 파라오를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public SolarPharaohEntity(EntityType<? extends SolarPharaohEntity> type, Level world) {
		super(type, world, BossEvent.BossBarColor.YELLOW);
	}

	/**
	 * 일식의 파라오 능력치를 만듭니다.
	 *
	 * @return 체력 520
	 */
	public static AttributeSupplier.Builder createPharaohAttributes() {
		return createBossAttributes(
				BiomeBossRules.PHARAOH_HEALTH, BiomeBossRules.PHARAOH_DAMAGE, BiomeBossRules.PHARAOH_ARMOR, BiomeBossRules.PHARAOH_SPEED
		);
	}

	@Override
	protected void tickAbilities(ServerLevel world, int ticks) {
		if (ready(ticks, BiomeBossRules.BEAM_TICKS)) {
			beamWarmup = BiomeBossRules.BEAM_WARMUP;
			playSound(SoundEvents.BEACON_POWER_SELECT, 1.6F, 1.4F);
		}
		// 분신은 태양 광선과 근접 공격만 씁니다.
		if (clone) {
			return;
		}
		if (ready(ticks, BiomeBossRules.STORM_TICKS)) {
			sandstorm(world);
		}
		if (!isPhaseTwo()) {
			return;
		}
		if (MidBossRules.isAbilityTick(ticks, BiomeBossRules.PILLAR_TICKS)) {
			raisePillars(world);
		}
		if (ticks == 40 || MidBossRules.isAbilityTick(ticks, BiomeBossRules.CURSE_TICKS)) {
			eclipseCurse(world);
		}
	}

	@Override
	protected void tickOngoing(ServerLevel world) {
		if (clone) {
			world.sendParticles(ParticleTypes.SMOKE, getX(), getY(0.5D), getZ(), 3, 0.5D, 1.0D, 0.5D, 0.01D);
			if (--cloneTicksLeft <= 0) {
				world.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(0.5D), getZ(), 30, 0.5D, 1.0D, 0.5D, 0.02D);
				discard();
				return;
			}
		}
		tickBeam(world);
	}

	/**
	 * 광선을 조준하고, 마지막 10틱은 방향을 고정해 피할 틈을 줍니다.
	 *
	 * @param world 서버 월드
	 */
	private void tickBeam(ServerLevel world) {
		if (beamWarmup <= 0) {
			return;
		}
		beamWarmup--;
		LivingEntity target = getTarget();
		Vec3 start = beamStart();
		if (target != null && beamWarmup >= BiomeBossRules.BEAM_LOCK) {
			beamDirection = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D).subtract(start).normalize();
		}
		if (beamDirection.lengthSqr() < 0.01D) {
			return;
		}
		if (beamWarmup % 3 == 0) {
			drawBeam(world, ParticleTypes.SMALL_FLAME, start, beamEnd(world, start, beamDirection), 1.2D);
		}
		if (beamWarmup > 0) {
			return;
		}
		int half = isPhaseTwo() ? 1 : 0;
		for (int i = -half; i <= half; i++) {
			fireBeam(world, start, beamDirection.yRot((float) Math.toRadians(i * 16.0D)));
		}
		playSound(SoundEvents.BLAZE_SHOOT, 1.8F, 0.5F);
		playSound(SoundEvents.GUARDIAN_ATTACK, 1.6F, 1.5F);
		beamDirection = Vec3.ZERO;
	}

	private void fireBeam(ServerLevel world, Vec3 start, Vec3 direction) {
		Vec3 end = beamEnd(world, start, direction);
		drawBeam(world, ParticleTypes.FLAME, start, end, 0.5D);
		drawBeam(world, ParticleTypes.END_ROD, start, end, 1.0D);
		for (ServerPlayer player : playersWithin(world, BiomeBossRules.BEAM_RANGE + 2.0D)) {
			double distance = BiomeBossRules.segmentDistanceSquared(
					player.getX(), player.getY(0.5D), player.getZ(),
					start.x, start.y, start.z,
					end.x, end.y, end.z
			);
			if (MidBossRules.withinRadius(distance, BiomeBossRules.BEAM_WIDTH)) {
				strike(player, WitchDamage.fire(world, this), clone ? BiomeBossRules.BEAM_DAMAGE * 0.5F : BiomeBossRules.BEAM_DAMAGE);
				player.setSecondsOnFire(4);
			}
		}
	}

	private Vec3 beamStart() {
		return position().add(0.0D, 2.6D, 0.0D);
	}

	private Vec3 beamEnd(ServerLevel world, Vec3 start, Vec3 direction) {
		HitResult hit = world.clip(new ClipContext(
				start,
				start.add(direction.scale(BiomeBossRules.BEAM_RANGE)),
				ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE,
				this
		));
		return hit.getLocation();
	}

	private static void drawBeam(ServerLevel world, ParticleOptions particle, Vec3 start, Vec3 end, double gap) {
		Vec3 line = end.subtract(start);
		int points = Math.max(1, (int) (line.length() / gap));
		for (int i = 0; i <= points; i++) {
			Vec3 point = start.add(line.scale(i / (double) points));
			world.sendParticles(particle, point.x, point.y, point.z, 1, 0.03D, 0.03D, 0.03D, 0.0D);
		}
	}

	private void sandstorm(ServerLevel world) {
		BlockParticleOption sand = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState());
		for (double radius = 2.0D; radius <= BiomeBossRules.STORM_RADIUS; radius += 1.75D) {
			spawnRing(world, sand, getX(), getY() + 0.8D, getZ(), radius);
			spawnRing(world, ParticleTypes.CLOUD, getX(), getY() + 1.2D, getZ(), radius);
		}
		playSound(SoundEvents.PHANTOM_FLAP, 2.0F, 0.5F);
		playSound(SoundEvents.SAND_BREAK, 2.0F, 0.6F);
		for (ServerPlayer player : playersWithin(world, BiomeBossRules.STORM_RADIUS)) {
			strike(player, world.damageSources().mobAttack(this), BiomeBossRules.STORM_DAMAGE);
			player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0), this);
			pushAway(player, 1.9D, 0.5D);
		}
	}

	private void raisePillars(ServerLevel world) {
		for (ServerPlayer player : playersWithin(world, 24.0D)) {
			addHazard(new GroundHazard(GroundHazard.Kind.FIRE_PILLAR, player.position()));
			double turn = this.random.nextDouble() * Math.PI * 2.0D;
			for (int i = 0; i < 4; i++) {
				double angle = turn + Math.PI * 0.5D * i;
				addHazard(new GroundHazard(
						GroundHazard.Kind.FIRE_PILLAR,
						player.position().add(Math.cos(angle) * 4.5D, 0.0D, Math.sin(angle) * 4.5D)
				));
			}
		}
	}

	/**
	 * 하늘을 가려 어둠과 나약함을 걸고 강화된 분신을 부릅니다.
	 *
	 * @param world 서버 월드
	 */
	private void eclipseCurse(ServerLevel world) {
		playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.0F, 0.6F);
		world.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 4.0D, getZ(), 60, 2.0D, 0.6D, 2.0D, 0.02D);
		for (ServerPlayer player : playersWithin(world, BiomeBossRules.ARENA_RADIUS)) {
			player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0), this);
			player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0), this);
		}
		int room = BiomeBossRules.CLONE_LIMIT - minionCount(world);
		for (int i = 0; i < room; i++) {
			SolarPharaohEntity copy = ModEntities.SOLAR_PHARAOH.create(world);
			if (copy == null) {
				return;
			}
			double angle = Math.toRadians(getYRot()) + (i == 0 ? 0.0D : Math.PI);
			copy.moveTo(getX() + Math.cos(angle) * 3.0D, getY() + 0.1D, getZ() + Math.sin(angle) * 3.0D, getYRot(), 0.0F);
			copy.becomeClone();
			copy.finalizeSpawn(world, world.getCurrentDifficultyAt(copy.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
			copy.setHealth(copy.getMaxHealth());
			joinAsMinion(world, copy);
		}
	}

	private void becomeClone() {
		clone = true;
		cloneTicksLeft = BiomeBossRules.CLONE_LIFETIME;
		this.xpReward = 0;
		AttributeInstance health = getAttribute(Attributes.MAX_HEALTH);
		if (health != null) {
			health.setBaseValue(BiomeBossRules.CLONE_HEALTH);
		}
		AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed != null) {
			speed.setBaseValue(BiomeBossRules.PHARAOH_SPEED * 1.2D);
		}
		setCustomName(Component.translatable("entity.witch_ward.solar_pharaoh_clone").withStyle(ChatFormatting.DARK_GRAY));
	}

	/**
	 * 일식 저주로 나온 분신인지 반환합니다.
	 *
	 * @return 분신이면 true
	 */
	public boolean isClone() {
		return clone;
	}

	@Override
	protected boolean showsBossBar() {
		return !clone;
	}

	@Override
	protected ResourceLocation getDefaultLootTable() {
		return clone ? BuiltInLootTables.EMPTY : super.getDefaultLootTable();
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.putBoolean(CLONE_KEY, clone);
		nbt.putInt(CLONE_AGE_KEY, cloneTicksLeft);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		clone = nbt.getBoolean(CLONE_KEY);
		cloneTicksLeft = nbt.getInt(CLONE_AGE_KEY);
		if (clone) {
			this.xpReward = 0;
		}
	}

	@Override
	protected ParticleOptions phaseParticle() {
		return ParticleTypes.FLAME;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.HUSK_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.BLAZE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.WITHER_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.6F;
	}

	@Override
	protected GuideTask guideTask() {
		return GuideTask.SLAY_PHARAOH;
	}
}
