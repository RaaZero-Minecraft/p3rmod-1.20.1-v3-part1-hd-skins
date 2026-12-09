package com.p3rmod.client.renderer;

import com.p3rmod.client.model.ChidoriModel;
import com.p3rmod.entity.ChidoriEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ChidoriRenderer extends GeoEntityRenderer<ChidoriEntity> {
    public ChidoriRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new ChidoriModel());
    }
}
