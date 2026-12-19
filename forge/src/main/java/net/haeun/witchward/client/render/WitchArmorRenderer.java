package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.WitchHatModel;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/**
 * 마녀 모자는 머리 위 전용 모델로, 망토와 부츠는 방어구 모델에 맞춰 그립니다.
 */
public final class WitchArmorRenderer {
	private static WitchHatModel hatModel;
	private static HumanoidModel<LivingEntity> outerArmor;
	private static HumanoidModel<LivingEntity> slimOuterArmor;
	private static HumanoidModel<LivingEntity> hatArmor;

	private WitchArmorRenderer() {
	}

	/**
	 * 마녀 장비 아이템에 커스텀 방어구 렌더러를 등록합니다.
	 */
	public static void register() {
		WitchWardMod.LOGGER.info("Registered Witch Ward armor renderer");
	}

	/**
	 * 마녀 장비의 클라이언트 방어구 모델을 제공합니다.
	 *
	 * @return 방어구 모델 확장
	 */
	public static IClientItemExtensions extensions() {
		return new IClientItemExtensions() {
			@Override
			public HumanoidModel<?> getHumanoidArmorModel(
					LivingEntity entity,
					ItemStack stack,
					EquipmentSlot slot,
					HumanoidModel<?> original
			) {
				if (slot == EquipmentSlot.HEAD && stack.is(ModItems.WITCH_HAT)) {
					return hatArmor(entity);
				}
				HumanoidModel<LivingEntity> armorModel = armorModel(entity);
				copyPose(original, armorModel);
				armorModel.setAllVisible(false);
				if (slot == EquipmentSlot.CHEST) {
					armorModel.body.visible = true;
					armorModel.leftArm.visible = true;
					armorModel.rightArm.visible = true;
				} else if (slot == EquipmentSlot.FEET) {
					armorModel.leftLeg.visible = true;
					armorModel.rightLeg.visible = true;
				}
				return armorModel;
			}
		};
	}

	private static HumanoidModel<LivingEntity> hatArmor(LivingEntity entity) {
		ensureModels();
		if (entity instanceof AbstractClientPlayer player && "slim".equals(player.getModelName())) {
			hatModel.copyHeadTransform(slimOuterArmor);
		} else {
			hatModel.copyHeadTransform(outerArmor);
		}
		hatArmor.setAllVisible(false);
		return hatArmor;
	}

	private static void copyPose(HumanoidModel<?> source, HumanoidModel<LivingEntity> target) {
		target.crouching = source.crouching;
		target.riding = source.riding;
		target.young = source.young;
		target.head.copyFrom(source.head);
		target.hat.copyFrom(source.hat);
		target.body.copyFrom(source.body);
		target.leftArm.copyFrom(source.leftArm);
		target.rightArm.copyFrom(source.rightArm);
		target.leftLeg.copyFrom(source.leftLeg);
		target.rightLeg.copyFrom(source.rightLeg);
	}

	private static HumanoidModel<LivingEntity> armorModel(LivingEntity entity) {
		ensureModels();
		if (entity instanceof AbstractClientPlayer player && "slim".equals(player.getModelName())) {
			return slimOuterArmor;
		}
		return outerArmor;
	}

	private static void ensureModels() {
		if (outerArmor != null) {
			return;
		}
		EntityModelSet loader = Minecraft.getInstance().getEntityModels();
		hatModel = new WitchHatModel(loader.bakeLayer(WitchHatModel.LAYER));
		outerArmor = new HumanoidModel<>(loader.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
		slimOuterArmor = new HumanoidModel<>(loader.bakeLayer(ModelLayers.PLAYER_SLIM_OUTER_ARMOR));
		hatArmor = new WitchHatArmorModel(loader.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR), hatModel);
	}

	/**
	 * 모자 전용 모델을 그리는 방어구 모델입니다.
	 */
	private static final class WitchHatArmorModel extends HumanoidModel<LivingEntity> {
		private final WitchHatModel hat;

		private WitchHatArmorModel(ModelPart root, WitchHatModel hat) {
			super(root);
			this.hat = hat;
		}

		@Override
		public void renderToBuffer(
				com.mojang.blaze3d.vertex.PoseStack matrices,
				com.mojang.blaze3d.vertex.VertexConsumer vertices,
				int light,
				int overlay,
				float red,
				float green,
				float blue,
				float alpha
		) {
			hat.renderToBuffer(matrices, vertices, light, overlay, red, green, blue, alpha);
		}
	}
}
