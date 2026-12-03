/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core;

import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.blocks.BlockFluidGC;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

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

    private static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, Constants.MOD_ID_CORE);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, Constants.MOD_ID_CORE);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Constants.MOD_ID_CORE);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID_CORE);

    public static final Petroleum OIL = new Petroleum("oil", "crude_oil_still", 800, 1500, 8, false);
    public static final Petroleum FUEL = new Petroleum("fuel", "fuel", 400, 900, 5, true);

    public static void register(FMLJavaModLoadingContext context)
    {
        var bus = context.getModBusGroup();
        TYPES.register(bus);
        FLUIDS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        FMLCommonSetupEvent.getBus(bus).addListener(event -> event.enqueueWork(() -> {
            var bucketBehavior = DispenserBlock.DISPENSER_REGISTRY.get(Items.WATER_BUCKET);
            DispenserBlock.registerBehavior(OIL.bucket.get(), bucketBehavior);
            DispenserBlock.registerBehavior(FUEL.bucket.get(), bucketBehavior);
            registerMeteorDispenserBehaviour();
        }));
    }

    public static final class Petroleum
    {
        private final RegistryObject<FluidType> type;
        public final RegistryObject<ForgeFlowingFluid.Source> source;
        private final RegistryObject<ForgeFlowingFluid.Flowing> flowing;
        public final RegistryObject<BlockFluidGC> block;
        public final RegistryObject<Item> bucket;

        private Petroleum(String name, String blockName, int density, int viscosity, int tickRate, boolean fuel)
        {
            this.type = TYPES.register(name, () -> new FluidType(FluidType.Properties.create().density(density).viscosity(viscosity))
            {
                @Override
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer)
                {
                    consumer.accept(new IClientFluidTypeExtensions()
                    {
                        @Override
                        public Identifier getStillTexture()
                        {
                            return id("blocks/fluids/" + name + "_still");
                        }

                        @Override
                        public Identifier getFlowingTexture()
                        {
                            return id("blocks/fluids/" + name + "_flow");
                        }

                        @Override
                        public Identifier getRenderOverlayTexture(Minecraft minecraft)
                        {
                            return id("textures/misc/under" + name + ".png");
                        }
                    });
                }
            });
            this.source = FLUIDS.register(name, () -> new ForgeFlowingFluid.Source(this.fluidProperties(tickRate)));
            this.flowing = FLUIDS.register("flowing_" + name, () -> new ForgeFlowingFluid.Flowing(this.fluidProperties(tickRate)));
            this.block = BLOCKS.register(blockName, () -> new BlockFluidGC(this.source.get(), fuel,
                BlockUtil.properties(Constants.MOD_ID_CORE, blockName).mapColor(MapColor.COLOR_BROWN)
                    .noCollision().replaceable().strength(100F).noLootTable().liquid()));
            String bucketName = "bucket_" + name;
            this.bucket = ITEMS.register(bucketName, () -> new BucketItem(this.source.get(),
                new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(bucketName))).stacksTo(1)));
        }

        private ForgeFlowingFluid.Properties fluidProperties(int tickRate)
        {
            return new ForgeFlowingFluid.Properties(this.type, this.source, this.flowing).block(this.block).bucket(this.bucket)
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
