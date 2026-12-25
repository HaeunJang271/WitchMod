package net.haeun.witchward.entity;

import net.haeun.witchward.combat.WitchDamage;
import net.haeun.witchward.guide.GuideTask;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.loot.LootTables;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * 사막 보스 일식의 파라오입니다.
 * 1페이즈는 태양 광선과 모래 폭풍, 2페이즈는 화염 기둥과 일식 저주를 더합니다.
 */
public class SolarPharaohEntity extends BiomeBossEntity {
	private static final String CLONE_KEY = "EclipseClone";
	private static final String CLONE_AGE_KEY = "CloneTicksLeft";

	private Vec3d beamDirection = Vec3d.ZERO;
	private int beamWarmup;
	private boolean clone;
	private int cloneTicksLeft;

	/**
	 * 일식의 파라오를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public SolarPharaohEntity(EntityType<? extends SolarPharaohEntity> type, World world) {
		super(type, world, BossBar.Color.YELLOW);
	}

	/**
	 * 일식의 파라오 능력치를 만듭니다.
	 *
	 * @return 체력 520
	 */
	public static DefaultAttributeContainer.Builder createPharaohAttributes() {
		return createBossAttributes(
				BiomeBossRules.PHARAOH_HEALTH, BiomeBossRules.PHARAOH_DAMAGE, BiomeBossRules.PHARAOH_ARMOR, BiomeBossRules.PHARAOH_SPEED
		);
	}

	@Override
	protected void tickAbilities(ServerWorld world, int ticks) {
		if (ready(ticks, BiomeBossRules.BEAM_TICKS)) {
			beamWarmup = BiomeBossRules.BEAM_WARMUP;
			playSound(SoundEvents.BLOCK_BEACON_POWER_SELECT, 1.6F, 1.4F);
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
	protected void tickOngoing(ServerWorld world) {
		if (clone) {
			world.spawnParticles(ParticleTypes.SMOKE, getX(), getBodyY(0.5D), getZ(), 3, 0.5D, 1.0D, 0.5D, 0.01D);
			if (--cloneTicksLeft <= 0) {
				world.spawnParticles(ParticleTypes.LARGE_SMOKE, getX(), getBodyY(0.5D), getZ(), 30, 0.5D, 1.0D, 0.5D, 0.02D);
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
	private void tickBeam(ServerWorld world) {
		if (beamWarmup <= 0) {
			return;
		}
		beamWarmup--;
		LivingEntity target = getTarget();
		Vec3d start = beamStart();
		if (target != null && beamWarmup >= BiomeBossRules.BEAM_LOCK) {
			beamDirection = target.getPos().add(0.0D, target.getHeight() * 0.5D, 0.0D).subtract(start).normalize();
		}
		if (beamDirection.lengthSquared() < 0.01D) {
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
			fireBeam(world, start, beamDirection.rotateY((float) Math.toRadians(i * 16.0D)));
		}
		playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1.8F, 0.5F);
		playSound(SoundEvents.ENTITY_GUARDIAN_ATTACK, 1.6F, 1.5F);
		beamDirection = Vec3d.ZERO;
	}

	private void fireBeam(ServerWorld world, Vec3d start, Vec3d direction) {
		Vec3d end = beamEnd(world, start, direction);
		drawBeam(world, ParticleTypes.FLAME, start, end, 0.5D);
		drawBeam(world, ParticleTypes.END_ROD, start, end, 1.0D);
		for (ServerPlayerEntity player : playersWithin(world, BiomeBossRules.BEAM_RANGE + 2.0D)) {
			double distance = BiomeBossRules.segmentDistanceSquared(
					player.getX(), player.getBodyY(0.5D), player.getZ(),
					start.x, start.y, start.z,
					end.x, end.y, end.z
			);
			if (MidBossRules.withinRadius(distance, BiomeBossRules.BEAM_WIDTH)) {
				strike(player, WitchDamage.fire(world, this), clone ? BiomeBossRules.BEAM_DAMAGE * 0.5F : BiomeBossRules.BEAM_DAMAGE);
				player.setOnFireFor(4);
			}
		}
	}

	private Vec3d beamStart() {
		return getPos().add(0.0D, 2.6D, 0.0D);
	}

	private Vec3d beamEnd(ServerWorld world, Vec3d start, Vec3d direction) {
		HitResult hit = world.raycast(new RaycastContext(
				start,
				start.add(direction.multiply(BiomeBossRules.BEAM_RANGE)),
				RaycastContext.ShapeType.COLLIDER,
				RaycastContext.FluidHandling.NONE,
				this
		));
		return hit.getPos();
	}

	private static void drawBeam(ServerWorld world, ParticleEffect particle, Vec3d start, Vec3d end, double gap) {
		Vec3d line = end.subtract(start);
		int points = Math.max(1, (int) (line.length() / gap));
		for (int i = 0; i <= points; i++) {
			Vec3d point = start.add(line.multiply(i / (double) points));
			world.spawnParticles(particle, point.x, point.y, point.z, 1, 0.03D, 0.03D, 0.03D, 0.0D);
		}
	}

	private void sandstorm(ServerWorld world) {
		BlockStateParticleEffect sand = new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.SAND.getDefaultState());
		for (double radius = 2.0D; radius <= BiomeBossRules.STORM_RADIUS; radius += 1.75D) {
			spawnRing(world, sand, getX(), getY() + 0.8D, getZ(), radius);
			spawnRing(world, ParticleTypes.CLOUD, getX(), getY() + 1.2D, getZ(), radius);
		}
		playSound(SoundEvents.ENTITY_PHANTOM_FLAP, 2.0F, 0.5F);
		playSound(SoundEvents.BLOCK_SAND_BREAK, 2.0F, 0.6F);
		for (ServerPlayerEntity player : playersWithin(world, BiomeBossRules.STORM_RADIUS)) {
			strike(player, world.getDamageSources().mobAttack(this), BiomeBossRules.STORM_DAMAGE);
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 50, 0), this);
			pushAway(player, 1.9D, 0.5D);
		}
	}

	private void raisePillars(ServerWorld world) {
		for (ServerPlayerEntity player : playersWithin(world, 24.0D)) {
			addHazard(new GroundHazard(GroundHazard.Kind.FIRE_PILLAR, player.getPos()));
			double turn = this.random.nextDouble() * Math.PI * 2.0D;
			for (int i = 0; i < 4; i++) {
				double angle = turn + Math.PI * 0.5D * i;
				addHazard(new GroundHazard(
						GroundHazard.Kind.FIRE_PILLAR,
						player.getPos().add(Math.cos(angle) * 4.5D, 0.0D, Math.sin(angle) * 4.5D)
				));
			}
		}
	}

	/**
	 * 하늘을 가려 어둠과 나약함을 걸고 강화된 분신을 부릅니다.
	 *
	 * @param world 서버 월드
	 */
	private void eclipseCurse(ServerWorld world) {
		playSound(SoundEvents.ENTITY_WARDEN_SONIC_CHARGE, 2.0F, 0.6F);
		world.spawnParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 4.0D, getZ(), 60, 2.0D, 0.6D, 2.0D, 0.02D);
		for (ServerPlayerEntity player : playersWithin(world, BiomeBossRules.ARENA_RADIUS)) {
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 160, 0), this);
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 120, 0), this);
		}
		int room = BiomeBossRules.CLONE_LIMIT - minionCount(world);
		for (int i = 0; i < room; i++) {
			SolarPharaohEntity copy = ModEntities.SOLAR_PHARAOH.create(world);
			if (copy == null) {
				return;
			}
			double angle = Math.toRadians(getYaw()) + (i == 0 ? 0.0D : Math.PI);
			copy.refreshPositionAndAngles(getX() + Math.cos(angle) * 3.0D, getY() + 0.1D, getZ() + Math.sin(angle) * 3.0D, getYaw(), 0.0F);
			copy.becomeClone();
			copy.initialize(world, world.getLocalDifficulty(copy.getBlockPos()), SpawnReason.MOB_SUMMONED, null, null);
			copy.setHealth(copy.getMaxHealth());
			joinAsMinion(world, copy);
		}
	}

	private void becomeClone() {
		clone = true;
		cloneTicksLeft = BiomeBossRules.CLONE_LIFETIME;
		this.experiencePoints = 0;
		EntityAttributeInstance health = getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
		if (health != null) {
			health.setBaseValue(BiomeBossRules.CLONE_HEALTH);
		}
		EntityAttributeInstance speed = getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		if (speed != null) {
			speed.setBaseValue(BiomeBossRules.PHARAOH_SPEED * 1.2D);
		}
		setCustomName(Text.translatable("entity.witch_ward.solar_pharaoh_clone").formatted(Formatting.DARK_GRAY));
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
	protected Identifier getLootTableId() {
		return clone ? LootTables.EMPTY : super.getLootTableId();
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putBoolean(CLONE_KEY, clone);
		nbt.putInt(CLONE_AGE_KEY, cloneTicksLeft);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		clone = nbt.getBoolean(CLONE_KEY);
		cloneTicksLeft = nbt.getInt(CLONE_AGE_KEY);
		if (clone) {
			this.experiencePoints = 0;
		}
	}

	@Override
	protected ParticleEffect phaseParticle() {
		return ParticleTypes.FLAME;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_HUSK_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_BLAZE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_WITHER_DEATH;
	}

	@Override
	public float getSoundPitch() {
		return 0.6F;
	}

	@Override
	protected GuideTask guideTask() {
		return GuideTask.SLAY_PHARAOH;
	}
}
