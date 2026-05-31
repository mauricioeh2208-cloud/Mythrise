package org.turtlemandev.mythrise.entity.client;

import org.turtlemandev.mythrise.entity.KarkaBebeEntity;
import org.turtlemandev.mythrise.entity.MythriseEntities;

import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class KarkaBebeModel extends GeoModel<KarkaBebeEntity> {
	@Override
	public Identifier getModelResource(KarkaBebeEntity animatable) {
		return MythriseEntities.id("geo/entity/karkabebe.geo.json");
	}

	@Override
	public Identifier getTextureResource(KarkaBebeEntity animatable) {
		if (animatable.getVariant() == 1) {
			return MythriseEntities.id("textures/entity/karka/karkabebevariante2.png");
		}

		return MythriseEntities.id("textures/entity/karka/karkabebe.png");
	}

	@Override
	public Identifier getAnimationResource(KarkaBebeEntity animatable) {
		return MythriseEntities.id("animations/entity/karkabebe.animation.json");
	}
}
