/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.level.block.AirBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.level.material.PushReaction;

public class BlockBrightAir extends AirBlock
{

    public BlockBrightAir(String assetName)
    {
        super(Properties.of().air().replaceable().noCollision().noOcclusion().noLootTable().strength(0.0F, 1000.0F)
            .pushReaction(PushReaction.POPPED).lightLevel(state -> 15)
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, assetName))));
    }

}
