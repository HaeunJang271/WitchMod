package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.EclipseGuardianModel;
import net.haeun.witchward.entity.EclipseGuardianEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * 밤의 균열 수호자를 전용 모델과 텍스처로 그립니다.
 */
public class EclipseGuardianRenderer extends MobRenderer<EclipseGuardianEntity, EclipseGuardianModel<EclipseGuardianEntity>> {
	private static final ResourceLocation TEXTURE = WitchWardMod.id("textures/entity/eclipse_guardian.png");

	/**
	 * 균열 수호자 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 컨텍스트
	 */
	public EclipseGuardianRenderer(EntityRendererProvider.Context context) {
		super(context, new EclipseGuardianModel<>(context.bakeLayer(EclipseGuardianModel.LAYER_LOCATION)), 0.7F);
		this.addLayer(new EclipseGuardianGlowLayer(this));
	}

	/**
	 * 균열 수호자 텍스처를 반환합니다.
	 *
	 * @param entity 균열 수호자
	 * @return eclipse_guardian 텍스처
	 */
	@Override
	public ResourceLocation getTextureLocation(EclipseGuardianEntity entity) {
		return TEXTURE;
	}
}
