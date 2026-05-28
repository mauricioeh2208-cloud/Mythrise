package org.turtlemandev.mythrise.entity.client;

import org.turtlemandev.mythrise.entity.GalletyCriaEntity;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class GalletyCriaRenderer extends GeoEntityRenderer<GalletyCriaEntity> {
	public GalletyCriaRenderer(EntityRendererFactory.Context renderManager) {
		super(renderManager, new GalletyCriaModel());
		this.shadowRadius = 0.25F;
	}

	@Override
	public RenderLayer getRenderType(GalletyCriaEntity animatable, Identifier texture, VertexConsumerProvider bufferSource, float partialTick) {
		return RenderLayer.getEntityCutoutNoCull(texture);
	}
}
