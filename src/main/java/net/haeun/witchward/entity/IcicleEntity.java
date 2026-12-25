package net.haeun.witchward.entity;

import net.haeun.witchward.registry.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/**
 * 극야의 군주가 쏘는 고드름입니다.
 */
public class IcicleEntity extends ThrownItemEntity {
	private static final float DAMAGE = 7.0F;

	/**
	 * 타입과 월드로 고드름을 만듭니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public IcicleEntity(EntityType<? extends IcicleEntity> type, World world) {
		super(type, world);
	}

	/**
	 * 발사한 몹의 고드름을 만듭니다.
	 *
	 * @param world 월드
	 * @param owner 발사한 몹
	 */
	public IcicleEntity(World world, LivingEntity owner) {
		super(ModEntities.ICICLE, owner, world);
	}

	@Override
	protected Item getDefaultItem() {
		return Items.PRISMARINE_SHARD;
	}

	@Override
	protected boolean canHit(Entity entity) {
		return super.canHit(entity) && !(entity instanceof BiomeBossEntity);
	}

	@Override
	protected void onEntityHit(EntityHitResult hit) {
		super.onEntityHit(hit);
		LivingEntity owner = getOwner() instanceof LivingEntity living ? living : null;
		Entity target = hit.getEntity();
		if (target.damage(getDamageSources().mobProjectile(this, owner), DAMAGE) && target instanceof LivingEntity living) {
			living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1), owner);
			living.setFrozenTicks(Math.min(300, living.getFrozenTicks() + 60));
		}
	}

	@Override
	protected void onCollision(HitResult hit) {
		super.onCollision(hit);
		if (getWorld() instanceof ServerWorld world) {
			world.spawnParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 10, 0.2D, 0.2D, 0.2D, 0.05D);
			discard();
		}
	}

	@Override
	protected float getGravity() {
		return 0.02F;
	}
}
