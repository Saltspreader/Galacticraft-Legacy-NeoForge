/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.block.IBlockFaceSupport;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.network.chat.Component;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.tile.IMultiBlock;
import micdoodle8.mods.galacticraft.core.tile.TileEntityMulti;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMars;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;

public class BlockMulti extends BlockAdvanced implements IPartialSealableBlock, EntityBlock, LegacyBlockMetadata
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return List.of();
    }


    public static final EnumProperty<EnumBlockMultiType> MULTI_TYPE      = EnumProperty.create("type", EnumBlockMultiType.class);
    public static final IntegerProperty                  RENDER_TYPE     = IntegerProperty.create("rendertype", 0, 7);

    protected static final AABB                 AABB_PAD        = new AABB(0.0F, 0.0F, 0.0F, 1.0F, 0.1875F, 1.0F);
    protected static final AABB                 AABB_SOLAR      = new AABB(0.0F, 0.2F, 0.0F, 1.0F, 0.8F, 1.0F);
    protected static final AABB                 AABB_SOLAR_POLE = new AABB(0.3F, 0.0F, 0.3F, 0.7F, 1.0F, 0.7F);
    protected static final AABB                 AABB_TURRET     = new AABB(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);

    public enum EnumBlockMultiType implements StringRepresentable
    {

        SOLAR_PANEL_0(0, "solar"),
        SPACE_STATION_BASE(1, "ss_base"),
        ROCKET_PAD(2, "rocket_pad"),
        NASA_WORKBENCH(3, "nasa_workbench"),
        SOLAR_PANEL_1(4, "solar_panel"),
        CRYO_CHAMBER(5, "cryo_chamber"),
        BUGGY_FUEL_PAD(6, "buggy_pad"),
        MINER_BASE(7, "miner_base"), // UNUSED
        DISH_LARGE(8, "dish_large"),
        LASER_TURRET(9, "laser_turret");

        private final int    meta;
        private final String name;

        EnumBlockMultiType(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        private final static EnumBlockMultiType[] values = values();

        public static EnumBlockMultiType byMetadata(int meta)
        {
            return values[meta % values.length];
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

    public BlockMulti(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.METAL).strength(1.0F, 1000000000000000.0F).sound(SoundType.METAL).noOcclusion().dynamicShape());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter source, BlockPos pos, CollisionContext context)
    {
        switch (state.getValue(MULTI_TYPE))
        {
            case SOLAR_PANEL_0:
            case SOLAR_PANEL_1:
                boolean midPole = source.getBlockState(pos.above()).getBlock() == this;
                boolean topPole = source.getBlockState(pos.below()).getBlock() == this;
                if (topPole || midPole)
                    return Shapes.create(midPole ? AABB_SOLAR_POLE : AABB_SOLAR);
                else
                    return Shapes.create(AABB_SOLAR);
            case ROCKET_PAD:
            case BUGGY_FUEL_PAD:
                return Shapes.create(AABB_PAD);
            case LASER_TURRET:
                return Shapes.create(AABB_TURRET);
            default:
                return Shapes.block();
        }
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public boolean canDropFromExplosion(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion)
    {
        return false;
    }

    public void makeFakeBlock(Level worldObj, BlockPos pos, BlockPos mainBlock, int meta)
    {
        this.placePart(worldObj, pos, mainBlock, this.getStateFromMeta(meta));
    }

    public void makeFakeBlock(LevelAccessor level, Collection<BlockPos> positions, BlockPos mainBlock, EnumBlockMultiType type)
    {
        BlockState state = this.defaultBlockState().setValue(MULTI_TYPE, type);
        for (BlockPos pos : positions)
        {
            this.placePart(level, pos, mainBlock, state);
        }
        if (type == EnumBlockMultiType.CRYO_CHAMBER)
        {
            for (BlockPos pos : positions)
            {
                BlockState placed = level.getBlockState(pos);
                if (placed.is(this))
                {
                    level.setBlock(pos, this.getActualState(placed, level, pos), Block.UPDATE_CLIENTS);
                }
            }
        }
    }

    private void placePart(LevelAccessor level, BlockPos pos, BlockPos mainBlock, BlockState state)
    {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        if (level.getBlockEntity(pos) instanceof TileEntityMulti part)
        {
            part.setMainBlockPosition(mainBlock);
        }
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter worldIn, BlockPos pos)
    {
        BlockEntity tileEntity = worldIn.getBlockEntity(pos);

        if (tileEntity instanceof TileEntityMulti)
        {
            BlockPos mainBlockPosition = ((TileEntityMulti) tileEntity).mainBlockPosition;

            if (mainBlockPosition != null && !mainBlockPosition.equals(pos))
            {
                return worldIn.getBlockState(mainBlockPosition).getDestroyProgress(player, worldIn, mainBlockPosition);
            }
        }

        return super.getDestroyProgress(state, player, worldIn, pos);
    }

    @Override
    public boolean isSealed(Level worldIn, BlockPos pos, Direction direction)
    {
        int metadata = getMetaFromState(worldIn.getBlockState(pos));

        // Landing pad and refueling pad
        if (metadata == 2 || metadata == 6)
        {
            return direction == Direction.DOWN;
        }

        // Basic solar panel fixed top
        if (metadata == 4)
        {
            return direction == Direction.UP;
        }

        return false;
    }

    @Override
    public boolean onMachineActivated(Level worldIn, BlockPos pos, BlockState state, Player playerIn, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        TileEntityMulti tileEntity = (TileEntityMulti) worldIn.getBlockEntity(pos);
        if (tileEntity == null)
        {
            return false;
        }
        return tileEntity.onBlockActivated(worldIn, pos, playerIn);
    }

    @Override
    public boolean onUseWrench(Level world, BlockPos pos, Player entityPlayer, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        TileEntityMulti tileEntity = (TileEntityMulti) world.getBlockEntity(pos);
        return tileEntity.onBlockWrenched(world, pos, entityPlayer, hand, side, hitX, hitY, hitZ);
    }

    /**
     * Returns the quantity of items to drop on block destruction.
     */
    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityMulti(pos, state);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData)
    {
        BlockEntity tileEntity = world.getBlockEntity(pos);
        if (tileEntity instanceof TileEntityMulti)
        {
            BlockPos mainBlockPosition = ((TileEntityMulti) tileEntity).mainBlockPosition;

            if (mainBlockPosition != null && !mainBlockPosition.equals(pos))
            {
                BlockState mainBlockState = world.getBlockState(mainBlockPosition);

                if (Blocks.AIR != mainBlockState.getBlock())
                {
                    return mainBlockState.getCloneItemStack(world, mainBlockPosition, includeData);
                }
            }
        }

        return ItemStack.EMPTY;
    }

    public Direction getBedDirection(BlockState state, LevelReader world, BlockPos pos)
    {
        BlockEntity tileEntity = world.getBlockEntity(pos);
        if (tileEntity instanceof TileEntityMulti)
        {
            BlockPos mainBlockPosition = ((TileEntityMulti) tileEntity).mainBlockPosition;

            if (mainBlockPosition != null && !mainBlockPosition.equals(pos))
            {
                BlockState mainState = world.getBlockState(mainBlockPosition);
                return mainState.getBlock() instanceof micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMars machine
                        ? machine.getBedDirection(mainState, world, mainBlockPosition) : Direction.NORTH;
            }
        }

        return Direction.UP; // TODO
    }

    public boolean isBed(BlockState state, BlockGetter world, BlockPos pos, Entity player)
    {
        BlockEntity tileEntity = world.getBlockEntity(pos);
        if (tileEntity instanceof TileEntityMulti)
        {
            BlockPos mainBlockPosition = ((TileEntityMulti) tileEntity).mainBlockPosition;

            if (mainBlockPosition != null && !mainBlockPosition.equals(pos))
            {
                BlockState mainState = world.getBlockState(mainBlockPosition);
                return mainState.getBlock() instanceof micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMars machine
                        && machine.isBed(mainState, world, mainBlockPosition, player);
            }
        }

        return false;
    }

    public void setBedOccupied(BlockState state, Level world, BlockPos pos, LivingEntity player, boolean occupied)
    {
        BlockEntity tileEntity = world.getBlockEntity(pos);
        if (tileEntity instanceof TileEntityMulti part && part.mainBlockPosition != null && !part.mainBlockPosition.equals(pos))
        {
            BlockState mainState = world.getBlockState(part.mainBlockPosition);
            if (mainState.getBlock() instanceof micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMars machine)
            {
                machine.setBedOccupied(mainState, world, part.mainBlockPosition, player, occupied);
            }
        }
    }

    public BlockPos getBedSpawnPosition(BlockState state, BlockGetter world, BlockPos pos, Player player)
    {
        if (!(world instanceof Level))
        {
            return null;
        }
        int tries = 3;
        Level worldIn = (Level) world;
        if (!(worldIn.getBlockEntity(pos) instanceof TileEntityMulti part) || part.mainBlockPosition == null)
        {
            return null;
        }
        BlockPos mainBlockPosition = part.mainBlockPosition;
        BlockState cryoChamber = worldIn.getBlockState(mainBlockPosition);
        Direction enumfacing = Direction.NORTH;
        if (cryoChamber.getBlock() == MarsBlocks.machine)
        {
            enumfacing = cryoChamber.getValue(BlockMachineMars.FACING);
        }
        int i = pos.getX();
        int j = pos.getY();
        int k = pos.getZ();

        for (int l = 0; l <= 1; ++l)
        {
            int i1 = i - enumfacing.getStepX() * l - 1;
            int j1 = k - enumfacing.getStepZ() * l - 1;
            int k1 = i1 + 2;
            int l1 = j1 + 2;

            for (int i2 = i1; i2 <= k1; ++i2)
            {
                for (int j2 = j1; j2 <= l1; ++j2)
                {
                    BlockPos blockpos = new BlockPos(i2, j, j2);

                    if (hasRoomForPlayer(worldIn, blockpos))
                    {
                        if (tries <= 0)
                        {
                            return blockpos;
                        }

                        --tries;
                    }
                }
            }
        }

        return null;
    }

    private static boolean hasRoomForPlayer(Level worldIn, BlockPos pos)
    {
        return IBlockFaceSupport.isSturdy(worldIn, pos.below(), Direction.UP, false) && !worldIn.getBlockState(pos).isSolid() && !worldIn.getBlockState(pos.above()).isSolid();
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState().setValue(MULTI_TYPE, EnumBlockMultiType.byMetadata(meta));
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return state.getValue(MULTI_TYPE).getMeta();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(MULTI_TYPE, RENDER_TYPE);
    }

    public BlockState getActualState(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        EnumBlockMultiType type = state.getValue(MULTI_TYPE);
        int renderType = 0;

        switch (type)
        {
            case CRYO_CHAMBER:
                BlockState stateAbove = worldIn.getBlockState(pos.above());
                TileEntityMulti tile = (TileEntityMulti) worldIn.getBlockEntity(pos);
                if (stateAbove.getBlock() == this && (stateAbove.getValue(MULTI_TYPE)) == EnumBlockMultiType.CRYO_CHAMBER)
                {
                    renderType = 0;
                }
                else
                {
                    renderType = 4;
                }
                if (tile != null && tile.mainBlockPosition != null)
                {
                    BlockState stateMain = worldIn.getBlockState(tile.mainBlockPosition);
                    if (stateMain.getBlock() == MarsBlocks.machine && stateMain.getValue(BlockMachineMars.TYPE) == BlockMachineMars.EnumMachineType.CRYOGENIC_CHAMBER)
                    {
                        Direction dir = stateMain.getValue(BlockMachineMars.FACING);
                        renderType += dir.get2DDataValue();
                    }
                }
                break;
            default:
                break;
        }

        return state.setValue(RENDER_TYPE, renderType);
    }

    public static void onPlacement(Level worldIn, BlockPos pos, LivingEntity placer, Block callingBlock)
    {
        final BlockEntity tile = worldIn.getBlockEntity(pos);

        if (tile instanceof IMultiBlock)
        {
            boolean validSpot = true;
            List<BlockPos> toCheck = new LinkedList<>();
            ((IMultiBlock) tile).getPositions(pos, toCheck);
            for (BlockPos toTest : toCheck)
            {
                BlockState blockAt = worldIn.getBlockState(toTest);
                if (!blockAt.canBeReplaced())
                {
                    validSpot = false;
                    break;
                }
            }

            if (!validSpot)
            {
                worldIn.removeBlock(pos, false);

                if (!worldIn.isClientSide() && placer instanceof ServerPlayer)
                {
                    ServerPlayer player = (ServerPlayer) placer;
                    player.sendSystemMessage(Component.literal(EnumColor.RED + GCCoreUtil.translate("gui.warning.noroom")));
                    if (!player.isCreative())
                    {
                        final ItemStack nasaWorkbench = new ItemStack(callingBlock, 1);
                        final ItemEntity entityitem = player.drop(nasaWorkbench, false, Prediction.SERVER_ONLY);
                        if (entityitem != null)
                        {
                            entityitem.setNoPickUpDelay();
                            entityitem.setTarget(player.getUUID());
                        }
                    }
                }

                return;
            }

            ((IMultiBlock) tile).onCreate(worldIn, pos);
        }
    }
}
