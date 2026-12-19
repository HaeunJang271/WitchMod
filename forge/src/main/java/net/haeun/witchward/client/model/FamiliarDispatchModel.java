package net.haeun.witchward.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.haeun.witchward.entity.FamiliarEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * 사역마 종류에 따라 고양이 모델과 부엉이 모델을 고릅니다.
 */
public class FamiliarDispatchModel extends EntityModel<FamiliarEntity> {
	private final FamiliarCatModel<FamiliarEntity> catModel;
	private final FamiliarOwlModel<FamiliarEntity> owlModel;
	private boolean cat = true;

	/**
	 * 두 종류의 모델 파트로 전환 모델을 만듭니다.
	 *
	 * @param catRoot 고양이 루트
	 * @param owlRoot 부엉이 루트
	 */
	public FamiliarDispatchModel(ModelPart catRoot, ModelPart owlRoot) {
		this.catModel = new FamiliarCatModel<>(catRoot);
		this.owlModel = new FamiliarOwlModel<>(owlRoot);
	}

	/**
	 * 현재 종류에 맞는 각도를 적용합니다.
	 *
	 * @param entity 사역마
	 * @param limbAngle 팔다리 각도
	 * @param limbDistance 이동량
	 * @param animationProgress 애니메이션 진행
	 * @param headYaw 머리 좌우
	 * @param headPitch 머리 상하
	 */
	@Override
	public void setupAnim(
			FamiliarEntity entity,
			float limbAngle,
			float limbDistance,
			float animationProgress,
			float headYaw,
			float headPitch
	) {
		this.cat = entity.isCat();
		current().setupAnim(entity, limbAngle, limbDistance, animationProgress, headYaw, headPitch);
	}

	/**
	 * 현재 종류 모델을 그립니다.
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
		current().renderToBuffer(matrices, vertices, light, overlay, red, green, blue, alpha);
	}

	private EntityModel<FamiliarEntity> current() {
		return this.cat ? this.catModel : this.owlModel;
	}
}
