package net.haeun.witchward.nyx;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.night.NightRules;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;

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
	public static void tick(ServerPlayerEntity player) {
		tickPulse(player);
		if (!NightRules.isNight(player.getWorld().getTimeOfDay()) || !hasCharm(player)) {
			return;
		}
		applyBlessing(player, StatusEffects.NIGHT_VISION);
		applyBlessing(player, StatusEffects.SPEED);
	}

	/**
	 * 부적 파동을 발동합니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 * @return 밤에 발동하면 true
	 */
	public static boolean pulse(ServerWorld world, ServerPlayerEntity player) {
		if (!NightRules.isNight(world.getTimeOfDay())) {
			player.sendMessage(net.minecraft.text.Text.translatable("message.witch_ward.nyx.day"), true);
			return false;
		}
		PULSE_TICKS.put(player.getUuid(), NightRules.NYX_PULSE_TICKS);
		clearNightHazards(player);
		knockbackMobs(world, player);
		world.spawnParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(), 24, 0.6D, 0.4D, 0.6D, 0.02D);
		world.spawnParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1.0D, player.getZ(), 18, 0.7D, 0.4D, 0.7D, 0.01D);
		world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0F, 0.7F);
		player.sendMessage(net.minecraft.text.Text.translatable("message.witch_ward.nyx.pulse"), true);
		WitchWardMod.LOGGER.info("Nyx pulse used by {}", player.getName().getString());
		return true;
	}

	/**
	 * 플레이어가 부적을 가지고 있는지 확인합니다.
	 *
	 * @param player 플레이어
	 * @return 인벤토리 또는 손에 있으면 true
	 */
	public static boolean hasCharm(ServerPlayerEntity player) {
		return player.getInventory().contains(new ItemStack(ModItems.NYX_CHARM))
				|| player.getOffHandStack().isOf(ModItems.NYX_CHARM)
				|| player.getMainHandStack().isOf(ModItems.NYX_CHARM);
	}

	private static void tickPulse(ServerPlayerEntity player) {
		Integer remaining = PULSE_TICKS.get(player.getUuid());
		if (remaining == null) {
			return;
		}
		if (remaining <= 1) {
			PULSE_TICKS.remove(player.getUuid());
			return;
		}
		PULSE_TICKS.put(player.getUuid(), remaining - 1);
		clearNightHazards(player);
	}

	private static void applyBlessing(ServerPlayerEntity player, net.minecraft.entity.effect.StatusEffect effect) {
		StatusEffectInstance current = player.getStatusEffect(effect);
		if (current != null && current.getDuration() > 220) {
			return;
		}
		player.addStatusEffect(new StatusEffectInstance(effect, NightRules.NYX_EFFECT_TICKS, 0, true, false, true));
	}

	private static void clearNightHazards(ServerPlayerEntity player) {
		player.removeStatusEffect(StatusEffects.DARKNESS);
		player.removeStatusEffect(StatusEffects.SLOWNESS);
		player.removeStatusEffect(StatusEffects.BLINDNESS);
	}

	private static void knockbackMobs(ServerWorld world, ServerPlayerEntity player) {
		Box box = player.getBoundingBox().expand(PULSE_RADIUS);
		for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class, box, living -> living instanceof MobEntity && living.isAlive())) {
			double dx = entity.getX() - player.getX();
			double dz = entity.getZ() - player.getZ();
			entity.takeKnockback(1.35D, -dx, -dz);
		}
	}
}
