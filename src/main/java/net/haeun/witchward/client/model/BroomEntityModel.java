package net.haeun.witchward.client.model;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.BroomEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;

/**
 * 128x64 텍스처를 쓰는 비행 빗자루 엔티티 모델입니다.
 * 앞쪽 끝은 -Z, 빗솔은 +Z를 향합니다.
 */
public class BroomEntityModel extends EntityModel<BroomEntity> {
	public static final EntityModelLayer LAYER = new EntityModelLayer(WitchWardMod.id("broom"), "main");

	private final ModelPart root;
	private final ModelPart shaft;
	private final ModelPart bristles;

	/**
	 * 구운 모델 파트로 빗자루 모델을 만듭니다.
	 *
	 * @param root 루트 파트
	 */
	public BroomEntityModel(ModelPart root) {
		this.root = root;
		this.shaft = root.getChild("shaft");
		this.bristles = root.getChild("bristles");
	}

	/**
	 * 자루, 묶음, 빗솔 큐브로 모델 데이터를 만듭니다.
	 *
	 * @return 텍스처 모델 데이터
	 */
	public static TexturedModelData getTexturedModelData() {
		ModelData modelData = new ModelData();
		ModelPartData modelPartData = modelData.getRoot();

		ModelPartData shaft = modelPartData.addChild(
				"shaft",
				ModelPartBuilder.create()
						.uv(0, 0)
						.cuboid(-1.0F, -1.0F, -14.0F, 2.0F, 2.0F, 22.0F, Dilation.NONE)
						.uv(52, 0)
						.cuboid(-1.0F, -1.5F, -17.0F, 2.0F, 2.0F, 3.0F, Dilation.NONE),
				ModelTransform.pivot(0.0F, 22.0F, 0.0F)
		);

		shaft.addChild(
				"binding",
				ModelPartBuilder.create()
						.uv(52, 8)
						.cuboid(-1.5F, -1.5F, 6.0F, 3.0F, 3.0F, 3.0F, new Dilation(0.15F))
						.uv(68, 8)
						.cuboid(-1.0F, -1.9F, 7.0F, 2.0F, 1.0F, 1.0F, Dilation.NONE),
				ModelTransform.NONE
		);

		ModelPartData bristles = modelPartData.addChild(
				"bristles",
				ModelPartBuilder.create()
						.uv(0, 28)
						.cuboid(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 5.0F, Dilation.NONE)
						.uv(24, 28)
						.cuboid(-3.0F, -2.5F, 4.5F, 6.0F, 5.0F, 6.0F, Dilation.NONE)
						.uv(54, 28)
						.cuboid(-3.5F, -3.0F, 9.5F, 7.0F, 6.0F, 3.0F, Dilation.NONE),
				ModelTransform.pivot(0.0F, 22.0F, 8.5F)
		);

		bristles.addChild(
				"tuft_top",
				ModelPartBuilder.create()
						.uv(0, 44)
						.cuboid(-2.0F, -1.0F, 0.0F, 4.0F, 2.0F, 9.0F, Dilation.NONE),
				ModelTransform.of(0.0F, -2.0F, 2.0F, 0.16F, 0.0F, 0.0F)
		);

		return TexturedModelData.of(modelData, 128, 64);
	}

	/**
	 * 공중에 뜬 빗자루가 살짝 흔들리게 합니다.
	 *
	 * @param entity 빗자루
	 * @param limbAngle 팔다리 각도
	 * @param limbDistance 이동량
	 * @param animationProgress 애니메이션 진행
	 * @param headYaw 머리 좌우
	 * @param headPitch 머리 상하
	 */
	@Override
	public void setAngles(
			BroomEntity entity,
			float limbAngle,
			float limbDistance,
			float animationProgress,
			float headYaw,
			float headPitch
	) {
		float bob = (float) Math.sin(animationProgress * 0.12F) * 0.35F;
		this.shaft.pivotY = 22.0F + bob;
		this.bristles.pivotY = 22.0F + bob;
		this.bristles.pitch = (float) Math.sin(animationProgress * 0.18F) * 0.03F;
	}

	/**
	 * 빗자루 모델을 그립니다.
	 *
	 * @param matrices 행렬
	 * @param vertices 정점
	 * @param light 밝기
	 * @param overlay 오버레이
	 * @param red 빨강
	 * @param green 초록
	 * @param blue 파랑
	 * @param alpha 투명도
	 */
	@Override
	public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
		this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}
