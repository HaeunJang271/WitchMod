package net.haeun.witchward.client.render;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.entity.EclipseSlashEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/**
 * 초승달 참격을 빛나는 판 하나로 그립니다.
 */
public class EclipseSlashRenderer extends EntityRenderer<EclipseSlashEntity> {
	private static final Identifier TEXTURE = WitchWardMod.id("textures/entity/eclipse_slash.png");
	/** 쏜 사람 눈높이에서도 면이 보이도록 판을 세우는 각도입니다. */
	private static final float TILT_DEGREES = -40.0F;
	private static final float ROLL_DEGREES = 12.0F;

	/**
	 * 참격 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 문맥
	 */
	public EclipseSlashRenderer(EntityRendererFactory.Context context) {
		super(context);
	}

	@Override
	public void render(
			EclipseSlashEntity entity,
			float yaw,
			float tickDelta,
			MatrixStack matrices,
			VertexConsumerProvider vertexConsumers,
			int light
	) {
		float half = entity.slashWidth() / 2.0F;
		matrices.push();
		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-entity.getYaw()));
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(entity.getPitch() + TILT_DEGREES));
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(ROLL_DEGREES));
		VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(TEXTURE));
		MatrixStack.Entry entry = matrices.peek();
		vertex(consumer, entry, -half, -half, 0.0F, 1.0F);
		vertex(consumer, entry, half, -half, 1.0F, 1.0F);
		vertex(consumer, entry, half, half, 1.0F, 0.0F);
		vertex(consumer, entry, -half, half, 0.0F, 0.0F);
		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	@Override
	public Identifier getTexture(EclipseSlashEntity entity) {
		return TEXTURE;
	}

	private static void vertex(VertexConsumer consumer, MatrixStack.Entry entry, float x, float z, float u, float v) {
		Matrix4f position = entry.getPositionMatrix();
		Matrix3f normal = entry.getNormalMatrix();
		consumer.vertex(position, x, 0.0F, z)
				.color(255, 255, 255, 255)
				.texture(u, v)
				.overlay(OverlayTexture.DEFAULT_UV)
				.light(LightmapTextureManager.MAX_LIGHT_COORDINATE)
				.normal(normal, 0.0F, 1.0F, 0.0F)
				.next();
	}
}
