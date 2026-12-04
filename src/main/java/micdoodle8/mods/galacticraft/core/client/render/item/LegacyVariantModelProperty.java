/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterSelectItemModelPropertyEvent;
import org.jspecify.annotations.Nullable;

public record LegacyVariantModelProperty() implements SelectItemModelProperty<Integer>
{
    private static final Type<LegacyVariantModelProperty, Integer> TYPE =
        Type.create(MapCodec.unit(new LegacyVariantModelProperty()), Codec.INT);

    public static void register(IEventBus modBus)
    {
        modBus.addListener(RegisterSelectItemModelPropertyEvent.class, event ->
            event.register(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "legacy_variant"), TYPE));
    }

    @Override
    public Integer get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed,
        ItemDisplayContext displayContext)
    {
        return GCItemData.variant(stack);
    }

    @Override
    public Codec<Integer> valueCodec()
    {
        return Codec.INT;
    }

    @Override
    public Type<LegacyVariantModelProperty, Integer> type()
    {
        return TYPE;
    }
}
