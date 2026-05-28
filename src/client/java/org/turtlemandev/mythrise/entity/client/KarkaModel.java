package org.turtlemandev.mythrise.entity.client;

import org.turtlemandev.mythrise.entity.KarkaEntity;
import org.turtlemandev.mythrise.entity.MythriseEntities;

import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class KarkaModel extends GeoModel<KarkaEntity> {
	@Override
	public Identifier getModelResource(KarkaEntity animatable) {
		return MythriseEntities.id("geo/entity/karka_domestic.geo.json");
	}

	@Override
	public Identifier getTextureResource(KarkaEntity animatable) {
		return MythriseEntities.id("textures/entity/karka/karka.png");
	}

	@Override
	public Identifier getAnimationResource(KarkaEntity animatable) {
		return MythriseEntities.id("animations/entity/karka_domestic.json");
	}
}
