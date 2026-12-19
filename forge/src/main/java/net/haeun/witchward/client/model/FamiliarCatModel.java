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
 * 검은 고양이 사역마의 큐브 모델입니다.
 */
public class FamiliarCatModel<T extends Entity> extends HierarchicalModel<T> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(WitchWardMod.id("familiar_cat"), "main");

	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart legFl;
	private final ModelPart legFr;
	private final ModelPart legBl;
	private final ModelPart legBr;

	/**
	 * 구운 모델 파트로 고양이 모델을 만듭니다.
	 *
	 * @param root 루트 파트
	 */
	public FamiliarCatModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		this.tail = root.getChild("tail");
		this.legFl = root.getChild("leg_fl");
		this.legFr = root.getChild("leg_fr");
		this.legBl = root.getChild("leg_bl");
		this.legBr = root.getChild("leg_br");
	}

	/**
	 * 머리, 몸, 다리, 꼬리 큐브로 모델 데이터를 만듭니다.
	 *
	 * @return 텍스처 모델 데이터
	 */
	public static LayerDefinition getTexturedModelData() {
		MeshDefinition data = new MeshDefinition();
		PartDefinition root = data.getRoot();

		PartDefinition head = root.addOrReplaceChild(
				"head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -2.0F, -4.0F, 5.0F, 4.0F, 5.0F),
				PartPose.offset(0.0F, 17.5F, -5.0F)
		);
		head.addOrReplaceChild(
				"ear_left",
				CubeListBuilder.create().texOffs(22, 0).addBox(-2.0F, -4.0F, -1.0F, 1.0F, 2.0F, 2.0F),
				PartPose.ZERO
		);
		head.addOrReplaceChild(
				"ear_right",
				CubeListBuilder.create().texOffs(30, 0).addBox(1.0F, -4.0F, -1.0F, 1.0F, 2.0F, 2.0F),
				PartPose.ZERO
		);

		root.addOrReplaceChild(
				"body",
				CubeListBuilder.create().texOffs(0, 10).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 10.0F),
				PartPose.offset(0.0F, 18.5F, 0.0F)
		);
		root.addOrReplaceChild(
				"collar",
				CubeListBuilder.create().texOffs(30, 10).addBox(-2.0F, -0.5F, -1.0F, 4.0F, 1.0F, 2.0F),
				PartPose.offset(0.0F, 18.2F, -4.5F)
		);

		root.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(0, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(-1.2F, 20.0F, -3.5F));
		root.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(10, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(1.2F, 20.0F, -3.5F));
		root.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(20, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(-1.2F, 20.0F, 3.5F));
		root.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(30, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(1.2F, 20.0F, 3.5F));

		root.addOrReplaceChild(
				"tail",
				CubeListBuilder.create().texOffs(0, 34).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 7.0F),
				PartPose.offsetAndRotation(0.0F, 17.5F, 4.5F, 0.45F, 0.0F, 0.0F)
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
	 * 고개, 다리, 꼬리를 움직입니다.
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
		this.legFl.xRot = Mth.cos(limbAngle * 0.6662F) * 1.1F * limbDistance;
		this.legFr.xRot = Mth.cos(limbAngle * 0.6662F + (float) Math.PI) * 1.1F * limbDistance;
		this.legBl.xRot = this.legFr.xRot;
		this.legBr.xRot = this.legFl.xRot;
		this.tail.yRot = Mth.sin(animationProgress * 0.12F) * 0.25F;
	}
}
