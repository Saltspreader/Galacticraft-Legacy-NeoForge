/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars;

import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockSludge;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class MarsSludge
{
    private static final String NAME = "sludge";
    private static final String BUCKET_NAME = "bucket_sludge";
    private static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID_PLANETS);

    private static final RegistryObject<FluidType> TYPE = TYPES.register(NAME, () -> new FluidType(FluidType.Properties.create().density(800).viscosity(1500))
    {
        @Override
        public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer)
        {
            consumer.accept(new IClientFluidTypeExtensions()
            {
                @Override
                public Identifier getStillTexture()
                {
                    return id("blocks/fluids/sludge_still");
                }

                @Override
                public Identifier getFlowingTexture()
                {
                    return id("blocks/fluids/sludge_flow");
                }

                @Override
                public Identifier getRenderOverlayTexture(Minecraft minecraft)
                {
                    return id("textures/misc/underbecterial.png");
                }
            });
        }
    });
    private static final RegistryObject<ForgeFlowingFluid.Source> SOURCE = FLUIDS.register(NAME, () -> new ForgeFlowingFluid.Source(fluidProperties()));
    private static final RegistryObject<ForgeFlowingFluid.Flowing> FLOWING = FLUIDS.register("flowing_" + NAME, () -> new ForgeFlowingFluid.Flowing(fluidProperties()));
    public static final RegistryObject<BlockSludge> BLOCK = BLOCKS.register(NAME, () -> new BlockSludge(SOURCE.get(),
        BlockUtil.properties(Constants.MOD_ID_PLANETS, NAME).mapColor(MapColor.PLANT).noCollision().replaceable().strength(100F).noLootTable().liquid().lightLevel(state -> 15)));
    private static final RegistryObject<Item> BUCKET = ITEMS.register(BUCKET_NAME, () -> new BucketItem(SOURCE.get(),
        new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(BUCKET_NAME))).stacksTo(1)));

    private MarsSludge()
    {
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        TYPES.register(context.getModBusGroup());
        FLUIDS.register(context.getModBusGroup());
        BLOCKS.register(context.getModBusGroup());
        ITEMS.register(context.getModBusGroup());
        FMLCommonSetupEvent.getBus(context.getModBusGroup()).addListener(event -> event.enqueueWork(() ->
            DispenserBlock.registerBehavior(BUCKET.get(), DispenserBlock.DISPENSER_REGISTRY.get(Items.WATER_BUCKET))));
    }

    public static Fluid source()
    {
        return SOURCE.get();
    }

    private static ForgeFlowingFluid.Properties fluidProperties()
    {
        return new ForgeFlowingFluid.Properties(TYPE, SOURCE, FLOWING).block(BLOCK).bucket(BUCKET).slopeFindDistance(2).levelDecreasePerBlock(3).tickRate(8);
    }

    private static Identifier id(String path)
    {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, path);
    }
}
