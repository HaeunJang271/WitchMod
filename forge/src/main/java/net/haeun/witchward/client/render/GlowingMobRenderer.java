package net.haeun.witchward.client.render;

import net.haeun.witchward.WitchWardMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/**
 * 본체 텍스처와 {@code _glow} 발광 텍스처를 함께 그리는 몹 렌더러입니다.
 *
 * @param <T> 몹 타입
 * @param <M> 모델 타입
 */
public class GlowingMobRenderer<T extends Mob, M extends EntityModel<T>> extends MobRenderer<T, M> {
	private final ResourceLocation texture;

	/**
	 * 발광 몹 렌더러를 생성합니다.
	 *
	 * @param context 렌더러 컨텍스트
	 * @param model 모델
	 * @param shadowRadius 그림자 반경
	 * @param id 텍스처 이름
	 */
	public GlowingMobRenderer(EntityRendererProvider.Context context, M model, float shadowRadius, String id) {
		super(context, model, shadowRadius);
		this.texture = WitchWardMod.id("textures/entity/" + id + ".png");
		this.addLayer(new GlowLayer<>(this, RenderType.eyes(WitchWardMod.id("textures/entity/" + id + "_glow.png"))));
	}

	@Override
	public ResourceLocation getTextureLocation(T entity) {
		return texture;
	}

	private static final class GlowLayer<T extends Mob, M extends EntityModel<T>> extends EyesLayer<T, M> {
		private final RenderType glow;

		private GlowLayer(RenderLayerParent<T, M> context, RenderType glow) {
			super(context);
			this.glow = glow;
		}

		@Override
		public RenderType renderType() {
			return glow;
		}
	}
}
