package net.haeun.witchward.entity;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.haeun.witchward.item.AstralScytheRules;
import net.haeun.witchward.item.EclipseScytheRules;
import net.haeun.witchward.item.EclipseScytheSlash;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 일식의 낫이 날리는 관통형 초승달 참격입니다.
 * 직선으로 날아가며 블록에 닿거나, 사거리 또는 관통 수를 다 쓰면 사라집니다.
 */
public class EclipseSlashEntity extends Projectile {
	private static final EntityDataAccessor<Float> WIDTH = SynchedEntityData.defineId(EclipseSlashEntity.class, EntityDataSerializers.FLOAT);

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
	public EclipseSlashEntity(EntityType<? extends EclipseSlashEntity> type, Level world) {
		super(type, world);
		this.noPhysics = true;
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
	public EclipseSlashEntity(Level world, LivingEntity owner, int edgeLevel, int reachLevel, int siphonLevel) {
		this(ModEntities.ECLIPSE_SLASH, world);
		setOwner(owner);
		this.damage = EclipseScytheRules.withEdge(EclipseScytheRules.SLASH_DAMAGE, edgeLevel);
		this.rangeLeft = EclipseScytheRules.slashRange(reachLevel);
		this.pierceLeft = EclipseScytheRules.slashPierce(reachLevel);
		this.siphonLevel = siphonLevel;
		this.entityData.set(WIDTH, EclipseScytheRules.slashWidth(reachLevel));
		moveTo(owner.getX(), owner.getEyeY() - 0.35D, owner.getZ(), owner.getYRot(), owner.getXRot());
		setDeltaMovement(owner.getViewVector(1.0F).scale(EclipseScytheRules.SLASH_SPEED));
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
		float yaw = owner.getYRot() + yawOffset;
		moveTo(getX(), getY(), getZ(), yaw, owner.getXRot());
		setDeltaMovement(Vec3.directionFromRotation(owner.getXRot(), yaw).scale(EclipseScytheRules.SLASH_SPEED));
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
		return this.entityData.get(WIDTH);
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
	protected void defineSynchedData() {
		this.entityData.define(WIDTH, EclipseScytheRules.SLASH_WIDTH);
	}

	@Override
	public void tick() {
		super.tick();
		Vec3 start = position();
		Vec3 velocity = getDeltaMovement();
		if (!(level() instanceof ServerLevel world)) {
			setPos(start.add(velocity));
			return;
		}
		double step = Math.min(velocity.length(), rangeLeft);
		if (step < 0.01D) {
			discard();
			return;
		}
		Vec3 end = start.add(velocity.normalize().scale(step));
		BlockHitResult blockHit = world.clip(new ClipContext(
				start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this
		));
		boolean blocked = blockHit.getType() != HitResult.Type.MISS;
		if (blocked) {
			end = blockHit.getLocation();
		}
		rangeLeft -= step;
		hitTargets(world, start, end);
		setPos(end);
		spawnTrail(world, end, velocity);
		if (blocked || pierceLeft <= 0) {
			discard();
		}
	}

	private void hitTargets(ServerLevel world, Vec3 start, Vec3 end) {
		double halfWidth = slashWidth() / 2.0D;
		AABB area = new AABB(start, end).inflate(halfWidth, 1.0D, halfWidth);
		Entity owner = getOwner();
		List<LivingEntity> targets = world.getEntitiesOfClass(
				LivingEntity.class,
				area,
				entity -> !hitIds.contains(entity.getId())
						&& EclipseScytheSlash.canHit(owner, entity)
						&& isAhead(start, entity)
						&& isExposed(world, start, entity)
		);
		targets.sort(Comparator.comparingDouble(entity -> entity.distanceToSqr(start)));
		for (LivingEntity target : targets) {
			if (pierceLeft <= 0) {
				return;
			}
			hitIds.add(target.getId());
			pierceLeft--;
			strike(world, target, owner);
		}
	}

	private boolean isAhead(Vec3 start, LivingEntity entity) {
		return entity.getBoundingBox().getCenter().subtract(start).dot(getDeltaMovement()) >= 0.0D;
	}

	private boolean isExposed(ServerLevel world, Vec3 start, LivingEntity entity) {
		return world.clip(new ClipContext(
				start,
				entity.getBoundingBox().getCenter(),
				ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE,
				this
		)).getType() == HitResult.Type.MISS;
	}

	private void strike(ServerLevel world, LivingEntity target, Entity owner) {
		// 근접 공격 직후의 무적 시간에 참격 피해가 묻히지 않게 합니다.
		target.invulnerableTime = 0;
		target.hurt(damageSources().indirectMagic(this, owner), damage);
		target.addEffect(new MobEffectInstance(MobEffects.WITHER, EclipseScytheRules.SLASH_WITHER_TICKS, 0), owner);
		double y = target.getY(0.5D);
		world.sendParticles(ParticleTypes.WITCH, target.getX(), y, target.getZ(), 14, 0.35D, 0.4D, 0.35D, 0.1D);
		world.sendParticles(ParticleTypes.SMOKE, target.getX(), y, target.getZ(), 8, 0.25D, 0.3D, 0.25D, 0.03D);
	}

	private void spawnTrail(ServerLevel world, Vec3 center, Vec3 velocity) {
		double yaw = Math.toRadians(getYRot());
		double halfWidth = slashWidth() / 2.0D;
		Vec3 side = new Vec3(Math.cos(yaw), 0.0D, Math.sin(yaw));
		Vec3 back = velocity.normalize().scale(-0.8D);
		for (int i = -4; i <= 4; i++) {
			double offset = i / 4.0D;
			Vec3 point = center.add(side.scale(offset * halfWidth)).add(back.scale(offset * offset));
			world.sendParticles(ParticleTypes.WITCH, point.x, point.y, point.z, 1, 0.04D, 0.04D, 0.04D, 0.0D);
			if (i % 2 == 0) {
				world.sendParticles(ParticleTypes.SMOKE, point.x, point.y, point.z, 1, 0.03D, 0.03D, 0.03D, 0.0D);
			}
		}
	}
}
