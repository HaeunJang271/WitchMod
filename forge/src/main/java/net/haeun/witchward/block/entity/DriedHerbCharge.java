package net.haeun.witchward.block.entity;

import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.ward.WardConstants;
import net.haeun.witchward.ward.WardEnergy;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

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
	public static boolean tryCharge(WardStoneBlockEntity wardStone, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(ModItems.DRIED_NIGHT_HERB)) {
			return false;
		}
		if (wardStone.getLevel() == null || wardStone.getLevel().isClientSide) {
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
