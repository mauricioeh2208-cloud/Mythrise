package org.turtlemandev.mythrise.entity.client;

import org.turtlemandev.mythrise.entity.KarkaEntity;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class KarkaRenderer extends GeoEntityRenderer<KarkaEntity> {
	public KarkaRenderer(EntityRendererFactory.Context renderManager) {
		super(renderManager, new KarkaModel());
		this.shadowRadius = 0.8F;
	}

	@Override
	public RenderLayer getRenderType(KarkaEntity animatable, Identifier texture, VertexConsumerProvider bufferSource, float partialTick) {
		return RenderLayer.getEntityCutoutNoCull(texture);
	}
}
