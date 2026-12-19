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
 * 날개 달린 밤 부엉이 사역마의 큐브 모델입니다.
 */
public class FamiliarOwlModel<T extends Entity> extends SinglePartEntityModel<T> {
	public static final EntityModelLayer LAYER = new EntityModelLayer(WitchWardMod.id("familiar_owl"), "main");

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
	public static TexturedModelData getTexturedModelData() {
		ModelData data = new ModelData();
		ModelPartData root = data.getRoot();

		ModelPartData head = root.addChild(
				"head",
				ModelPartBuilder.create().uv(0, 0).cuboid(-3.0F, -5.0F, -2.5F, 6.0F, 5.0F, 5.0F),
				ModelTransform.pivot(0.0F, 15.0F, 0.0F)
		);
		head.addChild(
				"beak",
				ModelPartBuilder.create().uv(24, 0).cuboid(-1.0F, -2.5F, -3.5F, 2.0F, 2.0F, 2.0F),
				ModelTransform.NONE
		);
		head.addChild(
				"tuft_l",
				ModelPartBuilder.create().uv(34, 0).cuboid(-3.0F, -6.8F, -1.0F, 1.0F, 2.0F, 1.0F),
				ModelTransform.NONE
		);
		head.addChild(
				"tuft_r",
				ModelPartBuilder.create().uv(40, 0).cuboid(2.0F, -6.8F, -1.0F, 1.0F, 2.0F, 1.0F),
				ModelTransform.NONE
		);

		root.addChild(
				"body",
				ModelPartBuilder.create().uv(0, 12).cuboid(-3.0F, 0.0F, -2.5F, 6.0F, 7.0F, 5.0F),
				ModelTransform.pivot(0.0F, 15.0F, 0.0F)
		);
		root.addChild(
				"wing_l",
				ModelPartBuilder.create().uv(24, 12).cuboid(-2.0F, 0.0F, -2.0F, 2.0F, 6.0F, 4.0F),
				ModelTransform.pivot(-3.0F, 15.5F, 0.0F)
		);
		root.addChild(
				"wing_r",
				ModelPartBuilder.create().uv(38, 12).cuboid(0.0F, 0.0F, -2.0F, 2.0F, 6.0F, 4.0F),
				ModelTransform.pivot(3.0F, 15.5F, 0.0F)
		);
		root.addChild(
				"tail",
				ModelPartBuilder.create().uv(0, 26).cuboid(-2.0F, 0.0F, 0.0F, 4.0F, 1.0F, 4.0F),
				ModelTransform.of(0.0F, 21.5F, 2.0F, -0.55F, 0.0F, 0.0F)
		);
		root.addChild(
				"foot_l",
				ModelPartBuilder.create().uv(18, 26).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
				ModelTransform.pivot(-1.5F, 22.0F, 0.0F)
		);
		root.addChild(
				"foot_r",
				ModelPartBuilder.create().uv(28, 26).cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
				ModelTransform.pivot(1.5F, 22.0F, 0.0F)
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
	public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
		this.head.yaw = headYaw * ((float) Math.PI / 180.0F);
		this.head.pitch = headPitch * ((float) Math.PI / 180.0F);
		float flap = entity.isOnGround() ? 0.05F : (0.35F + MathHelper.sin(animationProgress * 0.65F) * 0.55F);
		this.wingL.roll = flap;
		this.wingR.roll = -flap;
	}
}
