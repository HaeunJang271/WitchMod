package net.haeun.witchward.anomaly;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/**
 * 균열 수호자 처치 시 일식의 핵을 떨어뜨립니다.
 */
public final class AnomalyBossDrops {
	private AnomalyBossDrops() {
	}

	/**
	 * 보스가 죽으면 일식의 핵 1개를 확정 드롭합니다.
	 *
	 * @param entity 죽은 엔티티
	 */
	public static void onDeath(LivingEntity entity) {
		if (entity == null || !AnomalyBoss.isBoss(entity)) {
			return;
		}
		if (!(entity.level() instanceof ServerLevel world)) {
			WitchWardMod.LOGGER.warn("Skipped eclipse core drop outside a server world");
			return;
		}
		ItemStack drop = new ItemStack(ModItems.ECLIPSE_CORE);
		ItemEntity item = new ItemEntity(world, entity.getX(), entity.getY() + 0.4D, entity.getZ(), drop);
		item.setDefaultPickUpDelay();
		world.addFreshEntity(item);
		WitchWardMod.LOGGER.info("Dropped eclipse core from rift guardian at {}", entity.blockPosition());
	}
}
