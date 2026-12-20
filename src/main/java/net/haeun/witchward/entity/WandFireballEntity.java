package net.haeun.witchward.entity;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModEntities;
import net.haeun.witchward.wand.ElementalWandRules;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/**
 * 지형을 부수지 않는 원소 지팡이 화염 투사체입니다.
 */
public class WandFireballEntity extends SmallFireballEntity {
	private float damage = ElementalWandRules.FIRE_DAMAGE;
	private int fireSeconds = ElementalWandRules.FIRE_SECONDS;

	/**
	 * 타입과 월드로 화염 투사체를 만듭니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public WandFireballEntity(EntityType<? extends SmallFireballEntity> type, World world) {
		super(type, world);
	}

	/**
	 * 시전자를 기준으로 화염 투사체를 만듭니다.
	 *
	 * @param world 월드
	 * @param owner 시전자
	 */
	public WandFireballEntity(World world, LivingEntity owner) {
		this(ModEntities.WAND_FIREBALL, world);
		setOwner(owner);
		setPosition(owner.getX(), owner.getEyeY() - 0.1D, owner.getZ());
	}

	/**
	 * 적중 피해와 화상 시간을 설정합니다.
	 *
	 * @param damage 피해량
	 * @param fireSeconds 화상 초
	 */
	public void configure(float damage, int fireSeconds) {
		this.damage = Math.max(0.0F, damage);
		this.fireSeconds = Math.max(1, fireSeconds);
	}

	@Override
	protected void onEntityHit(EntityHitResult hitResult) {
		Entity hit = hitResult.getEntity();
		if (hit == getOwner() || !(hit instanceof LivingEntity living)) {
			return;
		}
		Entity owner = getOwner();
		living.damage(getDamageSources().fireball(this, owner), damage);
		living.setOnFireFor(fireSeconds);
		WitchWardMod.LOGGER.debug("Wand fireball hit {} for {}", living.getName().getString(), damage);
	}

	@Override
	protected void onBlockHit(BlockHitResult hitResult) {
		WitchWardMod.LOGGER.debug("Wand fireball hit block at {}", hitResult.getBlockPos());
	}

	@Override
	protected void onCollision(HitResult hitResult) {
		if (hitResult.getType() == HitResult.Type.ENTITY) {
			onEntityHit((EntityHitResult) hitResult);
		} else if (hitResult.getType() == HitResult.Type.BLOCK) {
			onBlockHit((BlockHitResult) hitResult);
		}
		if (!getWorld().isClient) {
			discard();
		}
	}
}
