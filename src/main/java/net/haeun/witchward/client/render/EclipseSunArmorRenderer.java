package net.haeun.witchward.client.render;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.registry.ModItems;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

/**
 * 태양일식 흉갑과 왕관을 바닐라 방어구 모델에 맞춰 그립니다.
 */
public final class EclipseSunArmorRenderer implements ArmorRenderer {
	private static final Identifier TEXTURE = WitchWardMod.id("textures/models/armor/eclipse_sun_layer_1.png");

	private BipedEntityModel<LivingEntity> model;

	/**
	 * 태양일식 장비에 렌더러를 등록합니다.
	 */
	public static void register() {
		ArmorRenderer.register(new EclipseSunArmorRenderer(), ModItems.ECLIPSE_SUN_ARMOR, ModItems.ECLIPSE_SUN_CROWN);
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
		if (model == null) {
			model = new BipedEntityModel<>(MinecraftClient.getInstance().getEntityModelLoader().getModelPart(EntityModelLayers.PLAYER_OUTER_ARMOR));
		}
		contextModel.copyBipedStateTo(model);
		model.setVisible(false);
		if (slot == EquipmentSlot.HEAD) {
			model.head.visible = true;
			model.hat.visible = true;
		} else if (slot == EquipmentSlot.CHEST) {
			model.body.visible = true;
			model.leftArm.visible = true;
			model.rightArm.visible = true;
		}
		ArmorRenderer.renderPart(matrices, vertexConsumers, light, stack, model, TEXTURE);
	}
}
