package net.haeun.witchward.client.render;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.WitchHatModel;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.EntityModelLoader;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

/**
 * 마녀 모자는 머리 위 전용 모델로, 망토와 부츠는 방어구 모델에 맞춰 그립니다.
 */
public final class WitchArmorRenderer implements ArmorRenderer {
	private static final Identifier HAT_TEXTURE = WitchWardMod.id("textures/models/armor/witch_hat_model.png");
	private static final Identifier LAYER_TEXTURE = WitchWardMod.id("textures/models/armor/witch_layer_1.png");

	private WitchHatModel hatModel;
	private BipedEntityModel<LivingEntity> outerArmor;
	private BipedEntityModel<LivingEntity> slimOuterArmor;

	/**
	 * 마녀 장비 아이템에 커스텀 방어구 렌더러를 등록합니다.
	 */
	public static void register() {
		ArmorRenderer.register(new WitchArmorRenderer(), ModItems.WITCH_HAT, ModItems.WITCH_CLOAK, ModItems.WITCH_BOOTS);
	}

	@Override
	public void render(
			MatrixStack matrices,
			VertexConsumerProvider vertexConsumers,
			ItemStack stack,
			LivingEntity entity,
			EquipmentSlot slot,
			int light,
			BipedEntityModel<LivingEntity> contextModel
	) {
		if (slot == EquipmentSlot.HEAD) {
			WitchHatModel model = hatModel();
			model.copyHeadTransform(contextModel);
			ArmorRenderer.renderPart(matrices, vertexConsumers, light, stack, model, HAT_TEXTURE);
			return;
		}
		BipedEntityModel<LivingEntity> armorModel = armorModel(entity);
		contextModel.copyBipedStateTo(armorModel);
		armorModel.setVisible(false);
		if (slot == EquipmentSlot.CHEST) {
			armorModel.body.visible = true;
			armorModel.leftArm.visible = true;
			armorModel.rightArm.visible = true;
		} else if (slot == EquipmentSlot.FEET) {
			armorModel.leftLeg.visible = true;
			armorModel.rightLeg.visible = true;
		}
		ArmorRenderer.renderPart(matrices, vertexConsumers, light, stack, armorModel, LAYER_TEXTURE);
	}

	private WitchHatModel hatModel() {
		if (hatModel == null) {
			hatModel = new WitchHatModel(modelLoader().getModelPart(WitchHatModel.LAYER));
		}
		return hatModel;
	}

	private BipedEntityModel<LivingEntity> armorModel(LivingEntity entity) {
		ensureArmorModels();
		if (entity instanceof AbstractClientPlayerEntity player && "slim".equals(player.getModel())) {
			return slimOuterArmor;
		}
		return outerArmor;
	}

	private void ensureArmorModels() {
		if (outerArmor != null) {
			return;
		}
		EntityModelLoader loader = modelLoader();
		outerArmor = new BipedEntityModel<>(loader.getModelPart(EntityModelLayers.PLAYER_OUTER_ARMOR));
		slimOuterArmor = new BipedEntityModel<>(loader.getModelPart(EntityModelLayers.PLAYER_SLIM_OUTER_ARMOR));
	}

	private static EntityModelLoader modelLoader() {
		return MinecraftClient.getInstance().getEntityModelLoader();
	}
}
