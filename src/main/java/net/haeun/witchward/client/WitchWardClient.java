package net.haeun.witchward.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.haeun.witchward.WitchWardMod;
import net.haeun.witchward.client.model.AshenWraithModel;
import net.haeun.witchward.client.model.BorealMonarchModel;
import net.haeun.witchward.client.model.BroomEntityModel;
import net.haeun.witchward.client.model.CinderImpModel;
import net.haeun.witchward.client.model.EclipseGuardianModel;
import net.haeun.witchward.client.model.FamiliarCatModel;
import net.haeun.witchward.client.model.FamiliarOwlModel;
import net.haeun.witchward.client.model.FrostRevenantModel;
import net.haeun.witchward.client.model.MireMatriarchModel;
import net.haeun.witchward.client.model.SolarPharaohModel;
import net.haeun.witchward.client.model.SwampWidowModel;
import net.haeun.witchward.client.model.ThornGolemModel;
import net.haeun.witchward.client.model.VoidAcolyteModel;
import net.haeun.witchward.client.model.WitchHatModel;
import net.haeun.witchward.client.render.AltarBlockEntityRenderer;
import net.haeun.witchward.client.render.AshenWraithRenderer;
import net.haeun.witchward.client.render.BroomEntityRenderer;
import net.haeun.witchward.client.render.EclipseGuardianRenderer;
import net.haeun.witchward.client.render.EclipseSlashRenderer;
import net.haeun.witchward.client.render.EclipseSunArmorRenderer;
import net.haeun.witchward.client.render.FamiliarEntityRenderer;
import net.haeun.witchward.client.render.GlowingMobRenderer;
import net.haeun.witchward.client.render.ThornGolemRenderer;
import net.haeun.witchward.client.render.WitchArmorRenderer;
import net.haeun.witchward.entity.BiomeBossRules;
import net.haeun.witchward.entity.EliteMobRules;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModBlocks;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

/**
 * Witch Ward 클라이언트 진입점입니다.
 */
public final class WitchWardClient implements ClientModInitializer {
	/**
	 * 제단 렌더러와 점술 팝업 수신기를 등록합니다.
	 */
	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.ALTAR, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.READING_TABLE, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CHALK_CIRCLE, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HERB_DRYING_RACK, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CRYSTAL_LAMP, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HERB_POT, RenderLayer.getCutout());
		BlockEntityRendererFactories.register(ModBlockEntities.ALTAR, AltarBlockEntityRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(BroomEntityModel.LAYER, BroomEntityModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.BROOM, BroomEntityRenderer::new);
		EntityRendererRegistry.register(ModEntities.PURIFYING_POTION, FlyingItemEntityRenderer::new);
		EntityRendererRegistry.register(ModEntities.WAND_FIREBALL, context -> new FlyingItemEntityRenderer<>(context, 0.75F, true));
		EntityRendererRegistry.register(ModEntities.ECLIPSE_SLASH, EclipseSlashRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(FamiliarCatModel.LAYER, FamiliarCatModel::getTexturedModelData);
		EntityModelLayerRegistry.registerModelLayer(FamiliarOwlModel.LAYER, FamiliarOwlModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.FAMILIAR, FamiliarEntityRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(EclipseGuardianModel.LAYER_LOCATION, EclipseGuardianModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.ECLIPSE_GUARDIAN, EclipseGuardianRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(AshenWraithModel.LAYER_LOCATION, AshenWraithModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.ASHEN_WRAITH, AshenWraithRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(ThornGolemModel.LAYER_LOCATION, ThornGolemModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.THORN_GOLEM, ThornGolemRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(CinderImpModel.LAYER_LOCATION, CinderImpModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.CINDER_IMP, context ->
				new GlowingMobRenderer<>(context, new CinderImpModel<>(context.getPart(CinderImpModel.LAYER_LOCATION)), 0.35F, EliteMobRules.IMP_ID));
		EntityModelLayerRegistry.registerModelLayer(SwampWidowModel.LAYER_LOCATION, SwampWidowModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.SWAMP_WIDOW, context ->
				new GlowingMobRenderer<>(context, new SwampWidowModel<>(context.getPart(SwampWidowModel.LAYER_LOCATION)), 0.8F, EliteMobRules.WIDOW_ID));
		EntityModelLayerRegistry.registerModelLayer(FrostRevenantModel.LAYER_LOCATION, FrostRevenantModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.FROST_REVENANT, context ->
				new GlowingMobRenderer<>(context, new FrostRevenantModel<>(context.getPart(FrostRevenantModel.LAYER_LOCATION)), 0.5F, EliteMobRules.REVENANT_ID));
		EntityModelLayerRegistry.registerModelLayer(VoidAcolyteModel.LAYER_LOCATION, VoidAcolyteModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.VOID_ACOLYTE, context ->
				new GlowingMobRenderer<>(context, new VoidAcolyteModel<>(context.getPart(VoidAcolyteModel.LAYER_LOCATION)), 0.5F, EliteMobRules.ACOLYTE_ID));
		EntityModelLayerRegistry.registerModelLayer(MireMatriarchModel.LAYER_LOCATION, MireMatriarchModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.MIRE_MATRIARCH, context ->
				new GlowingMobRenderer<>(context, new MireMatriarchModel<>(context.getPart(MireMatriarchModel.LAYER_LOCATION)), 1.0F, BiomeBossRules.MATRIARCH_ID));
		EntityModelLayerRegistry.registerModelLayer(BorealMonarchModel.LAYER_LOCATION, BorealMonarchModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.BOREAL_MONARCH, context ->
				new GlowingMobRenderer<>(context, new BorealMonarchModel<>(context.getPart(BorealMonarchModel.LAYER_LOCATION)), 0.9F, BiomeBossRules.MONARCH_ID));
		EntityModelLayerRegistry.registerModelLayer(SolarPharaohModel.LAYER_LOCATION, SolarPharaohModel::getTexturedModelData);
		EntityRendererRegistry.register(ModEntities.SOLAR_PHARAOH, context ->
				new GlowingMobRenderer<>(context, new SolarPharaohModel<>(context.getPart(SolarPharaohModel.LAYER_LOCATION)), 0.9F, BiomeBossRules.PHARAOH_ID));
		EntityRendererRegistry.register(ModEntities.ICICLE, FlyingItemEntityRenderer::new);
		EntityModelLayerRegistry.registerModelLayer(WitchHatModel.LAYER, WitchHatModel::getTexturedModelData);
		WitchArmorRenderer.register();
		EclipseSunArmorRenderer.register();
		DivinationClientNetworking.register();
		GrimoireClientNetworking.register();
		MoonPhaseHudOverlay.register();
		GuideHudOverlay.register();
		WitchWardMod.LOGGER.info("Registered Witch Ward client renderers");
	}
}
