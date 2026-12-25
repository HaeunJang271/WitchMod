package net.haeun.witchward.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CaveSpiderEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * 늪에 나오는 거미 정예 늪지 수확자입니다. 독을 걸고 새끼 거미를 부릅니다.
 */
public class SwampWidowEntity extends SpiderEntity {
	/**
	 * 늪지 수확자를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public SwampWidowEntity(EntityType<? extends SwampWidowEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 12;
	}

	/**
	 * 늪지 수확자 능력치를 만듭니다.
	 *
	 * @return 체력 34, 공격력 5
	 */
	public static DefaultAttributeContainer.Builder createWidowAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, EliteMobRules.WIDOW_HEALTH)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, EliteMobRules.WIDOW_DAMAGE)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, EliteMobRules.WIDOW_SPEED)
				.add(EntityAttributes.GENERIC_ARMOR, 4.0D);
	}

	@Override
	public boolean tryAttack(Entity target) {
		if (!super.tryAttack(target)) {
			return false;
		}
		if (target instanceof LivingEntity living) {
			living.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, EliteMobRules.WIDOW_POISON_TICKS, 0), this);
		}
		return true;
	}

	/**
	 * 싸우는 동안 10초마다 새끼 거미를 부릅니다.
	 */
	@Override
	protected void mobTick() {
		super.mobTick();
		if (getTarget() != null
				&& getWorld() instanceof ServerWorld world
				&& MidBossRules.isAbilityTick(this.age, EliteMobRules.WIDOW_SUMMON_TICKS)) {
			summonBrood(world);
		}
	}

	private void summonBrood(ServerWorld world) {
		int nearby = world.getEntitiesByClass(CaveSpiderEntity.class, getBoundingBox().expand(16.0D), LivingEntity::isAlive).size();
		int count = EliteMobRules.broodCount(nearby);
		for (int i = 0; i < count; i++) {
			CaveSpiderEntity spider = EntityType.CAVE_SPIDER.create(world);
			if (spider == null) {
				return;
			}
			spider.refreshPositionAndAngles(getX() + (i == 0 ? 0.8D : -0.8D), getY() + 0.2D, getZ(), getYaw(), 0.0F);
			spider.initialize(world, world.getLocalDifficulty(getBlockPos()), SpawnReason.MOB_SUMMONED, null, null);
			spider.setTarget(getTarget());
			world.spawnEntity(spider);
		}
		if (count > 0) {
			world.spawnParticles(ParticleTypes.ITEM_SLIME, getX(), getBodyY(0.6D), getZ(), 20, 0.6D, 0.4D, 0.6D, 0.05D);
			playSound(SoundEvents.ENTITY_TURTLE_EGG_CRACK, 1.0F, 0.7F);
		}
	}
}
