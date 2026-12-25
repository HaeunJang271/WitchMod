package net.haeun.witchward.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;

/**
 * 늪에 나오는 거미 정예 늪지 수확자입니다. 독을 걸고 새끼 거미를 부릅니다.
 */
public class SwampWidowEntity extends Spider {
	/**
	 * 늪지 수확자를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public SwampWidowEntity(EntityType<? extends SwampWidowEntity> type, Level world) {
		super(type, world);
		this.xpReward = 12;
	}

	/**
	 * 늪지 수확자 능력치를 만듭니다.
	 *
	 * @return 체력 34, 공격력 5
	 */
	public static AttributeSupplier.Builder createWidowAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, EliteMobRules.WIDOW_HEALTH)
				.add(Attributes.ATTACK_DAMAGE, EliteMobRules.WIDOW_DAMAGE)
				.add(Attributes.MOVEMENT_SPEED, EliteMobRules.WIDOW_SPEED)
				.add(Attributes.ARMOR, 4.0D);
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		if (!super.doHurtTarget(target)) {
			return false;
		}
		if (target instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(MobEffects.POISON, EliteMobRules.WIDOW_POISON_TICKS, 0), this);
		}
		return true;
	}

	/**
	 * 싸우는 동안 10초마다 새끼 거미를 부릅니다.
	 */
	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		if (getTarget() != null
				&& level() instanceof ServerLevel world
				&& MidBossRules.isAbilityTick(this.tickCount, EliteMobRules.WIDOW_SUMMON_TICKS)) {
			summonBrood(world);
		}
	}

	private void summonBrood(ServerLevel world) {
		int nearby = world.getEntitiesOfClass(CaveSpider.class, getBoundingBox().inflate(16.0D), LivingEntity::isAlive).size();
		int count = EliteMobRules.broodCount(nearby);
		for (int i = 0; i < count; i++) {
			CaveSpider spider = EntityType.CAVE_SPIDER.create(world);
			if (spider == null) {
				return;
			}
			spider.moveTo(getX() + (i == 0 ? 0.8D : -0.8D), getY() + 0.2D, getZ(), getYRot(), 0.0F);
			spider.finalizeSpawn(world, world.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
			spider.setTarget(getTarget());
			world.addFreshEntity(spider);
		}
		if (count > 0) {
			world.sendParticles(ParticleTypes.ITEM_SLIME, getX(), getY(0.6D), getZ(), 20, 0.6D, 0.4D, 0.6D, 0.05D);
			playSound(SoundEvents.TURTLE_EGG_CRACK, 1.0F, 0.7F);
		}
	}
}
