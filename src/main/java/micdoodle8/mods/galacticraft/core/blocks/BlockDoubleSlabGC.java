/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.level.block.state.properties.SlabType;

public class BlockDoubleSlabGC extends BlockSlabGC
{

    public BlockDoubleSlabGC(String name)
    {
        super(name);
        this.registerDefaultState(this.defaultBlockState().setValue(TYPE, SlabType.DOUBLE));
    }

    @Override
    public boolean isDouble()
    {
        return true;
    }
}
