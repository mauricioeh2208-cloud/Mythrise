package org.turtlemandev.mythrise.entity.client;

import org.turtlemandev.mythrise.entity.GalletyEntity;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class GalletyRenderer extends GeoEntityRenderer<GalletyEntity> {
	public GalletyRenderer(EntityRendererFactory.Context renderManager) {
		super(renderManager, new GalletyModel());
		this.shadowRadius = 0.5F;
	}

	@Override
	public RenderLayer getRenderType(GalletyEntity animatable, Identifier texture, VertexConsumerProvider bufferSource, float partialTick) {
		return RenderLayer.getEntityCutoutNoCull(texture);
	}
}
