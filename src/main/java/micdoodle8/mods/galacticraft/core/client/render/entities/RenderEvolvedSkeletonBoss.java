/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.client.model.ModelEvolvedSkeletonBoss;
import micdoodle8.mods.galacticraft.core.entities.EntitySkeletonBoss;
import micdoodle8.mods.galacticraft.core.client.render.entities.layer.LayerHeldItemEvolvedSkeletonBoss;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class RenderEvolvedSkeletonBoss extends MobRenderer<EntitySkeletonBoss, RenderEvolvedSkeletonBoss.State, ModelEvolvedSkeletonBoss>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/skeletonboss.png");

    private final ItemModelResolver itemModels;
    private ItemStack bow;

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                event.registerEntityRenderer(GCEntityTypes.SKELETON_BOSS.get(), RenderEvolvedSkeletonBoss::new));
    }

    public RenderEvolvedSkeletonBoss(EntityRendererProvider.Context context)
    {
        super(context, new ModelEvolvedSkeletonBoss(), 0.9F);
        this.itemModels = context.getItemModelResolver();
        this.addLayer(new LayerHeldItemEvolvedSkeletonBoss(this));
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
    public void extractRenderState(EntitySkeletonBoss entity, State state, float partialTick)
    {
        super.extractRenderState(entity, state, partialTick);
        state.bossDeathTicks = entity.deathTicks;
        state.riding = entity.isPassenger();
        state.throwPhase = entity.throwTimer + entity.postThrowDelay;
        if (state.throwPhase == 0)
        {
            if (this.bow == null)
            {
                this.bow = Items.BOW.getDefaultInstance();
            }
            this.itemModels.updateForLiving(state.leftBow, this.bow, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, entity);
            this.itemModels.updateForLiving(state.rightBow, this.bow, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, entity);
        }
        else
        {
            state.leftBow.clear();
            state.rightBow.clear();
        }
        int death = entity.deathTicks;
        state.deathSpin = death == 0 ? 0F : (death * death + (2 * death - 1) * partialTick) / 5F;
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
        pose.scale(1.2F, 1.2F, 1.2F);
    }

    public static final class State extends LivingEntityRenderState
    {
        public final ItemStackRenderState leftBow = new ItemStackRenderState();
        public final ItemStackRenderState rightBow = new ItemStackRenderState();
        public int bossDeathTicks;
        public int throwPhase;
        public boolean riding;
        private float deathSpin;
    }
}
