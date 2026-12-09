package com.p3rmod.client.renderer;

import com.p3rmod.client.model.BossShadowModel;
import com.p3rmod.entity.BossShadowEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BossShadowRenderer extends GeoEntityRenderer<BossShadowEntity> {
    public BossShadowRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new BossShadowModel());
    }
}
