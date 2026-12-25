package net.haeun.witchward.client.render;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.EclipseSlashEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * 초승달 참격을 빛나는 판 하나로 그립니다.
 */
public class EclipseSlashRenderer extends EntityRenderer<EclipseSlashEntity> {
	private static final ResourceLocation TEXTURE = WitchWardMod.id("textures/entity/eclipse_slash.png");
	/** 쏜 사람 눈높이에서도 면이 보이도록 판을 세우는 각도입니다. */
	private static final float TILT_DEGREES = -40.0F;
	private static final float ROLL_DEGREES = 12.0F;

	/**
	 * 참격 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 문맥
	 */
	public EclipseSlashRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public void render(
			EclipseSlashEntity entity,
			float yaw,
			float tickDelta,
			PoseStack matrices,
			MultiBufferSource vertexConsumers,
			int light
	) {
		float half = entity.slashWidth() / 2.0F;
		matrices.pushPose();
		matrices.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
		matrices.mulPose(Axis.XP.rotationDegrees(entity.getXRot() + TILT_DEGREES));
		matrices.mulPose(Axis.ZP.rotationDegrees(ROLL_DEGREES));
		VertexConsumer consumer = vertexConsumers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
		PoseStack.Pose entry = matrices.last();
		vertex(consumer, entry, -half, -half, 0.0F, 1.0F);
		vertex(consumer, entry, half, -half, 1.0F, 1.0F);
		vertex(consumer, entry, half, half, 1.0F, 0.0F);
		vertex(consumer, entry, -half, half, 0.0F, 0.0F);
		matrices.popPose();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	@Override
	public ResourceLocation getTextureLocation(EclipseSlashEntity entity) {
		return TEXTURE;
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose entry, float x, float z, float u, float v) {
		Matrix4f position = entry.pose();
		Matrix3f normal = entry.normal();
		consumer.vertex(position, x, 0.0F, z)
				.color(255, 255, 255, 255)
				.uv(u, v)
				.overlayCoords(OverlayTexture.NO_OVERLAY)
				.uv2(LightTexture.FULL_BRIGHT)
				.normal(normal, 0.0F, 1.0F, 0.0F)
				.endVertex();
	}
}
