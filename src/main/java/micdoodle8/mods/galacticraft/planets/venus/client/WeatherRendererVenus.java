/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.FilterMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.neoforged.neoforge.client.CustomWeatherEffectRenderer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;

public final class WeatherRendererVenus implements CustomWeatherEffectRenderer
{
    private static final Identifier PASS = Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "venus_rain");
    private static final Identifier RAIN = PASS.withPath("textures/misc/rain_venus.png");
    private static final ContextKey<List<RainColumn>> COLUMNS = new ContextKey<>(PASS);
    private GpuBuffer vertices;
    private AbstractTexture rainTexture;
    private int indexCount;

    public static void register()
    {
        WeatherRendererVenus renderer = new WeatherRendererVenus();
        NeoForge.EVENT_BUS.addListener(ExtractLevelRenderStateEvent.class, event -> {
            if (event.getLevel().dimension().equals(GCPlanetDimensions.VENUS))
            {
                LevelRenderState state = event.getRenderState();
                state.customWeatherEffectRenderer = renderer;
                renderer.extract(event.getLevel(), state);
            }
        });
    }

    private void extract(ClientLevel level, LevelRenderState state)
    {
        if (state.cameraRenderState.fogType == FogType.LAVA
            || state.cameraRenderState.fogType == FogType.POWDER_SNOW)
        {
            return;
        }

        float strength = level.getRainLevel(state.worldPartialTicks);
        if (strength <= 0F)
        {
            return;
        }
        state.setRenderData(COLUMNS,
            collectColumns(level, state.cameraRenderState.pos, state.gameTime + (double) state.worldPartialTicks, strength));
    }

    static float columnAlpha(double distance, int radius, float strength)
    {
        double fraction = distance / radius;
        return Mth.clamp((float) ((1D - fraction * fraction * 0.5D) * strength / 0.6D), 0F, 1F);
    }

    private static List<RainColumn> collectColumns(ClientLevel level, Vec3 camera, double time, float strength)
    {
        int radius = Minecraft.getInstance().options.weatherRadius().get();
        if (radius <= 0)
        {
            return List.of();
        }
        int baseX = Mth.floor(camera.x);
        int baseY = Mth.floor(camera.y);
        int baseZ = Mth.floor(camera.z);
        List<RainColumn> result = new ArrayList<>();
        Random random = new Random();
        var pos = new BlockPos.MutableBlockPos();

        for (int z = baseZ - radius; z <= baseZ + radius; z++)
        {
            for (int x = baseX - radius; x <= baseX + radius; x++)
            {
                if (!level.hasChunk(x >> 4, z >> 4))
                {
                    continue;
                }
                int floor = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                int bottom = Math.max(baseY - radius, floor);
                int top = baseY + radius;
                double dx = x + 0.5D - camera.x;
                double dz = z + 0.5D - camera.z;
                double distance = Math.hypot(dx, dz);
                float alpha = columnAlpha(distance, radius, strength);
                if (bottom >= top || alpha == 0F)
                {
                    continue;
                }

                long salt = (long) x * x * 3121 + (long) x * 45238971 ^ (long) z * z * 418711 + (long) z * 13761;
                random.setSeed(salt);
                double scroll = -(((long) time + salt & 31) + time % 1D) / 80D * (3D + random.nextDouble());
                float sideX = distance < 0.001D ? 0.5F : (float) (-dz * 0.5D / distance);
                float sideZ = distance < 0.001D ? 0F : (float) (dx * 0.5D / distance);
                int light = BlockUtil.packedLight(level, pos.set(x, Math.max(floor, baseY), z));
                result.add(new RainColumn((float) dx, (float) dz, sideX, sideZ,
                    (float) (bottom - camera.y), (float) (top - camera.y),
                    (float) (-top * 0.25D + scroll), (float) (-bottom * 0.25D + scroll), alpha, light));
            }
        }
        return result;
    }

    @Override
    public void prepare(LevelRenderState state, WeatherRenderState weather, Vec3 camera)
    {
        this.indexCount = 0;
        List<RainColumn> columns = state.getRenderData(COLUMNS);
        if (columns == null || columns.isEmpty())
        {
            return;
        }

        // First use can upload the texture; resolve it before either weather pass opens.
        this.rainTexture = Minecraft.getInstance().getTextureManager().getTexture(RAIN);
        int byteCount = columns.size() * 4 * DefaultVertexFormat.PARTICLE.getVertexSize();
        try (var storage = ByteBufferBuilder.exactlySized(byteCount))
        {
            var meshBuilder = new BufferBuilder(storage, PrimitiveTopology.QUADS, DefaultVertexFormat.PARTICLE);
            for (RainColumn column : columns)
            {
                column.addVertices(meshBuilder);
            }

            try (var mesh = meshBuilder.buildOrThrow())
            {
                var device = RenderSystem.getDevice();
                if (this.vertices == null || this.vertices.size() < byteCount)
                {
                    if (this.vertices != null)
                    {
                        this.vertices.close();
                    }
                    this.vertices = device.createBuffer(() -> "Venus rain columns",
                        GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_COPY_DST, byteCount);
                }
                device.createCommandEncoder().writeToBuffer(this.vertices.slice(), mesh.vertexBuffer());
                this.indexCount = mesh.drawState().indexCount();
                RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS).requestIndexCount(this.indexCount);
            }
        }
    }

    @Override
    public boolean renderSnowAndRain(LevelRenderState state, WeatherRenderState weather, Vec3 camera, RenderPass pass)
    {
        this.render(pass, RenderPipelines.WEATHER);
        return true;
    }

    @Override
    public boolean renderSnowAndRainOit(LevelRenderState state, WeatherRenderState weather, Vec3 camera, OitStage stage, RenderPass pass)
    {
        this.render(pass, RenderPipelines.OIT_WEATHER.getPipeline(stage));
        return true;
    }

    private void render(RenderPass pass, RenderPipeline pipeline)
    {
        if (this.indexCount == 0)
        {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        var indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        var transform = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy());

        pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
        RenderSystem.bindDefaultUniforms(pass);
        pass.setUniform("DynamicTransforms", transform);
        pass.setUniform("Sampler0", this.rainTexture.getTextureView(), RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST));
        pass.setUniform("Sampler2", minecraft.gameRenderer.lightmap(),
            RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        pass.setVertexBuffer(0, this.vertices.slice());
        pass.setIndexBuffer(indices.getBuffer(), indices.type());
        pass.drawIndexed(this.indexCount, 1, 0, 0, 0);
    }

    private record RainColumn(float x, float z, float sideX, float sideZ, float bottom, float top, float vTop,
                              float vBottom, float alpha, int light)
    {
        void addVertices(BufferBuilder builder)
        {
            builder.addVertex(x - sideX, top, z - sideZ).setUv(0F, vTop).setColor(1F, 1F, 1F, alpha).setLight(light);
            builder.addVertex(x + sideX, top, z + sideZ).setUv(1F, vTop).setColor(1F, 1F, 1F, alpha).setLight(light);
            builder.addVertex(x + sideX, bottom, z + sideZ).setUv(1F, vBottom).setColor(1F, 1F, 1F, alpha).setLight(light);
            builder.addVertex(x - sideX, bottom, z - sideZ).setUv(0F, vBottom).setColor(1F, 1F, 1F, alpha).setLight(light);
        }
    }
}
