package net.haeun.witchward.gear;

import net.haeun.witchward.anomaly.AnomalyMobTags;
import net.haeun.witchward.night.NightRules;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * 마녀 장비 착용 여부를 읽고 플레이어 효과를 적용합니다.
 */
public final class WitchGearEffects {
	private WitchGearEffects() {
	}

	/**
	 * 모자를 착용했는지 확인합니다.
	 *
	 * @param player 플레이어
	 * @return 착용했으면 true
	 */
	public static boolean wearsHat(Player player) {
		return player != null && player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(ModItems.WITCH_HAT);
	}

	/**
	 * 망토를 착용했는지 확인합니다.
	 *
	 * @param player 플레이어
	 * @return 착용했으면 true
	 */
	public static boolean wearsCloak(Player player) {
		return player != null && player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(ModItems.WITCH_CLOAK);
	}

	/**
	 * 부츠를 착용했는지 확인합니다.
	 *
	 * @param player 플레이어
	 * @return 착용했으면 true
	 */
	public static boolean wearsBoots(Player player) {
		return player != null && player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET).is(ModItems.WITCH_BOOTS);
	}

	/**
	 * 세 부위를 모두 착용했는지 확인합니다.
	 *
	 * @param player 플레이어
	 * @return 풀세트이면 true
	 */
	public static boolean wearsFullSet(Player player) {
		return WitchGearRules.isFullSet(wearsHat(player), wearsCloak(player), wearsBoots(player));
	}

	/**
	 * 20틱마다 모자, 망토, 부츠 효과를 갱신합니다.
	 *
	 * @param player 플레이어
	 */
	public static void tick(Player player) {
		if (player == null || player.level().isClientSide || !WitchGearRules.shouldTick(player.tickCount)) {
			return;
		}
		boolean night = NightRules.isNight(player.level().getDayTime());
		if (WitchGearRules.grantsNightVision(wearsHat(player), night)) {
			player.addEffect(new MobEffectInstance(
					MobEffects.NIGHT_VISION,
					WitchGearRules.NIGHT_VISION_TICKS,
					0,
					true,
					false,
					true
			));
		}
		if (WitchGearRules.grantsNightSpeed(wearsBoots(player), night)) {
			player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, WitchGearRules.SPEED_TICKS, 0, true, false, true));
		}
		if (wearsCloak(player) && player.fallDistance > 2.0F) {
			player.addEffect(new MobEffectInstance(
					MobEffects.SLOW_FALLING,
					WitchGearRules.SLOW_FALLING_TICKS,
					0,
					true,
					false,
					true
			));
		}
		if (wearsBoots(player) && player.level() instanceof ServerLevel serverWorld) {
			sparkleNearbyIngredients(serverWorld, player);
		}
	}

	/**
	 * 모자 착용 여부에 따라 점술 쿨다운을 보정합니다.
	 *
	 * @param player 플레이어
	 * @param cooldownTicks 기본 쿨다운
	 * @return 보정된 쿨다운
	 */
	public static int divinationCooldown(Player player, int cooldownTicks) {
		return WitchGearRules.divinationCooldown(cooldownTicks, wearsHat(player));
	}

	/**
	 * 망토 착용 여부에 따라 빗자루 연료 주기를 보정합니다.
	 *
	 * @param rider 탑승자
	 * @param baseInterval 기본 주기
	 * @return 보정된 주기
	 */
	public static int broomConsumeInterval(Entity rider, int baseInterval) {
		boolean cloak = rider instanceof Player player && wearsCloak(player);
		return WitchGearRules.broomConsumeInterval(baseInterval, cloak);
	}

	/**
	 * 결계석 주변 풀세트 여부로 충전량을 보정합니다.
	 *
	 * @param world 월드
	 * @param pos 결계석 위치
	 * @param gain 원래 충전량
	 * @return 보정된 충전량
	 */
	public static int boostWardCharge(Level world, BlockPos pos, int gain) {
		return WitchGearRules.boostWardCharge(gain, hasFullSetNearby(world, pos));
	}

	/**
	 * 풀세트와 이변 몹 여부로 받는 피해를 보정합니다.
	 *
	 * @param player 플레이어
	 * @param source 피해 원인
	 * @param amount 원래 피해
	 * @return 보정된 피해
	 */
	public static float scaleIncomingDamage(Player player, DamageSource source, float amount) {
		boolean anomaly = source != null && (AnomalyMobTags.isAnomalyMob(source.getEntity()) || AnomalyMobTags.isAnomalyMob(source.getDirectEntity()));
		return WitchGearRules.anomalyDamage(amount, wearsFullSet(player), anomaly);
	}

	/**
	 * 망토 착용 시 낙하 거리를 줄입니다.
	 *
	 * @param player 플레이어
	 * @param fallDistance 원래 낙하 거리
	 * @return 보정된 낙하 거리
	 */
	public static float scaleFallDistance(Player player, float fallDistance) {
		return WitchGearRules.fallDistance(fallDistance, wearsCloak(player));
	}

	private static boolean hasFullSetNearby(Level world, BlockPos pos) {
		if (!(world instanceof ServerLevel serverWorld) || pos == null) {
			return false;
		}
		double cx = pos.getX() + 0.5D;
		double cy = pos.getY() + 0.5D;
		double cz = pos.getZ() + 0.5D;
		double maxSq = (double) WitchGearRules.WARD_RADIUS * (double) WitchGearRules.WARD_RADIUS;
		for (ServerPlayer player : serverWorld.players()) {
			if (player.distanceToSqr(cx, cy, cz) <= maxSq && wearsFullSet(player)) {
				return true;
			}
		}
		return false;
	}

	private static void sparkleNearbyIngredients(ServerLevel world, Player player) {
		AABB box = player.getBoundingBox().inflate(WitchGearRules.INGREDIENT_RADIUS);
		for (ItemEntity item : world.getEntitiesOfClass(ItemEntity.class, box, WitchGearEffects::isTrackedIngredient)) {
			world.sendParticles(ParticleTypes.END_ROD, item.getX(), item.getY() + 0.2D, item.getZ(), 2, 0.1D, 0.1D, 0.1D, 0.0D);
		}
	}

	private static boolean isTrackedIngredient(ItemEntity entity) {
		ItemStack stack = entity.getItem();
		return stack.is(ModItems.NIGHT_HERB) || stack.is(ModItems.MOON_DEW);
	}
}
