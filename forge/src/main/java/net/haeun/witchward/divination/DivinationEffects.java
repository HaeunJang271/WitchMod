package net.haeun.witchward.divination;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.moon.MoonPhaseHelper;
import net.haeun.witchward.moon.MoonPhaseRules;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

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
	public static void apply(ServerPlayer player, MobEffect effect, int durationTicks) {
		player.addEffect(new MobEffectInstance(effect, durationTicks, 0, false, true, true));
	}

	/**
	 * 뽑힌 룬의 실제 효과를 적용합니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 * @param rune 룬
	 */
	public static void applyRune(ServerLevel world, ServerPlayer player, RuneType rune) {
		int duration = MoonPhaseRules.buffDuration(DivinationRules.RUNE_BUFF_TICKS, MoonPhaseHelper.isFullMoonNight(world));
		switch (rune.blessing()) {
			case LUCK_XP -> {
				apply(player, MobEffects.LUCK, duration);
				ExperienceOrb.award(world, player.position().add(0.0D, 0.4D, 0.0D), 5);
			}
			case STRENGTH -> apply(player, MobEffects.DAMAGE_BOOST, duration);
			case HEALTH_BOOST -> apply(player, MobEffects.HEALTH_BOOST, duration);
			case NIGHT_VISION, NIGHT_VISION_OMEN -> apply(player, MobEffects.NIGHT_VISION, duration);
			case SPEED -> apply(player, MobEffects.MOVEMENT_SPEED, duration);
			case FIRE_RESISTANCE -> apply(player, MobEffects.FIRE_RESISTANCE, duration);
			case LUCK -> apply(player, MobEffects.LUCK, duration);
			case REGENERATION -> apply(player, MobEffects.REGENERATION, duration);
			case RESISTANCE -> apply(player, MobEffects.DAMAGE_RESISTANCE, duration);
			case SLOW_FALLING -> apply(player, MobEffects.SLOW_FALLING, duration);
			case HASTE_REGEN -> {
				apply(player, MobEffects.DIG_SPEED, duration);
				apply(player, MobEffects.REGENERATION, duration);
			}
			case RESISTANCE_ABSORPTION -> {
				apply(player, MobEffects.DAMAGE_RESISTANCE, duration);
				apply(player, MobEffects.ABSORPTION, duration);
			}
			case WATER_BREATHING -> apply(player, MobEffects.WATER_BREATHING, duration);
			case HERO -> apply(player, MobEffects.HERO_OF_THE_VILLAGE, duration);
			case ABSORPTION -> apply(player, MobEffects.ABSORPTION, duration);
			case HASTE -> apply(player, MobEffects.DIG_SPEED, duration);
			case JUMP -> apply(player, MobEffects.JUMP, duration);
		}
		WitchWardMod.LOGGER.info("Applied rune {} to {}", rune.id(), player.getName().getString());
	}

	/**
	 * 타로 정방향 효과를 적용합니다.
	 *
	 * @param player 플레이어
	 * @param card 카드
	 */
	public static void applyUprightTarot(ServerPlayer player, TarotCard card) {
		int duration = MoonPhaseRules.buffDuration(
				DivinationRules.TAROT_BUFF_TICKS,
				MoonPhaseHelper.isFullMoonNight(player.level())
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
	public static void applyReversedTarot(ServerLevel world, ServerPlayer player, TarotCard card) {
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
	public static void dropRandomShard(ServerLevel world, ServerPlayer player) {
		Item[] shards = {ModItems.FIRE_SHARD, ModItems.WATER_SHARD, ModItems.AIR_SHARD, ModItems.EARTH_SHARD};
		Item shard = shards[world.random.nextInt(shards.length)];
		ItemStack stack = new ItemStack(shard);
		if (player.drop(stack, false) == null) {
			WitchWardMod.LOGGER.warn("Could not drop shard for {}, giving it directly", player.getName().getString());
			player.getInventory().placeItemBackInInventory(stack);
		}
	}

	/**
	 * 점술 연출용 위치를 반환합니다.
	 *
	 * @param player 플레이어
	 * @return 눈높이 근처 위치
	 */
	public static Vec3 effectPos(ServerPlayer player) {
		return player.position().add(0.0D, 1.2D, 0.0D);
	}

	private static MobEffect uprightEffect(TarotBlessing blessing) {
		return switch (blessing) {
			case SPEED -> MobEffects.MOVEMENT_SPEED;
			case STRENGTH -> MobEffects.DAMAGE_BOOST;
			case NIGHT_VISION -> MobEffects.NIGHT_VISION;
			case LUCK -> MobEffects.LUCK;
			case REGENERATION -> MobEffects.REGENERATION;
			case HERO -> MobEffects.HERO_OF_THE_VILLAGE;
			case HASTE -> MobEffects.DIG_SPEED;
			case RESISTANCE -> MobEffects.DAMAGE_RESISTANCE;
			case FIRE_RESISTANCE -> MobEffects.FIRE_RESISTANCE;
			case WATER_BREATHING -> MobEffects.WATER_BREATHING;
			case ABSORPTION -> MobEffects.ABSORPTION;
			case JUMP -> MobEffects.JUMP;
			case HEALTH_BOOST -> MobEffects.HEALTH_BOOST;
			case SLOW_FALLING -> MobEffects.SLOW_FALLING;
		};
	}

	private static MobEffect reversedEffect(TarotRisk risk) {
		return switch (risk) {
			case SLOWNESS -> MobEffects.MOVEMENT_SLOWDOWN;
			case NAUSEA -> MobEffects.CONFUSION;
			case DARKNESS -> MobEffects.DARKNESS;
			case WEAKNESS -> MobEffects.WEAKNESS;
			case HUNGER -> MobEffects.HUNGER;
			case MINING_FATIGUE -> MobEffects.DIG_SLOWDOWN;
			case UNLUCK -> MobEffects.UNLUCK;
		};
	}
}
