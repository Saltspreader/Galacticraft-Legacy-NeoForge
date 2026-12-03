/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import com.mojang.serialization.MapCodec;
import java.util.Random;
import micdoodle8.mods.galacticraft.api.event.wgen.GCCoreEventPopulate;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasicMoon;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

public final class BiomeDecoratorMoon implements Feature
{
    private static final MapCodec<BiomeDecoratorMoon> CODEC = MapCodec.unit(BiomeDecoratorMoon::new);
    private static final DeferredRegister<MapCodec<? extends Feature>> TYPES =
        DeferredRegister.create(Registries.FEATURE_TYPE, Constants.MOD_ID_CORE);

    static
    {
        TYPES.register("moon_ores", () -> CODEC);
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        TYPES.register(context.getModBusGroup());
    }

    @Override
    public MapCodec<BiomeDecoratorMoon> codec()
    {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel world, ChunkGenerator generator, RandomSource random, BlockPos origin)
    {
        decorate(world, new Random(random.nextLong()), origin);
        return true;
    }

    static void decorate(WorldGenLevel world, Random random, BlockPos origin)
    {
        GCCoreEventPopulate.Pre.BUS.post(new GCCoreEventPopulate.Pre(world, random, origin));
        generateVeins(world, random, origin, 20, 32, 3, 200);
        if (!ConfigManagerCore.disableCopperMoon)
        {
            generateVeins(world, random, origin, 26, 4, 0, 60);
        }
        if (!ConfigManagerCore.disableTinMoon)
        {
            generateVeins(world, random, origin, 23, 4, 1, 60);
        }
        if (!ConfigManagerCore.disableCheeseMoon)
        {
            generateVeins(world, random, origin, 14, 3, 2, 85);
        }
        if (!ConfigManagerCore.disableSapphireMoon)
        {
            int count = 3 + random.nextInt(6);
            BlockState sapphire = GCBlocks.blockMoon.defaultBlockState()
                .setValue(BlockBasicMoon.BASIC_TYPE_MOON, BlockBasicMoon.EnumBlockBasicMoon.ORE_SAPPHIRE);
            for (int i = 0; i < count; i++)
            {
                BlockPos pos = origin.offset(random.nextInt(16) + 8, random.nextInt(28) + 4, random.nextInt(16) + 8);
                BlockState state = world.getBlockState(pos);
                if (state == MoonTerrain.BLOCK_LOWER || state == MoonTerrain.BLOCK_FILL)
                {
                    world.setBlock(pos, sapphire, Block.UPDATE_CLIENTS);
                }
            }
        }
        GCCoreEventPopulate.Post.BUS.post(new GCCoreEventPopulate.Post(world, random, origin));
    }

    private static void generateVeins(WorldGenLevel world, Random random, BlockPos origin, int count, int size,
        int metadata, int maxHeight)
    {
        WorldGenMinableMeta vein = new WorldGenMinableMeta(GCBlocks.blockMoon, size, metadata, true, GCBlocks.blockMoon, 4);
        for (int i = 0; i < count; i++)
        {
            BlockPos pos = origin.offset(random.nextInt(16), random.nextInt(maxHeight), random.nextInt(16));
            vein.generate(world, random, pos);
        }
    }
}
