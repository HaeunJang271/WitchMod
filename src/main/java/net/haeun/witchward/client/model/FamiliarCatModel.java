package net.haeun.witchward.client.model;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * 검은 고양이 사역마의 큐브 모델입니다.
 */
public class FamiliarCatModel<T extends Entity> extends SinglePartEntityModel<T> {
	public static final EntityModelLayer LAYER = new EntityModelLayer(WitchWardMod.id("familiar_cat"), "main");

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
	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();

		ModelPartData head = root.addChild(
				"head",
				ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, -2.0F, -4.0F, 5.0F, 4.0F, 5.0F),
				ModelTransform.pivot(0.0F, 17.5F, -5.0F)
		);
		head.addChild(
				"ear_left",
				ModelPartBuilder.create().uv(22, 0).cuboid(-2.0F, -4.0F, -1.0F, 1.0F, 2.0F, 2.0F),
				ModelTransform.NONE
		);
		head.addChild(
				"ear_right",
				ModelPartBuilder.create().uv(30, 0).cuboid(1.0F, -4.0F, -1.0F, 1.0F, 2.0F, 2.0F),
				ModelTransform.NONE
		);

		root.addChild(
				"body",
				ModelPartBuilder.create().uv(0, 10).cuboid(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 10.0F),
				ModelTransform.pivot(0.0F, 18.5F, 0.0F)
		);
		root.addChild(
				"collar",
				ModelPartBuilder.create().uv(30, 10).cuboid(-2.0F, -0.5F, -1.0F, 4.0F, 1.0F, 2.0F),
				ModelTransform.pivot(0.0F, 18.2F, -4.5F)
		);

		root.addChild("leg_fl", ModelPartBuilder.create().uv(0, 26).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.pivot(-1.2F, 20.0F, -3.5F));
		root.addChild("leg_fr", ModelPartBuilder.create().uv(10, 26).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.pivot(1.2F, 20.0F, -3.5F));
		root.addChild("leg_bl", ModelPartBuilder.create().uv(20, 26).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.pivot(-1.2F, 20.0F, 3.5F));
		root.addChild("leg_br", ModelPartBuilder.create().uv(30, 26).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F), ModelTransform.pivot(1.2F, 20.0F, 3.5F));

		root.addChild(
				"tail",
				ModelPartBuilder.create().uv(0, 34).cuboid(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 7.0F),
				ModelTransform.of(0.0F, 17.5F, 4.5F, 0.45F, 0.0F, 0.0F)
		);

		return TexturedModelData.of(data, 64, 64);
	}

	/**
	 * 루트 파트를 반환합니다.
	 *
	 * @return 루트 파트
	 */
	@Override
	public ModelPart getPart() {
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
	public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
		this.head.yaw = headYaw * ((float) Math.PI / 180.0F);
		this.head.pitch = headPitch * ((float) Math.PI / 180.0F);
		this.legFl.pitch = MathHelper.cos(limbAngle * 0.6662F) * 1.1F * limbDistance;
		this.legFr.pitch = MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI) * 1.1F * limbDistance;
		this.legBl.pitch = this.legFr.pitch;
		this.legBr.pitch = this.legFl.pitch;
		this.tail.yaw = MathHelper.sin(animationProgress * 0.12F) * 0.25F;
	}
}
