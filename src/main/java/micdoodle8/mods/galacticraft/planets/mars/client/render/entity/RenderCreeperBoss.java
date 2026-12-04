/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.render.entity;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.planets.mars.client.model.ModelCreeperBoss;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCreeperBoss;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderCreeperBoss extends MobRenderer<EntityCreeperBoss, RenderCreeperBoss.State, ModelCreeperBoss>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/model/creeper.png");

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerEntityRenderer(GCEntityTypes.CREEPER_BOSS.get(), RenderCreeperBoss::new));
    }

    public RenderCreeperBoss(EntityRendererProvider.Context context)
    {
        super(context, new ModelCreeperBoss(), 1F);
    }

    @Override
    public State createRenderState()
    {
        return new State();
    }

    @Override
    public Identifier getTextureLocation(State state)
    {
        return TEXTURE;
    }

    @Override
    public void extractRenderState(EntityCreeperBoss entity, State state, float partialTick)
    {
        super.extractRenderState(entity, state, partialTick);
        state.heads = entity.headsRemaining;
        int death = entity.deathTicks;
        state.deathSpin = death == 0 ? 0F : (death * death + (2 * death - 1) * partialTick) / 5F;
    }

    @Override
    protected int getBlockLightLevel(EntityCreeperBoss entity, BlockPos pos)
    {
        return Math.max(6, super.getBlockLightLevel(entity, pos));
    }

    @Override
    protected float getFlipDegrees()
    {
        return 0F;
    }

    @Override
    protected void setupRotations(State state, PoseStack pose, float bodyRotation, float scale)
    {
        super.setupRotations(state, pose, bodyRotation, scale);
        pose.rotateDegrees(Axis.YP, state.deathSpin);
    }

    @Override
    protected void scale(State state, PoseStack pose)
    {
        pose.scale(4F, 4F, 4F);
    }

    public static final class State extends LivingEntityRenderState
    {
        public int heads;
        private float deathSpin;
    }
}
