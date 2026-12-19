package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.FamiliarCatModel;
import net.haeun.witchward.client.model.FamiliarDispatchModel;
import net.haeun.witchward.client.model.FamiliarOwlModel;
import net.haeun.witchward.entity.FamiliarEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * 고양이/부엉이 사역마를 그리는 렌더러입니다.
 */
public class FamiliarEntityRenderer extends MobRenderer<FamiliarEntity, FamiliarDispatchModel> {
	private static final ResourceLocation CAT_TEXTURE = WitchWardMod.id("textures/entity/familiar_cat.png");
	private static final ResourceLocation OWL_TEXTURE = WitchWardMod.id("textures/entity/familiar_owl.png");

	/**
	 * 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 컨텍스트
	 */
	public FamiliarEntityRenderer(EntityRendererProvider.Context context) {
		super(
				context,
				new FamiliarDispatchModel(context.bakeLayer(FamiliarCatModel.LAYER), context.bakeLayer(FamiliarOwlModel.LAYER)),
				0.35F
		);
	}

	/**
	 * 종류에 맞는 임시 스킨을 반환합니다.
	 *
	 * @param entity 사역마
	 * @return 텍스처
	 */
	@Override
	public ResourceLocation getTextureLocation(FamiliarEntity entity) {
		return entity.isCat() ? CAT_TEXTURE : OWL_TEXTURE;
	}
}
