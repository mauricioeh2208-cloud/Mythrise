package org.turtlemandev.mythrise;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.turtlemandev.mythrise.entity.GalletyCriaEntity;
import org.turtlemandev.mythrise.entity.GalletyEntity;
import org.turtlemandev.mythrise.entity.KarkaBebeEntity;
import org.turtlemandev.mythrise.entity.KarkaDomesticEntity;
import org.turtlemandev.mythrise.entity.KarkaEntity;
import org.turtlemandev.mythrise.entity.KarkasEggEntity;
import org.turtlemandev.mythrise.entity.MythriseEntities;
import org.turtlemandev.mythrise.sound.MythriseSounds;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

public class Mythrise implements ModInitializer {
	public static final String MOD_ID = "mythrise";
	public static final Logger LOGGER = LoggerFactory.getLogger("MYTHRISE");

	@Override
	public void onInitialize() {
		MythriseSounds.register();
		MythriseEntities.register();
		FabricDefaultAttributeRegistry.register(MythriseEntities.GALLETY, GalletyEntity.createGalletyAttributes());
		FabricDefaultAttributeRegistry.register(MythriseEntities.GALLETY_CRIA, GalletyCriaEntity.createGalletyCriaAttributes());
		FabricDefaultAttributeRegistry.register(MythriseEntities.KARKA_DOMESTIC, KarkaDomesticEntity.createKarkaDomesticAttributes());
		FabricDefaultAttributeRegistry.register(MythriseEntities.KARKA, KarkaEntity.createKarkaAttributes());
		FabricDefaultAttributeRegistry.register(MythriseEntities.KARKA_BEBE, KarkaBebeEntity.createKarkaBebeAttributes());
		FabricDefaultAttributeRegistry.register(MythriseEntities.KARKAS_EGG, KarkasEggEntity.createKarkasEggAttributes());
		LOGGER.info("MYTHRISE loaded by TurtleManDev");
	}
}
