package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.EclipseGuardianModel;
import net.haeun.witchward.entity.EclipseGuardianEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

/**
 * 밤의 균열 수호자를 전용 모델과 텍스처로 그립니다.
 */
public class EclipseGuardianRenderer extends MobEntityRenderer<EclipseGuardianEntity, EclipseGuardianModel<EclipseGuardianEntity>> {
	private static final Identifier TEXTURE = WitchWardMod.id("textures/entity/eclipse_guardian.png");

	/**
	 * 균열 수호자 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 컨텍스트
	 */
	public EclipseGuardianRenderer(EntityRendererFactory.Context context) {
		super(context, new EclipseGuardianModel<>(context.getPart(EclipseGuardianModel.LAYER_LOCATION)), 0.7F);
		this.addFeature(new EclipseGuardianGlowLayer(this));
	}

	/**
	 * 균열 수호자 텍스처를 반환합니다.
	 *
	 * @param entity 균열 수호자
	 * @return eclipse_guardian 텍스처
	 */
	@Override
	public Identifier getTexture(EclipseGuardianEntity entity) {
		return TEXTURE;
	}
}
