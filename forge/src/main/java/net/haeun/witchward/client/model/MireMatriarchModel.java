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

public class MireMatriarchModel<T extends Monster> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("witch_ward", "mire_matriarch"), "main");
    private final ModelPart skirt, body, head, rightArm, leftArm, spores;

    public MireMatriarchModel(ModelPart root) {
        this.skirt = root.getChild("skirt");
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.spores = root.getChild("spores");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition skirt = root.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(0, 0).addBox(-15.0F, -7.0F, -8.0F, 30.0F, 7.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        skirt.addOrReplaceChild("skirt_mid", CubeListBuilder.create().texOffs(0, 23).addBox(-12.0F, -14.0F, -6.0F, 24.0F, 7.0F, 12.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("skirt_upper", CubeListBuilder.create().texOffs(0, 42).addBox(-9.0F, -22.0F, -5.0F, 18.0F, 8.0F, 10.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("moss_hem_l", CubeListBuilder.create().texOffs(48, 84).addBox(-12.0F, -6.0F, -9.0F, 9.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("moss_hem_r", CubeListBuilder.create().texOffs(64, 79).addBox(3.0F, -6.0F, -9.0F, 9.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("root_l", CubeListBuilder.create().texOffs(20, 113).addBox(-20.0F, -2.0F, -3.0F, 5.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("root_r", CubeListBuilder.create().texOffs(20, 120).addBox(15.0F, -2.0F, -3.0F, 5.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("root_f", CubeListBuilder.create().texOffs(62, 74).addBox(-4.0F, -2.0F, -11.0F, 8.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("root_b", CubeListBuilder.create().texOffs(42, 79).addBox(-4.0F, -2.0F, 8.0F, 8.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("vine_l", CubeListBuilder.create().texOffs(120, 0).addBox(-16.0F, -13.0F, -5.0F, 1.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        skirt.addOrReplaceChild("vine_r", CubeListBuilder.create().texOffs(120, 16).addBox(15.0F, -13.0F, -5.0F, 1.0F, 13.0F, 3.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(72, 23).addBox(-7.0F, -14.0F, -5.0F, 14.0F, 14.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.12F, 0.0F, 0.0F));
        body.addOrReplaceChild("chest_moss", CubeListBuilder.create().texOffs(50, 64).addBox(-6.0F, -12.0F, -6.0F, 12.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("core_frame", CubeListBuilder.create().texOffs(36, 94).addBox(-3.0F, -8.0F, -6.0F, 6.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        body.addOrReplaceChild("back_hump", CubeListBuilder.create().texOffs(0, 60).addBox(-6.0F, -11.0F, 5.0F, 12.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(56, 47).addBox(-6.0F, -8.0F, -4.0F, 12.0F, 9.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -14.0F, -3.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("face_bark", CubeListBuilder.create().texOffs(20, 77).addBox(-5.0F, -7.0F, -5.0F, 10.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("brow", CubeListBuilder.create().texOffs(20, 85).addBox(-6.0F, -9.0F, -5.0F, 12.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(36, 89).addBox(-4.0F, 0.0F, -6.0F, 8.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("mush_c_stem", CubeListBuilder.create().texOffs(40, 123).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("mush_c_cap", CubeListBuilder.create().texOffs(92, 14).addBox(-3.0F, -13.0F, -3.0F, 7.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("mush_l_stem", CubeListBuilder.create().texOffs(20, 72).addBox(-6.0F, -11.0F, -3.0F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("mush_l_cap", CubeListBuilder.create().texOffs(16, 99).addBox(-8.0F, -13.0F, -5.0F, 5.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("mush_r_stem", CubeListBuilder.create().texOffs(62, 69).addBox(4.0F, -11.0F, -4.0F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        head.addOrReplaceChild("mush_r_cap", CubeListBuilder.create().texOffs(16, 106).addBox(2.0F, -13.0F, -6.0F, 5.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition hornL1 = head.addOrReplaceChild("horn_l1", CubeListBuilder.create().texOffs(76, 64).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offsetAndRotation(5.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.55F));
        PartDefinition hornL2 = hornL1.addOrReplaceChild("horn_l2", CubeListBuilder.create().texOffs(88, 64).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.5F));
        PartDefinition hornL3 = hornL1.addOrReplaceChild("horn_l3", CubeListBuilder.create().texOffs(40, 116).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, -0.5F));
        PartDefinition hornR1 = head.addOrReplaceChild("horn_r1", CubeListBuilder.create().texOffs(50, 69).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 7.0F, 3.0F), PartPose.offsetAndRotation(-5.0F, -8.0F, 0.0F, 0.0F, 0.0F, -0.55F));
        PartDefinition hornR2 = hornR1.addOrReplaceChild("horn_r2", CubeListBuilder.create().texOffs(120, 32).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, -0.5F));
        PartDefinition hornR3 = hornR1.addOrReplaceChild("horn_r3", CubeListBuilder.create().texOffs(48, 101).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, 0.5F));
        PartDefinition rightArm = body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(96, 62).addBox(-4.5F, -4.0F, -3.5F, 9.0F, 8.0F, 7.0F), PartPose.offsetAndRotation(-11.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.22F));
        rightArm.addOrReplaceChild("r_upper", CubeListBuilder.create().texOffs(0, 72).addBox(-2.5F, 3.0F, -2.5F, 5.0F, 12.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        rightArm.addOrReplaceChild("r_forearm", CubeListBuilder.create().texOffs(0, 103).addBox(-2.0F, 15.0F, -2.0F, 4.0F, 10.0F, 4.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition rightClaws = rightArm.addOrReplaceChild("right_claws", CubeListBuilder.create().texOffs(48, 120).addBox(-2.5F, 0.0F, -3.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 25.0F, 0.0F, 0.35F, 0.0F, 0.0F));
        rightClaws.addOrReplaceChild("r_claw2", CubeListBuilder.create().texOffs(56, 101).addBox(0.5F, 0.0F, -3.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        rightClaws.addOrReplaceChild("r_claw3", CubeListBuilder.create().texOffs(58, 89).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition leftArm = body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(96, 47).addBox(-4.5F, -4.0F, -3.5F, 9.0F, 8.0F, 7.0F), PartPose.offsetAndRotation(11.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.22F));
        leftArm.addOrReplaceChild("l_upper", CubeListBuilder.create().texOffs(30, 60).addBox(-2.5F, 3.0F, -2.5F, 5.0F, 12.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        leftArm.addOrReplaceChild("l_forearm", CubeListBuilder.create().texOffs(0, 89).addBox(-2.0F, 15.0F, -2.0F, 4.0F, 10.0F, 4.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition leftClaws = leftArm.addOrReplaceChild("left_claws", CubeListBuilder.create().texOffs(120, 41).addBox(-2.5F, 0.0F, -3.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 25.0F, 0.0F, 0.35F, 0.0F, 0.0F));
        leftClaws.addOrReplaceChild("l_claw2", CubeListBuilder.create().texOffs(48, 108).addBox(0.5F, 0.0F, -3.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        leftClaws.addOrReplaceChild("l_claw3", CubeListBuilder.create().texOffs(48, 114).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition spores = root.addOrReplaceChild("spores", CubeListBuilder.create().texOffs(92, 0).addBox(-3.5F, -4.5F, -3.5F, 7.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 9.0F, 0.0F, 0.0F, 0.0F));
        spores.addOrReplaceChild("sac_l", CubeListBuilder.create().texOffs(0, 117).addBox(-12.0F, -9.0F, -3.0F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        spores.addOrReplaceChild("sac_r", CubeListBuilder.create().texOffs(16, 89).addBox(8.0F, 0.0F, -2.0F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        spores.addOrReplaceChild("pod_l", CubeListBuilder.create().texOffs(84, 74).addBox(-8.0F, 2.0F, -2.0F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        spores.addOrReplaceChild("pod_r", CubeListBuilder.create().texOffs(36, 101).addBox(7.0F, -13.0F, -1.0F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        spores.addOrReplaceChild("tendril1", CubeListBuilder.create().texOffs(40, 107).addBox(-2.0F, 3.0F, 1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        spores.addOrReplaceChild("tendril2", CubeListBuilder.create().texOffs(50, 94).addBox(2.0F, 4.0F, 2.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        float breathe = Mth.sin(ageInTicks * 0.06F);
        this.body.xRot = 0.12F + breathe * 0.03F;
        this.skirt.zRot = Mth.sin(ageInTicks * 0.05F) * 0.02F;
        this.rightArm.zRot = 0.22F + Mth.sin(ageInTicks * 0.05F) * 0.06F;
        this.leftArm.zRot = -0.22F - Mth.sin(ageInTicks * 0.05F + 1.0F) * 0.06F;
        this.rightArm.xRot = Mth.cos(limbSwing * 0.5F) * 0.3F * limbSwingAmount;
        this.leftArm.xRot = Mth.cos(limbSwing * 0.5F + (float) Math.PI) * 0.3F * limbSwingAmount;
        this.spores.yRot = ageInTicks * 0.06F;
        this.spores.y = -2.0F + Mth.sin(ageInTicks * 0.08F) * 1.6F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        skirt.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        body.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        spores.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
