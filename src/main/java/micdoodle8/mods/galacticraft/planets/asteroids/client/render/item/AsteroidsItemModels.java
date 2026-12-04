/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.render.item;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.function.Consumer;
import java.util.function.Function;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.core.client.render.item.ItemModelTransforms;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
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

public final class AsteroidsItemModels implements SpecialModelRenderer<Void>
{
    private static final String NAMESPACE = Constants.MOD_ID_PLANETS;
    private final Part[] parts;
    private final Vector3fc[] extents;

    private AsteroidsItemModels(Part... parts)
    {
        this.parts = parts;
        var bounds = new ArrayList<Vector3fc>();
        for (Part part : parts)
        {
            part.mesh().collectBounds(bounds::add);
        }
        this.extents = bounds.toArray(Vector3fc[]::new);
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(ModelEvent.ModifyBakingResult.class, event -> {
            ResourceManager resources = Minecraft.getInstance().getResourceManager();
            var models = event.getBakingResult().itemStackModels();
            var receiver = new AsteroidsItemModels(
                part(resources, "block/receiver", "beam_receiver", "Main", "Receiver", "Ring"));
            models.put(id("beam_receiver"), receiver.itemModel(receiver::transformBeamReceiver, false));
            var reflector = new AsteroidsItemModels(
                part(resources, "block/reflector", "beam_reflector", "Base", "Axle", "EnergyBlaster", "Ring"));
            models.put(id("beam_reflector"), reflector.itemModel(reflector::transformBeamReflector, false));
            var telepad = new AsteroidsItemModels(
                part(resources, "block/telepad_short", "telepad_short", "Top", "Bottom"),
                part(resources, "block/telepad_short", "telepad_short0", "Connector"));
            models.put(id("telepad_short"), telepad.itemModel(telepad::transformTelepad, false));
            var grapple = new AsteroidsItemModels(part(resources, "grapple", "grapple", "Grapple"));
            models.put(id("grapple"), grapple.itemModel(grapple::transformGrapple, false));
            var miner = new AsteroidsItemModels(part(resources, "astro_miner_inv", "astro_miner_off", "Hull_Center"));
            models.put(id("astro_miner"), miner.itemModel(miner::transformAstroMiner, true));
        });
    }

    private static Identifier id(String path)
    {
        return Identifier.fromNamespaceAndPath(NAMESPACE, path);
    }

    private static Part part(ResourceManager resources, String mesh, String texture, String... objects)
    {
        return new Part(VehicleMesh.loadFromNamespace(resources, NAMESPACE, mesh, objects),
            RenderTypes.entityCutout(id("textures/blocks/" + texture + ".png")));
    }

    private record Part(VehicleMesh mesh, RenderType renderType)
    {
    }

    private ItemModel itemModel(Function<ItemDisplayContext, Matrix4f> transform, boolean animated)
    {
        return (state, stack, resolver, context, level, owner, seed) -> {
            if (animated && context == ItemDisplayContext.GUI && level != null)
            {
                state.setAnimated();
            }
            state.appendModelIdentityElement(this);
            var layer = state.newLayer();
            layer.setUsesBlockLight(false);
            layer.setLocalTransform(transform.apply(context));
            layer.setExtents(() -> this.extents);
            layer.setupSpecialModel(this, null);
        };
    }

    @Override
    public Void extractArgument(ItemStack stack)
    {
        return null;
    }

    @Override
    public void submit(Void argument, PoseStack pose, SubmitNodeCollector collector, int light, int overlay,
        boolean foil, int outline)
    {
        for (Part part : this.parts)
        {
            part.mesh().submit(pose, collector, part.renderType(), light, overlay, -1);
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer)
    {
        for (Vector3fc extent : this.extents)
        {
            consumer.accept(extent);
        }
    }

    private Matrix4f transformBeamReceiver(ItemDisplayContext cameraTransformType)
    {
        if (cameraTransformType == ItemDisplayContext.GUI)
        {
            Matrix4f rotation = new Matrix4f().rotateX((float) Math.toRadians(30))
                .rotateY((float) Math.toRadians(-45));
            return ItemModelTransforms.fitGui(this.extents, rotation);
        }

        if (cameraTransformType == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
        {
            float xTran = cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -0.5F : 0.5F;
            float zTran = cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? 0.3F : 0.7F;
            int yRot = cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -90 : 90;
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ(0.0F, (float) Math.toRadians(yRot), 0.0F);
            ret.rotateY((float) (Math.PI));
            ret.scale(0.35F);
            ret.translate(xTran, 0.4F, zTran);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
        {
            float xTran = cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND ? -0.4F : 0.4F;
            float zTran = cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND ? 0.5F : 0.5F;
            int yRot = cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND ? -45 : -225;
            Vector3f trans = new Vector3f(xTran, 0.0F, zTran);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ((float) Math.toRadians(70), (float) Math.toRadians(yRot), 0.0F);
            ret.scale(0.35F);
            ret.translate(trans);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.GROUND)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.35F);
            ret.translate(0.1F, 0.25F, 0.5F);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.FIXED)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.6F);
            ret.rotateY(1.565F);
            ret.translate(0.4F, -0.2F, 0.45F);
            return ret;
        }
        return new Matrix4f();
    }

    private Matrix4f transformBeamReflector(ItemDisplayContext cameraTransformType)
    {
        if (cameraTransformType == ItemDisplayContext.GUI)
        {
            Matrix4f rotation = new Matrix4f().rotateX((float) Math.toRadians(30))
                .rotateY((float) Math.toRadians(225));
            return ItemModelTransforms.fitGui(this.extents, rotation);
        }

        if (cameraTransformType == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
        {
            float xTran = cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -0.5F : 0.5F;
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ(0.0F, (float) Math.toRadians(-90), 0.0F);
            ret.rotateY((float) (Math.PI));
            ret.scale(0.3F);
            ret.translate(xTran, 0.5F, 0.5F);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
        {
            float xTran = cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND ? -0.3F : 0.6F;
            float zTran = cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND ? 0.3F : 0.3F;
            Vector3f trans = new Vector3f(xTran, 0.3F, zTran);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ((float) Math.toRadians(70), (float) Math.toRadians(45), 0.0F);
            ret.scale(0.35F);
            ret.translate(trans);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.GROUND)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.25F);
            ret.translate(0.5F, 0.25F, 0.5F);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.FIXED)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.4F);
            ret.rotateY(1.565F);
            ret.translate(0.5F, 0.0F, 0.5F);
            return ret;
        }

        return new Matrix4f();
    }
    private Matrix4f transformTelepad(ItemDisplayContext cameraTransformType)
    {
        if (cameraTransformType == ItemDisplayContext.GUI)
        {
            Matrix4f rotation = new Matrix4f().rotateX((float) Math.toRadians(23))
                .rotateY((float) Math.toRadians(36));
            return ItemModelTransforms.fitGui(this.extents, rotation);
        }

        if (cameraTransformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(-0.6F, 0.1F, 1.6F);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ((float) Math.toRadians(80), (float) Math.toRadians(225), 0.0F);
            ret.scale(0.1F);
            ret.translate(trans);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(0.5F, 1.0F, 0.7F);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ((float) Math.toRadians(-12), (float) Math.toRadians(20), 0.0F);
            ret.scale(0.1F);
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
            ret.scale(0.15F);
            ret.rotateY(1.575F);
            ret.translate(0.5F, -1.0F, 0.5F);
            return ret;
        }
        return new Matrix4f();
    }
    private Matrix4f transformGrapple(ItemDisplayContext cameraTransformType)
    {
        if (cameraTransformType == ItemDisplayContext.GUI)
        {
            Matrix4f rotation = new Matrix4f().rotateX((float) Math.toRadians(30))
                .rotateY((float) Math.toRadians(135));
            return ItemModelTransforms.fitGui(this.extents, rotation);
        }

        if (cameraTransformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
        {
            float xTran = cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND ? 0.3F : 0.3F;
            float yTran = cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND ? 0.2F : -0.2F;
            float zTran = cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND ? 0.2F : 0.8F;
            int xRot = cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND ? 180 : 0;
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ((float) Math.toRadians(xRot), 0.0F, 0.0F);
            ret.scale(0.35F);
            ret.translate(xTran, yTran, zTran);
            ret.rotateZ(-Constants.halfPI);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
        {
            float xTran = cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -0.275F : 0.5F;
            float yTran = cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? 0.925F : 0.05F;
            float zTran = cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? 0.2F : -0.2F;
            boolean left = cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
            int xRot = left ? -180 : 0;
            int yRot = left ? 75 : 45;
            Matrix4f ret = new Matrix4f().translation(left ? -0.20F : 0.20F, 0F, 0F);
            ret.rotateXYZ((float) Math.toRadians(xRot), (float) Math.toRadians(yRot), 0.0F);
            ret.scale(1.6F);
            ret.translate(xTran, yTran, zTran);
            ret.rotateY((float) (-Math.PI / 1.2F));
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.GROUND)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.35F);
            ret.translate(0.65F, 0.35F, 0.5F);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.FIXED)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.6F);
            ret.rotateY(3.15F);
            ret.translate(0.8F, 0.5F, 0.525F);
            return ret;
        }

        return new Matrix4f();
    }
    private Matrix4f transformAstroMiner(ItemDisplayContext cameraTransformType)
    {
        if (cameraTransformType == ItemDisplayContext.GUI)
        {
            float spin = Minecraft.getInstance().level == null ? 0.0F : ClientUtil.getClientTimeTotal() / 1000.0F;
            Matrix4f rotation = new Matrix4f().rotateX((float) Math.toRadians(30))
                .rotateY((float) Math.toRadians(225) + spin);
            return ItemModelTransforms.fitGui(this.extents, rotation);
        }

        if (cameraTransformType == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(0.5F, 0.0F, -1.7F);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ(0.0F, (float) Math.toRadians(45), 0.0F);
            ret.scale(4.0F);
            ret.rotateX(Constants.halfPI);
            ret.rotateZ(-0.65F);
            ret.translate(trans);
            ret.rotateX((float) -(Math.PI / 2.0F));
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(-0.2F, -0.0F, 1.1F);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ((float) Math.toRadians(75), (float) Math.toRadians(15), 0.0F);
            ret.scale(0.8F);
            ret.rotateZ(-Constants.halfPI);
            ret.rotateY(Constants.halfPI);
            ret.rotateX(0.2F);
            ret.rotateZ(0.5F);
            ret.rotateZ(-0.65F);
            ret.translate(trans);
            ret.rotateX((float) -(Math.PI / 2.0F));
            ret.rotateZ((float) (Math.PI));
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.GROUND)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.2F);
            ret.translate(0.5F, 1.0F, 0.5F);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.FIXED)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.3F);
            ret.rotateY(1.5F);
            ret.translate(0.5F, 0.5F, 0.6F);
            return ret;
        }

        return new Matrix4f();
    }
}
