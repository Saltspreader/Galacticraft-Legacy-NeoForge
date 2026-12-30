/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core;

import micdoodle8.mods.galacticraft.core.blocks.BlockFluidGC;
import micdoodle8.mods.galacticraft.core.fluid.WaterLikeFluidType;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import net.minecraft.world.level.material.Fluid;

import micdoodle8.mods.galacticraft.core.entities.EntityMeteorChunk;
import micdoodle8.mods.galacticraft.core.items.ItemTier1Rocket;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemTier3Rocket;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemTier2Rocket;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;


public class GCFluids
{

    private static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Constants.MOD_ID_CORE);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, Constants.MOD_ID_CORE);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, Constants.MOD_ID_CORE);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Constants.MOD_ID_CORE);

    public static final Petroleum OIL = new Petroleum("oil", "crude_oil_still", 800, 1500, 8, false);
    public static final Petroleum FUEL = new Petroleum("fuel", "fuel", 400, 900, 5, true);

    public static void register(IEventBus modBus)
    {
        var bus = modBus;
        TYPES.register(bus);
        FLUIDS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        registerClientTextures(modBus, OIL.type, OIL.source, OIL.flowing, id("blocks/fluids/oil_still"),
                id("blocks/fluids/oil_flow"), id("textures/misc/underoil.png"));
        registerClientTextures(modBus, FUEL.type, FUEL.source, FUEL.flowing, id("blocks/fluids/fuel_still"),
                id("blocks/fluids/fuel_flow"), id("textures/misc/underfuel.png"));
        bus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() -> {
            var bucketBehavior = DispenserBlock.DISPENSER_REGISTRY.get(Items.WATER_BUCKET);
            DispenserBlock.registerBehavior(OIL.bucket.get(), bucketBehavior);
            DispenserBlock.registerBehavior(FUEL.bucket.get(), bucketBehavior);
            registerMeteorDispenserBehaviour();
        }));
    }

    public static void registerClientTextures(IEventBus modBus, DeferredHolder<FluidType, FluidType> type,
            java.util.function.Supplier<? extends Fluid> source, java.util.function.Supplier<? extends Fluid> flowingFluid,
            Identifier still, Identifier flowing, Identifier overlay)
    {
        if (FMLEnvironment.getDist() == Dist.CLIENT)
        {
            ClientTextures.register(modBus, type, source, flowingFluid, still, flowing, overlay);
        }
    }

    private static final class ClientTextures
    {
        private static void register(IEventBus modBus, DeferredHolder<FluidType, FluidType> type,
                java.util.function.Supplier<? extends Fluid> source, java.util.function.Supplier<? extends Fluid> flowingFluid,
            Identifier still, Identifier flowing, Identifier overlay)
        {
            modBus.addListener(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent.class, event -> {
                var model = new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                        new net.minecraft.client.resources.model.sprite.Material(still, false),
                        new net.minecraft.client.resources.model.sprite.Material(flowing, false), null,
                        (net.neoforged.neoforge.client.fluid.FluidTintSource) null);
                event.register(model, source, flowingFluid);
            });
            if (overlay == null) {
                return;
            }
            modBus.addListener(RegisterClientExtensionsEvent.class, event ->
                    event.registerFluidType(new IClientFluidTypeExtensions()
                    {

                        @Override
                        public Identifier getRenderOverlayTexture(Minecraft minecraft)
                        {
                            return overlay;
                        }
                    }, type));
        }
    }

    public static final class Petroleum
    {
        private final DeferredHolder<FluidType, FluidType> type;
        public final DeferredHolder<Fluid, BaseFlowingFluid.Source> source;
        private final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> flowing;
        public final DeferredHolder<Block, BlockFluidGC> block;
        public final DeferredHolder<Item, Item> bucket;

        private Petroleum(String name, String blockName, int density, int viscosity, int tickRate, boolean fuel)
        {
            this.type = TYPES.register(name, () -> new WaterLikeFluidType(
                FluidType.Properties.create().density(density).viscosity(viscosity)));
            this.source = FLUIDS.register(name, () -> new BaseFlowingFluid.Source(this.fluidProperties(tickRate)));
            this.flowing = FLUIDS.register("flowing_" + name, () -> new BaseFlowingFluid.Flowing(this.fluidProperties(tickRate)));
            this.block = BLOCKS.register(blockName, () -> new BlockFluidGC(this.source.get(), fuel,
                BlockUtil.properties(Constants.MOD_ID_CORE, blockName).mapColor(MapColor.COLOR_BROWN)
                    .noCollision().replaceable().strength(100F).noLootTable().liquid()));
            String bucketName = "bucket_" + name;
            this.bucket = ITEMS.register(bucketName, () -> new BucketItem(this.source.get(),
                new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(bucketName))).stacksTo(1)));
        }

        private BaseFlowingFluid.Properties fluidProperties(int tickRate)
        {
            return new BaseFlowingFluid.Properties(this.type, this.source, this.flowing).block(this.block).bucket(this.bucket)
                .slopeFindDistance(2).levelDecreasePerBlock(3).tickRate(tickRate);
        }
    }

    private static Identifier id(String path)
    {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, path);
    }

    private static void registerMeteorDispenserBehaviour()
    {
        DispenserBlock.registerBehavior(GCItems.METEOR_CHUNK.get(), new DefaultDispenseItemBehavior()
        {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack)
            {
                var position = DispenserBlock.getDispensePosition(source);
                var direction = source.state().getValue(DispenserBlock.FACING);
                EntityMeteorChunk meteor = new EntityMeteorChunk(source.level());
                meteor.setPos(position.x(), position.y(), position.z());
                if (GCItemData.variant(stack) > 0)
                {
                    meteor.igniteForSeconds(20);
                    meteor.setHot(true);
                }
                meteor.canBePickedUp = 1;
                meteor.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.0F, 6.0F);
                if (source.level().addFreshEntity(meteor))
                {
                    stack.shrink(1);
                }
                return stack;
            }
        });
    }

    public static void registerDispenserBehaviours()
    {
        DispenserBlock.registerBehavior(GCItems.rocketTier1, new DefaultDispenseItemBehavior()
        {

            @Override
            public ItemStack execute(BlockSource source, ItemStack stack)
            {
                Level world = source.level();
                BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING), 2);
                BlockState iblockstate = world.getBlockState(pos);
                boolean rocketPlaced = false;
                if (iblockstate.getBlock() == GCBlocks.landingPadFull && LegacyBlockMetadata.metadata(GCBlocks.landingPadFull, iblockstate) == 0)
                {
                    float centerX = pos.getX() + 0.5F;
                    float centerY = pos.getY() + 0.4F;
                    float centerZ = pos.getZ() + 0.5F;
                    rocketPlaced = ItemTier1Rocket.placeRocketOnPad(stack, world, world.getBlockEntity(pos), centerX, centerY, centerZ);
                }

                if (rocketPlaced)
                {
                    stack.shrink(1);
                }
                return stack;
            }
        });

        DispenserBlock.registerBehavior(MarsItems.rocketMars, new DefaultDispenseItemBehavior()
        {

            @Override
            public ItemStack execute(BlockSource source, ItemStack stack)
            {
                Level world = source.level();
                BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING), 2);
                BlockState iblockstate = world.getBlockState(pos);
                boolean rocketPlaced = false;
                if (iblockstate.getBlock() == GCBlocks.landingPadFull && LegacyBlockMetadata.metadata(GCBlocks.landingPadFull, iblockstate) == 0)
                {
                    float centerX = pos.getX() + 0.5F;
                    float centerY = pos.getY() + 0.4F;
                    float centerZ = pos.getZ() + 0.5F;
                    rocketPlaced = ItemTier2Rocket.placeRocketOnPad(stack, world, world.getBlockEntity(pos), centerX, centerY, centerZ);
                }

                if (rocketPlaced)
                {
                    stack.shrink(1);
                }
                return stack;
            }
        });

        DispenserBlock.registerBehavior(AsteroidsItems.tier3Rocket, new DefaultDispenseItemBehavior()
        {

            @Override
            public ItemStack execute(BlockSource source, ItemStack stack)
            {
                Level world = source.level();
                BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING), 2);
                BlockState iblockstate = world.getBlockState(pos);
                boolean rocketPlaced = false;
                if (iblockstate.getBlock() == GCBlocks.landingPadFull && LegacyBlockMetadata.metadata(GCBlocks.landingPadFull, iblockstate) == 0)
                {
                    float centerX = pos.getX() + 0.5F;
                    float centerY = pos.getY() + 0.4F;
                    float centerZ = pos.getZ() + 0.5F;
                    rocketPlaced = ItemTier3Rocket.placeRocketOnPad(stack, world, world.getBlockEntity(pos), centerX, centerY, centerZ);
                }

                if (rocketPlaced)
                {
                    stack.shrink(1);
                }
                return stack;
            }
        });
    }
}
