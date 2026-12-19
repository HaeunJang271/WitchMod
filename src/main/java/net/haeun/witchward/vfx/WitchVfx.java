package net.haeun.witchward.vfx;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 바닐라 사운드와 파티클로 마녀 연출을 재생합니다.
 */
public final class WitchVfx {
	private WitchVfx() {
	}

	/**
	 * 결계석 충전 시 공명음과 소용돌이 입자를 재생합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 결계석 위치
	 * @param energy 충전 후 에너지
	 */
	public static void playWardCharge(ServerWorld world, BlockPos pos, int energy) {
		if (world == null || pos == null) {
			WitchWardMod.LOGGER.warn("Skipped ward charge vfx because world or pos was null");
			return;
		}
		world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.BLOCKS, 0.9F, WitchVfxRules.wardChargePitch(energy));
		spawnSwirl(world, pos);
		WitchWardMod.LOGGER.debug("Played ward charge vfx at {} energy {}", pos, energy);
	}

	/**
	 * 의식 완료 시 신호기 활성음과 입자 고리를 재생합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 의식 중심
	 */
	public static void playRitualComplete(ServerWorld world, BlockPos pos) {
		if (world == null || pos == null) {
			WitchWardMod.LOGGER.warn("Skipped ritual complete vfx because world or pos was null");
			return;
		}
		world.playSound(null, pos, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.BLOCKS, 0.8F, 1.15F);
		spawnRitualRing(world, pos);
		WitchWardMod.LOGGER.debug("Played ritual complete vfx at {}", pos);
	}

	/**
	 * 룬 시전 시 자수정 파괴음과 마법 부여 입자를 재생합니다.
	 *
	 * @param world 서버 월드
	 * @param player 시전자
	 */
	public static void playRuneCast(ServerWorld world, PlayerEntity player) {
		if (world == null || player == null) {
			WitchWardMod.LOGGER.warn("Skipped rune cast vfx because world or player was null");
			return;
		}
		world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, SoundCategory.PLAYERS, 0.85F, 1.25F);
		world.spawnParticles(ParticleTypes.ENCHANT, player.getX(), player.getY() + 1.1D, player.getZ(), 18, 0.35D, 0.45D, 0.35D, 0.4D);
		WitchWardMod.LOGGER.debug("Played rune cast vfx for {}", player.getName().getString());
	}

	/**
	 * 타로 뽑기 시 책장 소리와 방향별 입자를 재생합니다.
	 *
	 * @param world 서버 월드
	 * @param player 뽑은 플레이어
	 * @param reversed 역방향이면 true
	 */
	public static void playTarotDraw(ServerWorld world, PlayerEntity player, boolean reversed) {
		if (world == null || player == null) {
			WitchWardMod.LOGGER.warn("Skipped tarot draw vfx because world or player was null");
			return;
		}
		world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 0.9F, WitchVfxRules.tarotPitch(reversed));
		world.spawnParticles(
				reversed ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.END_ROD,
				player.getX(),
				player.getY() + 1.2D,
				player.getZ(),
				10,
				0.25D,
				0.3D,
				0.25D,
				0.01D
		);
		WitchWardMod.LOGGER.debug("Played tarot draw vfx reversed={}", reversed);
	}

	/**
	 * 탑승 비행 중 2~3틱마다 작은 꼬리 입자를 남깁니다.
	 *
	 * @param world 월드
	 * @param entity 빗자루
	 */
	public static void playBroomTick(World world, Entity entity) {
		if (world == null || entity == null) {
			WitchWardMod.LOGGER.warn("Skipped broom tick vfx because world or entity was null");
			return;
		}
		if (!entity.hasPassengers() || !WitchVfxRules.shouldSpawnBroomTrail(entity.age)) {
			return;
		}
		Vec3d tail = entity.getPos().add(Vec3d.fromPolar(0.0F, entity.getYaw() + 180.0F).multiply(0.65D));
		if (world instanceof ServerWorld serverWorld) {
			serverWorld.spawnParticles(ParticleTypes.PORTAL, tail.x, tail.y + 0.12D, tail.z, 1, 0.04D, 0.03D, 0.04D, 0.0D);
			serverWorld.spawnParticles(ParticleTypes.ENCHANT, tail.x, tail.y + 0.12D, tail.z, 1, 0.05D, 0.04D, 0.05D, 0.0D);
			return;
		}
		if (world.isClient) {
			world.addParticle(ParticleTypes.PORTAL, tail.x, tail.y + 0.12D, tail.z, 0.0D, 0.02D, 0.0D);
			world.addParticle(ParticleTypes.ENCHANT, tail.x, tail.y + 0.12D, tail.z, 0.0D, 0.02D, 0.0D);
		}
	}

	/**
	 * 빗자루 연료를 채울 때 화염구 소리와 밀랍 입자를 재생합니다.
	 *
	 * @param world 서버 월드
	 * @param entity 빗자루
	 */
	public static void playBroomBoost(ServerWorld world, Entity entity) {
		if (world == null || entity == null) {
			WitchWardMod.LOGGER.warn("Skipped broom boost vfx because world or entity was null");
			return;
		}
		world.playSound(null, entity.getBlockPos(), SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS, 0.7F, 1.3F);
		world.spawnParticles(ParticleTypes.WAX_ON, entity.getX(), entity.getY() + 0.35D, entity.getZ(), 12, 0.25D, 0.18D, 0.25D, 0.01D);
		WitchWardMod.LOGGER.debug("Played broom boost vfx at {}", entity.getBlockPos());
	}

	/**
	 * 그리모어를 열 때 책장 소리를 클라이언트에서만 재생합니다.
	 *
	 * @param player 플레이어
	 */
	public static void playGrimoireOpen(PlayerEntity player) {
		if (player == null) {
			WitchWardMod.LOGGER.warn("Skipped grimoire open vfx because player was null");
			return;
		}
		if (!player.getWorld().isClient) {
			return;
		}
		player.playSound(SoundEvents.ITEM_BOOK_PAGE_TURN, 0.75F, 1.05F);
		WitchWardMod.LOGGER.debug("Played grimoire open vfx");
	}

	/**
	 * 가마솥이 끓을 때 거품과 마녀 입자를 보강합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 가마솥 위치
	 */
	public static void playCauldronBoil(ServerWorld world, BlockPos pos) {
		if (world == null || pos == null) {
			WitchWardMod.LOGGER.warn("Skipped cauldron boil vfx because world or pos was null");
			return;
		}
		double x = pos.getX() + 0.5D;
		double y = pos.getY() + 0.95D;
		double z = pos.getZ() + 0.5D;
		world.spawnParticles(ParticleTypes.WITCH, x, y, z, 2, 0.12D, 0.08D, 0.12D, 0.0D);
		world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.15D, z, 1, 0.05D, 0.04D, 0.05D, 0.0D);
	}

	/**
	 * 향로가 탈 때 연기 위에 마녀 입자를 보강합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 향로 위치
	 */
	public static void playIncenseSmoke(ServerWorld world, BlockPos pos) {
		if (world == null || pos == null) {
			WitchWardMod.LOGGER.warn("Skipped incense smoke vfx because world or pos was null");
			return;
		}
		world.spawnParticles(ParticleTypes.WITCH, pos.getX() + 0.5D, pos.getY() + 1.1D, pos.getZ() + 0.5D, 1, 0.08D, 0.1D, 0.08D, 0.0D);
		world.spawnParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5D, pos.getY() + 1.15D, pos.getZ() + 0.5D, 2, 0.1D, 0.12D, 0.1D, 0.0D);
	}

	/**
	 * 마법진 의식이 시작될 때 종소리와 포털 입자를 보강합니다.
	 *
	 * @param world 서버 월드
	 * @param pos 의식 중심
	 */
	public static void playChalkRitualStart(ServerWorld world, BlockPos pos) {
		if (world == null || pos == null) {
			WitchWardMod.LOGGER.warn("Skipped chalk ritual start vfx because world or pos was null");
			return;
		}
		world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.BLOCKS, 0.7F, 0.9F);
		world.spawnParticles(ParticleTypes.PORTAL, pos.getX() + 0.5D, pos.getY() + 0.4D, pos.getZ() + 0.5D, 16, 0.7D, 0.15D, 0.7D, 0.05D);
		WitchWardMod.LOGGER.debug("Played chalk ritual start vfx at {}", pos);
	}

	private static void spawnSwirl(ServerWorld world, BlockPos pos) {
		double cx = pos.getX() + 0.5D;
		double cy = pos.getY() + 0.7D;
		double cz = pos.getZ() + 0.5D;
		for (int i = 0; i < 16; i++) {
			double angle = (Math.PI * 2.0D * i) / 16.0D;
			double radius = 0.35D + (i % 4) * 0.08D;
			double x = cx + Math.cos(angle) * radius;
			double z = cz + Math.sin(angle) * radius;
			double y = cy + (i % 5) * 0.08D;
			world.spawnParticles(i % 2 == 0 ? ParticleTypes.END_ROD : ParticleTypes.REVERSE_PORTAL, x, y, z, 1, 0.0D, 0.02D, 0.0D, 0.0D);
		}
	}

	private static void spawnRitualRing(ServerWorld world, BlockPos pos) {
		double cx = pos.getX() + 0.5D;
		double cy = pos.getY() + 1.0D;
		double cz = pos.getZ() + 0.5D;
		for (int i = 0; i < 24; i++) {
			double angle = (Math.PI * 2.0D * i) / 24.0D;
			double x = cx + Math.cos(angle) * 1.15D;
			double z = cz + Math.sin(angle) * 1.15D;
			var particle = i % 3 == 0 ? ParticleTypes.WITCH : (i % 3 == 1 ? ParticleTypes.PORTAL : ParticleTypes.ENCHANT);
			world.spawnParticles(particle, x, cy, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		}
	}
}
