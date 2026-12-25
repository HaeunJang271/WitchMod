package net.haeun.witchward.entity;

import net.haeun.witchward.combat.WitchDamage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * 보스가 바닥에 까는 장판입니다. 테두리로 예고한 뒤 효과가 켜집니다.
 */
public final class GroundHazard {
	private static final int EFFECT_INTERVAL = 10;
	private static final double HEIGHT = 3.0D;

	private final Kind kind;
	private final Vec3 center;
	private int age;

	/**
	 * 장판을 만듭니다.
	 *
	 * @param kind 종류
	 * @param center 바닥 중심
	 */
	public GroundHazard(Kind kind, Vec3 center) {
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
	public boolean tick(ServerLevel world, BiomeBossEntity owner) {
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
			for (ServerPlayer player : owner.playersWithin(world, BiomeBossRules.FOLLOW_RANGE)) {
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

	private void affect(ServerLevel world, BiomeBossEntity owner, ServerPlayer player) {
		switch (kind) {
			case FROST -> {
				player.hurt(world.damageSources().indirectMagic(owner, owner), 2.0F);
				player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2), owner);
				player.setTicksFrozen(Math.min(300, player.getTicksFrozen() + 60));
			}
			case VINES -> {
				player.hurt(world.damageSources().indirectMagic(owner, owner), 2.0F);
				player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 6), owner);
				player.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), owner);
			}
			case FIRE_PILLAR -> {
				BiomeBossEntity.strike(player, WitchDamage.fire(world, owner), 11.0F);
				player.setSecondsOnFire(5);
				player.setDeltaMovement(player.getDeltaMovement().x, 0.75D, player.getDeltaMovement().z);
				player.hurtMarked = true;
			}
		}
	}

	private void playStart(ServerLevel world) {
		BlockPos pos = BlockPos.containing(center);
		switch (kind) {
			case FROST -> world.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.0F, 0.6F);
			case VINES -> world.playSound(null, pos, SoundEvents.ROOTS_BREAK, SoundSource.HOSTILE, 1.4F, 0.5F);
			case FIRE_PILLAR -> world.playSound(null, pos, SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0F, 0.6F);
		}
	}

	private void spawnActiveParticles(ServerLevel world) {
		double spread = kind.radius * 0.45D;
		if (kind == Kind.FIRE_PILLAR) {
			world.sendParticles(ParticleTypes.FLAME, center.x, center.y + 2.0D, center.z, 40, 0.5D, 1.8D, 0.5D, 0.03D);
			world.sendParticles(ParticleTypes.LAVA, center.x, center.y + 0.3D, center.z, 4, 0.5D, 0.1D, 0.5D, 0.0D);
			return;
		}
		world.sendParticles(kind.particle, center.x, center.y + 0.3D, center.z, 22, spread, 0.25D, spread, 0.02D);
	}

	/**
	 * 장판 종류별 크기와 시간입니다.
	 */
	public enum Kind {
		FROST(3.5D, 20, 100, false, ParticleTypes.SNOWFLAKE),
		VINES(2.5D, 24, 50, false, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState())),
		FIRE_PILLAR(1.8D, 28, 14, true, ParticleTypes.FLAME);

		private final double radius;
		private final int warmup;
		private final int duration;
		private final boolean burst;
		private final ParticleOptions particle;

		Kind(double radius, int warmup, int duration, boolean burst, ParticleOptions particle) {
			this.radius = radius;
			this.warmup = warmup;
			this.duration = duration;
			this.burst = burst;
			this.particle = particle;
		}
	}
}
