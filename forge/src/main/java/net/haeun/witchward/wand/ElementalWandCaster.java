package net.haeun.witchward.wand;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.item.ElementType;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.vfx.WitchVfxWand;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 지팡이 원소 전환, 파편 소모, 주문 시전을 처리합니다.
 */
public final class ElementalWandCaster {
	private ElementalWandCaster() {
	}

	/**
	 * 스택에 저장된 원소를 읽습니다.
	 *
	 * @param stack 지팡이
	 * @return 원소
	 */
	public static ElementType read(ItemStack stack) {
		if (stack == null || !stack.hasTag()) {
			return ElementType.FIRE;
		}
		return ElementType.fromWandKey(stack.getTag().getString(ElementalWandRules.NBT_KEY));
	}

	/**
	 * 다음 원소로 바꾸고 액션바에 알립니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 * @param stack 지팡이
	 * @return 바뀐 원소
	 */
	public static ElementType cycle(ServerLevel world, Player player, ItemStack stack) {
		ElementType next = read(stack).next();
		stack.getOrCreateTag().putString(ElementalWandRules.NBT_KEY, next.wandKey());
		announce(player, next);
		WitchVfxWand.playCycle(world, player, next);
		WitchWardMod.LOGGER.info("Player {} switched wand element to {}", player.getName().getString(), next.wandKey());
		return next;
	}

	/**
	 * 파편을 소모하고 현재 원소 주문을 시전합니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 * @param stack 지팡이
	 * @param wand 지팡이 아이템
	 * @return 시전에 성공하면 true
	 */
	public static boolean cast(ServerLevel world, Player player, ItemStack stack, Item wand) {
		ElementType element = read(stack);
		if (player.getCooldowns().isOnCooldown(wand)) {
			return false;
		}
		if (!player.getAbilities().instabuild && !consumeShard(player, shardOf(element))) {
			player.displayClientMessage(Component.translatable("message.witch_ward.wand.no_shard", nameOf(element)), true);
			WitchWardMod.LOGGER.info("Player {} lacked {} shard for wand cast", player.getName().getString(), element.wandKey());
			return false;
		}
		boolean fullMoon = MoonPhaseHelper.isFullMoonNight(world);
		if (!ElementalWandSpells.cast(world, player, element, fullMoon)) {
			if (!player.getAbilities().instabuild) {
				player.getInventory().placeItemBackInInventory(new ItemStack(shardOf(element)));
			}
			player.displayClientMessage(Component.translatable("message.witch_ward.wand.no_target"), true);
			return false;
		}
		player.getCooldowns().addCooldown(wand, ElementalWandRules.cooldownTicks(element, fullMoon));
		announce(player, element);
		return true;
	}

	private static boolean consumeShard(Player player, Item shard) {
		Inventory inventory = player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack.is(shard) && !stack.isEmpty()) {
				stack.shrink(1);
				return true;
			}
		}
		return false;
	}

	private static Item shardOf(ElementType element) {
		return switch (element) {
			case WATER -> ModItems.WATER_SHARD;
			case AIR -> ModItems.AIR_SHARD;
			case EARTH -> ModItems.EARTH_SHARD;
			case FIRE -> ModItems.FIRE_SHARD;
		};
	}

	private static void announce(Player player, ElementType element) {
		player.displayClientMessage(
				Component.translatable("message.witch_ward.wand.element", nameOf(element)).withStyle(colorOf(element)),
				true
		);
	}

	private static Component nameOf(ElementType element) {
		return Component.translatable("element.witch_ward." + element.wandKey());
	}

	private static ChatFormatting colorOf(ElementType element) {
		return switch (element) {
			case WATER -> ChatFormatting.AQUA;
			case AIR -> ChatFormatting.WHITE;
			case EARTH -> ChatFormatting.GREEN;
			case FIRE -> ChatFormatting.GOLD;
		};
	}
}
