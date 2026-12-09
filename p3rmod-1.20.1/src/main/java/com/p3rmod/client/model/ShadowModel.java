package com.p3rmod.client.model;

import com.p3rmod.P3RMod;
import com.p3rmod.entity.ShadowEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ShadowModel extends GeoModel<ShadowEntity> {
    @Override
    public ResourceLocation getModelResource(ShadowEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "geo/shadow.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ShadowEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "textures/entity/shadow.png");
    }

    @Override
    public ResourceLocation getAnimationResource(ShadowEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "animations/shadow.animation.json");
    }
}
