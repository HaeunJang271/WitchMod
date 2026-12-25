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
 * 공허의 시종 전용 모델입니다. 텍스처는 128×128, 발 위치는 y=24, 정면은 -Z입니다.
 */
public class VoidAcolyteModel<T extends HostileEntity> extends EntityModel<T> {
    public static final EntityModelLayer LAYER_LOCATION = new EntityModelLayer(new Identifier("witch_ward", "void_acolyte"), "main");
    private final ModelPart body, head, rightArm, leftArm, shards, skirt;

    public VoidAcolyteModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.shards = root.getChild("shards");
        this.skirt = this.body.getChild("skirt");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(36, 0).cuboid(-4F, 0F, -2.5F, 8F, 11F, 5F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        body.addChild("skirt", ModelPartBuilder.create().uv(0, 0).cuboid(-5F, 0F, -4F, 10F, 11F, 8F), ModelTransform.of(0F, 11F, 0F, 0F, 0F, 0F));
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(0, 19).cuboid(-3.5F, -7F, -3.5F, 7F, 7F, 7F), ModelTransform.of(0F, 0F, 0F, 0F, 0F, 0F));
        head.addChild("hood_top", ModelPartBuilder.create().uv(28, 19).cuboid(-4.5F, -2F, -4.5F, 9F, 2F, 9F), ModelTransform.of(0F, -7F, 0F, 0F, 0F, 0F));
        head.addChild("hood_right", ModelPartBuilder.create().uv(62, 0).cuboid(-0.5F, 0F, -4.5F, 1F, 7F, 9F), ModelTransform.of(-4F, -7F, 0F, 0F, 0F, 0F));
        head.addChild("hood_left", ModelPartBuilder.create().uv(82, 0).cuboid(-0.5F, 0F, -4.5F, 1F, 7F, 9F), ModelTransform.of(4F, -7F, 0F, 0F, 0F, 0F));
        head.addChild("hood_back", ModelPartBuilder.create().uv(0, 33).cuboid(-3.5F, 0F, -0.5F, 7F, 8F, 1F), ModelTransform.of(0F, -7F, 4F, 0F, 0F, 0F));
        head.addChild("hood_tip", ModelPartBuilder.create().uv(16, 33).cuboid(-2F, -2F, 0F, 4F, 4F, 5F), ModelTransform.of(0F, -8F, 4F, -0.6F, 0F, 0F));
        ModelPartData rightArm = root.addChild("right_arm", ModelPartBuilder.create().uv(64, 19).cuboid(-1.5F, -1.5F, -1.5F, 3F, 8F, 3F), ModelTransform.of(-5.5F, 1.5F, 0F, -0.9F, 0.2F, 0F));
        ModelPartData leftArm = root.addChild("left_arm", ModelPartBuilder.create().uv(76, 19).cuboid(-1.5F, -1.5F, -1.5F, 3F, 8F, 3F), ModelTransform.of(5.5F, 1.5F, 0F, -0.9F, -0.2F, 0F));
        rightArm.addChild("right_sleeve", ModelPartBuilder.create().uv(88, 19).cuboid(-2.5F, 0F, -2.5F, 5F, 5F, 5F), ModelTransform.of(0F, 5F, 0F, 0F, 0F, 0F));
        leftArm.addChild("left_sleeve", ModelPartBuilder.create().uv(108, 19).cuboid(-2.5F, 0F, -2.5F, 5F, 5F, 5F), ModelTransform.of(0F, 5F, 0F, 0F, 0F, 0F));
        rightArm.addChild("right_hand", ModelPartBuilder.create().uv(42, 33).cuboid(-1F, 0F, -1F, 2F, 2F, 2F), ModelTransform.of(0F, 10F, 0F, 0F, 0F, 0F));
        leftArm.addChild("left_hand", ModelPartBuilder.create().uv(50, 33).cuboid(-1F, 0F, -1F, 2F, 2F, 2F), ModelTransform.of(0F, 10F, 0F, 0F, 0F, 0F));
        ModelPartData shards = root.addChild("shards", ModelPartBuilder.create(), ModelTransform.of(0F, 2F, 0F, 0F, 0F, 0F));
        shards.addChild("shard_0", ModelPartBuilder.create().uv(34, 33).cuboid(-1F, -3F, -1F, 2F, 6F, 2F), ModelTransform.of(0F, 0F, -11F, 0F, 0.8F, 0.3F));
        shards.addChild("shard_1", ModelPartBuilder.create().uv(34, 33).cuboid(-1F, -3F, -1F, 2F, 6F, 2F), ModelTransform.of(9.5F, -3F, 5.5F, 0F, 0.8F, -0.3F));
        shards.addChild("shard_2", ModelPartBuilder.create().uv(34, 33).cuboid(-1F, -3F, -1F, 2F, 6F, 2F), ModelTransform.of(-9.5F, 3F, 5.5F, 0F, 0.8F, 0.2F));
        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.head.yaw = headYaw * ((float) Math.PI / 180F);
        this.head.pitch = headPitch * ((float) Math.PI / 180F);
        float hover = MathHelper.sin(animationProgress * 0.1F) * 1.0F;
        this.body.pivotY = hover;
        this.head.pivotY = hover;
        this.rightArm.pivotY = 1.5F + hover;
        this.leftArm.pivotY = 1.5F + hover;
        this.rightArm.pitch = -0.9F + MathHelper.sin(animationProgress * 0.09F) * 0.12F;
        this.leftArm.pitch = -0.9F - MathHelper.sin(animationProgress * 0.09F) * 0.12F;
        this.skirt.pitch = 0.05F + limbDistance * 0.35F;
        this.shards.yaw = animationProgress * 0.06F;
        this.shards.pivotY = 2.0F + hover * 1.5F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        body.render(matrices, vertices, light, overlay, r, g, b, a);
        head.render(matrices, vertices, light, overlay, r, g, b, a);
        rightArm.render(matrices, vertices, light, overlay, r, g, b, a);
        leftArm.render(matrices, vertices, light, overlay, r, g, b, a);
        shards.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
