package com.p3rmod.client.renderer;

import com.p3rmod.client.model.GoldenHandModel;
import com.p3rmod.entity.GoldenHandEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class GoldenHandRenderer extends GeoEntityRenderer<GoldenHandEntity> {
    public GoldenHandRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new GoldenHandModel());
    }
}
