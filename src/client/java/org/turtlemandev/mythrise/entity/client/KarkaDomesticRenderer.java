package org.turtlemandev.mythrise.entity.client;

import org.turtlemandev.mythrise.entity.KarkaDomesticEntity;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class KarkaDomesticRenderer extends GeoEntityRenderer<KarkaDomesticEntity> {
	public KarkaDomesticRenderer(EntityRendererFactory.Context renderManager) {
		super(renderManager, new KarkaDomesticModel());
		this.shadowRadius = 0.8F;
	}

	@Override
	public RenderLayer getRenderType(KarkaDomesticEntity animatable, Identifier texture, VertexConsumerProvider bufferSource, float partialTick) {
		return RenderLayer.getEntityCutoutNoCull(texture);
	}

	@Override
	protected float getDeathMaxRotation(KarkaDomesticEntity animatable) {
		return 0.0F;
	}

	@Override
	public int getPackedOverlay(KarkaDomesticEntity animatable, float u, float partialTick) {
		if (animatable.deathTime > 0 || animatable.isDead()) {
			return OverlayTexture.DEFAULT_UV;
		}

		return super.getPackedOverlay(animatable, u, partialTick);
	}
}
