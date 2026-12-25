package net.haeun.witchward.client.model;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * 잿불 임프 전용 모델입니다. 텍스처는 128×128, 발 위치는 y=24, 정면은 -Z입니다.
 */
public class CinderImpModel<T extends HostileEntity> extends EntityModel<T> {
    public static final EntityModelLayer LAYER_LOCATION = new EntityModelLayer(new Identifier("witch_ward", "cinder_imp"), "main");
    private final ModelPart body, head, rightArm, leftArm, rightLeg, leftLeg, rightWing, leftWing, tail;

    public CinderImpModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
        this.tail = this.body.getChild("tail");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(28, 0).cuboid(-3F, -1F, -2F, 6F, 6F, 4F), ModelTransform.of(0F, 16F, 0F, 0F, 0F, 0F));
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-3.5F, -6F, -3.5F, 7F, 6F, 7F), ModelTransform.of(0F, 15F, 0F, 0F, 0F, 0F));
        head.addChild("right_horn", ModelPartBuilder.create().uv(88, 0).cuboid(-1F, -4F, -1F, 2F, 4F, 2F), ModelTransform.of(-2.5F, -5F, -1F, -0.35F, 0F, -0.35F));
        head.addChild("left_horn", ModelPartBuilder.create().uv(88, 0).cuboid(-1F, -4F, -1F, 2F, 4F, 2F), ModelTransform.of(2.5F, -5F, -1F, -0.35F, 0F, 0.35F));
        head.addChild("right_ear", ModelPartBuilder.create().uv(116, 0).cuboid(-3F, -1F, -0.5F, 3F, 2F, 1F), ModelTransform.of(-3.5F, -3F, 0F, 0F, 0.4F, 0F));
        head.addChild("left_ear", ModelPartBuilder.create().uv(0, 13).cuboid(0F, -1F, -0.5F, 3F, 2F, 1F), ModelTransform.of(3.5F, -3F, 0F, 0F, -0.4F, 0F));
        root.addChild("right_arm", ModelPartBuilder.create().uv(48, 0).cuboid(-1F, -1F, -1F, 2F, 6F, 2F), ModelTransform.of(-4F, 16F, 0F, 0F, 0F, 0.15F));
        root.addChild("left_arm", ModelPartBuilder.create().uv(48, 0).cuboid(-1F, -1F, -1F, 2F, 6F, 2F), ModelTransform.of(4F, 16F, 0F, 0F, 0F, -0.15F));
        root.addChild("right_leg", ModelPartBuilder.create().uv(96, 0).cuboid(-1F, 0F, -1F, 2F, 4F, 2F), ModelTransform.of(-1.7F, 20F, 0F, 0F, 0F, 0F));
        root.addChild("left_leg", ModelPartBuilder.create().uv(96, 0).cuboid(-1F, 0F, -1F, 2F, 4F, 2F), ModelTransform.of(1.7F, 20F, 0F, 0F, 0F, 0F));
        body.addChild("right_wing", ModelPartBuilder.create().uv(56, 0).cuboid(-8F, -4F, 0F, 8F, 7F, 1F), ModelTransform.of(-1F, 0F, 2F, 0.1F, 0.55F, 0F));
        body.addChild("left_wing", ModelPartBuilder.create().uv(56, 0).cuboid(0F, -4F, 0F, 8F, 7F, 1F), ModelTransform.of(1F, 0F, 2F, 0.1F, -0.55F, 0F));
        ModelPartData tail = body.addChild("tail", ModelPartBuilder.create().uv(74, 0).cuboid(-0.5F, -0.5F, 0F, 1F, 1F, 6F), ModelTransform.of(0F, 4F, 2F, 0.45F, 0F, 0F));
        tail.addChild("tail_flame", ModelPartBuilder.create().uv(104, 0).cuboid(-1.5F, -1.5F, -0.5F, 3F, 3F, 3F), ModelTransform.of(0F, 0F, 6F, 0F, 0F, 0F));
        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.head.yaw = headYaw * ((float) Math.PI / 180F);
        this.head.pitch = headPitch * ((float) Math.PI / 180F);
        this.rightArm.pitch = MathHelper.cos(limbAngle * 0.9F + (float) Math.PI) * 1.1F * limbDistance;
        this.leftArm.pitch = MathHelper.cos(limbAngle * 0.9F) * 1.1F * limbDistance;
        this.rightLeg.pitch = MathHelper.cos(limbAngle * 0.9F) * 1.2F * limbDistance;
        this.leftLeg.pitch = MathHelper.cos(limbAngle * 0.9F + (float) Math.PI) * 1.2F * limbDistance;
        float flap = MathHelper.sin(animationProgress * 0.6F) * 0.35F;
        this.rightWing.yaw = 0.55F + flap;
        this.leftWing.yaw = -0.55F - flap;
        this.tail.yaw = MathHelper.sin(animationProgress * 0.15F) * 0.4F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        body.render(matrices, vertices, light, overlay, r, g, b, a);
        head.render(matrices, vertices, light, overlay, r, g, b, a);
        rightArm.render(matrices, vertices, light, overlay, r, g, b, a);
        leftArm.render(matrices, vertices, light, overlay, r, g, b, a);
        rightLeg.render(matrices, vertices, light, overlay, r, g, b, a);
        leftLeg.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
