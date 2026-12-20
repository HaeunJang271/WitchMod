package net.haeun.witchward.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 마지막 이변 웨이브에 나오는 밤의 균열 수호자입니다.
 */
public class EclipseGuardianEntity extends Monster {
	/**
	 * 균열 수호자를 생성합니다.
	 *
	 * @param type 엔티티 타입
	 * @param world 월드
	 */
	public EclipseGuardianEntity(EntityType<? extends EclipseGuardianEntity> type, Level world) {
		super(type, world);
		this.xpReward = 50;
	}

	/**
	 * 균열 수호자의 기본 능력치를 만듭니다.
	 *
	 * @return 체력 80, 공격력 8, 넉백 저항 0.6, 이동속도 0.27
	 */
	public static AttributeSupplier.Builder createGuardianAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, EclipseGuardianRules.MAX_HEALTH)
				.add(Attributes.ATTACK_DAMAGE, EclipseGuardianRules.ATTACK_DAMAGE)
				.add(Attributes.KNOCKBACK_RESISTANCE, EclipseGuardianRules.KNOCKBACK_RESISTANCE)
				.add(Attributes.MOVEMENT_SPEED, EclipseGuardianRules.MOVEMENT_SPEED)
				.add(Attributes.FOLLOW_RANGE, 40.0D);
	}

	/**
	 * 근접 전투와 플레이어 추적 행동을 등록합니다.
	 */
	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	/**
	 * 멀리 있어도 사라지지 않게 합니다.
	 *
	 * @param distanceSquared 플레이어와의 거리 제곱
	 * @return 항상 false
	 */
	@Override
	public boolean removeWhenFarAway(double distanceSquared) {
		return false;
	}
}
