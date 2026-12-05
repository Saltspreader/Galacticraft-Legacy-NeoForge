/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.item;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ModelEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class RocketItemModel implements SpecialModelRenderer<Void>
{
    private final VehicleMesh mesh;
    private final RenderType renderType;
    private final Vector3fc[] extents;
    private final Vector3fc[] guiPositions;
    private float lastGuiSpin = Float.NaN;
    private Matrix4f guiTransform;

    private RocketItemModel(ResourceManager resources, String namespace, String meshName, String texture, String... objects)
    {
        this.mesh = VehicleMesh.loadFromNamespace(resources, namespace, meshName, objects);
        this.renderType = RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(namespace, "textures/" + texture + ".png"));
        var bounds = new ArrayList<Vector3fc>(8);
        this.mesh.collectBounds(bounds::add);
        this.extents = bounds.toArray(Vector3fc[]::new);
        this.guiPositions = this.mesh.positions();
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(ModelEvent.ModifyBakingResult.class, event -> {
            ResourceManager resources = Minecraft.getInstance().getResourceManager();
            var models = event.getBakingResult().itemStackModels();
            String core = Constants.MOD_ID_CORE;
            String planets = Constants.MOD_ID_PLANETS;
            var tier1 = new RocketItemModel(resources, core, "rocket_t1", "model/rocket_t1", "Rocket");
            var tier2 = new RocketItemModel(resources, planets, "rocket_t2", "blocks/rocket_t2", "Rocket");
            var cargo = new RocketItemModel(resources, planets, "cargo_rocket", "blocks/cargo_rocket", "Rocket");
            var tier3 = new RocketItemModel(resources, planets, "tier3rocket", "blocks/tier3rocket", "Boosters", "Cube", "NoseCone", "Rocket");
            models.put(Identifier.fromNamespaceAndPath(core, "rocket_t1"),
                    (state, stack, resolver, context, level, owner, seed) -> tier1.addLayer(state, context, tier1Transform(context)));
            models.put(Identifier.fromNamespaceAndPath(planets, "rocket_t2"), (state, stack, resolver, context, level, owner, seed) -> {
                if (GCItemData.variant(stack) >= 10)
                {
                    cargo.addLayer(state, context, cargoTransform(context));
                }
                else
                {
                    tier2.addLayer(state, context, tier2Transform(context));
                }
            });
            models.put(Identifier.fromNamespaceAndPath(planets, "rocket_t3"),
                    (state, stack, resolver, context, level, owner, seed) -> tier3.addLayer(state, context, tier3Transform(context)));
        });
    }

    private void addLayer(ItemStackRenderState state, ItemDisplayContext context, Matrix4f transform)
    {
        if (context == ItemDisplayContext.GUI)
        {
            boolean animated = !ConfigManagerCore.disableRocketIconRotation && Minecraft.getInstance().level != null;
            if (animated)
            {
                state.setAnimated();
            }
            transform = this.inventoryTransform(animated);
        }
        else if (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
        {
            // Lower the hull onto the raised hands and pull it back toward the player.
            transform.translateLocal(0.07F, -0.06F, 0.70F);
            ItemModelTransforms.mirrorHandGrip(transform, context);
        }
        state.appendModelIdentityElement(this);
        var layer = state.newLayer();
        layer.setUsesBlockLight(false);
        layer.setLocalTransform(transform);
        layer.setExtents(() -> this.extents);
        layer.setupSpecialModel(this, null);
    }

    private Matrix4f inventoryTransform(boolean animated)
    {
        float spin = animated ? (float) (ClientUtil.getClientTimeTotal() / 1000.0 % (2 * Math.PI)) : 0.0F;
        if (spin != this.lastGuiSpin)
        {
            // The legacy icon combines a three-quarter view with a fixed launch angle.
            Matrix4f rotation = new Matrix4f().rotateX((float) Math.toRadians(30))
                .rotateY((float) Math.toRadians(-45)).rotateX((float) Math.toRadians(45)).rotateY(spin);
            this.guiTransform = ItemModelTransforms.fitGui(this.guiPositions, rotation, 0.94F);
            this.lastGuiSpin = spin;
        }
        return this.guiTransform;
    }

    @Override
    public void submit(Void argument, PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline)
    {
        this.mesh.submit(pose, collector, this.renderType, light, overlay, -1);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer)
    {
        for (Vector3fc point : this.extents)
        {
            consumer.accept(point);
        }
    }

    @Override
    public Void extractArgument(ItemStack stack)
    {
        return null;
    }

    private static Matrix4f tier1Transform(ItemDisplayContext cameraTransformType)
    {
        if (cameraTransformType == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(0.5F, -3.2F, -2.6F);
            Matrix4f ret = new Matrix4f().translation(0.14F, 0.48F, -0.15F);
            ret.rotateXYZ(0.0F, (float) Math.toRadians(45), 0.0F);
            ret.scale(0.5F);
            ret.rotateX(Constants.halfPI);
            ret.rotateZ(-0.65F);
            ret.translate(trans);
            return ItemModelTransforms.mirrorHandGrip(ret, cameraTransformType);
        }

        if (cameraTransformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(0.4F, -2.8F, 1.2F);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ((float) Math.toRadians(75), 0.0F, 0.0F);
            ret.scale(0.5F);
            ret.rotateZ(-Constants.halfPI);
            ret.rotateY(Constants.halfPI);
            ret.rotateX(0.2F);
            ret.rotateZ(0.5F);
            ret.rotateZ(-0.65F);
            ret.translate(trans);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.GROUND)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.1F);
            ret.translate(0.5F, 0.0F, 0.5F);
            return ret;
        }
        if (cameraTransformType == ItemDisplayContext.FIXED)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.135F);
            ret.rotateY(0.0F);
            ret.translate(0.5F, -2.75F, 0.5F);
            return ret;
        }

        return new Matrix4f();
    }

    private static Matrix4f tier2Transform(ItemDisplayContext cameraTransformType)
    {
        if (cameraTransformType == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(0.5F, 4.2F, -3.6F);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ(0.0F, (float) Math.toRadians(45), 0.0F);
            ret.scale(0.5F);
            ret.rotateX(Constants.halfPI);
            ret.rotateZ((float) (-0.65F + Math.PI));
            ret.translate(trans);
            ret.rotateX((float) (Math.PI));
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(0.0F, -3.9F, 1.45F);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ((float) Math.toRadians(75), (float) Math.toRadians(15), (float) Math.toRadians(5));
            ret.scale(0.5F);
            ret.rotateX((float) (Math.PI / 2.0F));
            ret.rotateZ((float) (-Math.PI / 2.0F));
            ret.rotateX(0.3F);
            ret.translate(trans);
            ret.translateLocal(0.034F, 0.046F, 0.12F);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.GROUND)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.1F);
            ret.translate(0.5F, 0.0F, 0.5F);
            return ret;
        }
        if (cameraTransformType == ItemDisplayContext.FIXED)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.135F);
            ret.rotateY(0.0F);
            ret.translate(0.5F, -2.75F, 0.5F);
            return ret;
        }

        return new Matrix4f();
    }

    private static Matrix4f tier3Transform(ItemDisplayContext cameraTransformType)
    {
        if (cameraTransformType == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(0.5F, 3.2F, -3.6F);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ(0.0F, (float) Math.toRadians(45), 0.0F);
            ret.scale(0.45F);
            ret.rotateX(Constants.halfPI);
            ret.rotateZ((float) (-0.65F + Math.PI));
            ret.translate(trans);
            ret.rotateX((float) (Math.PI));
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(1.0F, -2.5F, 1.05F);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ((float) Math.toRadians(75), (float) Math.toRadians(15), 0.0F);
            ret.scale(0.6F);
            ret.rotateX((float) (Math.PI / 3.0F));
            ret.rotateZ((float) (-Math.PI / 2.0F));
            ret.rotateX(0.3F);
            ret.translate(trans);
            ret.translateLocal(0.025F, -0.023F, 0.08F);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.GROUND)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.135F);
            ret.translate(0.5F, 1.5F, 0.5F);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.FIXED)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.135F);
            ret.rotateY(3.1F);
            ret.translate(0.5F, -1.5F, 0.5F);
            return ret;
        }

        return new Matrix4f();
    }

    private static Matrix4f cargoTransform(ItemDisplayContext cameraTransformType)
    {
        if (cameraTransformType == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(-2.5F, 1.8F, -3.0F);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ(0.0F, (float) Math.toRadians(45), 0.0F);
            ret.scale(4.0F);
            ret.rotateX(Constants.halfPI);
            ret.rotateZ((float) (-0.65F + Math.PI));
            ret.translate(trans);
            ret.rotateY((float) (Math.PI / 4.0F));
            ret.rotateX((float) (Math.PI));
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(1.2F, -2.7F, 1.0F);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ((float) Math.toRadians(65), (float) Math.toRadians(15), (float) Math.toRadians(-3));
            ret.scale(0.5F);
            ret.rotateX((float) (Math.PI / 3.0F));
            ret.rotateZ((float) (-Math.PI / 2.0F));
            ret.rotateX(0.3F);
            ret.translate(trans);
            ret.rotateY((float) (Math.PI / 4.0F));
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.GROUND)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.1F);
            ret.translate(0.5F, 0.0F, 0.5F);
            return ret;
        }
        if (cameraTransformType == ItemDisplayContext.FIXED)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.135F);
            ret.rotateY(0.0F);
            ret.translate(0.5F, -2.75F, 0.5F);
            return ret;
        }

        return new Matrix4f();
    }
}
