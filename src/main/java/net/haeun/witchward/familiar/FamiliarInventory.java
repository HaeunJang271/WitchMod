package net.haeun.witchward.familiar;

import net.haeun.witchward.registry.ModItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

/**
 * 계약서와 달빛 이슬을 인벤토리에서 찾습니다.
 */
public final class FamiliarInventory {
	private FamiliarInventory() {
	}

	/**
	 * 계약서에 적힌 종류를 읽습니다.
	 *
	 * @param stack 계약서
	 * @return 선택된 종류
	 */
	public static FamiliarKind kindOf(ItemStack stack) {
		if (stack == null || !stack.hasNbt() || !stack.getNbt().contains(FamiliarRules.KIND_KEY)) {
			return FamiliarKind.CAT;
		}
		return FamiliarKind.fromId(stack.getNbt().getString(FamiliarRules.KIND_KEY));
	}

	/**
	 * 계약서에 종류를 적습니다.
	 *
	 * @param stack 계약서
	 * @param kind 종류
	 */
	public static void setKind(ItemStack stack, FamiliarKind kind) {
		stack.getOrCreateNbt().putString(FamiliarRules.KIND_KEY, kind.id());
	}

	/**
	 * 달빛 이슬이 있는지 확인합니다.
	 *
	 * @param player 플레이어
	 * @return 있으면 true
	 */
	public static boolean hasMoonDew(PlayerEntity player) {
		if (player.isCreative()) {
			return true;
		}
		return countMoonDew(player) > 0;
	}

	/**
	 * 재소환에 달빛 이슬 하나를 소모합니다.
	 *
	 * @param player 플레이어
	 * @return 소모했거나 크리에이티브면 true
	 */
	public static boolean consumeMoonDew(PlayerEntity player) {
		if (player.isCreative()) {
			return true;
		}
		PlayerInventory inventory = player.getInventory();
		for (int i = 0; i < inventory.size(); i++) {
			ItemStack stack = inventory.getStack(i);
			if (stack.isOf(ModItems.MOON_DEW)) {
				stack.decrement(1);
				return true;
			}
		}
		return false;
	}

	private static int countMoonDew(PlayerEntity player) {
		int count = 0;
		PlayerInventory inventory = player.getInventory();
		for (int i = 0; i < inventory.size(); i++) {
			ItemStack stack = inventory.getStack(i);
			if (stack.isOf(ModItems.MOON_DEW)) {
				count += stack.getCount();
			}
		}
		return count;
	}
}
