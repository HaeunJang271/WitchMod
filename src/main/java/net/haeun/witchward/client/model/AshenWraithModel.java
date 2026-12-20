package net.haeun.witchward.client.model;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class AshenWraithModel<T extends HostileEntity> extends EntityModel<T> {
    public static final EntityModelLayer LAYER_LOCATION = new EntityModelLayer(new Identifier("witch_ward", "ashen_wraith"), "main");
    private final ModelPart body, head, rightArm, leftArm, wisps;

    public AshenWraithModel(ModelPart root) {
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.wisps = root.getChild("wisps");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        ModelPartData body = root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-4F, -10F, -3F, 8F, 12F, 6F), ModelTransform.of(0F, 8F, 0F, 0.0000F, 0.0000F, 0.0000F));
        ModelPartData head = root.addChild("head", ModelPartBuilder.create().uv(75, 0).cuboid(-4F, -8F, -4F, 8F, 8F, 8F), ModelTransform.of(0F, -2F, 0F, 0.0000F, 0.0000F, 0.0000F));
        ModelPartData rightArm = root.addChild("right_arm", ModelPartBuilder.create().uv(87, 19).cuboid(-3F, -1F, -2F, 4F, 12F, 4F), ModelTransform.of(-6F, -1F, 0F, -0.3142F, 0.0000F, -0.2443F));
        ModelPartData leftArm = root.addChild("left_arm", ModelPartBuilder.create().uv(0, 36).cuboid(-1F, -1F, -2F, 4F, 12F, 4F), ModelTransform.of(6F, -1F, 0F, -0.3142F, 0.0000F, 0.2443F));
        ModelPartData wisps = root.addChild("wisps", ModelPartBuilder.create(), ModelTransform.pivot(0F, 0F, 0F));
        body.addChild("skirt", ModelPartBuilder.create().uv(29, 0).cuboid(-5F, 0F, -3.5F, 10F, 9F, 7F), ModelTransform.of(0F, 2F, 0F, 0.1396F, 0.0000F, 0.0000F));
        body.addChild("chest_glow", ModelPartBuilder.create().uv(64, 0).cuboid(-2F, -3F, -0.5F, 4F, 6F, 1F), ModelTransform.of(0F, -4F, -3.2F, 0.0000F, 0.0000F, 0.0000F));
        head.addChild("hood_top", ModelPartBuilder.create().uv(0, 19).cuboid(-5F, -1F, -5F, 10F, 3F, 10F), ModelTransform.of(0F, -8.5F, 0.5F, -0.1396F, 0.0000F, 0.0000F));
        head.addChild("hood_back", ModelPartBuilder.create().uv(41, 19).cuboid(-5F, -5F, -1F, 10F, 10F, 3F), ModelTransform.of(0F, -4F, 4.5F, 0.2094F, 0.0000F, 0.0000F));
        head.addChild("hood_tail", ModelPartBuilder.create().uv(68, 19).cuboid(-3F, -1F, -1F, 6F, 7F, 3F), ModelTransform.of(0F, -7F, 7.2F, 0.4887F, 0.0000F, 0.0000F));
        rightArm.addChild("right_claw", ModelPartBuilder.create().uv(104, 19).cuboid(-2F, 0F, -1F, 4F, 4F, 3F), ModelTransform.of(-1F, 10F, -1F, 0.0000F, 0.0000F, 0.0000F));
        leftArm.addChild("left_claw", ModelPartBuilder.create().uv(17, 36).cuboid(-2F, 0F, -1F, 4F, 4F, 3F), ModelTransform.of(1F, 10F, -1F, 0.0000F, 0.0000F, 0.0000F));
        wisps.addChild("wisp_l", ModelPartBuilder.create().uv(32, 36).cuboid(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F), ModelTransform.of(-10F, -2F, -2F, 0.0000F, 0.0000F, 0.0000F));
        wisps.addChild("wisp_r", ModelPartBuilder.create().uv(45, 36).cuboid(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F), ModelTransform.of(10F, 1F, 2F, 0.0000F, 0.0000F, 0.0000F));
        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.head.yaw = headYaw * ((float) Math.PI / 180F);
        this.head.pitch = headPitch * ((float) Math.PI / 180F);
        float hover = MathHelper.sin(animationProgress * 0.1F) * 1.4F;
        this.body.pivotY = 8.0F + hover;
        this.head.pivotY = -2.0F + hover;
        this.rightArm.pivotY = -1.0F + hover;
        this.leftArm.pivotY = -1.0F + hover;
        this.wisps.yaw = animationProgress * 0.08F;
        this.wisps.pivotY = hover * 1.2F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float r, float g, float b, float a) {
        body.render(matrices, vertices, light, overlay, r, g, b, a);
        head.render(matrices, vertices, light, overlay, r, g, b, a);
        rightArm.render(matrices, vertices, light, overlay, r, g, b, a);
        leftArm.render(matrices, vertices, light, overlay, r, g, b, a);
        wisps.render(matrices, vertices, light, overlay, r, g, b, a);
    }
}
