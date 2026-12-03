/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.blocks;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.world.level.block.NetherWartBlock;

public class BlockSpaceWart extends NetherWartBlock
{

    public BlockSpaceWart(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_PLANETS, assetName).noCollision().instabreak());
    }
}
