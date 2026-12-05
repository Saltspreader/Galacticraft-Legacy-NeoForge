/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.mixin.LivingEntityFluidInvoker;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockSludge;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.bus.api.IEventBus;
import micdoodle8.mods.galacticraft.core.GCFluids;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class MarsSludge
{
    private static final String NAME = "sludge";
    private static final String BUCKET_NAME = "bucket_sludge";
    private static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Constants.MOD_ID_PLANETS);

    private static final DeferredHolder<FluidType, FluidType> TYPE = TYPES.register(NAME,
        () -> new FluidType(FluidType.Properties.create().density(800).viscosity(1500))
        {
            @Override
            public boolean move(LivingEntity entity, Vec3 input, double gravity)
            {
                ((LivingEntityFluidInvoker) entity).galacticraft$travelInWater(input, gravity,
                    entity.getDeltaMovement().y <= 0D, entity.getY());
                return true;
            }
        });
    private static final DeferredHolder<Fluid, BaseFlowingFluid.Source> SOURCE = FLUIDS.register(NAME, () -> new BaseFlowingFluid.Source(fluidProperties()));
    private static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING = FLUIDS.register("flowing_" + NAME, () -> new BaseFlowingFluid.Flowing(fluidProperties()));
    public static final DeferredHolder<Block, BlockSludge> BLOCK = BLOCKS.register(NAME, () -> new BlockSludge(SOURCE.get(),
        BlockUtil.properties(Constants.MOD_ID_PLANETS, NAME).mapColor(MapColor.PLANT).noCollision().replaceable().strength(100F).noLootTable().liquid().lightLevel(state -> 15)));
    private static final DeferredHolder<Item, Item> BUCKET = ITEMS.register(BUCKET_NAME, () -> new BucketItem(SOURCE.get(),
        new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(BUCKET_NAME))).stacksTo(1)));

    private MarsSludge()
    {
    }

    public static void register(IEventBus modBus)
    {
        TYPES.register(modBus);
        FLUIDS.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        GCFluids.registerClientTextures(modBus, TYPE, SOURCE, FLOWING, id("blocks/fluids/sludge_still"),
                id("blocks/fluids/sludge_flow"), id("textures/misc/underbecterial.png"));
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() ->
            DispenserBlock.registerBehavior(BUCKET.get(), DispenserBlock.DISPENSER_REGISTRY.get(Items.WATER_BUCKET))));
    }

    public static Fluid source()
    {
        return SOURCE.get();
    }

    private static BaseFlowingFluid.Properties fluidProperties()
    {
        return new BaseFlowingFluid.Properties(TYPE, SOURCE, FLOWING).block(BLOCK).bucket(BUCKET).slopeFindDistance(2).levelDecreasePerBlock(3).tickRate(8);
    }

    private static Identifier id(String path)
    {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, path);
    }
}
