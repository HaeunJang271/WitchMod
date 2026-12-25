package net.haeun.witchward.vfx;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.item.ElementType;
import net.haeun.witchward.wand.WandTier;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

/**
 * 원소 지팡이 전환과 주문 연출을 재생합니다.
 */
public final class WitchVfxWand {
	public static final double CAST_CIRCLE_RADIUS = 1.4D;
	private static final int STAR_POINTS = 6;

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

	/**
	 * 궁극기 준비 중 지팡이 주변에 모이는 입자를 재생합니다.
	 *
	 * @param world 서버 월드
	 * @param player 플레이어
	 * @param element 현재 원소
	 */
	public static void playCharge(ServerWorld world, PlayerEntity player, ElementType element) {
		world.spawnParticles(particleOf(element), player.getX(), player.getY() + 1.0D, player.getZ(), 5, 0.45D, 0.5D, 0.45D, 0.01D);
		world.spawnParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.4D, player.getZ(), 8, 0.4D, 0.4D, 0.4D, 0.5D);
	}

	/**
	 * 궁극기 소리, 퍼지는 원소 고리, 마법진을 재생합니다.
	 *
	 * @param world 서버 월드
	 * @param player 시전자
	 * @param element 시전 원소
	 * @param radius 궁극기 반경
	 * @param tier 지팡이 등급
	 */
	public static void playUltimate(ServerWorld world, PlayerEntity player, ElementType element, double radius, WandTier tier) {
		double x = player.getX();
		double y = player.getY();
		double z = player.getZ();
		switch (element) {
			case FIRE -> {
				world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.0F, 0.9F);
				world.spawnParticles(ParticleTypes.EXPLOSION, x, y + 0.8D, z, 10, radius * 0.4D, 0.3D, radius * 0.4D, 0.0D);
				world.spawnParticles(ParticleTypes.LAVA, x, y + 0.5D, z, 24, radius * 0.4D, 0.2D, radius * 0.4D, 0.0D);
			}
			case WATER -> {
				world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED, SoundCategory.PLAYERS, 1.0F, 0.9F);
				world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 0.7F, 1.4F);
				world.spawnParticles(ParticleTypes.SNOWFLAKE, x, y + 0.8D, z, 80, radius * 0.45D, 0.5D, radius * 0.45D, 0.05D);
				world.spawnParticles(ParticleTypes.HEART, x, y + 1.6D, z, 5, 0.4D, 0.3D, 0.4D, 0.0D);
			}
			case AIR -> {
				world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_TRIDENT_RIPTIDE_3, SoundCategory.PLAYERS, 0.9F, 1.2F);
				spawnTornado(world, x, y, z);
			}
			case EARTH -> {
				world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_IRON_GOLEM_DAMAGE, SoundCategory.PLAYERS, 1.0F, 0.5F);
				world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.6F, 0.6F);
				world.spawnParticles(particleOf(element), x, y + 0.2D, z, 160, radius * 0.45D, 0.2D, radius * 0.45D, 0.2D);
			}
		}
		for (double ring = radius / 3.0D; ring <= radius + 0.01D; ring += radius / 3.0D) {
			spawnRing(world, particleOf(element), x, y + 0.25D, z, ring);
		}
		playMagicCircle(world, player, element, radius * 0.6D, tier);
	}

	/**
	 * 발밑에 마법진을 그립니다. 강화 지팡이는 겹고리와 육각별이 더해집니다.
	 *
	 * @param world 서버 월드
	 * @param player 시전자
	 * @param element 원소
	 * @param radius 마법진 반경
	 * @param tier 지팡이 등급
	 */
	public static void playMagicCircle(ServerWorld world, PlayerEntity player, ElementType element, double radius, WandTier tier) {
		double x = player.getX();
		double y = player.getY() + 0.12D;
		double z = player.getZ();
		spawnRing(world, ParticleTypes.WITCH, x, y, z, radius);
		if (tier != WandTier.GREATER) {
			return;
		}
		spawnRing(world, ParticleTypes.END_ROD, x, y, z, radius * 1.15D);
		int steps = Math.max(4, (int) (radius * 5.0D));
		for (int corner = 0; corner < STAR_POINTS; corner++) {
			double from = Math.PI * 2.0D * corner / STAR_POINTS;
			double to = Math.PI * 2.0D * (corner + 2) / STAR_POINTS;
			for (int i = 0; i < steps; i++) {
				double t = i / (double) steps;
				double px = x + radius * (Math.cos(from) * (1.0D - t) + Math.cos(to) * t);
				double pz = z + radius * (Math.sin(from) * (1.0D - t) + Math.sin(to) * t);
				world.spawnParticles(particleOf(element), px, y, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
			}
		}
	}

	private static void spawnRing(ServerWorld world, ParticleEffect particle, double x, double y, double z, double radius) {
		int points = Math.max(12, (int) (radius * 8.0D));
		for (int i = 0; i < points; i++) {
			double angle = Math.PI * 2.0D * i / points;
			world.spawnParticles(particle, x + Math.cos(angle) * radius, y, z + Math.sin(angle) * radius, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		}
	}

	private static void spawnTornado(ServerWorld world, double x, double y, double z) {
		for (int i = 0; i < 60; i++) {
			double angle = i * 0.5D;
			double radius = 0.5D + i * 0.035D;
			world.spawnParticles(ParticleTypes.CLOUD, x + Math.cos(angle) * radius, y + i * 0.05D, z + Math.sin(angle) * radius, 1, 0.0D, 0.0D, 0.0D, 0.01D);
		}
	}

	private static ParticleEffect particleOf(ElementType element) {
		return switch (element) {
			case FIRE -> ParticleTypes.FLAME;
			case WATER -> ParticleTypes.SPLASH;
			case AIR -> ParticleTypes.CLOUD;
			case EARTH -> new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.DIRT.getDefaultState());
		};
	}
}
