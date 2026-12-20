package net.haeun.witchward.vfx;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.item.ElementType;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * 원소 지팡이 전환과 주문 연출을 재생합니다.
 */
public final class WitchVfxWand {
	private WitchVfxWand() {
	}

	/**
	 * 원소 전환 차임과 현재 원소 입자를 재생합니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 * @param element 현재 원소
	 */
	public static void playCycle(ServerLevel world, Player player, ElementType element) {
		if (world == null || player == null) {
			WitchWardMod.LOGGER.warn("Skipped wand cycle vfx because world or player was null");
			return;
		}
		world.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.2F);
		world.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.1D, player.getZ(), 10, 0.25D, 0.3D, 0.25D, 0.2D);
		WitchWardMod.LOGGER.debug("Played wand cycle vfx for {}", element);
	}

	/**
	 * 시전한 원소에 맞는 소리와 입자를 재생합니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 * @param element 시전 원소
	 * @param focus 연출 중심
	 */
	public static void playCast(ServerLevel world, Player player, ElementType element, Vec3 focus) {
		if (world == null || player == null || focus == null) {
			WitchWardMod.LOGGER.warn("Skipped wand cast vfx because a required value was null");
			return;
		}
		ElementType safe = element == null ? ElementType.FIRE : element;
		switch (safe) {
			case FIRE -> {
				world.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.9F, 1.15F);
				world.sendParticles(ParticleTypes.FLAME, focus.x, focus.y, focus.z, 12, 0.15D, 0.15D, 0.15D, 0.02D);
			}
			case WATER -> {
				world.playSound(null, player.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 0.9F, 1.05F);
				world.sendParticles(ParticleTypes.SPLASH, focus.x, focus.y, focus.z, 28, 1.1D, 0.25D, 1.1D, 0.08D);
			}
			case AIR -> {
				world.playSound(null, player.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.8F, 1.35F);
				world.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.2D, player.getZ(), 18, 0.35D, 0.1D, 0.35D, 0.04D);
			}
			case EARTH -> {
				world.playSound(null, player.blockPosition(), SoundEvents.GRAVEL_BREAK, SoundSource.PLAYERS, 0.9F, 0.8F);
				world.sendParticles(
						new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()),
						focus.x,
						focus.y,
						focus.z,
						22,
						0.35D,
						0.1D,
						0.35D,
						0.08D
				);
			}
		}
		WitchWardMod.LOGGER.debug("Played wand cast vfx {}", safe.wandKey());
	}
}
