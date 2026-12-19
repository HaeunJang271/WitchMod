package net.haeun.witchward.entity;

import net.haeun.witchward.brew.PurifyingSplash;
import net.haeun.witchward.registry.ModEntities;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/**
 * 던져서 깨지는 정화 포션 엔티티입니다.
 */
public class PurifyingPotionEntity extends ThrowableItemProjectile {
	/**
	 * 타입과 월드로 포션 엔티티를 만듭니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public PurifyingPotionEntity(EntityType<? extends ThrowableItemProjectile> type, Level world) {
		super(type, world);
	}

	/**
	 * 던진 생물을 기준으로 포션 엔티티를 만듭니다.
	 *
	 * @param world 월드
	 * @param owner 던진 생물
	 */
	public PurifyingPotionEntity(Level world, LivingEntity owner) {
		super(ModEntities.PURIFYING_POTION, owner, world);
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.PURIFYING_POTION;
	}

	@Override
	protected void onHit(HitResult hitResult) {
		super.onHit(hitResult);
		if (!level().isClientSide) {
			LivingEntity attacker = getOwner() instanceof LivingEntity living ? living : null;
			PurifyingSplash.apply(level(), getX(), getY(), getZ(), attacker);
			discard();
		}
	}
}
