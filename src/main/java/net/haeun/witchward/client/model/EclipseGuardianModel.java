package net.haeun.witchward.client.model;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class EclipseGuardianModel<T extends HostileEntity> extends EntityModel<T> {
    public static final EntityModelLayer LAYER_LOCATION = new EntityModelLayer(new Identifier("witch_ward", "eclipse_guardian"), "main");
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

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        ModelPartData torso = root.addChild("torso", ModelPartBuilder.create().uv(0, 0).cuboid(-5F, -14F, -3F, 10F, 14F, 6F), ModelTransform.of(0F, 12F, 0F, 0.0000F, 0.0000F, 0.0000F));
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 21).cuboid(-4F, -8F, -4F, 8F, 8F, 8F), ModelTransform.of(0F, -2F, 0F, 0.0000F, 0.0000F, 0.0000F));
        ModelPartData halo = root.addChild("halo", ModelPartBuilder.create(), ModelTransform.pivot(0F, -7F, 7.5F));
        ModelPartData rightArm = root.addChild("right_arm", ModelPartBuilder.create().uv(71, 38).cuboid(-4F, -1F, -2F, 4F, 15F, 5F), ModelTransform.of(-7F, -1F, 0F, 0.0000F, 0.0000F, 0.0000F));
        ModelPartData leftArm = root.addChild("left_arm", ModelPartBuilder.create().uv(34, 59).cuboid(0F, -1F, -2F, 4F, 15F, 5F), ModelTransform.of(7F, -1F, 0F, 0.0000F, 0.0000F, 0.0000F));
        ModelPartData rightLeg = root.addChild("right_leg", ModelPartBuilder.create().uv(0, 80).cuboid(-2F, 0F, -2.5F, 4F, 12F, 5F), ModelTransform.of(-2.8F, 12F, 0F, 0.0000F, 0.0000F, 0.0000F));
        ModelPartData leftLeg = root.addChild("left_leg", ModelPartBuilder.create().uv(42, 80).cuboid(-2F, 0F, -2.5F, 4F, 12F, 5F), ModelTransform.of(2.8F, 12F, 0F, 0.0000F, 0.0000F, 0.0000F));
        ModelPartData cape = root.addChild("cape", ModelPartBuilder.create().uv(84, 80).cuboid(-6F, 0F, 0F, 12F, 20F, 1F), ModelTransform.of(0F, -1F, 3.5F, 0.1745F, 0.0000F, 0.0000F));
        torso.addChild("waist", ModelPartBuilder.create().uv(33, 0).cuboid(-4F, -2F, -2.5F, 8F, 4F, 5F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        torso.addChild("chest_plate", ModelPartBuilder.create().uv(60, 0).cuboid(-6F, -13F, -4F, 12F, 8F, 2F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        torso.addChild("eclipse_core", ModelPartBuilder.create().uv(89, 0).cuboid(-2F, -11F, -5F, 4F, 4F, 1F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        head.addChild("mask", ModelPartBuilder.create().uv(33, 21).cuboid(-3F, -7F, -5F, 6F, 7F, 1F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        head.addChild("horn_l_base", ModelPartBuilder.create().uv(48, 21).cuboid(-6F, -11F, -2F, 2F, 5F, 3F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, -0.3142F));
        head.addChild("horn_l_tip", ModelPartBuilder.create().uv(59, 21).cuboid(-7F, -15F, -1F, 2F, 5F, 2F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, -0.1396F));
        head.addChild("horn_r_base", ModelPartBuilder.create().uv(68, 21).cuboid(4F, -11F, -2F, 2F, 5F, 3F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, 0.3142F));
        head.addChild("horn_r_tip", ModelPartBuilder.create().uv(79, 21).cuboid(5F, -15F, -1F, 2F, 5F, 2F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, 0.1396F));
        head.addChild("crown_gem", ModelPartBuilder.create().uv(88, 21).cuboid(-1F, -13F, -3F, 2F, 4F, 2F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        halo.addChild("halo_top", ModelPartBuilder.create().uv(97, 21).cuboid(-3F, -1F, -1F, 6F, 2F, 2F), ModelTransform.of(0F, -11F, 0F, 0.0000F, 0.0000F, 0.0000F));
        halo.addChild("halo_bot", ModelPartBuilder.create().uv(0, 38).cuboid(-3F, -1F, -1F, 6F, 2F, 2F), ModelTransform.of(0F, 11F, 0F, 0.0000F, 0.0000F, 0.0000F));
        halo.addChild("halo_l", ModelPartBuilder.create().uv(17, 38).cuboid(-1F, -3F, -1F, 2F, 6F, 2F), ModelTransform.of(-11F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        halo.addChild("halo_r", ModelPartBuilder.create().uv(26, 38).cuboid(-1F, -3F, -1F, 2F, 6F, 2F), ModelTransform.of(11F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        halo.addChild("halo_tl", ModelPartBuilder.create().uv(35, 38).cuboid(-1F, -1.5F, -1F, 2F, 3F, 2F), ModelTransform.of(-7.8F, -7.8F, 0F, 0.0000F, 0.0000F, -0.7854F));
        halo.addChild("halo_tr", ModelPartBuilder.create().uv(44, 38).cuboid(-1F, -1.5F, -1F, 2F, 3F, 2F), ModelTransform.of(7.8F, -7.8F, 0F, 0.0000F, 0.0000F, 0.7854F));
        halo.addChild("halo_bl", ModelPartBuilder.create().uv(53, 38).cuboid(-1F, -1.5F, -1F, 2F, 3F, 2F), ModelTransform.of(-7.8F, 7.8F, 0F, 0.0000F, 0.0000F, 0.7854F));
        halo.addChild("halo_br", ModelPartBuilder.create().uv(62, 38).cuboid(-1F, -1.5F, -1F, 2F, 3F, 2F), ModelTransform.of(7.8F, 7.8F, 0F, 0.0000F, 0.0000F, -0.7854F));
        rightArm.addChild("right_pauldron", ModelPartBuilder.create().uv(90, 38).cuboid(-5F, -3F, -4F, 7F, 6F, 8F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, -0.1745F));
        rightArm.addChild("right_spike", ModelPartBuilder.create().uv(0, 59).cuboid(-6F, -7F, -1F, 2F, 5F, 2F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, -0.3491F));
        rightArm.addChild("right_gauntlet", ModelPartBuilder.create().uv(9, 59).cuboid(-5F, 9F, -3F, 6F, 6F, 6F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        leftArm.addChild("left_pauldron", ModelPartBuilder.create().uv(53, 59).cuboid(-2F, -3F, -4F, 7F, 6F, 8F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, 0.1745F));
        leftArm.addChild("left_spike", ModelPartBuilder.create().uv(84, 59).cuboid(4F, -7F, -1F, 2F, 5F, 2F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, 0.3491F));
        leftArm.addChild("left_gauntlet", ModelPartBuilder.create().uv(93, 59).cuboid(-1F, 9F, -3F, 6F, 6F, 6F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        rightLeg.addChild("right_greave", ModelPartBuilder.create().uv(19, 80).cuboid(-2.5F, 5F, -3F, 5F, 7F, 6F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        leftLeg.addChild("left_greave", ModelPartBuilder.create().uv(61, 80).cuboid(-2.5F, 5F, -3F, 5F, 7F, 6F), ModelTransform.of(0F, 0F, 0F, 0.0000F, 0.0000F, 0.0000F));
        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.head.yaw = headYaw * ((float) Math.PI / 180F);
        this.head.pitch = headPitch * ((float) Math.PI / 180F);
        this.halo.roll = animationProgress * 0.04F;
        this.halo.pivotY = -7.0F + MathHelper.sin(animationProgress * 0.08F) * 1.1F;
        this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662F) * 0.9F * limbDistance;
        this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI) * 0.9F * limbDistance;
        this.rightArm.pitch = MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI) * 0.8F * limbDistance;
        this.leftArm.pitch = MathHelper.cos(limbAngle * 0.6662F) * 0.8F * limbDistance;
        this.cape.pitch = 0.1745F + Math.abs(MathHelper.sin(limbAngle * 0.35F)) * 0.25F * limbDistance + MathHelper.sin(animationProgress * 0.06F) * 0.05F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        torso.render(matrices, vertices, light, overlay, r, g, b, a);
        head.render(matrices, vertices, light, overlay, r, g, b, a);
        halo.render(matrices, vertices, light, overlay, r, g, b, a);
        rightArm.render(matrices, vertices, light, overlay, r, g, b, a);
        leftArm.render(matrices, vertices, light, overlay, r, g, b, a);
        rightLeg.render(matrices, vertices, light, overlay, r, g, b, a);
        leftLeg.render(matrices, vertices, light, overlay, r, g, b, a);
        cape.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
