package org.turtlemandev.mythrise.entity;

import org.turtlemandev.mythrise.Mythrise;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;
import net.minecraft.world.ServerWorldAccess;

public final class MythriseEntities {
	public static final EntityType<GalletyEntity> GALLETY = Registry.register(
		Registries.ENTITY_TYPE,
		id("galleti"),
		EntityType.Builder.create(GalletyEntity::new, SpawnGroup.CREATURE)
			.dimensions(1.1F, 2.2F)
			.eyeHeight(1.8F)
			.build("galleti")
	);

	public static final EntityType<GalletyCriaEntity> GALLETY_CRIA = Registry.register(
		Registries.ENTITY_TYPE,
		id("galleti_cria"),
		EntityType.Builder.create(GalletyCriaEntity::new, SpawnGroup.CREATURE)
			.dimensions(0.55F, 0.8F)
			.eyeHeight(0.62F)
			.build("galleti_cria")
	);

	public static final EntityType<KarkaDomesticEntity> KARKA_DOMESTIC = Registry.register(
		Registries.ENTITY_TYPE,
		id("karka_domestic"),
		EntityType.Builder.create(KarkaDomesticEntity::new, SpawnGroup.CREATURE)
			.dimensions(2.4F, 1.8F)
			.eyeHeight(1.25F)
			.build("karka_domestic")
	);

	public static final EntityType<KarkaEntity> KARKA = Registry.register(
		Registries.ENTITY_TYPE,
		id("karka"),
		EntityType.Builder.create(KarkaEntity::new, SpawnGroup.CREATURE)
			.dimensions(2.4F, 1.8F)
			.eyeHeight(1.25F)
			.build("karka")
	);

	public static final EntityType<KarkaBebeEntity> KARKA_BEBE = Registry.register(
		Registries.ENTITY_TYPE,
		id("karkabebe"),
		EntityType.Builder.create(KarkaBebeEntity::new, SpawnGroup.MONSTER)
			.dimensions(1.15F, 0.85F)
			.eyeHeight(0.62F)
			.build("karkabebe")
	);

	public static final EntityType<KarkasEggEntity> KARKAS_EGG = Registry.register(
		Registries.ENTITY_TYPE,
		id("karkas_egg"),
		EntityType.Builder.create(KarkasEggEntity::new, SpawnGroup.CREATURE)
			.dimensions(0.8F, 0.95F)
			.eyeHeight(0.45F)
			.build("karkas_egg")
	);

	public static final Item GALLETY_SPAWN_EGG = Registry.register(
		Registries.ITEM,
		id("galleti_spawn_egg"),
		new SpawnEggItem(GALLETY, 0xffffff, 0xffffff, new Item.Settings())
	);

	public static final Item GALLETY_CRIA_SPAWN_EGG = Registry.register(
		Registries.ITEM,
		id("galleti_cria_spawn_egg"),
		new SpawnEggItem(GALLETY_CRIA, 0xffffff, 0xffffff, new Item.Settings())
	);

	public static final Item KARKA_DOMESTIC_SPAWN_EGG = Registry.register(
		Registries.ITEM,
		id("karka_domestic_spawn_egg"),
		new SpawnEggItem(KARKA_DOMESTIC, 0xffffff, 0xffffff, new Item.Settings())
	);

	public static final Item KARKA_SPAWN_EGG = Registry.register(
		Registries.ITEM,
		id("karka_spawn_egg"),
		new SpawnEggItem(KARKA, 0x3f3227, 0xd2ba78, new Item.Settings())
	);

	public static final Item KARKAS_EGG_ITEM = Registry.register(
		Registries.ITEM,
		id("karkas_egg"),
		new SpawnEggItem(KARKAS_EGG, 0xffffff, 0xffffff, new Item.Settings())
	);

	private MythriseEntities() {
	}

	public static void register() {
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> entries.add(GALLETY_SPAWN_EGG));
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> entries.add(GALLETY_CRIA_SPAWN_EGG));
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> entries.add(KARKA_DOMESTIC_SPAWN_EGG));
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> entries.add(KARKA_SPAWN_EGG));
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> entries.add(KARKAS_EGG_ITEM));
		BiomeModifications.addSpawn(BiomeSelectors.all(), SpawnGroup.CREATURE, GALLETY, 10, 4, 4);
		BiomeModifications.addSpawn(BiomeSelectors.all(), SpawnGroup.CREATURE, GALLETY_CRIA, 10, 4, 4);
		BiomeModifications.addSpawn(BiomeSelectors.all(), SpawnGroup.CREATURE, KARKA, 6, 1, 2);
		SpawnRestriction.register(GALLETY, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, GalletyEntity::canSpawn);
		SpawnRestriction.register(GALLETY_CRIA, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, GalletyCriaEntity::canSpawn);
		SpawnRestriction.register(KARKA, SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, KarkaEntity::canSpawn);
	}

	public static boolean canChickenLikeSpawn(EntityType<? extends MobEntity> type, ServerWorldAccess world, SpawnReason spawnReason, BlockPos pos, Random random) {
		return world.getBlockState(pos.down()).isOf(Blocks.GRASS_BLOCK)
			&& world.getBaseLightLevel(pos, 0) > 8
			&& MobEntity.canMobSpawn(type, world, spawnReason, pos, random);
	}

	public static Identifier id(String path) {
		return Identifier.of(Mythrise.MOD_ID, path);
	}
}
