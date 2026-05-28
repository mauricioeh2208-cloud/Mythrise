package org.turtlemandev.mythrise.entity.client;

import org.turtlemandev.mythrise.entity.KarkasEggEntity;
import org.turtlemandev.mythrise.entity.MythriseEntities;

import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class KarkasEggModel extends GeoModel<KarkasEggEntity> {
	@Override
	public Identifier getModelResource(KarkasEggEntity animatable) {
		return MythriseEntities.id("geo/entity/egg_krakas.geo.json");
	}

	@Override
	public Identifier getTextureResource(KarkasEggEntity animatable) {
		return MythriseEntities.id("textures/entity/karka/karka_egg.png");
	}

	@Override
	public Identifier getAnimationResource(KarkasEggEntity animatable) {
		return MythriseEntities.id("animations/entity/karkaegg.animation.json");
	}
}
