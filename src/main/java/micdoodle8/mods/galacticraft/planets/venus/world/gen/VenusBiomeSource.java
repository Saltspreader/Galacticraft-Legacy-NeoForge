/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import micdoodle8.mods.galacticraft.core.perlin.generator.GradientNoise;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

final class VenusBiomeSource extends BiomeSource
{
    static final MapCodec<VenusBiomeSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Biome.CODEC.fieldOf("flat").forGetter(source -> source.flat),
        Biome.CODEC.fieldOf("mountain").forGetter(source -> source.mountain),
        Biome.CODEC.fieldOf("valley").forGetter(source -> source.valley)
    ).apply(instance, VenusBiomeSource::new));

    private final Holder<Biome> flat;
    private final Holder<Biome> mountain;
    private final Holder<Biome> valley;
    private volatile GradientNoise regions = regions(0);

    private VenusBiomeSource(Holder<Biome> flat, Holder<Biome> mountain, Holder<Biome> valley)
    {
        this.flat = flat;
        this.mountain = mountain;
        this.valley = valley;
    }

    void seed(long seed)
    {
        this.regions = regions(seed);
    }

    static GradientNoise regions(long seed)
    {
        GradientNoise noise = new GradientNoise(seed ^ 10387317L, 2, 0.35F);
        noise.setFrequencyAll(1D / 40D);
        return noise;
    }

    enum Landform
    {
        FLAT(0.5F, 0.4F), MOUNTAIN(2F, 1F), VALLEY(-0.4F, 0.2F);

        final float height;
        final float variation;

        Landform(float height, float variation)
        {
            this.height = height;
            this.variation = variation;
        }
    }

    static Landform landform(GradientNoise noise, int quartX, int quartZ)
    {
        double value = noise.evalNoise(quartX, quartZ);
        return value < -0.14 ? Landform.VALLEY : value > 0.14 ? Landform.MOUNTAIN : Landform.FLAT;
    }

    @Override
    protected MapCodec<VenusBiomeSource> codec()
    {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes()
    {
        return Stream.of(this.flat, this.mountain, this.valley);
    }

    @Override
    public BiomeResolver createResolver(Climate.Sampler climate)
    {
        GradientNoise noise = this.regions;
        return (x, y, z) -> switch (landform(noise, x, z))
        {
            case VALLEY -> this.valley;
            case MOUNTAIN -> this.mountain;
            case FLAT -> this.flat;
        };
    }
}
