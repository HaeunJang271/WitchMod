package net.haeun.witchward.entity;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.haeun.witchward.item.AstralScytheRules;
import net.haeun.witchward.item.EclipseScytheRules;
import net.haeun.witchward.item.EclipseScytheSlash;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * 일식의 낫이 날리는 관통형 초승달 참격입니다.
 * 직선으로 날아가며 블록에 닿거나, 사거리 또는 관통 수를 다 쓰면 사라집니다.
 */
public class EclipseSlashEntity extends ProjectileEntity {
	private static final TrackedData<Float> WIDTH = DataTracker.registerData(EclipseSlashEntity.class, TrackedDataHandlerRegistry.FLOAT);

	private final Set<Integer> hitIds = new HashSet<>();
	private float damage = EclipseScytheRules.SLASH_DAMAGE;
	private double rangeLeft = EclipseScytheRules.SLASH_RANGE;
	private int pierceLeft = EclipseScytheRules.SLASH_PIERCE;
	private int siphonLevel;
	private boolean astral;

	/**
	 * 타입과 월드로 참격을 만듭니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public EclipseSlashEntity(EntityType<? extends EclipseSlashEntity> type, World world) {
		super(type, world);
		this.noClip = true;
		setNoGravity(true);
	}

	/**
	 * 사용자가 바라보는 방향으로 나아가는 참격을 만듭니다.
	 *
	 * @param world 월드
	 * @param owner 사용자
	 * @param edgeLevel 일식의 예리함 레벨
	 * @param reachLevel 초승달 확장 레벨
	 * @param siphonLevel 월식 흡수 레벨
	 */
	public EclipseSlashEntity(World world, LivingEntity owner, int edgeLevel, int reachLevel, int siphonLevel) {
		this(ModEntities.ECLIPSE_SLASH, world);
		setOwner(owner);
		this.damage = EclipseScytheRules.withEdge(EclipseScytheRules.SLASH_DAMAGE, edgeLevel);
		this.rangeLeft = EclipseScytheRules.slashRange(reachLevel);
		this.pierceLeft = EclipseScytheRules.slashPierce(reachLevel);
		this.siphonLevel = siphonLevel;
		this.dataTracker.set(WIDTH, EclipseScytheRules.slashWidth(reachLevel));
		refreshPositionAndAngles(owner.getX(), owner.getEyeY() - 0.35D, owner.getZ(), owner.getYaw(), owner.getPitch());
		setVelocity(owner.getRotationVec(1.0F).multiply(EclipseScytheRules.SLASH_SPEED));
	}

	/**
	 * 성운의 일식 낫이 쏘는 강화 참격으로 바꿉니다.
	 *
	 * @param owner 사용자
	 * @param yawOffset 정면에서 벗어난 각도
	 */
	public void empower(LivingEntity owner, float yawOffset) {
		this.astral = true;
		this.damage += AstralScytheRules.SLASH_BONUS_DAMAGE;
		this.rangeLeft += AstralScytheRules.SLASH_BONUS_RANGE;
		this.pierceLeft += AstralScytheRules.SLASH_BONUS_PIERCE;
		float yaw = owner.getYaw() + yawOffset;
		refreshPositionAndAngles(getX(), getY(), getZ(), yaw, owner.getPitch());
		setVelocity(Vec3d.fromPolar(owner.getPitch(), yaw).multiply(EclipseScytheRules.SLASH_SPEED));
	}

	/**
	 * 성운의 일식 낫이 쏜 참격인지 반환합니다.
	 *
	 * @return 강화 참격이면 true
	 */
	public boolean isAstral() {
		return astral;
	}

	/**
	 * 렌더링과 판정에 쓰는 전체 폭을 반환합니다.
	 *
	 * @return 블록 단위 폭
	 */
	public float slashWidth() {
		return this.dataTracker.get(WIDTH);
	}

	/**
	 * 발사한 낫의 월식 흡수 레벨을 반환합니다.
	 *
	 * @return 월식 흡수 레벨
	 */
	public int siphonLevel() {
		return siphonLevel;
	}

	@Override
	protected void initDataTracker() {
		this.dataTracker.startTracking(WIDTH, EclipseScytheRules.SLASH_WIDTH);
	}

	@Override
	public void tick() {
		super.tick();
		Vec3d start = getPos();
		Vec3d velocity = getVelocity();
		if (!(getWorld() instanceof ServerWorld world)) {
			setPosition(start.add(velocity));
			return;
		}
		double step = Math.min(velocity.length(), rangeLeft);
		if (step < 0.01D) {
			discard();
			return;
		}
		Vec3d end = start.add(velocity.normalize().multiply(step));
		BlockHitResult blockHit = world.raycast(new RaycastContext(
				start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this
		));
		boolean blocked = blockHit.getType() != HitResult.Type.MISS;
		if (blocked) {
			end = blockHit.getPos();
		}
		rangeLeft -= step;
		hitTargets(world, start, end);
		setPosition(end);
		spawnTrail(world, end, velocity);
		if (blocked || pierceLeft <= 0) {
			discard();
		}
	}

	private void hitTargets(ServerWorld world, Vec3d start, Vec3d end) {
		double halfWidth = slashWidth() / 2.0D;
		Box area = new Box(start, end).expand(halfWidth, 1.0D, halfWidth);
		Entity owner = getOwner();
		List<LivingEntity> targets = world.getEntitiesByClass(
				LivingEntity.class,
				area,
				entity -> !hitIds.contains(entity.getId())
						&& EclipseScytheSlash.canHit(owner, entity)
						&& isAhead(start, entity)
						&& isExposed(world, start, entity)
		);
		targets.sort(Comparator.comparingDouble(entity -> entity.squaredDistanceTo(start)));
		for (LivingEntity target : targets) {
			if (pierceLeft <= 0) {
				return;
			}
			hitIds.add(target.getId());
			pierceLeft--;
			strike(world, target, owner);
		}
	}

	private boolean isAhead(Vec3d start, LivingEntity entity) {
		return entity.getBoundingBox().getCenter().subtract(start).dotProduct(getVelocity()) >= 0.0D;
	}

	private boolean isExposed(ServerWorld world, Vec3d start, LivingEntity entity) {
		return world.raycast(new RaycastContext(
				start,
				entity.getBoundingBox().getCenter(),
				RaycastContext.ShapeType.COLLIDER,
				RaycastContext.FluidHandling.NONE,
				this
		)).getType() == HitResult.Type.MISS;
	}

	private void strike(ServerWorld world, LivingEntity target, Entity owner) {
		// 근접 공격 직후의 무적 시간에 참격 피해가 묻히지 않게 합니다.
		target.timeUntilRegen = 0;
		target.damage(getDamageSources().indirectMagic(this, owner), damage);
		target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, EclipseScytheRules.SLASH_WITHER_TICKS, 0), owner);
		double y = target.getBodyY(0.5D);
		world.spawnParticles(ParticleTypes.WITCH, target.getX(), y, target.getZ(), 14, 0.35D, 0.4D, 0.35D, 0.1D);
		world.spawnParticles(ParticleTypes.SMOKE, target.getX(), y, target.getZ(), 8, 0.25D, 0.3D, 0.25D, 0.03D);
	}

	private void spawnTrail(ServerWorld world, Vec3d center, Vec3d velocity) {
		double yaw = Math.toRadians(getYaw());
		double halfWidth = slashWidth() / 2.0D;
		Vec3d side = new Vec3d(Math.cos(yaw), 0.0D, Math.sin(yaw));
		Vec3d back = velocity.normalize().multiply(-0.8D);
		for (int i = -4; i <= 4; i++) {
			double offset = i / 4.0D;
			Vec3d point = center.add(side.multiply(offset * halfWidth)).add(back.multiply(offset * offset));
			world.spawnParticles(ParticleTypes.WITCH, point.x, point.y, point.z, 1, 0.04D, 0.04D, 0.04D, 0.0D);
			if (i % 2 == 0) {
				world.spawnParticles(ParticleTypes.SMOKE, point.x, point.y, point.z, 1, 0.03D, 0.03D, 0.03D, 0.0D);
			}
		}
	}
}
