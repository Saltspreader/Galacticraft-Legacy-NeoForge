/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core;


import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntitySmallAsteroid;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityGrapple;
import micdoodle8.mods.galacticraft.core.entities.EntitySkeletonBoss;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedEnderman;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedZombie;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedCreeper;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSkeleton;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSpider;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedWitch;
import micdoodle8.mods.galacticraft.core.entities.EntityAlienVillager;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySludgeling;
import micdoodle8.mods.galacticraft.core.entities.EntityParachest;
import micdoodle8.mods.galacticraft.core.entities.EntityBuggy;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.Enderman;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCreeperBoss;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityProjectileTNT;
import net.minecraft.world.entity.monster.Monster;
import micdoodle8.mods.galacticraft.core.entities.EntityLander;
import micdoodle8.mods.galacticraft.core.entities.EntityMeteor;
import micdoodle8.mods.galacticraft.core.entities.EntityFlag;
import micdoodle8.mods.galacticraft.core.entities.EntityHangingSchematic;
import micdoodle8.mods.galacticraft.core.entities.EntityMeteorChunk;
import micdoodle8.mods.galacticraft.core.entities.EntityCelestialFake;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityLandingBalloons;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityEntryPod;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntityEntryPodVenus;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityTier3Rocket;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityAstroMiner;
import micdoodle8.mods.galacticraft.core.entities.EntityTier1Rocket;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityTier2Rocket;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntitySpiderQueen;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntityWebShot;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntityJuicer;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.neoforged.neoforge.registries.DeferredHolder;

public final class GCEntityTypes
{
    private static final DeferredRegister<EntityType<?>> TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Constants.MOD_ID_CORE);

    private static final DeferredRegister<EntityType<?>> PLANET_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, Constants.MOD_ID_PLANETS);

    private static final DeferredRegister<Item> CORE_SPAWN_EGGS =
            DeferredRegister.create(Registries.ITEM, Constants.MOD_ID_CORE);

    private static final DeferredRegister<Item> PLANET_SPAWN_EGGS =
            DeferredRegister.create(Registries.ITEM, Constants.MOD_ID_PLANETS);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityBuggy>> BUGGY =
            vehicle(TYPES, Constants.MOD_ID_CORE, "buggy", EntityBuggy::new, 1.4F, 0.6F, 1, true);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityParachest>> PARACHEST =
            vehicle(TYPES, Constants.MOD_ID_CORE, "para_chest", EntityParachest::new, 1F, 1F, 5, false);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityHangingSchematic>> HANGING_SCHEMATIC =
            vehicle(TYPES, Constants.MOD_ID_CORE, "hanging_schematic", EntityHangingSchematic::new, 2F, 2F, 5, false);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityFlag>> FLAG =
            vehicle(TYPES, Constants.MOD_ID_CORE, "gcflag", EntityFlag::new, 0.4F, 3F, 5, false);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityMeteor>> METEOR =
            vehicle(TYPES, Constants.MOD_ID_CORE, "meteor", EntityMeteor::new, 1F, 1F, 5, true);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityMeteorChunk>> METEOR_CHUNK =
            vehicle(TYPES, Constants.MOD_ID_CORE, "meteor_chunk", EntityMeteorChunk::new, 0.5F, 0.5F, 5, false);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityLander>> LANDER =
            vehicle(TYPES, Constants.MOD_ID_CORE, "lander", EntityLander::new, 3.0F, 4.25F, 1, true);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityCelestialFake>> CELESTIAL_SCREEN =
            vehicle(TYPES, Constants.MOD_ID_CORE, "celestial_screen", EntityCelestialFake::new, 3.0F, 1.0F, 5, true);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityLandingBalloons>> LANDING_BALLOONS =
            vehicle(PLANET_TYPES, Constants.MOD_ID_PLANETS, "landing_balloons", EntityLandingBalloons::new, 2.0F, 2.0F, 1, true);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityEntryPod>> ENTRY_POD =
            vehicle(PLANET_TYPES, Constants.MOD_ID_PLANETS, "entry_pod", EntityEntryPod::new, 1.5F, 3.0F, 1, true);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityEntryPodVenus>> ENTRY_POD_VENUS =
            vehicle(PLANET_TYPES, Constants.MOD_ID_PLANETS, "entry_pod_venus", EntityEntryPodVenus::new, 1.5F, 3.0F, 1, true);

    public static final DeferredHolder<EntityType<?>, EntityType<EntitySmallAsteroid>> SMALL_ASTEROID =
            PLANET_TYPES.register("small_asteroid", () -> EntityType.Builder.<EntitySmallAsteroid>of(EntitySmallAsteroid::new, MobCategory.MISC)
                    .sized(1F, 1F).fireImmune().clientTrackingRange(10).updateInterval(3)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "small_asteroid"))));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityGrapple>> GRAPPLE =
            PLANET_TYPES.register("grapple_hook", () -> EntityType.Builder.<EntityGrapple>of(EntityGrapple::new, MobCategory.MISC)
                    .sized(0.75F, 0.75F).clientTrackingRange(10).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "grapple_hook"))));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityAstroMiner>> ASTRO_MINER =
            vehicle(PLANET_TYPES, Constants.MOD_ID_PLANETS, "astro_miner", EntityAstroMiner::new, 2.6F, 1.8F, 1, true);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityTier3Rocket>> ROCKET_TIER_3 =
            vehicle(PLANET_TYPES, Constants.MOD_ID_PLANETS, "rocket_t3", EntityTier3Rocket::new, 1.8F, 6.0F, 1, false);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityTier1Rocket>> ROCKET_TIER_1 =
            vehicle(TYPES, Constants.MOD_ID_CORE, "rocket_t1", EntityTier1Rocket::new, 1.2F, 3.5F, 1, false);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityTier2Rocket>> ROCKET_TIER_2 =
            vehicle(PLANET_TYPES, Constants.MOD_ID_PLANETS, "rocket_t2", EntityTier2Rocket::new, 1.2F, 4.5F, 1, false);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityCargoRocket>> CARGO_ROCKET =
            vehicle(PLANET_TYPES, Constants.MOD_ID_PLANETS, "rocket_cargo", EntityCargoRocket::new, 0.98F, 2.0F, 1, false);

    public static final DeferredHolder<EntityType<?>, EntityType<EntitySpiderQueen>> SPIDER_QUEEN =
            PLANET_TYPES.register("spider_queen", () -> EntityType.Builder.<EntitySpiderQueen>of(EntitySpiderQueen::new, MobCategory.MONSTER)
                    .sized(1.4F, 0.9F).eyeHeight(0.65F).clientTrackingRange(5).updateInterval(3)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "spider_queen"))));

    public static final DeferredHolder<EntityType<?>, EntityType<EntitySkeletonBoss>> SKELETON_BOSS =
            boss(TYPES, Constants.MOD_ID_CORE, "evolved_skeleton_boss", EntitySkeletonBoss::new, 1.5F, 4F);

    public static final DeferredHolder<EntityType<?>, EntityType<EntitySludgeling>> SLUDGELING =
            PLANET_TYPES.register("sludgeling", () -> EntityType.Builder.<EntitySludgeling>of(EntitySludgeling::new, MobCategory.MONSTER)
                    .sized(0.3F, 0.2F).clientTrackingRange(5)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "sludgeling"))));

    public static final DeferredHolder<Item, Item> SLUDGELING_SPAWN_EGG =
            spawnEgg(PLANET_SPAWN_EGGS, Constants.MOD_ID_PLANETS, "sludgeling", SLUDGELING);

    public static final DeferredHolder<EntityType<?>, EntityType<EntitySlimeling>> SLIMELING =
            PLANET_TYPES.register("slimeling", () -> EntityType.Builder.<EntitySlimeling>of(EntitySlimeling::new, MobCategory.CREATURE)
                    .sized(0.45F, 0.7F).eyeHeight(0.56F).clientTrackingRange(5)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "slimeling"))));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityCreeperBoss>> CREEPER_BOSS =
            boss(PLANET_TYPES, Constants.MOD_ID_PLANETS, "creeper_boss", EntityCreeperBoss::new, 2F, 7F);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityProjectileTNT>> PROJECTILE_TNT =
            PLANET_TYPES.register("projectile_tnt", () -> EntityType.Builder.<EntityProjectileTNT>of(EntityProjectileTNT::new, MobCategory.MISC)
                    .sized(1F, 1F).clientTrackingRange(10).updateInterval(1).build(ResourceKey.create(
                            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "projectile_tnt"))));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityWebShot>> WEB_SHOT =
            PLANET_TYPES.register("web_shot", () -> EntityType.Builder.<EntityWebShot>of(EntityWebShot::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).eyeHeight(0F).clientTrackingRange(10).updateInterval(1).build(ResourceKey.create(
                            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "web_shot"))));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityJuicer>> JUICER =
            PLANET_TYPES.register("juicer", () -> EntityType.Builder.<EntityJuicer>of(EntityJuicer::new, MobCategory.MONSTER)
                    .sized(0.95F, 0.6F).clientTrackingRange(5).updateInterval(3).build(ResourceKey.create(
                            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "juicer"))));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityEvolvedEnderman>> EVOLVED_ENDERMAN =
            TYPES.register("evolved_enderman", () -> EntityType.Builder.<EntityEvolvedEnderman>of(EntityEvolvedEnderman::new, MobCategory.MONSTER)
                    .sized(0.6F, 2.9F).eyeHeight(2.55F).clientTrackingRange(8).build(ResourceKey.create(
                            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "evolved_enderman"))));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityEvolvedZombie>> EVOLVED_ZOMBIE =
            TYPES.register("evolved_zombie", () -> EntityType.Builder.<EntityEvolvedZombie>of(EntityEvolvedZombie::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).eyeHeight(1.74F).clientTrackingRange(8).build(ResourceKey.create(
                            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "evolved_zombie"))));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityEvolvedCreeper>> EVOLVED_CREEPER =
            TYPES.register("evolved_creeper", () -> EntityType.Builder.<EntityEvolvedCreeper>of(EntityEvolvedCreeper::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.2F).eyeHeight(1.87F).clientTrackingRange(8).build(ResourceKey.create(
                            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "evolved_creeper"))));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityEvolvedSpider>> EVOLVED_SPIDER =
            TYPES.register("evolved_spider", () -> EntityType.Builder.<EntityEvolvedSpider>of(EntityEvolvedSpider::new, MobCategory.MONSTER)
                    .sized(1.5F, 1.0F).eyeHeight(0.75F).clientTrackingRange(8).build(ResourceKey.create(
                            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "evolved_spider"))));

    public static final DeferredHolder<Item, Item> EVOLVED_SPIDER_SPAWN_EGG =
            spawnEgg(CORE_SPAWN_EGGS, Constants.MOD_ID_CORE, "evolved_spider", EVOLVED_SPIDER);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityEvolvedSkeleton>> EVOLVED_SKELETON =
            TYPES.register("evolved_skeleton", () -> EntityType.Builder.<EntityEvolvedSkeleton>of(EntityEvolvedSkeleton::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.99F).eyeHeight(1.74F).clientTrackingRange(8).build(ResourceKey.create(
                            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "evolved_skeleton"))));

    public static final DeferredHolder<Item, Item> EVOLVED_SKELETON_SPAWN_EGG =
            spawnEgg(CORE_SPAWN_EGGS, Constants.MOD_ID_CORE, "evolved_skeleton", EVOLVED_SKELETON);

    public static final DeferredHolder<Item, Item> EVOLVED_CREEPER_SPAWN_EGG =
            spawnEgg(CORE_SPAWN_EGGS, Constants.MOD_ID_CORE, "evolved_creeper", EVOLVED_CREEPER);

    public static final DeferredHolder<Item, Item> EVOLVED_ZOMBIE_SPAWN_EGG =
            spawnEgg(CORE_SPAWN_EGGS, Constants.MOD_ID_CORE, "evolved_zombie", EVOLVED_ZOMBIE);

    public static final DeferredHolder<Item, Item> EVOLVED_ENDERMAN_SPAWN_EGG =
            spawnEgg(CORE_SPAWN_EGGS, Constants.MOD_ID_CORE, "evolved_enderman", EVOLVED_ENDERMAN);

    public static final DeferredHolder<Item, Item> JUICER_SPAWN_EGG =
            spawnEgg(PLANET_SPAWN_EGGS, Constants.MOD_ID_PLANETS, "juicer", JUICER);

    public static final DeferredHolder<Item, Item> SPIDER_QUEEN_SPAWN_EGG =
            spawnEgg(PLANET_SPAWN_EGGS, Constants.MOD_ID_PLANETS, "spider_queen", SPIDER_QUEEN);

    public static final DeferredHolder<Item, Item> SKELETON_BOSS_SPAWN_EGG =
            spawnEgg(CORE_SPAWN_EGGS, Constants.MOD_ID_CORE, "evolved_skeleton_boss", SKELETON_BOSS);

    public static final DeferredHolder<Item, Item> SLIMELING_SPAWN_EGG =
            spawnEgg(PLANET_SPAWN_EGGS, Constants.MOD_ID_PLANETS, "slimeling", SLIMELING);

    public static final DeferredHolder<Item, Item> CREEPER_BOSS_SPAWN_EGG =
            spawnEgg(PLANET_SPAWN_EGGS, Constants.MOD_ID_PLANETS, "creeper_boss", CREEPER_BOSS);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityEvolvedWitch>> EVOLVED_WITCH =
            TYPES.register("evolved_witch", () -> EntityType.Builder.<EntityEvolvedWitch>of(EntityEvolvedWitch::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(8).build(ResourceKey.create(
                            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "evolved_witch"))));

    public static final DeferredHolder<Item, Item> EVOLVED_WITCH_SPAWN_EGG =
            spawnEgg(CORE_SPAWN_EGGS, Constants.MOD_ID_CORE, "evolved_witch", EVOLVED_WITCH);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityAlienVillager>> ALIEN_VILLAGER =
            TYPES.register("alien_villager", () -> EntityType.Builder.<EntityAlienVillager>of(EntityAlienVillager::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(8).build(ResourceKey.create(
                            Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "alien_villager"))));

    public static final DeferredHolder<Item, Item> ALIEN_VILLAGER_SPAWN_EGG =
            spawnEgg(CORE_SPAWN_EGGS, Constants.MOD_ID_CORE, "alien_villager", ALIEN_VILLAGER);

    private static DeferredHolder<Item, Item> spawnEgg(DeferredRegister<Item> registry, String namespace,
            String entityName, DeferredHolder<EntityType<?>, ? extends EntityType<?>> type)
    {
        String name = entityName + "_spawn_egg";
        var key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(namespace, name));
        return registry.register(name, () -> new SpawnEggItem(new Item.Properties().setId(key).spawnEgg(type.get())));
    }

    private static <T extends Monster> DeferredHolder<EntityType<?>, EntityType<T>> boss(DeferredRegister<EntityType<?>> registry,
            String namespace, String name, EntityType.EntityFactory<T> factory, float width, float height)
    {
        var key = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(namespace, name));
        return registry.register(name, () -> EntityType.Builder.of(factory, MobCategory.MONSTER)
                .sized(width, height).fireImmune().clientTrackingRange(5).updateInterval(3).build(key));
    }

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> vehicle(DeferredRegister<EntityType<?>> registry,
            String namespace, String name, EntityType.EntityFactory<T> factory, float width, float height, int period, boolean fireImmune)
    {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(namespace, name));
        return registry.register(name, () -> {
            EntityType.Builder<T> builder = EntityType.Builder.of(factory, MobCategory.MISC)
                    .sized(width, height).clientTrackingRange(10).updateInterval(period);
            return (fireImmune ? builder.fireImmune() : builder).build(key);
        });
    }

    public static void register(IEventBus modBus)
    {
        TYPES.register(modBus);
        PLANET_TYPES.register(modBus);
        CORE_SPAWN_EGGS.register(modBus);
        PLANET_SPAWN_EGGS.register(modBus);
        modBus.addListener(RegisterSpawnPlacementsEvent.class, event -> event.register(EVOLVED_WITCH.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE));
        modBus.addListener(RegisterSpawnPlacementsEvent.class, event -> event.register(EVOLVED_SKELETON.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE));
        modBus.addListener(RegisterSpawnPlacementsEvent.class, event -> event.register(EVOLVED_SPIDER.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE));
        modBus.addListener(RegisterSpawnPlacementsEvent.class, event -> event.register(EVOLVED_CREEPER.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE));
        modBus.addListener(RegisterSpawnPlacementsEvent.class, event -> event.register(EVOLVED_ZOMBIE.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE));
        modBus.addListener(RegisterSpawnPlacementsEvent.class, event -> event.register(EVOLVED_ENDERMAN.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE));
        modBus.addListener(RegisterSpawnPlacementsEvent.class, event -> event.register(JUICER.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EntityJuicer::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE));
        modBus.addListener(EntityAttributeCreationEvent.class, event -> {
            event.put(ALIEN_VILLAGER.get(), EntityAlienVillager.createAttributes().build());
            event.put(EVOLVED_WITCH.get(), Witch.createAttributes().build());
            event.put(EVOLVED_SKELETON.get(), Skeleton.createAttributes().build());
            event.put(EVOLVED_SPIDER.get(), Spider.createAttributes().build());
            event.put(EVOLVED_CREEPER.get(), EntityEvolvedCreeper.createAttributes().build());
            event.put(EVOLVED_ZOMBIE.get(), Zombie.createAttributes().build());
            event.put(EVOLVED_ENDERMAN.get(), Enderman.createAttributes().build());
            event.put(JUICER.get(), EntityJuicer.createAttributes().build());
            event.put(SPIDER_QUEEN.get(), EntitySpiderQueen.createAttributes().build());
            event.put(SKELETON_BOSS.get(), Monster.createMonsterAttributes().build());
            event.put(SLUDGELING.get(), EntitySludgeling.createAttributes().build());
            event.put(SLIMELING.get(), EntitySlimeling.createMobAttributes().build());
            event.put(CREEPER_BOSS.get(), Monster.createMonsterAttributes().build());
        });
    }
}
