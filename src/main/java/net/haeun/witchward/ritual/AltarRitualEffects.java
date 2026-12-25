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
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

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
	public static boolean chargeNearestWard(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
		BlockPos wardPos = WardStoneTracker.getInstance().findNearestStone(world, pos, WARD_RITUAL_RADIUS);
		if (wardPos == null) {
			WitchWardMod.LOGGER.info("Ward recharge ritual failed because no ward stone was nearby");
			player.sendMessage(net.minecraft.text.Text.translatable("message.witch_ward.ritual.no_ward"), true);
			return false;
		}
		BlockEntity blockEntity = world.getBlockEntity(wardPos);
		if (!(blockEntity instanceof WardStoneBlockEntity wardStone)) {
			return false;
		}
		wardStone.setEnergy(WardConstants.MAX_ENERGY);
		applyToNearbyPlayers(world, pos, StatusEffects.REGENERATION, REGEN_TICKS);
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
	public static boolean purifyNight(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
		for (ServerPlayerEntity nearby : world.getPlayers()) {
			if (nearby.squaredDistanceTo(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D)
					> PLAYER_EFFECT_RADIUS * PLAYER_EFFECT_RADIUS) {
				continue;
			}
			clearHarmfulEffects(nearby);
			nearby.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, NIGHT_VISION_TICKS, 0, false, true, true));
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
	public static boolean craftRuneStone(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
		player.getInventory().offerOrDrop(new ItemStack(ModItems.RUNE_STONE));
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
	public static boolean craftTarotDeck(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
		player.getInventory().offerOrDrop(new ItemStack(ModItems.TAROT_DECK));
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
	public static boolean craftWitchBroom(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
		ItemStack stack = new ItemStack(ModItems.WITCH_BROOM);
		stack.getOrCreateNbt().putInt(BroomFuel.NBT_KEY, BroomFuel.DEFAULT);
		player.getInventory().offerOrDrop(stack);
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
	public static boolean craftNyxCharm(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
		player.getInventory().offerOrDrop(new ItemStack(ModItems.NYX_CHARM));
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
	public static boolean craftGreaterWand(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
		player.getInventory().offerOrDrop(new ItemStack(ModItems.GREATER_ELEMENTAL_WAND));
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
	public static boolean purifyMoonlight(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
		BlockPos wardPos = WardStoneTracker.getInstance().findNearestStone(world, pos, WARD_RITUAL_RADIUS);
		if (wardPos == null) {
			WitchWardMod.LOGGER.info("Moonlight purify ritual failed because no ward stone was nearby");
			player.sendMessage(net.minecraft.text.Text.translatable("message.witch_ward.ritual.no_ward"), true);
			return false;
		}
		BlockEntity blockEntity = world.getBlockEntity(wardPos);
		if (!(blockEntity instanceof WardStoneBlockEntity wardStone)) {
			return false;
		}
		wardStone.setEnergy(WardEnergy.add(wardStone.getEnergy(), 50));
		applyToNearbyPlayers(world, pos, StatusEffects.REGENERATION, 200);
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
	public static boolean extractEssence(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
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
	public static boolean calmAnomaly(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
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
	public static boolean cycleElement(ServerWorld world, BlockPos pos, ServerPlayerEntity player) {
		giveRandomShard(world, player);
		return true;
	}

	private static void giveRandomShard(ServerWorld world, ServerPlayerEntity player) {
		Item[] shards = {ModItems.FIRE_SHARD, ModItems.WATER_SHARD, ModItems.AIR_SHARD, ModItems.EARTH_SHARD};
		Item shard = shards[world.random.nextInt(shards.length)];
		player.getInventory().offerOrDrop(new ItemStack(shard));
	}

	private static void applyToNearbyPlayers(ServerWorld world, BlockPos pos, StatusEffect effect, int duration) {
		for (ServerPlayerEntity nearby : world.getPlayers()) {
			if (nearby.squaredDistanceTo(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D)
					<= PLAYER_EFFECT_RADIUS * PLAYER_EFFECT_RADIUS) {
				nearby.addStatusEffect(new StatusEffectInstance(effect, duration, 0, false, true, true));
			}
		}
	}

	private static void clearHarmfulEffects(ServerPlayerEntity player) {
		player.getStatusEffects().stream()
				.map(StatusEffectInstance::getEffectType)
				.filter(effect -> effect.getCategory() == StatusEffectCategory.HARMFUL)
				.toList()
				.forEach(player::removeStatusEffect);
	}
}
