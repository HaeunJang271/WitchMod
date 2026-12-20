package net.haeun.witchward.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/**
 * 마지막 이변 웨이브에 나오는 밤의 균열 수호자입니다.
 */
public class EclipseGuardianEntity extends HostileEntity {
	/**
	 * 균열 수호자를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public EclipseGuardianEntity(EntityType<? extends EclipseGuardianEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 50;
	}

	/**
	 * 균열 수호자의 기본 능력치를 만듭니다.
	 *
	 * @return 체력 80, 공격력 8, 넉백 저항 0.6, 이동속도 0.27
	 */
	public static DefaultAttributeContainer.Builder createGuardianAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, EclipseGuardianRules.MAX_HEALTH)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, EclipseGuardianRules.ATTACK_DAMAGE)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, EclipseGuardianRules.KNOCKBACK_RESISTANCE)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, EclipseGuardianRules.MOVEMENT_SPEED)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0D);
	}

	/**
	 * 근접 전투와 플레이어 추적 행동을 등록합니다.
	 */
	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0D, false));
		this.goalSelector.add(7, new WanderAroundFarGoal(this, 0.8D));
		this.goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
		this.goalSelector.add(8, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	/**
	 * 멀리 있어도 사라지지 않게 합니다.
	 *
	 * @return 항상 false
	 */
	@Override
	public boolean canImmediatelyDespawn(double distanceSquared) {
		return false;
	}
}
