package net.haeun.witchward.client.model;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;

/**
 * 뾰족하고 살짝 휜 마녀 모자 모델입니다.
 * 텍스처: {@code textures/models/armor/witch_hat_model.png}
 */
public class WitchHatModel extends Model {
	public static final EntityModelLayer LAYER = new EntityModelLayer(WitchWardMod.id("witch_hat"), "main");
	private static final float HEAD_TOP_OFFSET = -7.5F;

	private final ModelPart root;
	private final ModelPart hatGroup;

	/**
	 * 구운 모델 파트로 모자 모델을 만듭니다.
	 *
	 * @param root 루트 파트
	 */
	public WitchHatModel(ModelPart root) {
		super(RenderLayer::getEntityCutoutNoCull);
		this.root = root;
		this.hatGroup = root.getChild("hat_group");
	}

	/**
	 * 모자 큐브 UV를 정의합니다.
	 * 챙, 띠, 원뿔이 서로 맞닿도록 쌓습니다.
	 *
	 * @return 텍스처 모델 데이터
	 */
	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();
		ModelPartData hat = root.addChild("hat_group", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, -7.5F, 0.0F));
		hat.addChild(
				"brim",
				ModelPartBuilder.create().uv(0, 0).cuboid(-7.0F, -1.0F, -7.0F, 14.0F, 1.0F, 14.0F),
				ModelTransform.NONE
		);
		hat.addChild(
				"band",
				ModelPartBuilder.create().uv(0, 16).cuboid(-4.5F, -3.0F, -4.5F, 9.0F, 2.0F, 9.0F),
				ModelTransform.NONE
		);
		hat.addChild(
				"mid",
				ModelPartBuilder.create().uv(0, 28).cuboid(-3.5F, -7.0F, -3.5F, 7.0F, 4.0F, 7.0F),
				ModelTransform.of(0.0F, 0.0F, 0.3F, -0.08F, 0.0F, 0.04F)
		);
		hat.addChild(
				"upper",
				ModelPartBuilder.create().uv(30, 28).cuboid(-2.5F, -4.0F, -2.5F, 5.0F, 4.0F, 5.0F),
				ModelTransform.of(0.3F, -6.8F, 0.9F, -0.22F, 0.0F, 0.12F)
		);
		hat.addChild(
				"tip",
				ModelPartBuilder.create().uv(0, 40).cuboid(-1.5F, -4.0F, -1.5F, 3.0F, 4.0F, 3.0F),
				ModelTransform.of(0.8F, -10.6F, 2.2F, -0.45F, 0.0F, 0.18F)
		);
		return TexturedModelData.of(data, 64, 64);
	}

	/**
	 * 플레이어 머리 회전에 모자를 맞추고, 챙이 머리 맨 위에 오게 합니다.
	 *
	 * @param parent 바이페드 모델
	 * @param <T> 엔티티 타입
	 */
	public <T extends LivingEntity> void copyHeadTransform(BipedEntityModel<T> parent) {
		this.hatGroup.copyTransform(parent.head);
		this.hatGroup.pivotY += HEAD_TOP_OFFSET;
	}

	@Override
	public void render(
			MatrixStack matrices,
			VertexConsumer vertices,
			int light,
			int overlay,
			float red,
			float green,
			float blue,
			float alpha
	) {
		this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}
