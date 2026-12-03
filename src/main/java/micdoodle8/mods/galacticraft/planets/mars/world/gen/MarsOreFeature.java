/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.world.gen;

import com.mojang.serialization.MapCodec;
import java.util.Random;
import micdoodle8.mods.galacticraft.api.event.wgen.GCCoreEventPopulate;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.world.gen.WorldGenMinableMeta;
import micdoodle8.mods.galacticraft.planets.mars.ConfigManagerMars;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

public final class MarsOreFeature implements Feature
{
    private static final MapCodec<MarsOreFeature> CODEC = MapCodec.unit(MarsOreFeature::new);
    private static final DeferredRegister<MapCodec<? extends Feature>> TYPES =
        DeferredRegister.create(Registries.FEATURE_TYPE, Constants.MOD_ID_PLANETS);

    static
    {
        TYPES.register("mars_ores", () -> CODEC);
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        TYPES.register(context.getModBusGroup());
    }

    @Override
    public MapCodec<MarsOreFeature> codec()
    {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel world, ChunkGenerator generator, RandomSource source, BlockPos origin)
    {
        Random random = new Random(source.nextLong());
        GCCoreEventPopulate.Pre.BUS.post(new GCCoreEventPopulate.Pre(world, random, origin));
        generate(world, random, origin, Blocks.ICE, 0, 6, 18, 4, 60, 120);
        generate(world, random, origin, MarsBlocks.marsBlock, 6, 9, 32, 20, 0, 200);
        if (!ConfigManagerMars.disableDeshGen)
        {
            generate(world, random, origin, MarsBlocks.marsBlock, 2, 9, 6, 15, 20, 64);
        }
        if (!ConfigManagerMars.disableCopperGen)
        {
            generate(world, random, origin, MarsBlocks.marsBlock, 0, 9, 4, 26, 0, 60);
        }
        if (!ConfigManagerMars.disableTinGen)
        {
            generate(world, random, origin, MarsBlocks.marsBlock, 1, 9, 4, 23, 0, 60);
        }
        if (!ConfigManagerMars.disableIronGen)
        {
            generate(world, random, origin, MarsBlocks.marsBlock, 3, 9, 8, 20, 0, 64);
        }
        GCCoreEventPopulate.Post.BUS.post(new GCCoreEventPopulate.Post(world, random, origin));
        return true;
    }

    private static void generate(WorldGenLevel world, Random random, BlockPos origin, Block ore, int oreMeta,
        int replacementMeta, int size, int count, int minY, int maxY)
    {
        var vein = new WorldGenMinableMeta(ore, size, oreMeta, true, MarsBlocks.marsBlock, replacementMeta);
        for (int i = 0; i < count; i++)
        {
            BlockPos pos = new BlockPos(origin.getX() + random.nextInt(16), minY + random.nextInt(maxY - minY),
                origin.getZ() + random.nextInt(16));
            vein.generate(world, random, pos);
        }
    }
}
