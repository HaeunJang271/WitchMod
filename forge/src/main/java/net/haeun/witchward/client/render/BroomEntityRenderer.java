package net.haeun.witchward.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.BroomEntityModel;
import net.haeun.witchward.entity.BroomEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * 빗자루 엔티티를 그리는 렌더러입니다.
 */
public class BroomEntityRenderer extends EntityRenderer<BroomEntity> {
	private static final ResourceLocation TEXTURE = WitchWardMod.id("textures/entity/broom.png");

	private final BroomEntityModel model;

	/**
	 * 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 컨텍스트
	 */
	public BroomEntityRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 0.5F;
		this.model = new BroomEntityModel(context.bakeLayer(BroomEntityModel.LAYER));
	}

	@Override
	public void render(
			BroomEntity entity,
			float yaw,
			float tickDelta,
			PoseStack matrices,
			MultiBufferSource vertexConsumers,
			int light
	) {
		matrices.pushPose();
		matrices.translate(0.0D, 0.15D, 0.0D);
		matrices.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
		matrices.scale(-1.0F, -1.0F, 1.0F);
		matrices.translate(0.0D, -1.501D, 0.0D);
		VertexConsumer consumer = vertexConsumers.getBuffer(this.model.renderType(TEXTURE));
		this.model.renderToBuffer(matrices, consumer, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
		matrices.popPose();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	@Override
	public ResourceLocation getTextureLocation(BroomEntity entity) {
		return TEXTURE;
	}

	/**
	 * 등록에 쓰는 모델 레이어를 반환합니다.
	 *
	 * @return 빗자루 모델 레이어
	 */
	public static ModelLayerLocation layer() {
		return BroomEntityModel.LAYER;
	}
}
