package net.haeun.witchward.familiar;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.FamiliarEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.control.FlightMoveControl;
import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.ai.pathing.BirdNavigation;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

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
			BirdNavigation navigation = new BirdNavigation(familiar, familiar.getWorld());
			navigation.setCanEnterOpenDoors(true);
			familiar.setFamiliarNavigation(navigation);
			familiar.setFamiliarMoveControl(new FlightMoveControl(familiar, 16, true));
			familiar.setNoGravity(true);
			WitchWardMod.LOGGER.debug("Owl familiar {} started flying", familiar.getUuid());
		} else {
			familiar.setFamiliarNavigation(familiar.createFamiliarNavigation());
			familiar.setFamiliarMoveControl(new MoveControl(familiar));
			familiar.setNoGravity(false);
			WitchWardMod.LOGGER.debug("Cat familiar {} returned to walking", familiar.getUuid());
		}
		return shouldFly;
	}

	/**
	 * 부엉이를 주인 어깨 높이로 따라가게 합니다.
	 *
	 * @param familiar 사역마
	 */
	public static void tick(FamiliarEntity familiar) {
		if (familiar.isCat() || familiar.getWorld().isClient) {
			return;
		}
		LivingEntity owner = familiar.getOwner();
		if (!(owner instanceof PlayerEntity player) || !player.isAlive()) {
			hover(familiar, familiar.getX(), familiar.getY(), familiar.getZ());
			return;
		}
		double hoverY = hoverY(familiar, player);
		if (FamiliarRules.owlNeedsTeleport(familiar.distanceTo(player))) {
			familiar.teleport(player.getX() + FamiliarRules.OWL_SIDE_OFFSET, hoverY, player.getZ());
			familiar.getNavigation().stop();
			WitchWardMod.LOGGER.debug("Owl familiar {} teleported to owner shoulder", familiar.getUuid());
			return;
		}
		familiar.lookAtEntity(player, 30.0F, 30.0F);
		if (familiar.isSitting()) {
			hover(familiar, familiar.getX(), hoverY, familiar.getZ());
			return;
		}
		Vec3d offset = beside(player);
		familiar.getMoveControl().moveTo(player.getX() + offset.x, hoverY, player.getZ() + offset.z, FamiliarRules.OWL_FOLLOW_SPEED);
	}

	/**
	 * 주인 기준 어깨 비행 높이를 계산합니다.
	 *
	 * @param familiar 사역마
	 * @param owner 주인
	 * @return 비행 Y
	 */
	public static double hoverY(FamiliarEntity familiar, PlayerEntity owner) {
		return FamiliarRules.owlHoverY(owner.getY(), owner.getHeight(), familiar.getHeight());
	}

	private static void hover(FamiliarEntity familiar, double x, double y, double z) {
		familiar.getNavigation().stop();
		familiar.getMoveControl().moveTo(x, y, z, 0.6D);
	}

	private static Vec3d beside(PlayerEntity player) {
		float yaw = player.getYaw() * ((float) Math.PI / 180.0F);
		return new Vec3d(-Math.sin(yaw) * FamiliarRules.OWL_SIDE_OFFSET, 0.0D, Math.cos(yaw) * FamiliarRules.OWL_SIDE_OFFSET);
	}
}
