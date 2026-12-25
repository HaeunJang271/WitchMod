package net.haeun.witchward.entity;

import net.haeun.witchward.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 극야의 군주가 쏘는 고드름입니다.
 */
public class IcicleEntity extends ThrowableItemProjectile {
	private static final float DAMAGE = 7.0F;

	/**
	 * 타입과 월드로 고드름을 만듭니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public IcicleEntity(EntityType<? extends IcicleEntity> type, Level world) {
		super(type, world);
	}

	/**
	 * 발사한 몹의 고드름을 만듭니다.
	 *
	 * @param world 월드
	 * @param owner 발사한 몹
	 */
	public IcicleEntity(Level world, LivingEntity owner) {
		super(ModEntities.ICICLE, owner, world);
	}

	@Override
	protected Item getDefaultItem() {
		return Items.PRISMARINE_SHARD;
	}

	@Override
	protected boolean canHitEntity(Entity entity) {
		return super.canHitEntity(entity) && !(entity instanceof BiomeBossEntity);
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		super.onHitEntity(hit);
		LivingEntity owner = getOwner() instanceof LivingEntity living ? living : null;
		Entity target = hit.getEntity();
		if (target.hurt(damageSources().mobProjectile(this, owner), DAMAGE) && target instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), owner);
			living.setTicksFrozen(Math.min(300, living.getTicksFrozen() + 60));
		}
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);
		if (level() instanceof ServerLevel world) {
			world.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 10, 0.2D, 0.2D, 0.2D, 0.05D);
			discard();
		}
	}

	@Override
	protected float getGravity() {
		return 0.02F;
	}
}
