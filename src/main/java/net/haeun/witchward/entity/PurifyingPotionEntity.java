package net.haeun.witchward.entity;

import net.haeun.witchward.brew.PurifyingSplash;
import net.haeun.witchward.registry.ModEntities;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/**
 * 던져서 깨지는 정화 포션 엔티티입니다.
 */
public class PurifyingPotionEntity extends ThrownItemEntity {
	/**
	 * 타입과 월드로 포션 엔티티를 만듭니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public PurifyingPotionEntity(EntityType<? extends ThrownItemEntity> type, World world) {
		super(type, world);
	}

	/**
	 * 던진 생물을 기준으로 포션 엔티티를 만듭니다.
	 *
	 * @param world 월드
	 * @param owner 던진 생물
	 */
	public PurifyingPotionEntity(World world, LivingEntity owner) {
		super(ModEntities.PURIFYING_POTION, owner, world);
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.PURIFYING_POTION;
	}

	@Override
	protected void onCollision(HitResult hitResult) {
		super.onCollision(hitResult);
		if (!getWorld().isClient) {
			LivingEntity attacker = getOwner() instanceof LivingEntity living ? living : null;
			PurifyingSplash.apply(getWorld(), getX(), getY(), getZ(), attacker);
			discard();
		}
	}
}
