package com.p3rmod.client.model;

import com.p3rmod.P3RMod;
import com.p3rmod.entity.GoldenHandEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class GoldenHandModel extends GeoModel<GoldenHandEntity> {
    @Override
    public ResourceLocation getModelResource(GoldenHandEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "geo/golden_hand.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(GoldenHandEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "textures/entity/golden_hand.png");
    }

    @Override
    public ResourceLocation getAnimationResource(GoldenHandEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "animations/golden_hand.animation.json");
    }
}
