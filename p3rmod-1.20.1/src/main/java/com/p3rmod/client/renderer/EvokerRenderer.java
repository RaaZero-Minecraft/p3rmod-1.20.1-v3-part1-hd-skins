package com.p3rmod.client.renderer;

import com.p3rmod.client.model.EvokerModel;
import com.p3rmod.item.EvokerItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class EvokerRenderer extends GeoItemRenderer<EvokerItem> {
    public EvokerRenderer() {
        super(new EvokerModel());
    }
}
