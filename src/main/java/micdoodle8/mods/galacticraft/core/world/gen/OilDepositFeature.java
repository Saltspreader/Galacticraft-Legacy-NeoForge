/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import com.mojang.serialization.MapCodec;
import java.util.Random;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

public final class OilDepositFeature implements Feature
{
    private static final DeferredRegister<MapCodec<? extends Feature>> TYPES =
        DeferredRegister.create(Registries.FEATURE_TYPE, Constants.MOD_ID_CORE);
    private static final MapCodec<OilDepositFeature> CODEC = MapCodec.unit(OilDepositFeature::new);

    static
    {
        TYPES.register("oil_deposit", () -> CODEC);
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        TYPES.register(context.getModBusGroup());
    }

    @Override
    public MapCodec<OilDepositFeature> codec()
    {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel world, ChunkGenerator generator, RandomSource random, BlockPos origin)
    {
        return EventHandlerGC.generateOil(world, new Random(0L), origin.getX() + 15, origin.getZ() + 15, false);
    }
}
