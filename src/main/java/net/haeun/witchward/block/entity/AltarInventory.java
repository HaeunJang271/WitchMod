package net.haeun.witchward.block.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.collection.DefaultedList;

/**
 * 제단의 4칸 공물 인벤토리입니다.
 */
public final class AltarInventory {
	public static final int SIZE = 4;

	private final DefaultedList<ItemStack> stacks = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
	private int lastFilledSlot = -1;

	/**
	 * 빈 슬롯에 아이템 1개를 넣습니다.
	 *
	 * @param stack 넣을 아이템
	 * @return 성공하면 true
	 */
	public boolean insertOne(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}
		for (int i = 0; i < SIZE; i++) {
			if (stacks.get(i).isEmpty()) {
				ItemStack placed = stack.copy();
				placed.setCount(1);
				stacks.set(i, placed);
				lastFilledSlot = i;
				return true;
			}
		}
		return false;
	}

	/**
	 * 마지막에 올린 아이템 1개를 꺼냅니다.
	 *
	 * @return 꺼낸 아이템, 없으면 EMPTY
	 */
	public ItemStack removeLast() {
		int slot = lastFilledSlot;
		if (slot < 0 || stacks.get(slot).isEmpty()) {
			slot = findLastFilledSlot();
		}
		if (slot < 0) {
			return ItemStack.EMPTY;
		}
		ItemStack removed = stacks.get(slot);
		stacks.set(slot, ItemStack.EMPTY);
		lastFilledSlot = findLastFilledSlot();
		return removed;
	}

	/**
	 * 현재 올려진 아이템 목록을 반환합니다.
	 *
	 * @return 비어 있지 않은 스택
	 */
	public List<ItemStack> getFilledStacks() {
		List<ItemStack> filled = new ArrayList<>();
		for (ItemStack stack : stacks) {
			if (!stack.isEmpty()) {
				filled.add(stack);
			}
		}
		return filled;
	}

	/**
	 * 현재 올려진 아이템 종류를 반환합니다.
	 *
	 * @return 아이템 목록
	 */
	public List<Item> getFilledItems() {
		List<Item> items = new ArrayList<>();
		for (ItemStack stack : getFilledStacks()) {
			items.add(stack.getItem());
		}
		return items;
	}

	/**
	 * 슬롯 스택을 반환합니다.
	 *
	 * @param slot 슬롯 번호
	 * @return 아이템 스택
	 */
	public ItemStack getStack(int slot) {
		return stacks.get(slot);
	}

	/**
	 * 지정한 아이템이 하나라도 있는지 확인합니다.
	 *
	 * @param item 찾을 아이템
	 * @return 있으면 true
	 */
	public boolean contains(Item item) {
		if (item == null) {
			return false;
		}
		for (ItemStack stack : stacks) {
			if (stack.isOf(item)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 지정한 아이템 1개를 소모합니다.
	 *
	 * @param item 소모할 아이템
	 * @return 소모했으면 true
	 */
	public boolean consumeOne(Item item) {
		if (item == null) {
			return false;
		}
		for (int i = 0; i < SIZE; i++) {
			if (stacks.get(i).isOf(item)) {
				stacks.set(i, ItemStack.EMPTY);
				if (lastFilledSlot == i) {
					lastFilledSlot = findLastFilledSlot();
				}
				return true;
			}
		}
		return false;
	}

	/**
	 * 모든 슬롯을 비웁니다.
	 */
	public void clear() {
		for (int i = 0; i < SIZE; i++) {
			stacks.set(i, ItemStack.EMPTY);
		}
		lastFilledSlot = -1;
	}

	/**
	 * 내부 스택 목록을 반환합니다.
	 *
	 * @return 드랍용 스택 목록
	 */
	public DefaultedList<ItemStack> getStacks() {
		return stacks;
	}

	/**
	 * NBT에 저장합니다.
	 *
	 * @param nbt 대상 NBT
	 */
	public void writeNbt(NbtCompound nbt) {
		NbtList list = new NbtList();
		for (int i = 0; i < SIZE; i++) {
			ItemStack stack = stacks.get(i);
			if (!stack.isEmpty()) {
				NbtCompound entry = new NbtCompound();
				entry.putByte("Slot", (byte) i);
				stack.writeNbt(entry);
				list.add(entry);
			}
		}
		nbt.put("Items", list);
		nbt.putInt("LastFilledSlot", lastFilledSlot);
	}

	/**
	 * NBT에서 복원합니다.
	 *
	 * @param nbt 저장된 NBT
	 */
	public void readNbt(NbtCompound nbt) {
		clear();
		NbtList list = nbt.getList("Items", 10);
		for (int i = 0; i < list.size(); i++) {
			NbtCompound entry = list.getCompound(i);
			int slot = entry.getByte("Slot") & 255;
			if (slot < SIZE) {
				stacks.set(slot, ItemStack.fromNbt(entry));
			}
		}
		lastFilledSlot = nbt.contains("LastFilledSlot") ? nbt.getInt("LastFilledSlot") : findLastFilledSlot();
	}

	private int findLastFilledSlot() {
		for (int i = SIZE - 1; i >= 0; i--) {
			if (!stacks.get(i).isEmpty()) {
				return i;
			}
		}
		return -1;
	}
}
