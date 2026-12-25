package net.haeun.witchward.wand;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.ability.AbilityCooldowns;
import net.haeun.witchward.item.ElementType;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.vfx.WitchVfxWand;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * 지팡이 원소 전환, 파편 소모, 주문과 궁극기 시전을 처리합니다.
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
		if (stack == null || !stack.hasNbt()) {
			return ElementType.FIRE;
		}
		return ElementType.fromWandKey(stack.getNbt().getString(ElementalWandRules.NBT_KEY));
	}

	/**
	 * 다음 원소로 바꾸고 액션바에 알립니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 * @param stack 지팡이
	 * @return 바뀐 원소
	 */
	public static ElementType cycle(ServerWorld world, PlayerEntity player, ItemStack stack) {
		ElementType next = read(stack).next();
		stack.getOrCreateNbt().putString(ElementalWandRules.NBT_KEY, next.wandKey());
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
	 * @param tier 지팡이 등급
	 * @return 시전에 성공하면 true
	 */
	public static boolean cast(ServerWorld world, PlayerEntity player, ItemStack stack, Item wand, WandTier tier) {
		ElementType element = read(stack);
		if (player.getItemCooldownManager().isCoolingDown(wand)) {
			return false;
		}
		if (!payShard(player, element)) {
			return false;
		}
		boolean fullMoon = MoonPhaseHelper.isFullMoonNight(world);
		if (!ElementalWandSpells.cast(world, player, element, fullMoon, tier)) {
			if (!player.isCreative()) {
				player.getInventory().offerOrDrop(new ItemStack(shardOf(element)));
			}
			player.sendMessage(Text.translatable("message.witch_ward.wand.no_target"), true);
			return false;
		}
		player.getItemCooldownManager().set(wand, ElementalWandRules.cooldownTicks(element, fullMoon, tier));
		if (tier == WandTier.GREATER) {
			WitchVfxWand.playMagicCircle(world, player, element, WitchVfxWand.CAST_CIRCLE_RADIUS, tier);
		}
		announce(player, element);
		return true;
	}

	/**
	 * 파편을 소모하고 현재 원소의 궁극기를 발동합니다. 단타와 별도의 쿨다운을 씁니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 * @param stack 지팡이
	 * @param tier 지팡이 등급
	 * @return 발동에 성공하면 true
	 */
	public static boolean castUltimate(ServerWorld world, PlayerEntity player, ItemStack stack, WandTier tier) {
		ElementType element = read(stack);
		int remaining = AbilityCooldowns.WAND_ULTIMATE.remaining(player.getUuid(), world.getTime());
		if (remaining > 0) {
			player.sendMessage(Text.translatable("message.witch_ward.wand.ultimate_cooldown", AbilityCooldowns.seconds(remaining)), true);
			return false;
		}
		if (!payShard(player, element)) {
			return false;
		}
		ElementalWandUltimates.cast(world, player, element, MoonPhaseHelper.isFullMoonNight(world), tier);
		AbilityCooldowns.WAND_ULTIMATE.start(player.getUuid(), world.getTime(), tier.cooldown(ElementalWandRules.ULTIMATE_COOLDOWN));
		player.sendMessage(ultimateName(element).copy().formatted(colorOf(element), Formatting.BOLD), true);
		return true;
	}

	/**
	 * 원소별 궁극기 이름을 반환합니다.
	 *
	 * @param element 원소
	 * @return 궁극기 이름
	 */
	public static Text ultimateName(ElementType element) {
		return Text.translatable("ultimate.witch_ward." + element.wandKey());
	}

	private static boolean payShard(PlayerEntity player, ElementType element) {
		if (player.isCreative() || consumeShard(player, shardOf(element))) {
			return true;
		}
		player.sendMessage(Text.translatable("message.witch_ward.wand.no_shard", nameOf(element)), true);
		WitchWardMod.LOGGER.debug("Player {} lacked {} shard for wand cast", player.getName().getString(), element.wandKey());
		return false;
	}

	private static boolean consumeShard(PlayerEntity player, Item shard) {
		PlayerInventory inventory = player.getInventory();
		for (int slot = 0; slot < inventory.size(); slot++) {
			ItemStack stack = inventory.getStack(slot);
			if (stack.isOf(shard) && !stack.isEmpty()) {
				stack.decrement(1);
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

	private static void announce(PlayerEntity player, ElementType element) {
		player.sendMessage(
				Text.translatable("message.witch_ward.wand.element", nameOf(element)).formatted(colorOf(element)),
				true
		);
	}

	private static Text nameOf(ElementType element) {
		return Text.translatable("element.witch_ward." + element.wandKey());
	}

	private static Formatting colorOf(ElementType element) {
		return switch (element) {
			case WATER -> Formatting.AQUA;
			case AIR -> Formatting.WHITE;
			case EARTH -> Formatting.GREEN;
			case FIRE -> Formatting.GOLD;
		};
	}
}
