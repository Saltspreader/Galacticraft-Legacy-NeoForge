/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.state.StateDefinition;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;

import micdoodle8.mods.galacticraft.core.fluid.OxygenPressureProtocol;

public class BlockBreathableAir extends AirBlock implements LegacyBlockMetadata
{

    public static final BooleanProperty THERMAL = BooleanProperty.create("thermal");

    public BlockBreathableAir(String assetName)
    {
        super(Properties.of().air().replaceable().noCollision().noOcclusion().noLootTable().strength(0.0F, 1000.0F)
            .pushReaction(PushReaction.POPPED).lightLevel(state -> 0)
            .setId(ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, assetName))));
        this.registerDefaultState(this.stateDefinition.any().setValue(THERMAL, false));
    }

    @Override
    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block oldBlock, Orientation orientation, boolean movedByPiston)
    {
        if (oldBlock != Blocks.AIR)
        {
            OxygenPressureProtocol.onEdgeBlockUpdated(worldIn, pos);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(THERMAL);
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState().setValue(THERMAL, meta % 2 == 1);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return (state.getValue(THERMAL) ? 1 : 0);
    }

}
