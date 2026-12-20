package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.EclipseGuardianModel;
import net.haeun.witchward.entity.EclipseGuardianEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
/**
 * 밤의 균열 수호자의 발광 텍스처를 그립니다.
 */
public class EclipseGuardianGlowLayer extends EyesFeatureRenderer<EclipseGuardianEntity, EclipseGuardianModel<EclipseGuardianEntity>> {
	private static final RenderLayer GLOW = RenderLayer.getEyes(WitchWardMod.id("textures/entity/eclipse_guardian_glow.png"));

	/**
	 * 균열 수호자 발광 레이어를 생성합니다.
	 *
	 * @param context 부모 렌더러
	 */
	public EclipseGuardianGlowLayer(FeatureRendererContext<EclipseGuardianEntity, EclipseGuardianModel<EclipseGuardianEntity>> context) {
		super(context);
	}

	/**
	 * 발광 렌더 레이어를 반환합니다.
	 *
	 * @return eclipse_guardian_glow 레이어
	 */
	@Override
	public RenderLayer getEyesTexture() {
		return GLOW;
	}
}
