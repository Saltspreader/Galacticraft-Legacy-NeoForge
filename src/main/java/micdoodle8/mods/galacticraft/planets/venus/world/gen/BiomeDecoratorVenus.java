/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen;

import com.mojang.serialization.MapCodec;
import java.util.Random;
import micdoodle8.mods.galacticraft.api.event.wgen.GCCoreEventPopulate;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.world.gen.WorldGenMinableMeta;
import micdoodle8.mods.galacticraft.planets.venus.ConfigManagerVenus;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

public final class BiomeDecoratorVenus implements Feature
{
    private static final MapCodec<BiomeDecoratorVenus> CODEC = MapCodec.unit(BiomeDecoratorVenus::new);
    private static final DeferredRegister<MapCodec<? extends Feature>> TYPES =
        DeferredRegister.create(Registries.FEATURE_TYPE, Constants.MOD_ID_PLANETS);

    static
    {
        TYPES.register("venus_ores", () -> CODEC);
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        TYPES.register(context.getModBusGroup());
    }

    @Override
    public MapCodec<BiomeDecoratorVenus> codec()
    {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel world, ChunkGenerator generator, RandomSource source, BlockPos origin)
    {
        Random random = new Random(source.nextLong());
        GCCoreEventPopulate.Pre.BUS.post(new GCCoreEventPopulate.Pre(world, random, origin));
        if (!ConfigManagerVenus.disableAluminumGen)
        {
            generate(world, random, origin, 6, 6, 18, 60);
        }
        if (!ConfigManagerVenus.disableCopperGen)
        {
            generate(world, random, origin, 7, 6, 24, 60);
        }
        if (!ConfigManagerVenus.disableGalenaGen)
        {
            generate(world, random, origin, 8, 6, 18, 60);
        }
        if (!ConfigManagerVenus.disableQuartzGen)
        {
            generate(world, random, origin, 9, 6, 26, 60);
        }
        if (!ConfigManagerVenus.disableSiliconGen)
        {
            generate(world, random, origin, 10, 6, 4, 60);
        }
        if (!ConfigManagerVenus.disableTinGen)
        {
            generate(world, random, origin, 11, 6, 22, 60);
        }
        if (!ConfigManagerVenus.disableSolarGen)
        {
            generate(world, random, origin, 13, 5, 6, 50);
        }
        GCCoreEventPopulate.Post.BUS.post(new GCCoreEventPopulate.Post(world, random, origin));
        return true;
    }

    private static void generate(WorldGenLevel world, Random random, BlockPos origin, int oreMeta, int size, int count, int maxY)
    {
        var vein = new WorldGenMinableMeta(VenusBlocks.venusBlock, size, oreMeta, true, VenusBlocks.venusBlock, 1);
        for (int i = 0; i < count; i++)
        {
            BlockPos pos = new BlockPos(origin.getX() + random.nextInt(16), random.nextInt(maxY),
                origin.getZ() + random.nextInt(16));
            vein.generate(world, random, pos);
        }
    }
}
