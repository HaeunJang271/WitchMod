package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

/**
 * 본체 텍스처와 {@code _glow} 발광 텍스처를 함께 그리는 몹 렌더러입니다.
 *
 * @param <T> 몹 타입
 * @param <M> 모델 타입
 */
public class GlowingMobRenderer<T extends MobEntity, M extends EntityModel<T>> extends MobEntityRenderer<T, M> {
	private final Identifier texture;

	/**
	 * 발광 몹 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 컨텍스트
	 * @param model 모델
	 * @param shadowRadius 그림자 반경
	 * @param id 텍스처 이름
	 */
	public GlowingMobRenderer(EntityRendererFactory.Context context, M model, float shadowRadius, String id) {
		super(context, model, shadowRadius);
		this.texture = WitchWardMod.id("textures/entity/" + id + ".png");
		this.addFeature(new GlowLayer<>(this, RenderLayer.getEyes(WitchWardMod.id("textures/entity/" + id + "_glow.png"))));
	}

	@Override
	public Identifier getTexture(T entity) {
		return texture;
	}

	private static final class GlowLayer<T extends MobEntity, M extends EntityModel<T>> extends EyesFeatureRenderer<T, M> {
		private final RenderLayer glow;

		private GlowLayer(FeatureRendererContext<T, M> context, RenderLayer glow) {
			super(context);
			this.glow = glow;
		}

		@Override
		public RenderLayer getEyesTexture() {
			return glow;
		}
	}
}
