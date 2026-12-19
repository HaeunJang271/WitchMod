package net.haeun.witchward.client.model;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * 날개 달린 밤 부엉이 사역마의 큐브 모델입니다.
 */
public class FamiliarOwlModel<T extends Entity> extends HierarchicalModel<T> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(WitchWardMod.id("familiar_owl"), "main");

	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart wingL;
	private final ModelPart wingR;

	/**
	 * 구운 모델 파트로 부엉이 모델을 만듭니다.
	 *
	 * @param root 루트 파트
	 */
	public FamiliarOwlModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		this.wingL = root.getChild("wing_l");
		this.wingR = root.getChild("wing_r");
	}

	/**
	 * 머리, 몸, 날개 큐브로 모델 데이터를 만듭니다.
	 *
	 * @return 텍스처 모델 데이터
	 */
	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition root = data.getRoot();

		PartDefinition head = root.addOrReplaceChild(
				"head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -5.0F, -2.5F, 6.0F, 5.0F, 5.0F),
				PartPose.offset(0.0F, 15.0F, 0.0F)
		);
		head.addOrReplaceChild(
				"beak",
				CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -2.5F, -3.5F, 2.0F, 2.0F, 2.0F),
				PartPose.ZERO
		);
		head.addOrReplaceChild(
				"tuft_l",
				CubeListBuilder.create().texOffs(34, 0).addBox(-3.0F, -6.8F, -1.0F, 1.0F, 2.0F, 1.0F),
				PartPose.ZERO
		);
		head.addOrReplaceChild(
				"tuft_r",
				CubeListBuilder.create().texOffs(40, 0).addBox(2.0F, -6.8F, -1.0F, 1.0F, 2.0F, 1.0F),
				PartPose.ZERO
		);

		root.addOrReplaceChild(
				"body",
				CubeListBuilder.create().texOffs(0, 12).addBox(-3.0F, 0.0F, -2.5F, 6.0F, 7.0F, 5.0F),
				PartPose.offset(0.0F, 15.0F, 0.0F)
		);
		root.addOrReplaceChild(
				"wing_l",
				CubeListBuilder.create().texOffs(24, 12).addBox(-2.0F, 0.0F, -2.0F, 2.0F, 6.0F, 4.0F),
				PartPose.offset(-3.0F, 15.5F, 0.0F)
		);
		root.addOrReplaceChild(
				"wing_r",
				CubeListBuilder.create().texOffs(38, 12).addBox(0.0F, 0.0F, -2.0F, 2.0F, 6.0F, 4.0F),
				PartPose.offset(3.0F, 15.5F, 0.0F)
		);
		root.addOrReplaceChild(
				"tail",
				CubeListBuilder.create().texOffs(0, 26).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 1.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 21.5F, 2.0F, -0.55F, 0.0F, 0.0F)
		);
		root.addOrReplaceChild(
				"foot_l",
				CubeListBuilder.create().texOffs(18, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
				PartPose.offset(-1.5F, 22.0F, 0.0F)
		);
		root.addOrReplaceChild(
				"foot_r",
				CubeListBuilder.create().texOffs(28, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
				PartPose.offset(1.5F, 22.0F, 0.0F)
		);

		return LayerDefinition.create(data, 64, 64);
	}

	/**
	 * 루트 파트를 반환합니다.
	 *
	 * @return 루트 파트
	 */
	@Override
	public ModelPart root() {
		return this.root;
	}

	/**
	 * 고개와 날개를 움직입니다.
	 *
	 * @param entity 엔티티
	 * @param limbAngle 팔다리 각도
	 * @param limbDistance 이동량
	 * @param animationProgress 애니메이션 진행
	 * @param headYaw 머리 좌우
	 * @param headPitch 머리 상하
	 */
	@Override
	public void setupAnim(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
		this.head.yRot = headYaw * ((float) Math.PI / 180.0F);
		this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
		float flap = entity.onGround() ? 0.05F : (0.35F + Mth.sin(animationProgress * 0.65F) * 0.55F);
		this.wingL.zRot = flap;
		this.wingR.zRot = -flap;
	}
}
