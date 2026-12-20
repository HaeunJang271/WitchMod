package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.ThornGolemModel;
import net.haeun.witchward.entity.ThornGolemEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;

/**
 * 가시 골렘의 발광 텍스처를 그립니다.
 */
public class ThornGolemGlowLayer extends EyesLayer<ThornGolemEntity, ThornGolemModel<ThornGolemEntity>> {
	private static final RenderType GLOW = RenderType.eyes(WitchWardMod.id("textures/entity/thorn_golem_glow.png"));

	/**
	 * 가시 골렘 발광 레이어를 생성합니다.
	 *
	 * @param context 부모 렌더러
	 */
	public ThornGolemGlowLayer(RenderLayerParent<ThornGolemEntity, ThornGolemModel<ThornGolemEntity>> context) {
		super(context);
	}

	/**
	 * 발광 렌더 타입을 반환합니다.
	 *
	 * @return thorn_golem_glow 레이어
	 */
	@Override
	public RenderType renderType() {
		return GLOW;
	}
}
