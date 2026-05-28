package org.turtlemandev.mythrise.entity.client;

import org.turtlemandev.mythrise.entity.KarkaBebeEntity;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class KarkaBebeRenderer extends GeoEntityRenderer<KarkaBebeEntity> {
	public KarkaBebeRenderer(EntityRendererFactory.Context renderManager) {
		super(renderManager, new KarkaBebeModel());
		this.shadowRadius = 0.45F;
	}

	@Override
	public RenderLayer getRenderType(KarkaBebeEntity animatable, Identifier texture, VertexConsumerProvider bufferSource, float partialTick) {
		return RenderLayer.getEntityCutoutNoCull(texture);
	}
}
