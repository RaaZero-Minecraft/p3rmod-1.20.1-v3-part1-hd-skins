package com.p3rmod.client.model;

import com.p3rmod.P3RMod;
import com.p3rmod.entity.BossShadowEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BossShadowModel extends GeoModel<BossShadowEntity> {
    @Override
    public ResourceLocation getModelResource(BossShadowEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "geo/boss_shadow.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(BossShadowEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "textures/entity/boss_shadow.png");
    }

    @Override
    public ResourceLocation getAnimationResource(BossShadowEntity animatable) {
        return new ResourceLocation(P3RMod.MODID, "animations/shadow.animation.json");
    }
}
