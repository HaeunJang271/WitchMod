package net.haeun.witchward.familiar;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.FamiliarEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * 부엉이 사역마를 주인 어깨 높이로 날게 합니다.
 */
public final class FamiliarOwlFlight {
	private FamiliarOwlFlight() {
	}

	/**
	 * 종류에 맞춰 중력과 이동 방식을 바꿉니다.
	 *
	 * @param familiar 사역마
	 * @param flying 현재 비행 중이면 true
	 * @return 바뀐 비행 상태
	 */
	public static boolean syncMode(FamiliarEntity familiar, boolean flying) {
		boolean shouldFly = !familiar.isCat();
		if (shouldFly == flying) {
			familiar.setNoGravity(shouldFly);
			return flying;
		}
		if (shouldFly) {
			FlyingPathNavigation navigation = new FlyingPathNavigation(familiar, familiar.level());
			navigation.setCanPassDoors(true);
			familiar.setFamiliarNavigation(navigation);
			familiar.setFamiliarMoveControl(new FlyingMoveControl(familiar, 16, true));
			familiar.setNoGravity(true);
			WitchWardMod.LOGGER.debug("Owl familiar {} started flying", familiar.getUUID());
		} else {
			familiar.setFamiliarNavigation(familiar.createFamiliarNavigation());
			familiar.setFamiliarMoveControl(new MoveControl(familiar));
			familiar.setNoGravity(false);
			WitchWardMod.LOGGER.debug("Cat familiar {} returned to walking", familiar.getUUID());
		}
		return shouldFly;
	}

	/**
	 * 부엉이를 주인 어깨 높이로 따라가게 합니다.
	 *
	 * @param familiar 사역마
	 */
	public static void tick(FamiliarEntity familiar) {
		if (familiar.isCat() || familiar.level().isClientSide) {
			return;
		}
		LivingEntity owner = familiar.getOwner();
		if (!(owner instanceof Player player) || !player.isAlive()) {
			hover(familiar, familiar.getX(), familiar.getY(), familiar.getZ());
			return;
		}
		double hoverY = hoverY(familiar, player);
		if (FamiliarRules.owlNeedsTeleport(familiar.distanceTo(player))) {
			familiar.teleportTo(player.getX() + FamiliarRules.OWL_SIDE_OFFSET, hoverY, player.getZ());
			familiar.getNavigation().stop();
			WitchWardMod.LOGGER.debug("Owl familiar {} teleported to owner shoulder", familiar.getUUID());
			return;
		}
		familiar.lookAt(player, 30.0F, 30.0F);
		if (familiar.isOrderedToSit()) {
			hover(familiar, familiar.getX(), hoverY, familiar.getZ());
			return;
		}
		Vec3 offset = beside(player);
		familiar.getMoveControl().setWantedPosition(player.getX() + offset.x, hoverY, player.getZ() + offset.z, FamiliarRules.OWL_FOLLOW_SPEED);
	}

	/**
	 * 주인 기준 어깨 비행 높이를 계산합니다.
	 *
	 * @param familiar 사역마
	 * @param owner 주인
	 * @return 비행 Y
	 */
	public static double hoverY(FamiliarEntity familiar, Player owner) {
		return FamiliarRules.owlHoverY(owner.getY(), owner.getBbHeight(), familiar.getBbHeight());
	}

	private static void hover(FamiliarEntity familiar, double x, double y, double z) {
		familiar.getNavigation().stop();
		familiar.getMoveControl().setWantedPosition(x, y, z, 0.6D);
	}

	private static Vec3 beside(Player player) {
		float yaw = player.getYRot() * ((float) Math.PI / 180.0F);
		return new Vec3(-Math.sin(yaw) * FamiliarRules.OWL_SIDE_OFFSET, 0.0D, Math.cos(yaw) * FamiliarRules.OWL_SIDE_OFFSET);
	}
}
