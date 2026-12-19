package net.haeun.witchward.brew;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 마법 가마솥의 물 단계와 재료를 보관합니다.
 */
public final class CauldronContents {
	private static final String DEW_KEY = "dew";
	private static final String INGREDIENTS_KEY = "ingredients";

	private int dewLevel;
	private final List<String> ingredients = new ArrayList<>();

	/**
	 * 현재 물 단계를 반환합니다.
	 *
	 * @return 0~3
	 */
	public int dewLevel() {
		return dewLevel;
	}

	/**
	 * 넣은 재료 경로를 반환합니다.
	 *
	 * @return 재료 목록
	 */
	public List<String> ingredients() {
		return List.copyOf(ingredients);
	}

	/**
	 * 달빛 이슬을 한 단계 채웁니다.
	 *
	 * @return 채웠으면 true
	 */
	public boolean fillDew() {
		if (!CauldronRules.canFillDew(dewLevel)) {
			return false;
		}
		dewLevel = CauldronRules.fillDew(dewLevel);
		return true;
	}

	/**
	 * 재료 하나를 넣습니다.
	 *
	 * @param itemId 아이템 경로
	 * @return 넣었으면 true
	 */
	public boolean insertIngredient(String itemId) {
		if (!CauldronRules.isIngredient(itemId) || !CauldronRules.canInsertIngredient(ingredients.size())) {
			return false;
		}
		ingredients.add(itemId);
		return true;
	}

	/**
	 * 추출에 성공하면 물 1단계와 재료를 비웁니다.
	 */
	public void consumeBrew() {
		dewLevel = CauldronRules.consumeDew(dewLevel);
		ingredients.clear();
	}

	/**
	 * 남은 재료를 아이템으로 꺼내고 내용을 비웁니다.
	 *
	 * @return 떨어뜨릴 재료
	 */
	public List<ItemStack> drainIngredients() {
		List<ItemStack> stacks = new ArrayList<>();
		for (String itemId : ingredients) {
			Item item = BuiltInRegistries.ITEM.get(new ResourceLocation("witch_ward", itemId));
			stacks.add(new ItemStack(item));
		}
		ingredients.clear();
		dewLevel = 0;
		return stacks;
	}

	/**
	 * NBT에 내용을 기록합니다.
	 *
	 * @param nbt 대상 NBT
	 */
	public void writeNbt(CompoundTag nbt) {
		nbt.putInt(DEW_KEY, dewLevel);
		ListTag list = new ListTag();
		for (String itemId : ingredients) {
			list.add(StringTag.valueOf(itemId));
		}
		nbt.put(INGREDIENTS_KEY, list);
	}

	/**
	 * NBT에서 내용을 읽습니다.
	 *
	 * @param nbt 원본 NBT
	 */
	public void readNbt(CompoundTag nbt) {
		dewLevel = Math.max(0, Math.min(CauldronRules.MAX_DEW, nbt.getInt(DEW_KEY)));
		ingredients.clear();
		ListTag list = nbt.getList(INGREDIENTS_KEY, Tag.TAG_STRING);
		for (int i = 0; i < list.size() && ingredients.size() < CauldronRules.MAX_INGREDIENTS; i++) {
			String itemId = list.getString(i);
			if (CauldronRules.isIngredient(itemId)) {
				ingredients.add(itemId);
			}
		}
	}
}
