package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.AshenWraithModel;
import net.haeun.witchward.entity.AshenWraithEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;

/**
 * 잿빛 망령의 발광 텍스처를 그립니다.
 */
public class AshenWraithGlowLayer extends EyesLayer<AshenWraithEntity, AshenWraithModel<AshenWraithEntity>> {
	private static final RenderType GLOW = RenderType.eyes(WitchWardMod.id("textures/entity/ashen_wraith_glow.png"));

	/**
	 * 잿빛 망령 발광 레이어를 생성합니다.
	 *
	 * @param context 부모 렌더러
	 */
	public AshenWraithGlowLayer(RenderLayerParent<AshenWraithEntity, AshenWraithModel<AshenWraithEntity>> context) {
		super(context);
	}

	/**
	 * 발광 렌더 타입을 반환합니다.
	 *
	 * @return ashen_wraith_glow 레이어
	 */
	@Override
	public RenderType renderType() {
		return GLOW;
	}
}
