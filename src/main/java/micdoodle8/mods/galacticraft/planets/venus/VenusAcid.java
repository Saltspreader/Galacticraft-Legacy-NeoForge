/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockSulphuricAcid;
import net.minecraft.client.Minecraft;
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
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class VenusAcid
{
    private static final String NAME = "sulphuric_acid";
    private static final String BUCKET_NAME = "bucket_sulphuric_acid";
    private static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID_PLANETS);

    private static final RegistryObject<FluidType> TYPE = TYPES.register(NAME, () -> new FluidType(FluidType.Properties.create().density(6229).viscosity(1400))
    {
        @Override
        public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer)
        {
            consumer.accept(new IClientFluidTypeExtensions()
            {
                @Override
                public Identifier getStillTexture()
                {
                    return id("blocks/fluids/sulphuric_acid_still");
                }

                @Override
                public Identifier getFlowingTexture()
                {
                    return id("blocks/fluids/sulphuric_acid_flow");
                }

                @Override
                public Identifier getRenderOverlayTexture(Minecraft minecraft)
                {
                    return id("textures/misc/underacid.png");
                }
            });
        }
    });
    private static final RegistryObject<ForgeFlowingFluid.Source> SOURCE = FLUIDS.register(NAME, () -> new ForgeFlowingFluid.Source(fluidProperties()));
    private static final RegistryObject<ForgeFlowingFluid.Flowing> FLOWING = FLUIDS.register("flowing_" + NAME, () -> new ForgeFlowingFluid.Flowing(fluidProperties()));
    public static final RegistryObject<BlockSulphuricAcid> BLOCK = BLOCKS.register(NAME, () -> new BlockSulphuricAcid(SOURCE.get(),
        BlockUtil.properties(Constants.MOD_ID_PLANETS, NAME).mapColor(MapColor.EMERALD).noCollision().replaceable().strength(100F).noLootTable().liquid().lightLevel(state -> 1)));
    private static final RegistryObject<Item> BUCKET = ITEMS.register(BUCKET_NAME, () -> new BucketItem(SOURCE.get(),
        new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(BUCKET_NAME))).stacksTo(1)));

    private VenusAcid()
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
        TickEvent.LevelTickEvent.Pre.BUS.addListener(event -> {
            if (event.level() instanceof ServerLevel level)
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

    private static ForgeFlowingFluid.Properties fluidProperties()
    {
        return new ForgeFlowingFluid.Properties(TYPE, SOURCE, FLOWING).block(BLOCK).bucket(BUCKET).slopeFindDistance(4).tickRate(7);
    }

    private static Identifier id(String path)
    {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, path);
    }
}
