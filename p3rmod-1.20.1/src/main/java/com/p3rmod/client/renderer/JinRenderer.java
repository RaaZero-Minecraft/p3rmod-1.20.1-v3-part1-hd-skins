package com.p3rmod.client.renderer;

import com.p3rmod.client.model.JinModel;
import com.p3rmod.entity.JinEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class JinRenderer extends GeoEntityRenderer<JinEntity> {
    public JinRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new JinModel());
    }
}
