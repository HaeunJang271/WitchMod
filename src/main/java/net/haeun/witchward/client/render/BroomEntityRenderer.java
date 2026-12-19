package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.BroomEntityModel;
import net.haeun.witchward.entity.BroomEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/**
 * 빗자루 엔티티를 그리는 렌더러입니다.
 */
public class BroomEntityRenderer extends EntityRenderer<BroomEntity> {
	private static final Identifier TEXTURE = WitchWardMod.id("textures/entity/broom.png");

	private final BroomEntityModel model;

	/**
	 * 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 컨텍스트
	 */
	public BroomEntityRenderer(EntityRendererFactory.Context context) {
		super(context);
		this.shadowRadius = 0.5F;
		this.model = new BroomEntityModel(context.getPart(BroomEntityModel.LAYER));
	}

	@Override
	public void render(
			BroomEntity entity,
			float yaw,
			float tickDelta,
			MatrixStack matrices,
			VertexConsumerProvider vertexConsumers,
			int light
	) {
		matrices.push();
		matrices.translate(0.0D, 0.15D, 0.0D);
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));
		matrices.scale(-1.0F, -1.0F, 1.0F);
		matrices.translate(0.0D, -1.501D, 0.0D);
		VertexConsumer consumer = vertexConsumers.getBuffer(this.model.getLayer(TEXTURE));
		this.model.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	@Override
	public Identifier getTexture(BroomEntity entity) {
		return TEXTURE;
	}

	/**
	 * 등록에 쓰는 모델 레이어를 반환합니다.
	 *
	 * @return 빗자루 모델 레이어
	 */
	public static EntityModelLayer layer() {
		return BroomEntityModel.LAYER;
	}
}
