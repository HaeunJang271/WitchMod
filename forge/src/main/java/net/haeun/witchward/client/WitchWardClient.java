package net.haeun.witchward.client;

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
import net.haeun.witchward.client.render.FamiliarEntityRenderer;
import net.haeun.witchward.client.render.GlowingMobRenderer;
import net.haeun.witchward.client.render.ThornGolemRenderer;
import net.haeun.witchward.client.render.WitchArmorRenderer;
import net.haeun.witchward.entity.BiomeBossRules;
import net.haeun.witchward.entity.EliteMobRules;
import net.haeun.witchward.registry.ModBlockEntities;
import net.haeun.witchward.registry.ModBlocks;
import net.haeun.witchward.registry.ModEntities;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Witch Ward Forge 클라이언트 진입점입니다.
 */
@Mod.EventBusSubscriber(modid = WitchWardMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class WitchWardClient {
	private WitchWardClient() {
	}

	/**
	 * 렌더 레이어, 블록 엔티티 렌더러, 패킷 수신기를 등록합니다.
	 *
	 * @param event 클라이언트 설정 이벤트
	 */
	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ItemBlockRenderTypes.setRenderLayer(ModBlocks.ALTAR, RenderType.cutout());
			ItemBlockRenderTypes.setRenderLayer(ModBlocks.READING_TABLE, RenderType.cutout());
			ItemBlockRenderTypes.setRenderLayer(ModBlocks.CHALK_CIRCLE, RenderType.cutout());
			ItemBlockRenderTypes.setRenderLayer(ModBlocks.HERB_DRYING_RACK, RenderType.cutout());
			ItemBlockRenderTypes.setRenderLayer(ModBlocks.CRYSTAL_LAMP, RenderType.cutout());
			ItemBlockRenderTypes.setRenderLayer(ModBlocks.HERB_POT, RenderType.cutout());
			BlockEntityRenderers.register(ModBlockEntities.ALTAR, AltarBlockEntityRenderer::new);
			EntityRenderers.register(ModEntities.BROOM, BroomEntityRenderer::new);
			EntityRenderers.register(ModEntities.PURIFYING_POTION, ThrownItemRenderer::new);
			EntityRenderers.register(ModEntities.WAND_FIREBALL, context -> new ThrownItemRenderer<>(context, 0.75F, true));
			EntityRenderers.register(ModEntities.ECLIPSE_SLASH, EclipseSlashRenderer::new);
			EntityRenderers.register(ModEntities.FAMILIAR, FamiliarEntityRenderer::new);
			EntityRenderers.register(ModEntities.ECLIPSE_GUARDIAN, EclipseGuardianRenderer::new);
			EntityRenderers.register(ModEntities.ASHEN_WRAITH, AshenWraithRenderer::new);
			EntityRenderers.register(ModEntities.THORN_GOLEM, ThornGolemRenderer::new);
			EntityRenderers.register(ModEntities.CINDER_IMP, context ->
					new GlowingMobRenderer<>(context, new CinderImpModel<>(context.bakeLayer(CinderImpModel.LAYER_LOCATION)), 0.35F, EliteMobRules.IMP_ID));
			EntityRenderers.register(ModEntities.SWAMP_WIDOW, context ->
					new GlowingMobRenderer<>(context, new SwampWidowModel<>(context.bakeLayer(SwampWidowModel.LAYER_LOCATION)), 0.8F, EliteMobRules.WIDOW_ID));
			EntityRenderers.register(ModEntities.FROST_REVENANT, context ->
					new GlowingMobRenderer<>(context, new FrostRevenantModel<>(context.bakeLayer(FrostRevenantModel.LAYER_LOCATION)), 0.5F, EliteMobRules.REVENANT_ID));
			EntityRenderers.register(ModEntities.VOID_ACOLYTE, context ->
					new GlowingMobRenderer<>(context, new VoidAcolyteModel<>(context.bakeLayer(VoidAcolyteModel.LAYER_LOCATION)), 0.5F, EliteMobRules.ACOLYTE_ID));
			EntityRenderers.register(ModEntities.MIRE_MATRIARCH, context ->
					new GlowingMobRenderer<>(context, new MireMatriarchModel<>(context.bakeLayer(MireMatriarchModel.LAYER_LOCATION)), 1.0F, BiomeBossRules.MATRIARCH_ID));
			EntityRenderers.register(ModEntities.BOREAL_MONARCH, context ->
					new GlowingMobRenderer<>(context, new BorealMonarchModel<>(context.bakeLayer(BorealMonarchModel.LAYER_LOCATION)), 0.9F, BiomeBossRules.MONARCH_ID));
			EntityRenderers.register(ModEntities.SOLAR_PHARAOH, context ->
					new GlowingMobRenderer<>(context, new SolarPharaohModel<>(context.bakeLayer(SolarPharaohModel.LAYER_LOCATION)), 0.9F, BiomeBossRules.PHARAOH_ID));
			EntityRenderers.register(ModEntities.ICICLE, ThrownItemRenderer::new);
			WitchArmorRenderer.register();
			DivinationClientNetworking.register();
			GrimoireClientNetworking.register();
			GuideHudOverlay.register();
			WitchWardMod.LOGGER.info("Registered Witch Ward client renderers");
		});
	}

	/**
	 * 엔티티 모델 레이어를 등록합니다.
	 *
	 * @param event 레이어 등록 이벤트
	 */
	@SubscribeEvent
	public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(BroomEntityModel.LAYER, BroomEntityModel::getTexturedModelData);
		event.registerLayerDefinition(FamiliarCatModel.LAYER, FamiliarCatModel::getTexturedModelData);
		event.registerLayerDefinition(FamiliarOwlModel.LAYER, FamiliarOwlModel::getTexturedModelData);
		event.registerLayerDefinition(WitchHatModel.LAYER, WitchHatModel::getTexturedModelData);
		event.registerLayerDefinition(EclipseGuardianModel.LAYER_LOCATION, EclipseGuardianModel::createBodyLayer);
		event.registerLayerDefinition(AshenWraithModel.LAYER_LOCATION, AshenWraithModel::createBodyLayer);
		event.registerLayerDefinition(ThornGolemModel.LAYER_LOCATION, ThornGolemModel::createBodyLayer);
		event.registerLayerDefinition(CinderImpModel.LAYER_LOCATION, CinderImpModel::createBodyLayer);
		event.registerLayerDefinition(SwampWidowModel.LAYER_LOCATION, SwampWidowModel::createBodyLayer);
		event.registerLayerDefinition(FrostRevenantModel.LAYER_LOCATION, FrostRevenantModel::createBodyLayer);
		event.registerLayerDefinition(VoidAcolyteModel.LAYER_LOCATION, VoidAcolyteModel::createBodyLayer);
		event.registerLayerDefinition(MireMatriarchModel.LAYER_LOCATION, MireMatriarchModel::createBodyLayer);
		event.registerLayerDefinition(BorealMonarchModel.LAYER_LOCATION, BorealMonarchModel::createBodyLayer);
		event.registerLayerDefinition(SolarPharaohModel.LAYER_LOCATION, SolarPharaohModel::createBodyLayer);
	}

	/**
	 * 달 위상과 가이드 HUD를 등록합니다.
	 *
	 * @param event GUI 오버레이 등록 이벤트
	 */
	@SubscribeEvent
	public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
		MoonPhaseHudOverlay.register(event);
		GuideHudOverlay.register(event);
	}

	/**
	 * 가이드 HUD 단축키를 등록합니다.
	 *
	 * @param event 단축키 등록 이벤트
	 */
	@SubscribeEvent
	public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
		GuideHudOverlay.register(event);
	}
}
