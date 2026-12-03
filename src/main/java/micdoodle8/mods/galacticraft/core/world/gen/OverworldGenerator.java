/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import com.mojang.serialization.MapCodec;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.dimension.GCWorldProperties;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

public final class OverworldGenerator implements Feature
{
    private static final int VEIN_SIZE = 7;
    private static final MapCodec<OverworldGenerator> CODEC = MapCodec.unit(OverworldGenerator::new);
    private static final DeferredRegister<MapCodec<? extends Feature>> TYPES =
        DeferredRegister.create(Registries.FEATURE_TYPE, Constants.MOD_ID_CORE);

    static
    {
        TYPES.register("overworld_ores", () -> CODEC);
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        TYPES.register(context.getModBusGroup());
    }

    @Override
    public MapCodec<OverworldGenerator> codec()
    {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel world, ChunkGenerator generator, RandomSource random, BlockPos origin)
    {
        if (GCWorldProperties.isSpace(world.getLevel()))
        {
            return false;
        }

        boolean placed = false;
        if (ConfigManagerCore.enableCopperOreGen)
        {
            placed |= generate(world, random, origin, 5, 24, 75);
        }
        if (ConfigManagerCore.enableTinOreGen)
        {
            placed |= generate(world, random, origin, 6, 22, 60);
        }
        if (ConfigManagerCore.enableAluminumOreGen)
        {
            placed |= generate(world, random, origin, 7, 18, 45);
        }
        if (ConfigManagerCore.enableSiliconOreGen)
        {
            placed |= generate(world, random, origin, 8, 3, 25);
        }
        return placed;
    }

    private static boolean generate(WorldGenLevel world, RandomSource random, BlockPos origin, int variant, int attempts, int maxY)
    {
        BlockState ore = LegacyBlockMetadata.stateFor(GCBlocks.basicBlock, variant);
        boolean placed = false;
        for (int i = 0; i < attempts; i++)
        {
            int x = origin.getX() + random.nextInt(16);
            int z = origin.getZ() + random.nextInt(16);
            int y = random.nextInt(maxY);
            placed |= generateVein(world, random, ore, x, y, z);
        }
        return placed;
    }

    private static boolean generateVein(WorldGenLevel world, RandomSource random, BlockState ore, int x, int y, int z)
    {
        float angle = random.nextFloat() * (float) Math.PI;
        float xOffset = Mth.sin(angle) * VEIN_SIZE / 8.0F;
        float zOffset = Mth.cos(angle) * VEIN_SIZE / 8.0F;
        double startY = y + random.nextInt(3) - 2;
        double endY = y + random.nextInt(3) - 2;
        boolean placed = false;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int step = 0; step <= VEIN_SIZE; step++)
        {
            double fraction = (double) step / VEIN_SIZE;
            double centerX = Mth.lerp(fraction, x + 8 + xOffset, x + 8 - xOffset);
            double centerY = Mth.lerp(fraction, startY, endY);
            double centerZ = Mth.lerp(fraction, z + 8 + zOffset, z + 8 - zOffset);
            double scale = random.nextDouble() * VEIN_SIZE / 16.0D;
            double radius = ((Mth.sin(step * (float) Math.PI / VEIN_SIZE) + 1.0F) * scale + 1.0D) / 2.0D;

            for (int blockX = Mth.floor(centerX - radius); blockX <= Mth.floor(centerX + radius); blockX++)
            {
                double dx = (blockX + 0.5D - centerX) / radius;
                for (int blockY = Mth.floor(centerY - radius); blockY <= Mth.floor(centerY + radius); blockY++)
                {
                    double dy = (blockY + 0.5D - centerY) / radius;
                    for (int blockZ = Mth.floor(centerZ - radius); blockZ <= Mth.floor(centerZ + radius); blockZ++)
                    {
                        double dz = (blockZ + 0.5D - centerZ) / radius;
                        if (dx * dx + dy * dy + dz * dz < 1.0D && world.getBlockState(pos.set(blockX, blockY, blockZ)).is(Blocks.STONE))
                        {
                            placed |= world.setBlock(pos, ore, Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
        return placed;
    }
}
