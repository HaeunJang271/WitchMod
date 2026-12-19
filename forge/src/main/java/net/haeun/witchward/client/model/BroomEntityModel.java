package net.haeun.witchward.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.BroomEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * 128x64 텍스처를 쓰는 비행 빗자루 엔티티 모델입니다.
 * 앞쪽 끝은 -Z, 빗솔은 +Z를 향합니다.
 */
public class BroomEntityModel extends EntityModel<BroomEntity> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(WitchWardMod.id("broom"), "main");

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
	public static LayerDefinition getTexturedModelData() {
		MeshDefinition modelData = new MeshDefinition();
		PartDefinition modelPartData = modelData.getRoot();

		PartDefinition shaft = modelPartData.addOrReplaceChild(
				"shaft",
				CubeListBuilder.create()
						.texOffs(0, 0)
						.addBox(-1.0F, -1.0F, -14.0F, 2.0F, 2.0F, 22.0F, CubeDeformation.NONE)
						.texOffs(52, 0)
						.addBox(-1.0F, -1.5F, -17.0F, 2.0F, 2.0F, 3.0F, CubeDeformation.NONE),
				PartPose.offset(0.0F, 22.0F, 0.0F)
		);

		shaft.addOrReplaceChild(
				"binding",
				CubeListBuilder.create()
						.texOffs(52, 8)
						.addBox(-1.5F, -1.5F, 6.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.15F))
						.texOffs(68, 8)
						.addBox(-1.0F, -1.9F, 7.0F, 2.0F, 1.0F, 1.0F, CubeDeformation.NONE),
				PartPose.ZERO
		);

		PartDefinition bristles = modelPartData.addOrReplaceChild(
				"bristles",
				CubeListBuilder.create()
						.texOffs(0, 28)
						.addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 5.0F, CubeDeformation.NONE)
						.texOffs(24, 28)
						.addBox(-3.0F, -2.5F, 4.5F, 6.0F, 5.0F, 6.0F, CubeDeformation.NONE)
						.texOffs(54, 28)
						.addBox(-3.5F, -3.0F, 9.5F, 7.0F, 6.0F, 3.0F, CubeDeformation.NONE),
				PartPose.offset(0.0F, 22.0F, 8.5F)
		);

		bristles.addOrReplaceChild(
				"tuft_top",
				CubeListBuilder.create()
						.texOffs(0, 44)
						.addBox(-2.0F, -1.0F, 0.0F, 4.0F, 2.0F, 9.0F, CubeDeformation.NONE),
				PartPose.offsetAndRotation(0.0F, -2.0F, 2.0F, 0.16F, 0.0F, 0.0F)
		);

		return LayerDefinition.create(modelData, 128, 64);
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
	public void setupAnim(
			BroomEntity entity,
			float limbAngle,
			float limbDistance,
			float animationProgress,
			float headYaw,
			float headPitch
	) {
		float bob = (float) Math.sin(animationProgress * 0.12F) * 0.35F;
		this.shaft.y = 22.0F + bob;
		this.bristles.y = 22.0F + bob;
		this.bristles.xRot = (float) Math.sin(animationProgress * 0.18F) * 0.03F;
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
	public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
		this.root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
	}
}
