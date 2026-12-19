package net.haeun.witchward.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.haeun.witchward.block.entity.AltarBlockEntity;
import net.haeun.witchward.block.entity.AltarInventory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 제단 위 공물을 공중에 띄워 회전시키는 렌더러입니다.
 */
public class AltarBlockEntityRenderer implements BlockEntityRenderer<AltarBlockEntity> {
	/**
	 * 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 컨텍스트
	 */
	public AltarBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public void render(
			AltarBlockEntity entity,
			float tickDelta,
			PoseStack matrices,
			MultiBufferSource vertexConsumers,
			int light,
			int overlay
	) {
		AltarInventory inventory = entity.getInventory();
		float time = entity.getLevel() == null ? 0.0F : entity.getLevel().getGameTime() + tickDelta;
		int rendered = 0;
		for (int slot = 0; slot < AltarInventory.SIZE; slot++) {
			ItemStack stack = inventory.getStack(slot);
			if (stack.isEmpty()) {
				continue;
			}
			matrices.pushPose();
			double angle = (Math.PI * 2.0D * rendered) / AltarInventory.SIZE + time * 0.03D;
			matrices.translate(0.5D + Math.cos(angle) * 0.28D, 1.15D + Math.sin(time * 0.08D) * 0.04D, 0.5D + Math.sin(angle) * 0.28D);
			matrices.mulPose(Axis.YP.rotationDegrees(time * 2.0F));
			matrices.scale(0.45F, 0.45F, 0.45F);
			int lightAbove = entity.getLevel() == null
					? light
					: LevelRenderer.getLightColor(entity.getLevel(), entity.getBlockPos().above());
			Minecraft.getInstance().getItemRenderer().renderStatic(
					stack,
					ItemDisplayContext.GROUND,
					lightAbove,
					OverlayTexture.NO_OVERLAY,
					matrices,
					vertexConsumers,
					entity.getLevel(),
					0
			);
			matrices.popPose();
			rendered++;
		}
	}
}
