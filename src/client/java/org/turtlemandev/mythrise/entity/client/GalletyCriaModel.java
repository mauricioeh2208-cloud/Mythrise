package org.turtlemandev.mythrise.entity.client;

import org.turtlemandev.mythrise.entity.GalletyCriaEntity;
import org.turtlemandev.mythrise.entity.MythriseEntities;

import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class GalletyCriaModel extends GeoModel<GalletyCriaEntity> {
	@Override
	public Identifier getModelResource(GalletyCriaEntity animatable) {
		return MythriseEntities.id("geo/entity/gallety_cria.geo.json");
	}

	@Override
	public Identifier getTextureResource(GalletyCriaEntity animatable) {
		return MythriseEntities.id("textures/entity/gallety/gallety_cria.png");
	}

	@Override
	public Identifier getAnimationResource(GalletyCriaEntity animatable) {
		return MythriseEntities.id("animations/entity/gallety_cria.animation.json");
	}
}
