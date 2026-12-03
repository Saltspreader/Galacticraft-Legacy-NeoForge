/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.Optional;
import java.util.OptionalDouble;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector4f;

final class CelestialTextureRenderer
{
    private static final Identifier PIPELINE_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "orbit_sky");
    private static final RenderPipeline PLANET = createPipeline(PIPELINE_ID, BlendFunction.TRANSLUCENT, "PLANET_DISC");
    private static final RenderPipeline SUN = createPipeline(PIPELINE_ID.withPath("planet_sun"), BlendFunction.OVERLAY, "SUN_GLOW");

    private static RenderPipeline createPipeline(Identifier id, BlendFunction blend, String shaderDefine)
    {
        return RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(id)
            .withVertexShader("core/position_tex")
            .withFragmentShader(PIPELINE_ID.withPath("core/orbit_sky"))
            .withShaderDefine(shaderDefine)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withDepthStencilState(new DepthStencilState(CompareOp.EQUAL, false))
            .withColorTargetState(new ColorTargetState(blend))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withCull(false)
            .build();
    }

    private CelestialTextureRenderer()
    {
    }

    static void register()
    {
        micdoodle8.mods.galacticraft.core.GalacticraftCore.modEventBus().addListener(
                net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent.class, event -> {
                    event.registerPipeline(PLANET);
                    event.registerPipeline(SUN);
                });
    }

    static void draw(RenderTarget output, Matrix4f transform, Identifier sprite, float size, float distance)
    {
        draw(output, transform, sprite, size, distance, 1F);
    }

    static void draw(RenderTarget output, Matrix4f transform, Identifier sprite, float size, float distance, float brightness)
    {
        draw(output, transform, sprite, size, distance, brightness, PLANET);
    }

    static void drawSun(RenderTarget output, Matrix4f transform, Identifier sprite, float size, float distance)
    {
        draw(output, transform, sprite, size, distance, 1F, SUN);
    }

    private static void draw(RenderTarget output, Matrix4f transform, Identifier sprite, float size, float distance,
        float brightness, RenderPipeline definition)
    {
        var pipeline = RenderSystem.getCompiledPipelineNullable(definition);
        if (pipeline == null)
        {
            return;
        }

        var texture = Minecraft.getInstance().getTextureManager().getTexture(sprite);
        var uniforms = RenderSystem.getDynamicUniforms().writeTransform(transform, new Vector4f(brightness, brightness, brightness, 1F));
        var indices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        try (var storage = ByteBufferBuilder.exactlySized(4 * DefaultVertexFormat.POSITION_TEX.getVertexSize()))
        {
            var vertices = new BufferBuilder(storage, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX);
            vertices.addVertex(-size, distance, -size).setUv(0F, 0F);
            vertices.addVertex(size, distance, -size).setUv(1F, 0F);
            vertices.addVertex(size, distance, size).setUv(1F, 1F);
            vertices.addVertex(-size, distance, size).setUv(0F, 1F);

            try (var mesh = vertices.buildOrThrow();
                 var buffer = RenderSystem.getDevice().createBuffer(() -> "Galacticraft celestial texture", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
                 var render = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                     () -> "Galacticraft celestial sky", output.getColorTextureView(), Optional.empty(),
                     output.getDepthTextureView(), OptionalDouble.empty()))
            {
                render.setPipeline(pipeline);
                RenderSystem.bindDefaultUniforms(render);
                render.setUniform("DynamicTransforms", uniforms);
                render.setUniform("Sampler0", texture.getTextureView(), texture.getSampler());
                render.setVertexBuffer(0, buffer.slice());
                render.setIndexBuffer(indices.getBuffer(6), indices.type());
                render.drawIndexed(6, 1, 0, 0, 0);
            }
        }
    }
}
