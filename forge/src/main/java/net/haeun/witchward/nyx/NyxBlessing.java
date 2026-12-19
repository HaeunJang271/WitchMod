package net.haeun.witchward.nyx;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.night.NightRules;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/**
 * 닉스의 부적 가호와 파동을 처리합니다.
 */
public final class NyxBlessing {
	private static final Map<UUID, Integer> PULSE_TICKS = new ConcurrentHashMap<>();
	private static final double PULSE_RADIUS = 6.0D;

	private NyxBlessing() {
	}

	/**
	 * 밤이면 인벤토리의 부적으로 야간투시와 신속을 유지합니다.
	 *
	 * @param player 플레이어
	 */
	public static void tick(ServerPlayer player) {
		tickPulse(player);
		if (!NightRules.isNight(player.level().getDayTime()) || !hasCharm(player)) {
			return;
		}
		applyBlessing(player, MobEffects.NIGHT_VISION);
		applyBlessing(player, MobEffects.MOVEMENT_SPEED);
	}

	/**
	 * 부적 파동을 발동합니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 * @return 밤에 발동하면 true
	 */
	public static boolean pulse(ServerLevel world, ServerPlayer player) {
		if (!NightRules.isNight(world.getDayTime())) {
			player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.witch_ward.nyx.day"), true);
			return false;
		}
		PULSE_TICKS.put(player.getUUID(), NightRules.NYX_PULSE_TICKS);
		clearNightHazards(player);
		knockbackMobs(world, player);
		world.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(), 24, 0.6D, 0.4D, 0.6D, 0.02D);
		world.sendParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1.0D, player.getZ(), 18, 0.7D, 0.4D, 0.7D, 0.01D);
		world.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 0.7F);
		player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.witch_ward.nyx.pulse"), true);
		WitchWardMod.LOGGER.info("Nyx pulse used by {}", player.getName().getString());
		return true;
	}

	/**
	 * 플레이어가 부적을 가지고 있는지 확인합니다.
	 *
	 * @param player 플레이어
	 * @return 인벤토리 또는 손에 있으면 true
	 */
	public static boolean hasCharm(ServerPlayer player) {
		return player.getInventory().contains(new ItemStack(ModItems.NYX_CHARM))
				|| player.getOffhandItem().is(ModItems.NYX_CHARM)
				|| player.getMainHandItem().is(ModItems.NYX_CHARM);
	}

	private static void tickPulse(ServerPlayer player) {
		Integer remaining = PULSE_TICKS.get(player.getUUID());
		if (remaining == null) {
			return;
		}
		if (remaining <= 1) {
			PULSE_TICKS.remove(player.getUUID());
			return;
		}
		PULSE_TICKS.put(player.getUUID(), remaining - 1);
		clearNightHazards(player);
	}

	private static void applyBlessing(ServerPlayer player, net.minecraft.world.effect.MobEffect effect) {
		MobEffectInstance current = player.getEffect(effect);
		if (current != null && current.getDuration() > 220) {
			return;
		}
		player.addEffect(new MobEffectInstance(effect, NightRules.NYX_EFFECT_TICKS, 0, true, false, true));
	}

	private static void clearNightHazards(ServerPlayer player) {
		player.removeEffect(MobEffects.DARKNESS);
		player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
		player.removeEffect(MobEffects.BLINDNESS);
	}

	private static void knockbackMobs(ServerLevel world, ServerPlayer player) {
		AABB box = player.getBoundingBox().inflate(PULSE_RADIUS);
		for (LivingEntity entity : world.getEntitiesOfClass(LivingEntity.class, box, living -> living instanceof Mob && living.isAlive())) {
			double dx = entity.getX() - player.getX();
			double dz = entity.getZ() - player.getZ();
			entity.knockback(1.35D, -dx, -dz);
		}
	}
}
