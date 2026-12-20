package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.AshenWraithModel;
import net.haeun.witchward.entity.AshenWraithEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * 잿빛 망령을 전용 모델과 텍스처로 그립니다.
 */
public class AshenWraithRenderer extends MobRenderer<AshenWraithEntity, AshenWraithModel<AshenWraithEntity>> {
	private static final ResourceLocation TEXTURE = WitchWardMod.id("textures/entity/ashen_wraith.png");

	/**
	 * 잿빛 망령 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 컨텍스트
	 */
	public AshenWraithRenderer(EntityRendererProvider.Context context) {
		super(context, new AshenWraithModel<>(context.bakeLayer(AshenWraithModel.LAYER_LOCATION)), 0.5F);
		this.addLayer(new AshenWraithGlowLayer(this));
	}

	/**
	 * 잿빛 망령 텍스처를 반환합니다.
	 *
	 * @param entity 잿빛 망령
	 * @return ashen_wraith 텍스처
	 */
	@Override
	public ResourceLocation getTextureLocation(AshenWraithEntity entity) {
		return TEXTURE;
	}
}
