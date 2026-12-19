package net.haeun.witchward.client.render;

import net.haeun.witchward.block.entity.AltarBlockEntity;
import net.haeun.witchward.block.entity.AltarInventory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;

/**
 * 제단 위 공물을 공중에 띄워 회전시키는 렌더러입니다.
 */
public class AltarBlockEntityRenderer implements BlockEntityRenderer<AltarBlockEntity> {
	/**
	 * 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 컨텍스트
	 */
	public AltarBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
	}

	@Override
	public void render(
			AltarBlockEntity entity,
			float tickDelta,
			MatrixStack matrices,
			VertexConsumerProvider vertexConsumers,
			int light,
			int overlay
	) {
		AltarInventory inventory = entity.getInventory();
		float time = entity.getWorld() == null ? 0.0F : entity.getWorld().getTime() + tickDelta;
		int rendered = 0;
		for (int slot = 0; slot < AltarInventory.SIZE; slot++) {
			ItemStack stack = inventory.getStack(slot);
			if (stack.isEmpty()) {
				continue;
			}
			matrices.push();
			double angle = (Math.PI * 2.0D * rendered) / AltarInventory.SIZE + time * 0.03D;
			matrices.translate(0.5D + Math.cos(angle) * 0.28D, 1.15D + Math.sin(time * 0.08D) * 0.04D, 0.5D + Math.sin(angle) * 0.28D);
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(time * 2.0F));
			matrices.scale(0.45F, 0.45F, 0.45F);
			int lightAbove = entity.getWorld() == null
					? light
					: WorldRenderer.getLightmapCoordinates(entity.getWorld(), entity.getPos().up());
			MinecraftClient.getInstance().getItemRenderer().renderItem(
					stack,
					ModelTransformationMode.GROUND,
					lightAbove,
					OverlayTexture.DEFAULT_UV,
					matrices,
					vertexConsumers,
					entity.getWorld(),
					0
			);
			matrices.pop();
			rendered++;
		}
	}
}
