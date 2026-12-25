package net.haeun.witchward.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Monster;

public class SolarPharaohModel<T extends Monster> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("witch_ward", "solar_pharaoh"), "main");
    private final ModelPart skirt, body, head, eclipseHalo, sunRays, rightArm, leftArm, rightLeg, leftLeg;

    public SolarPharaohModel(ModelPart root) {
        this.skirt = root.getChild("skirt");
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.eclipseHalo = root.getChild("eclipse_halo");
        this.sunRays = root.getChild("sun_rays");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(52, 58).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F), PartPose.offsetAndRotation(-4.5F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("r_greave", CubeListBuilder.create().texOffs(102, 91).addBox(-3.0F, 2.0F, -3.5F, 6.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        rightLeg.addOrReplaceChild("r_sandal", CubeListBuilder.create().texOffs(0, 23).addBox(-3.0F, 9.0F, -3.5F, 6.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 76).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F), PartPose.offsetAndRotation(4.5F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftLeg.addOrReplaceChild("l_greave", CubeListBuilder.create().texOffs(102, 85).addBox(-3.0F, 2.0F, -3.5F, 6.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        leftLeg.addOrReplaceChild("l_sandal", CubeListBuilder.create().texOffs(42, 120).addBox(-3.0F, 9.0F, -3.5F, 6.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition skirt = root.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 43).addBox(-8.0F, -2.0F, -4.0F, 16.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        skirt.addOrReplaceChild("layer1", CubeListBuilder.create().texOffs(52, 31).addBox(-10.0F, 1.0F, -4.0F, 20.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("layer2", CubeListBuilder.create().texOffs(48, 16).addBox(-12.0F, 4.0F, -5.0F, 24.0F, 5.0F, 10.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("hem", CubeListBuilder.create().texOffs(48, 0).addBox(-11.0F, 9.0F, -5.0F, 22.0F, 6.0F, 10.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("apron", CubeListBuilder.create().texOffs(52, 73).addBox(-3.0F, 1.0F, -6.0F, 6.0F, 18.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("tassel_l", CubeListBuilder.create().texOffs(94, 79).addBox(-13.0F, 4.0F, -3.0F, 1.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("tassel_r", CubeListBuilder.create().texOffs(118, 63).addBox(12.0F, 4.0F, -3.0F, 1.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -16.0F, -4.0F, 16.0F, 15.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("cuirass", CubeListBuilder.create().texOffs(0, 65).addBox(-8.0F, -15.0F, -5.0F, 16.0F, 10.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(22, 23).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(0, 31).addBox(-9.0F, -16.0F, -5.5F, 18.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("back_plate", CubeListBuilder.create().texOffs(72, 58).addBox(-5.0F, -14.0F, 4.0F, 10.0F, 10.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(52, 42).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -16.0F, -1.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("nemes_top", CubeListBuilder.create().texOffs(0, 54).addBox(-7.0F, -9.0F, -5.0F, 14.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("nemes_l", CubeListBuilder.create().texOffs(0, 106).addBox(-9.0F, -6.0F, -5.0F, 4.0F, 10.0F, 7.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("nemes_r", CubeListBuilder.create().texOffs(22, 76).addBox(5.0F, -6.0F, -5.0F, 4.0F, 10.0F, 7.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("brow_band", CubeListBuilder.create().texOffs(0, 123).addBox(-5.0F, -8.0F, -6.0F, 10.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(34, 65).addBox(-1.5F, 1.0F, -6.5F, 3.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("cobra_hood", CubeListBuilder.create().texOffs(34, 70).addBox(-2.0F, -12.0F, -6.0F, 4.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("cobra_head", CubeListBuilder.create().texOffs(118, 81).addBox(-1.0F, -14.0F, -6.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition rightArm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(22, 106).addBox(-4.5F, -4.0F, -3.0F, 9.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(-11.0F, -13.0F, 0.0F, 0.0F, 0.0F, 0.14F));
        rightArm.addOrReplaceChild("r_upper", CubeListBuilder.create().texOffs(52, 105).addBox(-2.0F, 1.0F, -2.0F, 4.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        rightArm.addOrReplaceChild("r_bracer", CubeListBuilder.create().texOffs(66, 73).addBox(-2.5F, 12.0F, -2.5F, 5.0F, 8.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        rightArm.addOrReplaceChild("r_hand", CubeListBuilder.create().texOffs(102, 77).addBox(-2.0F, 20.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition rightPauldronSpike = rightArm.addOrReplaceChild("right_pauldron_spike", CubeListBuilder.create().texOffs(72, 86).addBox(-1.0F, -6.0F, -2.5F, 2.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(-3.5F, -3.0F, 0.0F, 0.0F, 0.0F, -0.55F));
        PartDefinition scepter = rightArm.addOrReplaceChild("scepter", CubeListBuilder.create().texOffs(44, 54).addBox(-1.0F, -38.0F, -1.0F, 2.0F, 50.0F, 2.0F), PartPose.offsetAndRotation(-1.5F, 22.0F, 0.0F, 0.0F, 0.0F, -0.14F));
        scepter.addOrReplaceChild("scepter_orb", CubeListBuilder.create().texOffs(22, 118).addBox(-2.5F, -42.0F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        scepter.addOrReplaceChild("scepter_wing_l", CubeListBuilder.create().texOffs(66, 86).addBox(-4.0F, -41.0F, -1.0F, 2.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        scepter.addOrReplaceChild("scepter_wing_r", CubeListBuilder.create().texOffs(108, 31).addBox(2.0F, -41.0F, -1.0F, 2.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        scepter.addOrReplaceChild("scepter_tip", CubeListBuilder.create().texOffs(118, 76).addBox(-1.0F, -45.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition leftArm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 93).addBox(-4.5F, -4.0F, -3.0F, 9.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(11.0F, -13.0F, 0.0F, 0.0F, 0.0F, -0.14F));
        leftArm.addOrReplaceChild("l_upper", CubeListBuilder.create().texOffs(112, 0).addBox(-2.0F, 1.0F, -2.0F, 4.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        leftArm.addOrReplaceChild("l_bracer", CubeListBuilder.create().texOffs(52, 92).addBox(-2.5F, 12.0F, -2.5F, 5.0F, 8.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        leftArm.addOrReplaceChild("l_hand", CubeListBuilder.create().texOffs(72, 97).addBox(-2.0F, 20.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition leftPauldronSpike = leftArm.addOrReplaceChild("left_pauldron_spike", CubeListBuilder.create().texOffs(30, 93).addBox(-1.0F, -6.0F, -2.5F, 2.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(3.5F, -3.0F, 0.0F, 0.0F, 0.0F, 0.55F));
        PartDefinition sunRays = root.addOrReplaceChild("sun_rays", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -14.0F, 13.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rayC = sunRays.addOrReplaceChild("ray_c", CubeListBuilder.create().texOffs(120, 15).addBox(-1.5F, -24.0F, 0.0F, 3.0F, 24.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition rayP1 = sunRays.addOrReplaceChild("ray_p1", CubeListBuilder.create().texOffs(120, 40).addBox(-1.5F, -22.0F, 0.0F, 3.0F, 22.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.42F));
        PartDefinition rayN1 = sunRays.addOrReplaceChild("ray_n1", CubeListBuilder.create().texOffs(68, 105).addBox(-1.5F, -22.0F, 0.0F, 3.0F, 22.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.42F));
        PartDefinition rayP2 = sunRays.addOrReplaceChild("ray_p2", CubeListBuilder.create().texOffs(86, 69).addBox(-1.5F, -20.0F, 0.0F, 3.0F, 20.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.82F));
        PartDefinition rayN2 = sunRays.addOrReplaceChild("ray_n2", CubeListBuilder.create().texOffs(94, 58).addBox(-1.5F, -20.0F, 0.0F, 3.0F, 20.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.82F));
        PartDefinition rayP3 = sunRays.addOrReplaceChild("ray_p3", CubeListBuilder.create().texOffs(110, 58).addBox(-1.5F, -18.0F, 0.0F, 3.0F, 18.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.18F));
        PartDefinition rayN3 = sunRays.addOrReplaceChild("ray_n3", CubeListBuilder.create().texOffs(102, 58).addBox(-1.5F, -18.0F, 0.0F, 3.0F, 18.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.18F));
        PartDefinition eclipseHalo = root.addOrReplaceChild("eclipse_halo", CubeListBuilder.create().texOffs(88, 42).addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -27.0F, 10.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition ring0 = eclipseHalo.addOrReplaceChild("ring0", CubeListBuilder.create().texOffs(72, 69).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -12.5F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition ring1 = eclipseHalo.addOrReplaceChild("ring1", CubeListBuilder.create().texOffs(88, 92).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(8.84F, -8.84F, 0.0F, 0.0F, 0.0F, 0.7854F));
        PartDefinition ring2 = eclipseHalo.addOrReplaceChild("ring2", CubeListBuilder.create().texOffs(88, 96).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(12.5F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5708F));
        PartDefinition ring3 = eclipseHalo.addOrReplaceChild("ring3", CubeListBuilder.create().texOffs(102, 97).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(8.84F, 8.84F, 0.0F, 0.0F, 0.0F, 2.3562F));
        PartDefinition ring4 = eclipseHalo.addOrReplaceChild("ring4", CubeListBuilder.create().texOffs(88, 100).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 12.5F, 0.0F, 0.0F, 0.0F, 3.1416F));
        PartDefinition ring5 = eclipseHalo.addOrReplaceChild("ring5", CubeListBuilder.create().texOffs(102, 101).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-8.84F, 8.84F, 0.0F, 0.0F, 0.0F, 3.927F));
        PartDefinition ring6 = eclipseHalo.addOrReplaceChild("ring6", CubeListBuilder.create().texOffs(88, 104).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-12.5F, 0.0F, 0.0F, 0.0F, 0.0F, 4.7124F));
        PartDefinition ring7 = eclipseHalo.addOrReplaceChild("ring7", CubeListBuilder.create().texOffs(102, 105).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-8.84F, -8.84F, 0.0F, 0.0F, 0.0F, 5.4978F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.eclipseHalo.zRot = ageInTicks * 0.02F;
        this.eclipseHalo.y = -27.0F + Mth.sin(ageInTicks * 0.06F) * 1.0F;
        this.sunRays.zRot = Mth.sin(ageInTicks * 0.04F) * 0.05F;
        this.skirt.zRot = Mth.sin(ageInTicks * 0.05F) * 0.015F;
        this.rightArm.xRot = Mth.cos(limbSwing * 0.5F + (float) Math.PI) * 0.15F * limbSwingAmount;
        this.leftArm.xRot = Mth.cos(limbSwing * 0.5F) * 0.35F * limbSwingAmount;
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.6F) * 0.55F * limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(limbSwing * 0.6F + (float) Math.PI) * 0.55F * limbSwingAmount;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        rightLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        skirt.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        body.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        sunRays.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        eclipseHalo.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
