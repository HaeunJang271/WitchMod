package net.haeun.witchward.recall;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

/**
 * 귀환 등불 ItemStack NBT를 읽고 씁니다.
 */
public final class RecallLanternData {
	private RecallLanternData() {
	}

	/**
	 * 결계석 또는 제단 좌표를 등불에 저장합니다.
	 *
	 * @param stack 등불
	 * @param dimension 차원 ID
	 * @param pos 블록 좌표
	 * @param name 등록 이름
	 */
	public static void bind(ItemStack stack, String dimension, BlockPos pos, String name) {
		NbtCompound nbt = stack.getOrCreateNbt();
		nbt.putString(RecallLanternRules.DIMENSION_KEY, dimension);
		nbt.putInt(RecallLanternRules.X_KEY, pos.getX());
		nbt.putInt(RecallLanternRules.Y_KEY, pos.getY());
		nbt.putInt(RecallLanternRules.Z_KEY, pos.getZ());
		nbt.putString(RecallLanternRules.NAME_KEY, name);
	}

	/**
	 * 귀속 정보가 있는지 확인합니다.
	 *
	 * @param stack 등불
	 * @return 차원이 저장되어 있으면 true
	 */
	public static boolean isBound(ItemStack stack) {
		NbtCompound nbt = stack.getNbt();
		return nbt != null && nbt.contains(RecallLanternRules.DIMENSION_KEY);
	}

	/**
	 * 저장된 차원을 반환합니다.
	 *
	 * @param stack 등불
	 * @return 차원 ID, 없으면 빈 문자열
	 */
	public static String dimension(ItemStack stack) {
		NbtCompound nbt = stack.getNbt();
		return nbt == null ? "" : nbt.getString(RecallLanternRules.DIMENSION_KEY);
	}

	/**
	 * 저장된 블록 좌표를 반환합니다.
	 *
	 * @param stack 등불
	 * @return 귀속 좌표
	 */
	public static BlockPos pos(ItemStack stack) {
		NbtCompound nbt = stack.getNbt();
		if (nbt == null) {
			return BlockPos.ORIGIN;
		}
		return new BlockPos(
				nbt.getInt(RecallLanternRules.X_KEY),
				nbt.getInt(RecallLanternRules.Y_KEY),
				nbt.getInt(RecallLanternRules.Z_KEY)
		);
	}

	/**
	 * 저장된 등록 이름을 반환합니다.
	 *
	 * @param stack 등불
	 * @return 이름, 없으면 빈 문자열
	 */
	public static String name(ItemStack stack) {
		NbtCompound nbt = stack.getNbt();
		return nbt == null ? "" : nbt.getString(RecallLanternRules.NAME_KEY);
	}
}
