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

public class AshenWraithModel<T extends Monster> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("witch_ward", "ashen_wraith"), "main");
    private final ModelPart body, head, rightArm, leftArm, wisps;

    public AshenWraithModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.wisps = root.getChild("wisps");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -10F, -3F, 8F, 12F, 6F), PartPose.offsetAndRotation(0F, 8F, 0F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(75, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F), PartPose.offsetAndRotation(0F, -2F, 0F, 0.0000F, 0.0000F, 0.0000F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(87, 19).addBox(-3F, -1F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(-6F, -1F, 0F, -0.3142F, 0.0000F, -0.2443F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 36).addBox(-1F, -1F, -2F, 4F, 12F, 4F), PartPose.offsetAndRotation(6F, -1F, 0F, -0.3142F, 0.0000F, 0.2443F));
        PartDefinition wisps = root.addOrReplaceChild("wisps", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        body.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(29, 0).addBox(-5F, 0F, -3.5F, 10F, 9F, 7F), PartPose.offsetAndRotation(0F, 2F, 0F, 0.1396F, 0.0000F, 0.0000F));
        body.addOrReplaceChild("chest_glow", CubeListBuilder.create().texOffs(64, 0).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F), PartPose.offsetAndRotation(0F, -4F, -3.2F, 0.0000F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("hood_top", CubeListBuilder.create().texOffs(0, 19).addBox(-5F, -1F, -5F, 10F, 3F, 10F), PartPose.offsetAndRotation(0F, -8.5F, 0.5F, -0.1396F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("hood_back", CubeListBuilder.create().texOffs(41, 19).addBox(-5F, -5F, -1F, 10F, 10F, 3F), PartPose.offsetAndRotation(0F, -4F, 4.5F, 0.2094F, 0.0000F, 0.0000F));
        head.addOrReplaceChild("hood_tail", CubeListBuilder.create().texOffs(68, 19).addBox(-3F, -1F, -1F, 6F, 7F, 3F), PartPose.offsetAndRotation(0F, -7F, 7.2F, 0.4887F, 0.0000F, 0.0000F));
        rightArm.addOrReplaceChild("right_claw", CubeListBuilder.create().texOffs(104, 19).addBox(-2F, 0F, -1F, 4F, 4F, 3F), PartPose.offsetAndRotation(-1F, 10F, -1F, 0.0000F, 0.0000F, 0.0000F));
        leftArm.addOrReplaceChild("left_claw", CubeListBuilder.create().texOffs(17, 36).addBox(-2F, 0F, -1F, 4F, 4F, 3F), PartPose.offsetAndRotation(1F, 10F, -1F, 0.0000F, 0.0000F, 0.0000F));
        wisps.addOrReplaceChild("wisp_l", CubeListBuilder.create().texOffs(32, 36).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F), PartPose.offsetAndRotation(-10F, -2F, -2F, 0.0000F, 0.0000F, 0.0000F));
        wisps.addOrReplaceChild("wisp_r", CubeListBuilder.create().texOffs(45, 36).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F), PartPose.offsetAndRotation(10F, 1F, 2F, 0.0000F, 0.0000F, 0.0000F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        float hover = Mth.sin(ageInTicks * 0.1F) * 1.4F;
        this.body.y = 8.0F + hover;
        this.head.y = -2.0F + hover;
        this.rightArm.y = -1.0F + hover;
        this.leftArm.y = -1.0F + hover;
        this.wisps.yRot = ageInTicks * 0.08F;
        this.wisps.y = hover * 1.2F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {
        body.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        head.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        rightArm.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        leftArm.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
        wisps.render(poseStack, buffer, packedLight, packedOverlay, r, g, b, a);
    }
}
