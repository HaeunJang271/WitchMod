package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.AshenWraithModel;
import net.haeun.witchward.entity.AshenWraithEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
/**
 * 잿빛 망령의 발광 텍스처를 그립니다.
 */
public class AshenWraithGlowLayer extends EyesFeatureRenderer<AshenWraithEntity, AshenWraithModel<AshenWraithEntity>> {
	private static final RenderLayer GLOW = RenderLayer.getEyes(WitchWardMod.id("textures/entity/ashen_wraith_glow.png"));

	/**
	 * 잿빛 망령 발광 레이어를 생성합니다.
	 *
	 * @param context 부모 렌더러
	 */
	public AshenWraithGlowLayer(FeatureRendererContext<AshenWraithEntity, AshenWraithModel<AshenWraithEntity>> context) {
		super(context);
	}

	/**
	 * 발광 렌더 레이어를 반환합니다.
	 *
	 * @return ashen_wraith_glow 레이어
	 */
	@Override
	public RenderLayer getEyesTexture() {
		return GLOW;
	}
}
