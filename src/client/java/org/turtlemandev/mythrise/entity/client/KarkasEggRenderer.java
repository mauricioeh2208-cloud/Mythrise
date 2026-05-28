package org.turtlemandev.mythrise.entity.client;

import org.turtlemandev.mythrise.entity.KarkasEggEntity;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class KarkasEggRenderer extends GeoEntityRenderer<KarkasEggEntity> {
	public KarkasEggRenderer(EntityRendererFactory.Context renderManager) {
		super(renderManager, new KarkasEggModel());
		this.shadowRadius = 0.35F;
	}

	@Override
	public RenderLayer getRenderType(KarkasEggEntity animatable, Identifier texture, VertexConsumerProvider bufferSource, float partialTick) {
		return RenderLayer.getEntityCutoutNoCull(texture);
	}
}
