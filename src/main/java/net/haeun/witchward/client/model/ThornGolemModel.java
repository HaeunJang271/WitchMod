package net.haeun.witchward.client.model;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class ThornGolemModel<T extends HostileEntity> extends EntityModel<T> {
    public static final EntityModelLayer LAYER_LOCATION = new EntityModelLayer(new Identifier("witch_ward", "thorn_golem"), "main");
    private final ModelPart torso, head, rightArm, leftArm, rightLeg, leftLeg;

    public ThornGolemModel(ModelPart root) {
        this.torso = root.getChild("torso");
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        ModelPartData torso = root.addChild("torso", ModelPartBuilder.create().uv(0, 0).cuboid(-7F, -14F, -5F, 14F, 15F, 10F), ModelTransform.of(0F, 10F, 0F, 0.0000F, 0.0000F, 0.0000F));
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(91, 0).cuboid(-4F, -6F, -4F, 8F, 7F, 7F), ModelTransform.of(0F, -5F, -2F, 0.0000F, 0.0000F, 0.0000F));
        ModelPartData rightArm = root.addChild("right_arm", ModelPartBuilder.create().uv(18, 26).cuboid(-3F, -1F, -3F, 6F, 19F, 6F), ModelTransform.of(-10F, -2F, 0F, 0.0000F, 0.0000F, 0.0000F));
        ModelPartData leftArm = root.addChild("left_arm", ModelPartBuilder.create().uv(0, 52).cuboid(-3F, -1F, -3F, 6F, 19F, 6F), ModelTransform.of(10F, -2F, 0F, 0.0000F, 0.0000F, 0.0000F));
        ModelPartData rightLeg = root.addChild("right_leg", ModelPartBuilder.create().uv(91, 52).cuboid(-3F, 0F, -3F, 6F, 13F, 6F), ModelTransform.of(-4F, 11F, 0F, 0.0000F, 0.0000F, 0.0000F));
        ModelPartData leftLeg = root.addChild("left_leg", ModelPartBuilder.create().uv(0, 78).cuboid(-3F, 0F, -3F, 6F, 13F, 6F), ModelTransform.of(4F, 11F, 0F, 0.0000F, 0.0000F, 0.0000F));
        torso.addChild("rune_core", ModelPartBuilder.create().uv(49, 0).cuboid(-3F, -3F, -0.5F, 6F, 6F, 1F), ModelTransform.of(0F, -8F, -5.2F, 0.0000F, 0.0000F, 0.0000F));
        torso.addChild("back_shrine", ModelPartBuilder.create().uv(64, 0).cuboid(-4F, -5F, -2F, 8F, 6F, 5F), ModelTransform.of(0F, -14F, 3F, 0.0000F, 0.0000F, 0.0000F));
        head.addChild("antler_l", ModelPartBuilder.create().uv(0, 26).cuboid(-1F, -6F, -1F, 2F, 6F, 2F), ModelTransform.of(-4F, -6F, 0F, 0.0000F, 0.0000F, -0.4189F));
        head.addChild("antler_r", ModelPartBuilder.create().uv(9, 26).cuboid(-1F, -6F, -1F, 2F, 6F, 2F), ModelTransform.of(4F, -6F, 0F, 0.0000F, 0.0000F, 0.4189F));
        rightArm.addChild("right_shldr", ModelPartBuilder.create().uv(43, 26).cuboid(-4F, -3F, -4F, 8F, 7F, 8F), ModelTransform.of(0F, -2F, 0F, 0.0000F, 0.0000F, -0.1396F));
        rightArm.addChild("right_fist", ModelPartBuilder.create().uv(76, 26).cuboid(-4F, 0F, -4F, 8F, 6F, 8F), ModelTransform.of(0F, 16F, 0F, 0.0000F, 0.0000F, 0.0000F));
        leftArm.addChild("left_shldr", ModelPartBuilder.create().uv(25, 52).cuboid(-4F, -3F, -4F, 8F, 7F, 8F), ModelTransform.of(0F, -2F, 0F, 0.0000F, 0.0000F, 0.1396F));
        leftArm.addChild("left_fist", ModelPartBuilder.create().uv(58, 52).cuboid(-4F, 0F, -4F, 8F, 6F, 8F), ModelTransform.of(0F, 16F, 0F, 0.0000F, 0.0000F, 0.0000F));
        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.head.yaw = headYaw * ((float) Math.PI / 180F);
        this.head.pitch = headPitch * ((float) Math.PI / 180F);
        this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.6F) * 0.7F * limbDistance;
        this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.6F + (float) Math.PI) * 0.7F * limbDistance;
        this.rightArm.pitch = MathHelper.cos(limbAngle * 0.6F + (float) Math.PI) * 0.9F * limbDistance;
        this.leftArm.pitch = MathHelper.cos(limbAngle * 0.6F) * 0.9F * limbDistance;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        torso.render(matrices, vertices, light, overlay, r, g, b, a);
        head.render(matrices, vertices, light, overlay, r, g, b, a);
        rightArm.render(matrices, vertices, light, overlay, r, g, b, a);
        leftArm.render(matrices, vertices, light, overlay, r, g, b, a);
        rightLeg.render(matrices, vertices, light, overlay, r, g, b, a);
        leftLeg.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
