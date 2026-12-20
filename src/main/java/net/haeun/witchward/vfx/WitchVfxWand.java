package net.haeun.witchward.vfx;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.item.ElementType;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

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
	public static void playCycle(ServerWorld world, PlayerEntity player, ElementType element) {
		if (world == null || player == null) {
			WitchWardMod.LOGGER.warn("Skipped wand cycle vfx because world or player was null");
			return;
		}
		world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.9F, 1.2F);
		world.spawnParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.1D, player.getZ(), 10, 0.25D, 0.3D, 0.25D, 0.2D);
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
	public static void playCast(ServerWorld world, PlayerEntity player, ElementType element, Vec3d focus) {
		if (world == null || player == null || focus == null) {
			WitchWardMod.LOGGER.warn("Skipped wand cast vfx because a required value was null");
			return;
		}
		ElementType safe = element == null ? ElementType.FIRE : element;
		switch (safe) {
			case FIRE -> {
				world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS, 0.9F, 1.15F);
				world.spawnParticles(ParticleTypes.FLAME, focus.x, focus.y, focus.z, 12, 0.15D, 0.15D, 0.15D, 0.02D);
			}
			case WATER -> {
				world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_SPLASH, SoundCategory.PLAYERS, 0.9F, 1.05F);
				world.spawnParticles(ParticleTypes.SPLASH, focus.x, focus.y, focus.z, 28, 1.1D, 0.25D, 1.1D, 0.08D);
			}
			case AIR -> {
				world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PHANTOM_FLAP, SoundCategory.PLAYERS, 0.8F, 1.35F);
				world.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.2D, player.getZ(), 18, 0.35D, 0.1D, 0.35D, 0.04D);
			}
			case EARTH -> {
				world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_GRAVEL_BREAK, SoundCategory.PLAYERS, 0.9F, 0.8F);
				world.spawnParticles(
						new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.DIRT.getDefaultState()),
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
