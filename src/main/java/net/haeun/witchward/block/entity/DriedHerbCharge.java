package net.haeun.witchward.block.entity;

import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.ward.WardConstants;
import net.haeun.witchward.ward.WardEnergy;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

/**
 * 말린 밤의 허브로 결계석을 충전합니다.
 */
public final class DriedHerbCharge {
	private DriedHerbCharge() {
	}

	/**
	 * 말린 허브 1개로 마력 25를 충전합니다.
	 *
	 * @param wardStone 결계석
	 * @param player 플레이어
	 * @param hand 사용한 손
	 * @return 처리했으면 true
	 */
	public static boolean tryCharge(WardStoneBlockEntity wardStone, PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (!stack.isOf(ModItems.DRIED_NIGHT_HERB)) {
			return false;
		}
		if (wardStone.getWorld() == null || wardStone.getWorld().isClient) {
			return true;
		}
		if (wardStone.getEnergy() >= WardConstants.MAX_ENERGY) {
			wardStone.showStatus(player);
			return true;
		}
		return wardStone.applyCharge(
				player,
				stack,
				WardEnergy.add(wardStone.getEnergy(), WardConstants.DRIED_HERB_ENERGY_GAIN)
		);
	}
}
