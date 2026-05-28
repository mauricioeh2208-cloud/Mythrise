package org.turtlemandev.mythrise.entity.client;

import org.turtlemandev.mythrise.entity.KarkaDomesticEntity;
import org.turtlemandev.mythrise.entity.MythriseEntities;

import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class KarkaDomesticModel extends GeoModel<KarkaDomesticEntity> {
	@Override
	public Identifier getModelResource(KarkaDomesticEntity animatable) {
		return MythriseEntities.id("geo/entity/karka_domestic.geo.json");
	}

	@Override
	public Identifier getTextureResource(KarkaDomesticEntity animatable) {
		return MythriseEntities.id("textures/entity/karka_domestic/karka_domestic.png");
	}

	@Override
	public Identifier getAnimationResource(KarkaDomesticEntity animatable) {
		return MythriseEntities.id("animations/entity/karka_domestic.json");
	}
}
