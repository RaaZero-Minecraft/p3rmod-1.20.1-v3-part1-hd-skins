package com.p3rmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.p3rmod.client.model.ShadowModel;
import com.p3rmod.entity.ShadowEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ShadowRenderer extends GeoEntityRenderer<ShadowEntity> {
    public ShadowRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new ShadowModel());
    }

    @Override
    public void render(ShadowEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        float s = entity.getScaleMultiplier();
        poseStack.scale(s, s, s);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}
