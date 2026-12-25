package net.haeun.witchward.entity;

import net.haeun.witchward.combat.WitchDamage;
import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * 보스가 바닥에 까는 장판입니다. 테두리로 예고한 뒤 효과가 켜집니다.
 */
public final class GroundHazard {
	private static final int EFFECT_INTERVAL = 10;
	private static final double HEIGHT = 3.0D;

	private final Kind kind;
	private final Vec3d center;
	private int age;

	/**
	 * 장판을 만듭니다.
	 *
	 * @param kind 종류
	 * @param center 바닥 중심
	 */
	public GroundHazard(Kind kind, Vec3d center) {
		this.kind = kind;
		this.center = center;
	}

	/**
	 * 장판을 한 틱 진행합니다.
	 *
	 * @param world 서버 월드
	 * @param owner 장판을 깐 보스
	 * @return 수명이 끝났으면 true
	 */
	public boolean tick(ServerWorld world, BiomeBossEntity owner) {
		age++;
		if (age <= kind.warmup) {
			if (age % 4 == 1) {
				BiomeBossEntity.spawnRing(world, kind.particle, center.x, center.y + 0.15D, center.z, kind.radius);
			}
			return false;
		}
		int activeTicks = age - kind.warmup;
		if (activeTicks == 1) {
			playStart(world);
		}
		if (activeTicks % 3 == 0) {
			spawnActiveParticles(world);
		}
		if (kind.burst ? activeTicks == 1 : activeTicks % EFFECT_INTERVAL == 1) {
			for (ServerPlayerEntity player : owner.playersWithin(world, BiomeBossRules.FOLLOW_RANGE)) {
				if (contains(player.getX(), player.getY(), player.getZ())) {
					affect(world, owner, player);
				}
			}
		}
		return activeTicks >= kind.duration;
	}

	/**
	 * 좌표가 장판 안인지 확인합니다.
	 *
	 * @param x X
	 * @param y Y
	 * @param z Z
	 * @return 원 안이고 높이 차가 3블록 이하이면 true
	 */
	public boolean contains(double x, double y, double z) {
		double dx = x - center.x;
		double dz = z - center.z;
		return Math.abs(y - center.y) <= HEIGHT && MidBossRules.withinRadius(dx * dx + dz * dz, kind.radius);
	}

	private void affect(ServerWorld world, BiomeBossEntity owner, ServerPlayerEntity player) {
		switch (kind) {
			case FROST -> {
				player.damage(world.getDamageSources().indirectMagic(owner, owner), 2.0F);
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 2), owner);
				player.setFrozenTicks(Math.min(300, player.getFrozenTicks() + 60));
			}
			case VINES -> {
				player.damage(world.getDamageSources().indirectMagic(owner, owner), 2.0F);
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 6), owner);
				player.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 60, 0), owner);
			}
			case FIRE_PILLAR -> {
				BiomeBossEntity.strike(player, WitchDamage.fire(world, owner), 11.0F);
				player.setOnFireFor(5);
				player.setVelocity(player.getVelocity().x, 0.75D, player.getVelocity().z);
				player.velocityModified = true;
			}
		}
	}

	private void playStart(ServerWorld world) {
		BlockPos pos = BlockPos.ofFloored(center);
		switch (kind) {
			case FROST -> world.playSound(null, pos, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.HOSTILE, 1.0F, 0.6F);
			case VINES -> world.playSound(null, pos, SoundEvents.BLOCK_ROOTS_BREAK, SoundCategory.HOSTILE, 1.4F, 0.5F);
			case FIRE_PILLAR -> world.playSound(null, pos, SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.HOSTILE, 1.0F, 0.6F);
		}
	}

	private void spawnActiveParticles(ServerWorld world) {
		double spread = kind.radius * 0.45D;
		if (kind == Kind.FIRE_PILLAR) {
			world.spawnParticles(ParticleTypes.FLAME, center.x, center.y + 2.0D, center.z, 40, 0.5D, 1.8D, 0.5D, 0.03D);
			world.spawnParticles(ParticleTypes.LAVA, center.x, center.y + 0.3D, center.z, 4, 0.5D, 0.1D, 0.5D, 0.0D);
			return;
		}
		world.spawnParticles(kind.particle, center.x, center.y + 0.3D, center.z, 22, spread, 0.25D, spread, 0.02D);
	}

	/**
	 * 장판 종류별 크기와 시간입니다.
	 */
	public enum Kind {
		FROST(3.5D, 20, 100, false, ParticleTypes.SNOWFLAKE),
		VINES(2.5D, 24, 50, false, new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.getDefaultState())),
		FIRE_PILLAR(1.8D, 28, 14, true, ParticleTypes.FLAME);

		private final double radius;
		private final int warmup;
		private final int duration;
		private final boolean burst;
		private final ParticleEffect particle;

		Kind(double radius, int warmup, int duration, boolean burst, ParticleEffect particle) {
			this.radius = radius;
			this.warmup = warmup;
			this.duration = duration;
			this.burst = burst;
			this.particle = particle;
		}
	}
}
