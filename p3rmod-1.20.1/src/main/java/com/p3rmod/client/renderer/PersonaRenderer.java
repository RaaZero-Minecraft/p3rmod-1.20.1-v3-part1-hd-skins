package com.p3rmod.client.renderer;

import com.p3rmod.client.model.PersonaModel;
import com.p3rmod.entity.PersonaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class PersonaRenderer extends GeoEntityRenderer<PersonaEntity> {
    public PersonaRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new PersonaModel());
    }
}
