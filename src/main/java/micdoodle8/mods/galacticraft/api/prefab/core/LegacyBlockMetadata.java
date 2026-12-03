package micdoodle8.mods.galacticraft.api.prefab.core;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.core.Direction;

public interface LegacyBlockMetadata
{
    BlockState getStateFromMeta(int metadata);

    int getMetaFromState(BlockState state);

    static BlockState stateFor(Block block, int metadata)
    {
        if (block instanceof LegacyBlockMetadata codec)
        {
            return codec.getStateFromMeta(metadata);
        }
        if (block instanceof StairBlock)
        {
            Direction facing = Direction.from3DDataValue(5 - (metadata & 3));
            Half half = (metadata & 4) == 0 ? Half.BOTTOM : Half.TOP;
            return block.defaultBlockState().setValue(StairBlock.FACING, facing).setValue(StairBlock.HALF, half);
        }
        if (block instanceof CropBlock crop)
        {
            return crop.getStateForAge(Math.min(metadata, crop.getMaxAge()));
        }
        return block.defaultBlockState();
    }

    static int metadata(BlockState state)
    {
        return metadata(state.getBlock(), state);
    }

    static int metadata(Block block, BlockState state)
    {
        if (block instanceof LegacyBlockMetadata codec)
        {
            return codec.getMetaFromState(state);
        }
        if (block instanceof StairBlock)
        {
            int facing = 5 - state.getValue(StairBlock.FACING).get3DDataValue();
            return facing | (state.getValue(StairBlock.HALF) == Half.TOP ? 4 : 0);
        }
        return block instanceof CropBlock crop ? crop.getAge(state) : 0;
    }
}
