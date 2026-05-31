package org.turtlemandev.mythrise.sound;

import org.turtlemandev.mythrise.Mythrise;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class MythriseSounds {
	public static final SoundEvent KARKABEBE_IDLE = register("entity.karkabebe.idle");
	public static final SoundEvent KARKABEBE_HURT = register("entity.karkabebe.hurt");
	public static final SoundEvent KARKABEBE_DEATH = register("entity.karkabebe.death");
	public static final SoundEvent KARKABEBE_EAT = register("entity.karkabebe.eat");
	public static final SoundEvent KARKA_EAT = register("entity.karka.eat");
	public static final SoundEvent KARKAS_EGG_CRACK = register("entity.karkas_egg.crack");

	private MythriseSounds() {
	}

	public static void register() {
	}

	private static SoundEvent register(String path) {
		Identifier id = Identifier.of(Mythrise.MOD_ID, path);
		return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
	}
}
