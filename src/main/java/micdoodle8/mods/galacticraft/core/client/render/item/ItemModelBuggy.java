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
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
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

public final class ItemModelBuggy implements SpecialModelRenderer<Integer>
{
    private static final String NS = Constants.MOD_ID_CORE;
    private final VehicleMesh body;
    private final VehicleMesh wheels;
    private final VehicleMesh[] cargo;
    private final Vector3fc[][] extents;
    private final RenderType bodyType = texture("buggy_main");
    private final RenderType wheelsType = texture("buggy_wheels");
    private final RenderType cargoType = texture("buggy_storage");

    private ItemModelBuggy(ResourceManager resources)
    {
        this.body = load(resources, "MainBody", "RadarDish_Dish");
        this.wheels = load(resources, "Wheel_Back_Left", "Wheel_Back_Right", "Wheel_Front_Left", "Wheel_Front_Right");
        this.cargo = new VehicleMesh[] {
            load(resources, "CargoLeft"), load(resources, "CargoMid"), load(resources, "CargoRight")
        };
        var bounds = new ArrayList<Vector3fc>();
        this.body.collectBounds(bounds::add);
        this.wheels.collectBounds(bounds::add);
        this.extents = new Vector3fc[this.cargo.length + 1][];
        this.extents[0] = bounds.toArray(Vector3fc[]::new);
        for (int index = 0; index < this.cargo.length; index++)
        {
            this.cargo[index].collectBounds(bounds::add);
            this.extents[index + 1] = bounds.toArray(Vector3fc[]::new);
        }
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(ModelEvent.ModifyBakingResult.class, event -> {
            ItemModelBuggy model = new ItemModelBuggy(Minecraft.getInstance().getResourceManager());
            event.getBakingResult().itemStackModels().put(Identifier.fromNamespaceAndPath(NS, "buggy"),
                (state, stack, resolver, context, level, owner, seed) -> {
                    int cargoCount = model.extractArgument(stack);
                    state.appendModelIdentityElement(model);
                    state.appendModelIdentityElement(cargoCount);
                    var layer = state.newLayer();
                    layer.setUsesBlockLight(false);
                    layer.setLocalTransform(model.transformFor(context, cargoCount));
                    layer.setExtents(() -> model.extents[cargoCount]);
                    layer.setupSpecialModel(model, cargoCount);
                });
        });
    }

    private static VehicleMesh load(ResourceManager resources, String... objects)
    {
        return VehicleMesh.loadFromNamespace(resources, NS, "buggy_inv", objects);
    }

    private static RenderType texture(String name)
    {
        return RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(NS, "textures/model/" + name + ".png"));
    }

    @Override
    public Integer extractArgument(ItemStack stack)
    {
        return Math.clamp(GCItemData.variant(stack), 0, this.cargo.length);
    }

    @Override
    public void submit(Integer cargoCount, PoseStack pose, SubmitNodeCollector collector, int light, int overlay,
        boolean foil, int outline)
    {
        this.body.submit(pose, collector, this.bodyType, light, overlay, -1);
        this.wheels.submit(pose, collector, this.wheelsType, light, overlay, -1);
        for (int index = 0; index < cargoCount; index++)
        {
            this.cargo[index].submit(pose, collector, this.cargoType, light, overlay, -1);
        }
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer)
    {
        for (Vector3fc extent : this.extents[this.cargo.length])
        {
            consumer.accept(extent);
        }
    }

    private Matrix4f transformFor(ItemDisplayContext cameraTransformType, int cargoCount)
    {
        if (cameraTransformType == ItemDisplayContext.GUI)
        {
            Matrix4f rotation = new Matrix4f().rotateX((float) Math.toRadians(30))
                .rotateY((float) Math.toRadians(225) - 0.3F);
            return ItemModelTransforms.fitGui(this.extents[cargoCount], rotation);
        }

        if (cameraTransformType == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(0.0F, -0.4F, -0.3F);
            Matrix4f ret = new Matrix4f();
            ret.scale(0.15F);
            ret.translate(trans);
            return ret;
        }

        if (cameraTransformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || cameraTransformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
        {
            Vector3f trans = new Vector3f(0.0F, -0.4F, 1.2F);
            Matrix4f ret = new Matrix4f();
            ret.rotateXYZ((float) Math.toRadians(75), (float) Math.toRadians(15), 0.0F);
            ret.scale(0.35F);
            ret.rotateY(Constants.halfPI);
            ret.rotateX((float) (0.2F - Math.PI));
            ret.rotateZ(0.5F);
            ret.rotateZ(-0.65F);
            ret.translate(trans);
            ret.translateLocal(0.07F, 0.16F, 0.28F);
            return ItemModelTransforms.mirrorHandGrip(ret, cameraTransformType);
        }

        if (cameraTransformType == ItemDisplayContext.GROUND)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.075F);
            ret.translate(0.5F, 0.0F, 0.5F);
            return ret;
        }
        if (cameraTransformType == ItemDisplayContext.FIXED)
        {
            Matrix4f ret = new Matrix4f();
            ret.scale(0.1F);
            ret.rotateY(1.5F);
            ret.translate(1.5F, -1.5F, -0.15F);
            return ret;
        }

        return new Matrix4f();
    }
}
