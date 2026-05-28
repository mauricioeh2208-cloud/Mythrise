package org.turtlemandev.mythrise.entity.client;

import org.turtlemandev.mythrise.entity.GalletyEntity;
import org.turtlemandev.mythrise.entity.MythriseEntities;

import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class GalletyModel extends GeoModel<GalletyEntity> {
	@Override
	public Identifier getModelResource(GalletyEntity animatable) {
		if (animatable.isFemale()) {
			return MythriseEntities.id("geo/entity/gallety_female.geo.json");
		}

		return MythriseEntities.id("geo/entity/gallety.geo.json");
	}

	@Override
	public Identifier getTextureResource(GalletyEntity animatable) {
		if (animatable.isFemale()) {
			return MythriseEntities.id("textures/entity/gallety/gallety_female.png");
		}

		return MythriseEntities.id("textures/entity/gallety/gallety.png");
	}

	@Override
	public Identifier getAnimationResource(GalletyEntity animatable) {
		if (animatable.isFemale()) {
			return MythriseEntities.id("animations/entity/gallety_female.animation.json");
		}

		return MythriseEntities.id("animations/entity/gallety.animation.json");
	}
}
