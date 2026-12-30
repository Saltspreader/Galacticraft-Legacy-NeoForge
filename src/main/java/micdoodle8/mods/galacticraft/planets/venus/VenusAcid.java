/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.event.tick.LevelTickEvent;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.fluid.WaterLikeFluidType;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockSulphuricAcid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.bus.api.IEventBus;
import micdoodle8.mods.galacticraft.core.GCFluids;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class VenusAcid
{
    private static final String NAME = "sulphuric_acid";
    private static final String BUCKET_NAME = "bucket_sulphuric_acid";
    private static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Constants.MOD_ID_PLANETS);

    private static final DeferredHolder<FluidType, FluidType> TYPE = TYPES.register(NAME,
        () -> new WaterLikeFluidType(FluidType.Properties.create().density(6229).viscosity(1400)));
    private static final DeferredHolder<Fluid, BaseFlowingFluid.Source> SOURCE = FLUIDS.register(NAME, () -> new BaseFlowingFluid.Source(fluidProperties()));
    private static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING = FLUIDS.register("flowing_" + NAME, () -> new BaseFlowingFluid.Flowing(fluidProperties()));
    public static final DeferredHolder<Block, BlockSulphuricAcid> BLOCK = BLOCKS.register(NAME, () -> new BlockSulphuricAcid(SOURCE.get(),
        BlockUtil.properties(Constants.MOD_ID_PLANETS, NAME).mapColor(MapColor.EMERALD).noCollision().replaceable().strength(100F).noLootTable().liquid().lightLevel(state -> 1)));
    private static final DeferredHolder<Item, Item> BUCKET = ITEMS.register(BUCKET_NAME, () -> new BucketItem(SOURCE.get(),
        new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(BUCKET_NAME))).stacksTo(1)));

    private VenusAcid()
    {
    }

    public static void register(IEventBus modBus)
    {
        TYPES.register(modBus);
        FLUIDS.register(modBus);
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        GCFluids.registerClientTextures(modBus, TYPE, SOURCE, FLOWING, id("blocks/fluids/sulphuric_acid_still"),
                id("blocks/fluids/sulphuric_acid_flow"), id("textures/misc/underacid.png"));
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() ->
            DispenserBlock.registerBehavior(BUCKET.get(), DispenserBlock.DISPENSER_REGISTRY.get(Items.WATER_BUCKET))));
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Pre.class, event -> {
            if (event.getLevel() instanceof ServerLevel level)
            {
                damageEntities(level);
            }
        });
    }

    public static boolean isAcid(FluidState state)
    {
        return SOURCE.get().isSame(state.getType());
    }

    private static void damageEntities(ServerLevel level)
    {
        for (Entity entity : level.getAllEntities())
        {
            if (entity instanceof LivingEntity living && living.tickCount % 20 == 1 && touchesAcid(level, living.getBoundingBox()))
            {
                living.hurtServer(level, DamageSourceGC.source(level, DamageSourceGC.ACID), 3.0F);
            }
        }
    }

    private static boolean touchesAcid(ServerLevel level, AABB box)
    {
        AABB inner = box.inflate(-Math.min(0.1D, box.getXsize() / 4), -Math.min(0.4D, box.getYsize() / 4), -Math.min(0.1D, box.getZsize() / 4));
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(inner.minX, inner.minY, inner.minZ), BlockPos.containing(inner.maxX, inner.maxY, inner.maxZ)))
        {
            if (!level.hasChunkAt(pos))
            {
                continue;
            }
            FluidState state = level.getFluidState(pos);
            if (isAcid(state) && inner.minY < pos.getY() + state.getHeight(level, pos))
            {
                return true;
            }
        }
        return false;
    }

    private static BaseFlowingFluid.Properties fluidProperties()
    {
        return new BaseFlowingFluid.Properties(TYPE, SOURCE, FLOWING).block(BLOCK).bucket(BUCKET).slopeFindDistance(4).tickRate(7);
    }

    private static Identifier id(String path)
    {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, path);
    }
}
