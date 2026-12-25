package net.haeun.witchward.ritual;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.anomaly.AnomalyCalm;
import net.haeun.witchward.block.entity.WardStoneBlockEntity;
import net.haeun.witchward.broom.BroomFuel;
import net.haeun.witchward.night.NightConsumableRules;
import net.haeun.witchward.registry.ModItems;
import net.haeun.witchward.ward.WardConstants;
import net.haeun.witchward.ward.WardEnergy;
import net.haeun.witchward.ward.WardStoneTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * 기본 의식 3종의 실제 효과입니다.
 */
public final class AltarRitualEffects {
	public static final int WARD_RITUAL_RADIUS = 16;
	public static final int PLAYER_EFFECT_RADIUS = 16;
	public static final int REGEN_TICKS = 300;
	public static final int NIGHT_VISION_TICKS = 3600;

	private AltarRitualEffects() {
	}

	/**
	 * 가까운 결계석을 완전 충전하고 주변 플레이어에게 재생을 부여합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 제단 위치
	 * @param player 플레이어
	 * @return 결계석을 찾으면 true
	 */
	public static boolean chargeNearestWard(ServerLevel world, BlockPos pos, ServerPlayer player) {
		BlockPos wardPos = WardStoneTracker.getInstance().findNearestStone(world, pos, WARD_RITUAL_RADIUS);
		if (wardPos == null) {
			WitchWardMod.LOGGER.info("Ward recharge ritual failed because no ward stone was nearby");
			player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.witch_ward.ritual.no_ward"), true);
			return false;
		}
		BlockEntity blockEntity = world.getBlockEntity(wardPos);
		if (!(blockEntity instanceof WardStoneBlockEntity wardStone)) {
			return false;
		}
		wardStone.setEnergy(WardConstants.MAX_ENERGY);
		applyToNearbyPlayers(world, pos, MobEffects.REGENERATION, REGEN_TICKS);
		return true;
	}

	/**
	 * 주변 플레이어의 해로운 효과를 제거하고 야간 투시를 부여합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 제단 위치
	 * @param player 플레이어
	 * @return 항상 true
	 */
	public static boolean purifyNight(ServerLevel world, BlockPos pos, ServerPlayer player) {
		for (ServerPlayer nearby : world.players()) {
			if (nearby.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D)
					> PLAYER_EFFECT_RADIUS * PLAYER_EFFECT_RADIUS) {
				continue;
			}
			clearHarmfulEffects(nearby);
			nearby.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION_TICKS, 0, false, true, true));
		}
		return true;
	}

	/**
	 * 룬 스톤 1개를 플레이어에게 지급합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 제단 위치
	 * @param player 플레이어
	 * @return 항상 true
	 */
	public static boolean craftRuneStone(ServerLevel world, BlockPos pos, ServerPlayer player) {
		player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.RUNE_STONE));
		return true;
	}

	/**
	 * 타로 덱 1개를 플레이어에게 지급합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 제단 위치
	 * @param player 플레이어
	 * @return 항상 true
	 */
	public static boolean craftTarotDeck(ServerLevel world, BlockPos pos, ServerPlayer player) {
		player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.TAROT_DECK));
		return true;
	}

	/**
	 * 기본 연료가 담긴 비행 빗자루 1개를 플레이어에게 지급합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 제단 위치
	 * @param player 플레이어
	 * @return 항상 true
	 */
	public static boolean craftWitchBroom(ServerLevel world, BlockPos pos, ServerPlayer player) {
		ItemStack stack = new ItemStack(ModItems.WITCH_BROOM);
		stack.getOrCreateTag().putInt(BroomFuel.NBT_KEY, BroomFuel.DEFAULT);
		player.getInventory().placeItemBackInInventory(stack);
		return true;
	}

	/**
	 * 닉스의 부적 1개를 플레이어에게 지급합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 제단 위치
	 * @param player 플레이어
	 * @return 항상 true
	 */
	public static boolean craftNyxCharm(ServerLevel world, BlockPos pos, ServerPlayer player) {
		player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.NYX_CHARM));
		return true;
	}

	/**
	 * 원소 지팡이를 강화 원소 지팡이로 바꿔 지급합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 제단 위치
	 * @param player 플레이어
	 * @return 항상 true
	 */
	public static boolean craftGreaterWand(ServerLevel world, BlockPos pos, ServerPlayer player) {
		player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.GREATER_ELEMENTAL_WAND));
		return true;
	}

	/**
	 * 달빛 정화수로 가까운 결계석을 충전하고 주변 플레이어에게 재생을 부여합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 제단 위치
	 * @param player 플레이어
	 * @return 결계석을 찾으면 true
	 */
	public static boolean purifyMoonlight(ServerLevel world, BlockPos pos, ServerPlayer player) {
		BlockPos wardPos = WardStoneTracker.getInstance().findNearestStone(world, pos, WARD_RITUAL_RADIUS);
		if (wardPos == null) {
			WitchWardMod.LOGGER.info("Moonlight purify ritual failed because no ward stone was nearby");
			player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.witch_ward.ritual.no_ward"), true);
			return false;
		}
		BlockEntity blockEntity = world.getBlockEntity(wardPos);
		if (!(blockEntity instanceof WardStoneBlockEntity wardStone)) {
			return false;
		}
		wardStone.setEnergy(WardEnergy.add(wardStone.getEnergy(), 50));
		applyToNearbyPlayers(world, pos, MobEffects.REGENERATION, 200);
		return true;
	}

	/**
	 * 밤 재료로 랜덤 원소 파편 3개를 지급합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 제단 위치
	 * @param player 플레이어
	 * @return 항상 true
	 */
	public static boolean extractEssence(ServerLevel world, BlockPos pos, ServerPlayer player) {
		for (int i = 0; i < NightConsumableRules.ESSENCE_SHARD_COUNT; i++) {
			giveRandomShard(world, player);
		}
		WitchWardMod.LOGGER.info("Extracted {} element shards for {}", NightConsumableRules.ESSENCE_SHARD_COUNT, player.getName().getString());
		return true;
	}

	/**
	 * 진행 중인 이변 몹을 발광과 나약함으로 진정시킵니다.
	 *
	 * @param world 서버 월드
	 * @param pos 제단 위치
	 * @param player 플레이어
	 * @return 이변이 진행 중이면 true
	 */
	public static boolean calmAnomaly(ServerLevel world, BlockPos pos, ServerPlayer player) {
		return AnomalyCalm.calm(world, player);
	}

	/**
	 * 랜덤 원소 파편 1개를 플레이어에게 지급합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 제단 위치
	 * @param player 플레이어
	 * @return 항상 true
	 */
	public static boolean cycleElement(ServerLevel world, BlockPos pos, ServerPlayer player) {
		giveRandomShard(world, player);
		return true;
	}

	private static void giveRandomShard(ServerLevel world, ServerPlayer player) {
		Item[] shards = {ModItems.FIRE_SHARD, ModItems.WATER_SHARD, ModItems.AIR_SHARD, ModItems.EARTH_SHARD};
		Item shard = shards[world.random.nextInt(shards.length)];
		player.getInventory().placeItemBackInInventory(new ItemStack(shard));
	}

	private static void applyToNearbyPlayers(ServerLevel world, BlockPos pos, MobEffect effect, int duration) {
		for (ServerPlayer nearby : world.players()) {
			if (nearby.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D)
					<= PLAYER_EFFECT_RADIUS * PLAYER_EFFECT_RADIUS) {
				nearby.addEffect(new MobEffectInstance(effect, duration, 0, false, true, true));
			}
		}
	}

	private static void clearHarmfulEffects(ServerPlayer player) {
		player.getActiveEffects().stream()
				.map(MobEffectInstance::getEffect)
				.filter(effect -> effect.getCategory() == MobEffectCategory.HARMFUL)
				.toList()
				.forEach(player::removeEffect);
	}
}
