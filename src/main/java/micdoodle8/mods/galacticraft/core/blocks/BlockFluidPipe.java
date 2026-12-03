/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraftforge.api.distmarker.Dist;
import micdoodle8.mods.galacticraft.core.util.GCDyeColors;
import net.minecraft.world.level.block.state.StateDefinition;
import java.util.Random;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;

import net.minecraftforge.api.distmarker.OnlyIn;

import micdoodle8.mods.galacticraft.api.tile.IColorable;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidPipe;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class BlockFluidPipe extends BlockTransmitter implements EntityBlock, IShiftDescription, ISortableBlock, LegacyBlockMetadata
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, GCBlocks.oxygenPipe, 1, 0);
    }


    public static final EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class);


    private EnumPipeMode mode;

    private static final float MIN = 0.35F;
    private static final float MAX = 0.65F;
    protected static final AABB[] BOUNDING_BOXES = new AABB[]
    {

            new AABB(MIN, MIN, MIN, MAX, MAX, MAX), // No connection
                                                             // 000000
            new AABB(MIN, MIN, MIN, MAX, MAX, 1.0D), // South 000001
            new AABB(0.0D, MIN, MIN, MAX, MAX, MAX), // West 000010
            new AABB(0.0D, MIN, MIN, MAX, MAX, 1.0D), // South West
                                                               // 000011
            new AABB(MIN, MIN, 0.0D, MAX, MAX, MAX), // North 000100
            new AABB(MIN, MIN, 0.0D, MAX, MAX, 1.0D), // North South
                                                               // 000101
            new AABB(0.0D, MIN, 0.0D, MAX, MAX, MAX), // North West
                                                               // 000110
            new AABB(0.0D, MIN, 0.0D, MAX, MAX, 1.0D), // North South
                                                                // West 000111
            new AABB(MIN, MIN, MIN, 1.0D, MAX, MAX), // East 001000
            new AABB(MIN, MIN, MIN, 1.0D, MAX, 1.0D), // East South
                                                               // 001001
            new AABB(0.0D, MIN, MIN, 1.0D, MAX, MAX), // West East
                                                               // 001010
            new AABB(0.0D, MIN, MIN, 1.0D, MAX, 1.0D), // South West
                                                                // East 001011
            new AABB(MIN, MIN, 0.0D, 1.0D, MAX, MAX), // North East
                                                               // 001100
            new AABB(MIN, MIN, 0.0D, 1.0D, MAX, 1.0D), // North South
                                                                // East 001101
            new AABB(0.0D, MIN, 0.0D, 1.0D, MAX, MAX), // North East
                                                                // West 001110
            new AABB(0.0D, MIN, 0.0D, 1.0D, MAX, 1.0D), // North South
                                                                 // East West
                                                                 // 001111

            new AABB(MIN, 0.0D, MIN, MAX, MAX, MAX), // Down 010000
            new AABB(MIN, 0.0D, MIN, MAX, MAX, 1.0D), // Down South
                                                               // 010001
            new AABB(0.0D, 0.0D, MIN, MAX, MAX, MAX), // Down West
                                                               // 010010
            new AABB(0.0D, 0.0D, MIN, MAX, MAX, 1.0D), // Down South
                                                                // West 010011
            new AABB(MIN, 0.0D, 0.0D, MAX, MAX, MAX), // Down North
                                                               // 010100
            new AABB(MIN, 0.0D, 0.0D, MAX, MAX, 1.0D), // Down North
                                                                // South 010101
            new AABB(0.0D, 0.0D, 0.0D, MAX, MAX, MAX), // Down North
                                                                // West 010110
            new AABB(0.0D, 0.0D, 0.0D, MAX, MAX, 1.0D), // Down North
                                                                 // South West
                                                                 // 010111
            new AABB(MIN, 0.0D, MIN, 1.0D, MAX, MAX), // Down East
                                                               // 011000
            new AABB(MIN, 0.0D, MIN, 1.0D, MAX, 1.0D), // Down East
                                                                // South 011001
            new AABB(0.0D, 0.0D, MIN, 1.0D, MAX, MAX), // Down West
                                                                // East 011010
            new AABB(0.0D, 0.0D, MIN, 1.0D, MAX, 1.0D), // Down South
                                                                 // West East
                                                                 // 011011
            new AABB(MIN, 0.0D, 0.0D, 1.0D, MAX, MAX), // Down North
                                                                // East 011100
            new AABB(MIN, 0.0D, 0.0D, 1.0D, MAX, 1.0D), // Down North
                                                                 // South East
                                                                 // 011101
            new AABB(0.0D, 0.0D, 0.0D, 1.0D, MAX, MAX), // Down North
                                                                 // East West
                                                                 // 011110
            new AABB(0.0D, 0.0D, 0.0D, 1.0D, MAX, 1.0D), // Down North
                                                                  // South East
                                                                  // West 011111

            new AABB(MIN, MIN, MIN, MAX, 1.0D, MAX), // Up 100000
            new AABB(MIN, MIN, MIN, MAX, 1.0D, 1.0D), // Up South
                                                               // 100001
            new AABB(0.0D, MIN, MIN, MAX, 1.0D, MAX), // Up West 100010
            new AABB(0.0D, MIN, MIN, MAX, 1.0D, 1.0D), // Up South West
                                                                // 100011
            new AABB(MIN, MIN, 0.0D, MAX, 1.0D, MAX), // Up North
                                                               // 100100
            new AABB(MIN, MIN, 0.0D, MAX, 1.0D, 1.0D), // Up North
                                                                // South 100101
            new AABB(0.0D, MIN, 0.0D, MAX, 1.0D, MAX), // Up North West
                                                                // 100110
            new AABB(0.0D, MIN, 0.0D, MAX, 1.0D, 1.0D), // Up North
                                                                 // South West
                                                                 // 100111
            new AABB(MIN, MIN, MIN, 1.0D, 1.0D, MAX), // Up East 101000
            new AABB(MIN, MIN, MIN, 1.0D, 1.0D, 1.0D), // Up East South
                                                                // 101001
            new AABB(0.0D, MIN, MIN, 1.0D, 1.0D, MAX), // Up West East
                                                                // 101010
            new AABB(0.0D, MIN, MIN, 1.0D, 1.0D, 1.0D), // Up South
                                                                 // West East
                                                                 // 101011
            new AABB(MIN, MIN, 0.0D, 1.0D, 1.0D, MAX), // Up North East
                                                                // 101100
            new AABB(MIN, MIN, 0.0D, 1.0D, 1.0D, 1.0D), // Up North
                                                                 // South East
                                                                 // 101101
            new AABB(0.0D, MIN, 0.0D, 1.0D, 1.0D, MAX), // Up North
                                                                 // East West
                                                                 // 101110
            new AABB(0.0D, MIN, 0.0D, 1.0D, 1.0D, 1.0D), // Up North
                                                                  // South East
                                                                  // West 101111

            new AABB(MIN, 0.0D, MIN, MAX, 1.0D, MAX), // Up Down 110000
            new AABB(MIN, 0.0D, MIN, MAX, 1.0D, 1.0D), // Up Down South
                                                                // 110001
            new AABB(0.0D, 0.0D, MIN, MAX, 1.0D, MAX), // Up Down West
                                                                // 110010
            new AABB(0.0D, 0.0D, MIN, MAX, 1.0D, 1.0D), // Up Down
                                                                 // South West
                                                                 // 110011
            new AABB(MIN, 0.0D, 0.0D, MAX, 1.0D, MAX), // Up Down North
                                                                // 110100
            new AABB(MIN, 0.0D, 0.0D, MAX, 1.0D, 1.0D), // Up Down
                                                                 // North South
                                                                 // 110101
            new AABB(0.0D, 0.0D, 0.0D, MAX, 1.0D, MAX), // Up Down
                                                                 // North West
                                                                 // 110110
            new AABB(0.0D, 0.0D, 0.0D, MAX, 1.0D, 1.0D), // Up Down
                                                                  // North South
                                                                  // West 110111
            new AABB(MIN, 0.0D, MIN, 1.0D, 1.0D, MAX), // Up Down East
                                                                // 111000
            new AABB(MIN, 0.0D, MIN, 1.0D, 1.0D, 1.0D), // Up Down East
                                                                 // South 111001
            new AABB(0.0D, 0.0D, MIN, 1.0D, 1.0D, MAX), // Up Down West
                                                                 // East 111010
            new AABB(0.0D, 0.0D, MIN, 1.0D, 1.0D, 1.0D), // Up Down
                                                                  // South West
                                                                  // East 111011
            new AABB(MIN, 0.0D, 0.0D, 1.0D, 1.0D, MAX), // Up Down
                                                                 // North East
                                                                 // 111100
            new AABB(MIN, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D), // Up Down
                                                                  // North South
                                                                  // East 111101
            new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, MAX), // Up Down
                                                                  // North East
                                                                  // West 111110
            new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D)}; // Up Down
                                                                    // North
                                                                    // South
                                                                    // East West
                                                                    // 111111

    public BlockFluidPipe(String assetName, EnumPipeMode mode)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.NONE).strength(0.3F, 2.5F).sound(SoundType.GLASS).noOcclusion().dynamicShape());
        this.registerDefaultState(disconnectedState(this.defaultBlockState()).setValue(COLOR, DyeColor.WHITE));
        this.mode = mode;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        state = this.connectedState(state, source, pos);
        return Shapes.create(BOUNDING_BOXES[getBoundingBoxIdx(state)]);
    }

    private static int getBoundingBoxIdx(BlockState state)
    {
        int i = 0;

        if (state.getValue(NORTH).booleanValue())
        {
            i |= 1 << Direction.NORTH.get2DDataValue();
        }

        if (state.getValue(EAST).booleanValue())
        {
            i |= 1 << Direction.EAST.get2DDataValue();
        }

        if (state.getValue(SOUTH).booleanValue())
        {
            i |= 1 << Direction.SOUTH.get2DDataValue();
        }

        if (state.getValue(WEST).booleanValue())
        {
            i |= 1 << Direction.WEST.get2DDataValue();
        }

        if (state.getValue(DOWN).booleanValue())
        {
            i |= 1 << 4;
        }

        if (state.getValue(UP).booleanValue())
        {
            i |= 1 << 5;
        }

        return i;
    }

    @Override
    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, Orientation orientation, boolean movedByPiston)
    {
        super.neighborChanged(state, worldIn, pos, blockIn, orientation, movedByPiston);
        worldIn.getLightEngine().checkBlock(pos);
    }

    @Override
    public boolean showsInCreativeTab()
    {
        return this.mode == EnumPipeMode.NORMAL;
    }

    @Override
    public boolean onUseWrench(Level world, BlockPos pos, Player entityPlayer, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        if (!world.isClientSide())
        {
            TileEntityFluidPipe tile = (TileEntityFluidPipe) world.getBlockEntity(pos);
            tile.switchType();
        }

        return true;
    }

    @Override
    public boolean onBlockActivated(Level worldIn, BlockPos pos, BlockState state, Player playerIn, InteractionHand hand, Direction side, float hitX, float hitY, float hitZ)
    {
        final TileEntityFluidPipe tileEntity = (TileEntityFluidPipe) worldIn.getBlockEntity(pos);

        if (super.onBlockActivated(worldIn, pos, state, playerIn, hand, side, hitX, hitY, hitZ))
        {
            return true;
        }

        if (!worldIn.isClientSide())
        {
            final ItemStack stack = playerIn.getInventory().getSelectedItem();

            if (!stack.isEmpty())
            {
                if (stack.getItem() instanceof DyeItem)
                {
                    final int dyeColor = GCDyeColors.toLegacyDamage(DyeColor.getColor(stack));

                    final byte colorBefore = tileEntity.getColor(state);

                    tileEntity.onColorUpdate();

                    worldIn.setBlockAndUpdate(pos, state.setValue(COLOR, GCDyeColors.fromLegacyDamage(dyeColor)));

                    int dimensionId = GCCoreUtil.getDimensionID(worldIn);
                    GCCoreUtil.sendToAllAround(new PacketSimple(PacketSimple.EnumSimplePacket.C_RECOLOR_PIPE, dimensionId, new Object[] {pos}),
                            worldIn, dimensionId, pos, 40.0);

                    if (colorBefore != (byte) dyeColor && !playerIn.isCreative())
                    {
                        playerIn.getInventory().getSelectedItem().shrink(1);
                    }

                    if (colorBefore != (byte) dyeColor && colorBefore != 15)
                    {
                        spawnItem(worldIn, pos, colorBefore);
                    }

                    // GCCorePacketManager.sendPacketToClients(GCCorePacketManager.getPacket(GalacticraftCore.CHANNELENTITIES,
                    // tileEntity, tileEntity.getColor(), (byte) -1)); TODO Fix
                    // pipe color

                    BlockPos tileVec = tileEntity.getBlockPos();
                    for (final Direction dir : Direction.values())
                    {
                        final BlockEntity tileAt = worldIn.getBlockEntity(tileVec.relative(dir));

                        if (tileAt != null && tileAt instanceof IColorable)
                        {
                            ((IColorable) tileAt).onAdjacentColorChanged(dir);
                        }
                    }

                    return true;
                }
            }

        }

        return false;
    }

    public void spawnItem(Level worldIn, BlockPos pos, int colorBefore)
    {
        final float f = 0.7F;
        Random syncRandom = GCCoreUtil.getRandom(pos);
        final double d0 = syncRandom.nextFloat() * f + (1.0F - f) * 0.5D;
        final double d1 = syncRandom.nextFloat() * f + (1.0F - f) * 0.2D + 0.6D;
        final double d2 = syncRandom.nextFloat() * f + (1.0F - f) * 0.5D;
        final ItemEntity entityitem = new ItemEntity(worldIn, pos.getX() + d0, pos.getY() + d1, pos.getZ() + d2, new ItemStack(GCDyeColors.dyeItem(GCDyeColors.fromLegacyDamage(colorBefore))));
        entityitem.setDefaultPickUpDelay();
        worldIn.addFreshEntity(entityitem);
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        return (world, pos, blockState, tile) ->
        {
            if (tile instanceof TileEntityFluidPipe pipe)
            {
                pipe.update();
            }
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityFluidPipe(pos, state);
    }

//    @OnlyIn(Dist.CLIENT)
//    @Override
//    public AxisAlignedBB getSelectedBoundingBox(IBlockState state, World worldIn, BlockPos pos)
//    {
//        return this.getCollisionBoundingBox(worldIn.getBlockState(pos), worldIn, pos);
//    }

    @Override
    public NetworkType getNetworkType(BlockState state)
    {
        return NetworkType.FLUID;
    }

    @Override
    public String getShiftDescription(int meta)
    {
        return GCCoreUtil.translate(GCItemData.legacyBlockKey(this) + ".description");
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
        Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random)
    {
        return this.connectedState(state, level, pos);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(COLOR, UP, DOWN, NORTH, EAST, SOUTH, WEST);
    }

    @Override
    public boolean showDescription(int meta)
    {
        return true;
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState().setValue(COLOR, DyeColor.byId(meta));
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return state.getValue(COLOR).getId();
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.TRANSMITTER;
    }

    public EnumPipeMode getMode()
    {
        return mode;
    }

    public enum EnumPipeMode implements StringRepresentable
    {

        NORMAL(0, "normal"), PULL(1, "pull");

        private final int meta;
        private final String name;

        EnumPipeMode(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return meta;
        }

        public static EnumPipeMode byMetadata(int ordinal)
        {
            return EnumPipeMode.values()[ordinal];
        }

        @Override
        public String getSerializedName()
        {
            return this.getName();
        }

        public String getName()
        {
            return this.name;
        }
    }
}
