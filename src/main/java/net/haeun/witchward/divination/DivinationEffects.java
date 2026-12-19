package net.haeun.witchward.divination;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.moon.MoonPhaseRules;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

/**
 * 룬과 타로가 공통으로 쓰는 버프, 경험치, 파편 지급입니다.
 */
public final class DivinationEffects {
	private DivinationEffects() {
	}

	/**
	 * 플레이어에게 상태 효과를 부여합니다.
	 *
	 * @param player 플레이어
	 * @param effect 효과
	 * @param durationTicks 지속 틱
	 */
	public static void apply(ServerPlayerEntity player, StatusEffect effect, int durationTicks) {
		player.addStatusEffect(new StatusEffectInstance(effect, durationTicks, 0, false, true, true));
	}

	/**
	 * 뽑힌 룬의 실제 효과를 적용합니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 * @param rune 룬
	 */
	public static void applyRune(ServerWorld world, ServerPlayerEntity player, RuneType rune) {
		int duration = MoonPhaseRules.buffDuration(DivinationRules.RUNE_BUFF_TICKS, MoonPhaseHelper.isFullMoonNight(world));
		switch (rune.blessing()) {
			case LUCK_XP -> {
				apply(player, StatusEffects.LUCK, duration);
				ExperienceOrbEntity.spawn(world, player.getPos().add(0.0D, 0.4D, 0.0D), 5);
			}
			case STRENGTH -> apply(player, StatusEffects.STRENGTH, duration);
			case HEALTH_BOOST -> apply(player, StatusEffects.HEALTH_BOOST, duration);
			case NIGHT_VISION, NIGHT_VISION_OMEN -> apply(player, StatusEffects.NIGHT_VISION, duration);
			case SPEED -> apply(player, StatusEffects.SPEED, duration);
			case FIRE_RESISTANCE -> apply(player, StatusEffects.FIRE_RESISTANCE, duration);
			case LUCK -> apply(player, StatusEffects.LUCK, duration);
			case REGENERATION -> apply(player, StatusEffects.REGENERATION, duration);
			case RESISTANCE -> apply(player, StatusEffects.RESISTANCE, duration);
			case SLOW_FALLING -> apply(player, StatusEffects.SLOW_FALLING, duration);
			case HASTE_REGEN -> {
				apply(player, StatusEffects.HASTE, duration);
				apply(player, StatusEffects.REGENERATION, duration);
			}
			case RESISTANCE_ABSORPTION -> {
				apply(player, StatusEffects.RESISTANCE, duration);
				apply(player, StatusEffects.ABSORPTION, duration);
			}
			case WATER_BREATHING -> apply(player, StatusEffects.WATER_BREATHING, duration);
			case HERO -> apply(player, StatusEffects.HERO_OF_THE_VILLAGE, duration);
			case ABSORPTION -> apply(player, StatusEffects.ABSORPTION, duration);
			case HASTE -> apply(player, StatusEffects.HASTE, duration);
			case JUMP -> apply(player, StatusEffects.JUMP_BOOST, duration);
		}
		WitchWardMod.LOGGER.info("Applied rune {} to {}", rune.id(), player.getName().getString());
	}

	/**
	 * 타로 정방향 효과를 적용합니다.
	 *
	 * @param player 플레이어
	 * @param card 카드
	 */
	public static void applyUprightTarot(ServerPlayerEntity player, TarotCard card) {
		int duration = MoonPhaseRules.buffDuration(
				DivinationRules.TAROT_BUFF_TICKS,
				MoonPhaseHelper.isFullMoonNight(player.getWorld())
		);
		apply(player, uprightEffect(card.blessing()), duration);
	}

	/**
	 * 타로 역방향의 짧은 리스크와 파편 보상을 적용합니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 * @param card 카드
	 */
	public static void applyReversedTarot(ServerWorld world, ServerPlayerEntity player, TarotCard card) {
		int duration = DivinationRules.reversedDurationTicks(world.random.nextInt(6));
		apply(player, reversedEffect(card.risk()), duration);
		dropRandomShard(world, player);
	}

	/**
	 * 랜덤 원소 파편 1개를 플레이어 위치에 떨어뜨립니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 */
	public static void dropRandomShard(ServerWorld world, ServerPlayerEntity player) {
		Item[] shards = {ModItems.FIRE_SHARD, ModItems.WATER_SHARD, ModItems.AIR_SHARD, ModItems.EARTH_SHARD};
		Item shard = shards[world.random.nextInt(shards.length)];
		ItemStack stack = new ItemStack(shard);
		if (player.dropItem(stack, false) == null) {
			WitchWardMod.LOGGER.warn("Could not drop shard for {}, giving it directly", player.getName().getString());
			player.getInventory().offerOrDrop(stack);
		}
	}

	/**
	 * 점술 연출용 위치를 반환합니다.
	 *
	 * @param player 플레이어
	 * @return 눈높이 근처 위치
	 */
	public static Vec3d effectPos(ServerPlayerEntity player) {
		return player.getPos().add(0.0D, 1.2D, 0.0D);
	}

	private static StatusEffect uprightEffect(TarotBlessing blessing) {
		return switch (blessing) {
			case SPEED -> StatusEffects.SPEED;
			case STRENGTH -> StatusEffects.STRENGTH;
			case NIGHT_VISION -> StatusEffects.NIGHT_VISION;
			case LUCK -> StatusEffects.LUCK;
			case REGENERATION -> StatusEffects.REGENERATION;
			case HERO -> StatusEffects.HERO_OF_THE_VILLAGE;
			case HASTE -> StatusEffects.HASTE;
			case RESISTANCE -> StatusEffects.RESISTANCE;
			case FIRE_RESISTANCE -> StatusEffects.FIRE_RESISTANCE;
			case WATER_BREATHING -> StatusEffects.WATER_BREATHING;
			case ABSORPTION -> StatusEffects.ABSORPTION;
			case JUMP -> StatusEffects.JUMP_BOOST;
			case HEALTH_BOOST -> StatusEffects.HEALTH_BOOST;
			case SLOW_FALLING -> StatusEffects.SLOW_FALLING;
		};
	}

	private static StatusEffect reversedEffect(TarotRisk risk) {
		return switch (risk) {
			case SLOWNESS -> StatusEffects.SLOWNESS;
			case NAUSEA -> StatusEffects.NAUSEA;
			case DARKNESS -> StatusEffects.DARKNESS;
			case WEAKNESS -> StatusEffects.WEAKNESS;
			case HUNGER -> StatusEffects.HUNGER;
			case MINING_FATIGUE -> StatusEffects.MINING_FATIGUE;
			case UNLUCK -> StatusEffects.UNLUCK;
		};
	}
}
