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

public class EclipseGuardianModel<T extends Monster> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("witch_ward", "eclipse_guardian"), "main");
    private final ModelPart torso, head, halo, rightArm, leftArm, rightLeg, leftLeg, cape;

    public EclipseGuardianModel(ModelPart root) {
        this.torso = root.getChild("torso");
        this.head = root.getChild("head");
        this.halo = root.getChild("halo");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.cape = root.getChild("cape");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -14F, -3F, 10F, 14F, 6F), PartPose.offsetAndRotation(0F, 12F, 0F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 21).addBox(-4F, -8F, -4F, 8F, 8F, 8F), PartPose.offsetAndRotation(0F, -2F, 0F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition halo = root.addOrReplaceChild("halo", CubeListBuilder.create(), PartPose.offset(0F, -7F, 7.5F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(71, 38).addBox(-4F, -1F, -2F, 4F, 15F, 5F), PartPose.offsetAndRotation(-7F, -1F, 0F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(34, 59).addBox(0F, -1F, -2F, 4F, 15F, 5F), PartPose.offsetAndRotation(7F, -1F, 0F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 80).addBox(-2F, 0F, -2.5F, 4F, 12F, 5F), PartPose.offsetAndRotation(-2.8F, 12F, 0F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(42, 80).addBox(-2F, 0F, -2.5F, 4F, 12F, 5F), PartPose.offsetAndRotation(2.8F, 12F, 0F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition cape = root.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(84, 80).addBox(-6F, 0F, 0F, 12F, 20F, 1F), PartPose.offsetAndRotation(0F, -1F, 3.5F, 0.1745F, 0.0000F, 0.0000F));
        torso.addOrReplaceChild("waist", CubeListBuilder.create().texOffs(33, 0).addBox(-4F, -2F, -2.5F, 8F, 4F, 5F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        torso.addOrReplaceChild("chest_plate", CubeListBuilder.create().texOffs(60, 0).addBox(-6F, -13F, -4F, 12F, 8F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        torso.addOrReplaceChild("eclipse_core", CubeListBuilder.create().texOffs(89, 0).addBox(-2F, -11F, -5F, 4F, 4F, 1F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("mask", CubeListBuilder.create().texOffs(33, 21).addBox(-3F, -7F, -5F, 6F, 7F, 1F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("horn_l_base", CubeListBuilder.create().texOffs(48, 21).addBox(-6F, -11F, -2F, 2F, 5F, 3F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, -0.3142F));
        head.addOrReplaceChild("horn_l_tip", CubeListBuilder.create().texOffs(59, 21).addBox(-7F, -15F, -1F, 2F, 5F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, -0.1396F));
        head.addOrReplaceChild("horn_r_base", CubeListBuilder.create().texOffs(68, 21).addBox(4F, -11F, -2F, 2F, 5F, 3F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, 0.3142F));
        head.addOrReplaceChild("horn_r_tip", CubeListBuilder.create().texOffs(79, 21).addBox(5F, -15F, -1F, 2F, 5F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, 0.1396F));
        head.addOrReplaceChild("crown_gem", CubeListBuilder.create().texOffs(88, 21).addBox(-1F, -13F, -3F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        halo.addOrReplaceChild("halo_top", CubeListBuilder.create().texOffs(97, 21).addBox(-3F, -1F, -1F, 6F, 2F, 2F), PartPose.offsetAndRotation(0F, -11F, 0F, 0.0000F, 0.0000F, 0.0000F));
        halo.addOrReplaceChild("halo_bot", CubeListBuilder.create().texOffs(0, 38).addBox(-3F, -1F, -1F, 6F, 2F, 2F), PartPose.offsetAndRotation(0F, 11F, 0F, 0.0000F, 0.0000F, 0.0000F));
        halo.addOrReplaceChild("halo_l", CubeListBuilder.create().texOffs(17, 38).addBox(-1F, -3F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(-11F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        halo.addOrReplaceChild("halo_r", CubeListBuilder.create().texOffs(26, 38).addBox(-1F, -3F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(11F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        halo.addOrReplaceChild("halo_tl", CubeListBuilder.create().texOffs(35, 38).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F), PartPose.offsetAndRotation(-7.8F, -7.8F, 0F, 0.0000F, 0.0000F, -0.7854F));
        halo.addOrReplaceChild("halo_tr", CubeListBuilder.create().texOffs(44, 38).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F), PartPose.offsetAndRotation(7.8F, -7.8F, 0F, 0.0000F, 0.0000F, 0.7854F));
        halo.addOrReplaceChild("halo_bl", CubeListBuilder.create().texOffs(53, 38).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F), PartPose.offsetAndRotation(-7.8F, 7.8F, 0F, 0.0000F, 0.0000F, 0.7854F));
        halo.addOrReplaceChild("halo_br", CubeListBuilder.create().texOffs(62, 38).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F), PartPose.offsetAndRotation(7.8F, 7.8F, 0F, 0.0000F, 0.0000F, -0.7854F));
        rightArm.addOrReplaceChild("right_pauldron", CubeListBuilder.create().texOffs(90, 38).addBox(-5F, -3F, -4F, 7F, 6F, 8F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, -0.1745F));
        rightArm.addOrReplaceChild("right_spike", CubeListBuilder.create().texOffs(0, 59).addBox(-6F, -7F, -1F, 2F, 5F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, -0.3491F));
        rightArm.addOrReplaceChild("right_gauntlet", CubeListBuilder.create().texOffs(9, 59).addBox(-5F, 9F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        leftArm.addOrReplaceChild("left_pauldron", CubeListBuilder.create().texOffs(53, 59).addBox(-2F, -3F, -4F, 7F, 6F, 8F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, 0.1745F));
        leftArm.addOrReplaceChild("left_spike", CubeListBuilder.create().texOffs(84, 59).addBox(4F, -7F, -1F, 2F, 5F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, 0.3491F));
        leftArm.addOrReplaceChild("left_gauntlet", CubeListBuilder.create().texOffs(93, 59).addBox(-1F, 9F, -3F, 6F, 6F, 6F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        rightLeg.addOrReplaceChild("right_greave", CubeListBuilder.create().texOffs(19, 80).addBox(-2.5F, 5F, -3F, 5F, 7F, 6F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        leftLeg.addOrReplaceChild("left_greave", CubeListBuilder.create().texOffs(61, 80).addBox(-2.5F, 5F, -3F, 5F, 7F, 6F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.halo.zRot = ageInTicks * 0.04F;
        this.halo.y = -7.0F + Mth.sin(ageInTicks * 0.08F) * 1.1F;
        this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 0.9F * limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 0.9F * limbSwingAmount;
        this.rightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 0.8F * limbSwingAmount;
        this.leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 0.8F * limbSwingAmount;
        this.cape.xRot = 0.1745F + Math.abs(Mth.sin(limbSwing * 0.35F)) * 0.25F * limbSwingAmount + Mth.sin(ageInTicks * 0.06F) * 0.05F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        torso.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        head.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        halo.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        rightArm.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftArm.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        rightLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftLeg.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        cape.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
