package com.p3rmod.client.model;

import com.p3rmod.P3RMod;
import com.p3rmod.entity.JinEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class JinModel extends GeoModel<JinEntity> {
    @Override
    public ResourceLocation getModelResource(JinEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "geo/strega_jin.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(JinEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "textures/entity/strega_jin.png");
    }

    @Override
    public ResourceLocation getAnimationResource(JinEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "animations/strega.animation.json");
    }
}
