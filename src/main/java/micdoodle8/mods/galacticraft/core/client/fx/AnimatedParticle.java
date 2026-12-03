/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.fx;

import java.util.List;
import java.util.stream.IntStream;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public abstract class AnimatedParticle extends SingleQuadParticle
{
    protected static final List<Identifier> SMOKE_FRAMES = vanillaFrames("generic");
    protected static final List<Identifier> SPARK_FRAMES = vanillaFrames("spark");

    private final List<Identifier> frames;

    protected AnimatedParticle(ClientLevel level, double x, double y, double z, List<Identifier> frames)
    {
        super(level, x, y, z, 0, 0, 0, sprite(frames.getFirst()));
        this.frames = frames;
    }

    @Override
    protected Layer getLayer()
    {
        return Layer.TRANSLUCENT;
    }

    @Override
    public float getQuadSize(float partialTick)
    {
        return this.quadSize * Mth.clamp((this.age + partialTick) * 32.0F / this.lifetime, 0.0F, 1.0F);
    }

    protected final boolean startTick()
    {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime)
        {
            this.remove();
            return false;
        }

        this.setSprite(sprite(this.frames.get(frameIndex(this.age, this.lifetime, this.frames.size()))));
        return true;
    }

    static int frameIndex(int age, int lifetime, int frameCount)
    {
        return Math.min(frameCount - 1, age * frameCount / lifetime);
    }

    private static List<Identifier> vanillaFrames(String prefix)
    {
        return IntStream.range(0, 8).mapToObj(frame -> Identifier.withDefaultNamespace(prefix + "_" + (7 - frame))).toList();
    }

    static TextureAtlasSprite sprite(Identifier id)
    {
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES).getSprite(id);
    }
}
