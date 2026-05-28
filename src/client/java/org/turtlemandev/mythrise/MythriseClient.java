package org.turtlemandev.mythrise;

import org.turtlemandev.mythrise.entity.MythriseEntities;
import org.turtlemandev.mythrise.entity.client.GalletyCriaRenderer;
import org.turtlemandev.mythrise.entity.client.GalletyRenderer;
import org.turtlemandev.mythrise.entity.client.KarkaBebeRenderer;
import org.turtlemandev.mythrise.entity.client.KarkaDomesticRenderer;
import org.turtlemandev.mythrise.entity.client.KarkaRenderer;
import org.turtlemandev.mythrise.entity.client.KarkasEggRenderer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class MythriseClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(MythriseEntities.GALLETY, GalletyRenderer::new);
		EntityRendererRegistry.register(MythriseEntities.GALLETY_CRIA, GalletyCriaRenderer::new);
		EntityRendererRegistry.register(MythriseEntities.KARKA_DOMESTIC, KarkaDomesticRenderer::new);
		EntityRendererRegistry.register(MythriseEntities.KARKA, KarkaRenderer::new);
		EntityRendererRegistry.register(MythriseEntities.KARKA_BEBE, KarkaBebeRenderer::new);
		EntityRendererRegistry.register(MythriseEntities.KARKAS_EGG, KarkasEggRenderer::new);
	}
}
