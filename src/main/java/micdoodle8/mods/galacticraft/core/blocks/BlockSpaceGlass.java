/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import com.mojang.math.OctahedralGroup;
import com.mojang.math.Quadrant;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.block.IBlockFaceSupport;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.neoforged.fml.LogicalSide;
import net.minecraft.world.level.block.state.StateDefinition;
import java.util.List;


import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.util.RandomSource;


import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.api.item.IPaintable;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class BlockSpaceGlass extends Block implements IPartialSealableBlock, IShiftDescription, ISortableBlock, IPaintable, LegacyBlockMetadata, IBlockFaceSupport, CreativeVariants
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this.baseBlock, 1, this.frame.ordinal());
    }


    public static final EnumProperty<GlassModel> MODEL = EnumProperty.create("modeltype", GlassModel.class);
    public static final EnumProperty<GlassRotation> ROTATION = EnumProperty.create("rot", GlassRotation.class);
    // public static final PropertyInteger PLACING =
    // PropertyInteger.create("placing", 0, 2);
    // This will define whether originally placed by the player facing NS - EW -
    // or UD

    public final GlassType type;
    private final GlassFrame frame; // frameValue corresponds to the damage of
                                    // the placing item
    public int color = 0xFFFFFF;
    private final Block baseBlock;

    public BlockSpaceGlass(String assetName, GlassType newType, GlassFrame newFrame, Block base)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.NONE).sound(SoundType.GLASS).noOcclusion()
            .strength(newType == GlassType.STRONG ? 4.0F : 0.3F,
                newType == GlassType.STRONG ? 35.0F : newFrame == GlassFrame.TIN_DECO ? 4.0F : 3.0F).dynamicShape());
        this.type = newType;
        this.frame = newFrame;
        this.baseBlock = base == null ? this : base;
        this.color = frame.getDefaultColor();
        this.registerDefaultState(this.stateDefinition.any().setValue(MODEL, GlassModel.STANDARD_PANE).setValue(ROTATION, GlassRotation.N));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(MODEL, ROTATION);
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        // The plain block variety produces items carrying all variants as
        // damage values
        // Other block varieties have no corresponding ItemBlock (see
        // registration in GCBlocks)
        if (this.frame == GlassFrame.PLAIN)
        {
            for (int i = 0; i < GlassFrame.values().length; i++)
                list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.DECORATION;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        // This allows the different item damage values to place different
        // instances of the block - the instances of the block are constructed
        // in GCBlocks
        int meta = GCItemData.variant(context.getItemInHand());
        if (meta < 0 || meta >= GlassFrame.values().length)
            meta = 0;
        switch (GlassFrame.values()[meta])
        {
            case TIN_DECO:
            {
                switch (this.type)
                {
                    case STRONG:
                        return GCBlocks.spaceGlassTinStrong.connectedState(GCBlocks.spaceGlassTinStrong.defaultBlockState(), context.getLevel(), context.getClickedPos());
                    case VANILLA:
                        return GCBlocks.spaceGlassTinVanilla.connectedState(GCBlocks.spaceGlassTinVanilla.defaultBlockState(), context.getLevel(), context.getClickedPos());
                    default:
                        return GCBlocks.spaceGlassTinClear.connectedState(GCBlocks.spaceGlassTinClear.defaultBlockState(), context.getLevel(), context.getClickedPos());
                }
            }
            case PLAIN:
            default:
                return this.connectedState(this.defaultBlockState(), context.getLevel(), context.getClickedPos());
        }
        // TODO: Add PLACING direction
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public boolean isSealed(Level world, BlockPos pos, Direction direction)
    {
        return direction.ordinal() > 1;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context)
    {
        BlockState north = worldIn.getBlockState(pos.north());
        BlockState south = worldIn.getBlockState(pos.south());
        BlockState west = worldIn.getBlockState(pos.west());
        BlockState east = worldIn.getBlockState(pos.east());

        boolean connectN = this.canPaneConnectToBlock(north, state);
        boolean connectS = this.canPaneConnectToBlock(south, state);
        boolean connectW = this.canPaneConnectToBlock(west, state);
        boolean connectE = this.canPaneConnectToBlock(east, state);

        boolean plateD = this.buildSolidSideUD(pos, Direction.DOWN, worldIn, state);
        boolean plateU = this.buildSolidSideUD(pos, Direction.UP, worldIn, state);
        boolean plateN = this.buildSolidSide(north, state);
        boolean plateS = this.buildSolidSide(south, state);
        boolean plateW = this.buildSolidSide(west, state);
        boolean plateE = this.buildSolidSide(east, state);

        // No plate on the sides which glass is facing
        if (connectN || connectS)
        {
            plateW = plateE = false;
        }
        if (connectW || connectE)
        {
            plateN = plateS = false;
        }

        // Singleton
        if (!connectE && !connectW && !connectN && !connectS)
        {
            boolean prefEW = this.prefersEastWest(worldIn, pos);

            if (prefEW)
            {
                plateN = plateS = false;
            } else
            {
                plateW = plateE = false;
            }
        }

        final double posGlass = 0.375D;
        final double posBase = 0.225D;
        double xMin = plateU || plateD || plateN || plateS ? posBase : posGlass;
        double xMax = plateU || plateD || plateN || plateS ? 1D - posBase : 1D - posGlass;
        double yMin = 0D; // plateE || plateW || plateN || plateS ? posBase :
                          // 0.375D;
        double yMax = 1D; // plateE || plateW || plateN || plateS ? 0.775D :
                          // 0.625D;
        double zMin = plateU || plateD || plateE || plateW ? posBase : posGlass;
        double zMax = plateU || plateD || plateE || plateW ? 1D - posBase : 1D - posGlass;

        if (plateW || connectW)
            xMin = 0D;
        if (plateE || connectE)
            xMax = 1D;
        if (plateN || connectN)
            zMin = 0D;
        if (plateS || connectS)
            zMax = 1D;

        // Special for corner diagonals
        if ((connectW ^ connectE) && (connectN ^ connectS) && !(plateU && plateD))
        {
            double diag = 0.25D;
            if (connectW)
            {
                xMin = diag - 0.01D;
                xMax = diag;
            } else
            {
                xMin = 1D - diag;
                xMax = 1.01D - diag;
            }
            if (connectN)
            {
                zMin = diag - 0.01D;
                zMax = diag;
            } else
            {
                zMin = 1D - diag;
                zMax = 1.01D - diag;
            }
        }

        return Shapes.box(xMin, yMin, zMin, xMax, yMax, zMax);
    }

    @Override
    public VoxelShape getShape(BlockState bs, BlockGetter worldIn, BlockPos pos, CollisionContext context)
    {
        BlockState state = worldIn.getBlockState(pos);
        BlockState north = worldIn.getBlockState(pos.north());
        BlockState south = worldIn.getBlockState(pos.south());
        BlockState west = worldIn.getBlockState(pos.west());
        BlockState east = worldIn.getBlockState(pos.east());

        boolean connectedN = this.canPaneConnectToBlock(north, state);
        boolean connectedS = this.canPaneConnectToBlock(south, state);
        boolean connectedW = this.canPaneConnectToBlock(west, state);
        boolean connectedE = this.canPaneConnectToBlock(east, state);

        boolean plateD = this.buildSolidSideUD(pos, Direction.DOWN, worldIn, state);
        boolean plateU = this.buildSolidSideUD(pos, Direction.UP, worldIn, state);
        boolean plateN = this.buildSolidSide(north, state);
        boolean plateS = this.buildSolidSide(south, state);
        boolean plateW = this.buildSolidSide(west, state);
        boolean plateE = this.buildSolidSide(east, state);

        // No plate on the sides which glass is facing
        if (connectedN || connectedS)
        {
            plateW = plateE = false;
        }
        if (connectedW || connectedE)
        {
            plateN = plateS = false;
        }

        // Singleton
        if (!connectedE && !connectedW && !connectedN && !connectedS)
        {
            boolean prefEW = this.prefersEastWest(worldIn, pos);

            if (prefEW)
            {
                plateN = plateS = false;
            } else
            {
                plateW = plateE = false;
            }
        }

        int offset = 0;
        int base = 1;
        int solids = (plateD ? 1 : 0) + (plateU ? 1 : 0) + (plateN ? 1 : 0) + (plateS ? 1 : 0) + (plateW ? 1 : 0) + (plateE ? 1 : 0);
        if (solids > 2 || (plateU && plateD) || (plateW && plateE) || (plateN && plateS))
        {
            base = 0;
        }

        if (connectedW || plateW)
        {
            offset = 2;
        }
        if (connectedN || plateN)
        {
            offset += 4;
        }
        if (connectedE || plateE)
        {
            offset += 8;
        }
        if (connectedS || plateS)
        {
            offset += 16;
        }

        // See 1.10 version for the logic
        return Shapes.create(BOUNDING_BOXES[offset + base]);
    }

    protected static final AABB[] BOUNDING_BOXES =
    {new AABB(0.25D, 0.0D, 0.25D, 0.75D, 1.0D, 0.75D), // Widen
                                                                // to the
                                                                // frame
                                                                // width,
                                                                // if
                                                                // frames
                                                                // on
                                                                // opposite
                                                                // sides
            new AABB(0.375D, 0.0D, 0.375D, 0.625D, 1.0D, 0.625D), // The
                                                                           // glass
                                                                           // width
            new AABB(0.0D, 0.0D, 0.25D, 0.75D, 1.0D, 0.75D), // 0001
            new AABB(0.0D, 0.0D, 0.375D, 0.625D, 1.0D, 0.625D), // 0001
            new AABB(0.25D, 0.0D, 0.0D, 0.75D, 1.0D, 0.75D), // 0010
            new AABB(0.375D, 0.0D, 0.0D, 0.625D, 1.0D, 0.625D), // 0010
            new AABB(0.0D, 0.0D, 0.0D, 0.75D, 1.0D, 0.75D), // 0011
            new AABB(0.0D, 0.0D, 0.0D, 0.625D, 1.0D, 0.625D), // 0011
            new AABB(0.25D, 0.0D, 0.25D, 1.0D, 1.0D, 0.75D), // 0100
            new AABB(0.375D, 0.0D, 0.375D, 1.0D, 1.0D, 0.625D), // 0100
            new AABB(0.0D, 0.0D, 0.25D, 1.0D, 1.0D, 0.75D), // 0101
            new AABB(0.0D, 0.0D, 0.375D, 1.0D, 1.0D, 0.625D), // 0101
            new AABB(0.25D, 0.0D, 0.0D, 1.0D, 1.0D, 0.75D), // 0110
            new AABB(0.375D, 0.0D, 0.0D, 1.0D, 1.0D, 0.625D), // 0110
            new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 0.75D), // 0111
            new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 0.625D), // 0111
            new AABB(0.25D, 0.0D, 0.25D, 0.75D, 1.0D, 1.0D), // 1000
            new AABB(0.375D, 0.0D, 0.375D, 0.625D, 1.0D, 1.0D), // 1000
            new AABB(0.0D, 0.0D, 0.25D, 0.75D, 1.0D, 1.0D), // 1001
            new AABB(0.0D, 0.0D, 0.375D, 0.625D, 1.0D, 1.0D), // 1001
            new AABB(0.25D, 0.0D, 0.0D, 0.75D, 1.0D, 1.0D), // 1010
            new AABB(0.375D, 0.0D, 0.0D, 0.625D, 1.0D, 1.0D), // 1010
            new AABB(0.0D, 0.0D, 0.0D, 0.75D, 1.0D, 1.0D), // 1011
            new AABB(0.0D, 0.0D, 0.0D, 0.625D, 1.0D, 1.0D), // 1011
            new AABB(0.25D, 0.0D, 0.25D, 1.0D, 1.0D, 1.0D), // 1100
            new AABB(0.375D, 0.0D, 0.375D, 1.0D, 1.0D, 1.0D), // 1100
            new AABB(0.0D, 0.0D, 0.25D, 1.0D, 1.0D, 1.0D), // 1101
            new AABB(0.0D, 0.0D, 0.375D, 1.0D, 1.0D, 1.0D), // 1101
            new AABB(0.25D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D), // 1110
            new AABB(0.375D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D), // 1110
            new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D), // 1111
            new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D) // 1111
    };

    @Override
    public boolean supportsBlockFace(BlockState base_state, BlockGetter world, BlockPos pos, Direction dir)
    {
        BlockState thisBlock = world.getBlockState(pos);
        if ((dir == Direction.NORTH || dir == Direction.SOUTH) && this.isConnectedEW(thisBlock, world, pos))
            return false;
        if ((dir == Direction.WEST || dir == Direction.EAST) && this.isConnectedNS(thisBlock, world, pos))
            return false;
        BlockState otherBlock = world.getBlockState(pos.relative(dir.getOpposite()));
        return this.buildSolidSide(otherBlock, thisBlock);
    }

    protected boolean isConnectedEW(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        BlockState west = worldIn.getBlockState(pos.west());
        BlockState east = worldIn.getBlockState(pos.east());
        return this.canPaneConnectToBlock(west, state) || this.canPaneConnectToBlock(east, state);
    }

    protected boolean isConnectedNS(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        BlockState north = worldIn.getBlockState(pos.north());
        BlockState south = worldIn.getBlockState(pos.south());
        return this.canPaneConnectToBlock(north, state) || this.canPaneConnectToBlock(south, state);
    }

    protected boolean isPreferenceEW(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        BlockState north = worldIn.getBlockState(pos.north());
        BlockState south = worldIn.getBlockState(pos.south());
        BlockState west = worldIn.getBlockState(pos.west());
        BlockState east = worldIn.getBlockState(pos.east());
        int solidsEW = (IBlockFaceSupport.isSturdy(west, worldIn, pos.west(), Direction.EAST) ? 1 : 0)
            + (IBlockFaceSupport.isSturdy(east, worldIn, pos.east(), Direction.WEST) ? 1 : 0);
        int solidsNS = (IBlockFaceSupport.isSturdy(north, worldIn, pos.north(), Direction.SOUTH) ? 1 : 0)
            + (IBlockFaceSupport.isSturdy(south, worldIn, pos.south(), Direction.NORTH) ? 1 : 0);
        return solidsEW > solidsNS;
    }

    protected boolean canPaneConnectToBlock(BlockState off, BlockState blockState)
    {
        return off.getBlock() == this;
    }

    protected boolean buildSolidSide(BlockState off, BlockState blockState)
    {
        return !(off.getBlock() == this);
    }

    protected boolean buildSolidSideUD(BlockPos pos, Direction testUD, BlockGetter worldIn, BlockState blockState)
    {
        BlockPos offPos = pos.relative(testUD);
        BlockState off = worldIn.getBlockState(offPos);
        if (off.getBlock() != this)
            return true;
        int trueThis = this.identifyHorizConnections(worldIn, pos, blockState);
        int trueOther = this.identifyHorizConnections(worldIn, offPos, off);
        if (this.connectionAxes(trueThis) != this.connectionAxes(trueOther))
        {
            return true;
        }

        // One side of connection only - and matches plane of the one
        // above/below -> no solid side
        if (trueThis < 3 || trueThis == 4 || trueThis == 8)
        {
            return false;
        }
        if (trueOther < 3 || trueOther == 4 || trueOther == 8)
        {
            return false;
        }

        // Special cases: T junctions above/below 2-way corners, or similar ->
        // solid side because the glass can't connect properly
        if ((trueThis & 7) != (trueOther & 7))
        {
            return true;
        }
        if ((trueThis & 11) != (trueOther & 11))
        {
            return true;
        }
        if ((trueThis & 13) != (trueOther & 13))
        {
            return true;
        }
        if ((trueThis & 14) != (trueOther & 14))
        {
            return true;
        }

        // Anything still left, it's matching planes of connection and not a
        // special case -> no solid side
        return false;
    }

    private int identifyHorizConnections(BlockGetter world, BlockPos pos, BlockState state)
    {
        int connections = this.horizontalConnections(world, pos, state);
        return connections != 0 ? connections : this.prefersEastWest(world, pos) ? 3 : 12;
    }

    private int horizontalConnections(BlockGetter world, BlockPos pos, BlockState state)
    {
        return (this.canPaneConnectToBlock(world.getBlockState(pos.north()), state) ? 8 : 0)
            | (this.canPaneConnectToBlock(world.getBlockState(pos.south()), state) ? 4 : 0)
            | (this.canPaneConnectToBlock(world.getBlockState(pos.west()), state) ? 2 : 0)
            | (this.canPaneConnectToBlock(world.getBlockState(pos.east()), state) ? 1 : 0);
    }

    private int connectionAxes(int connections)
    {
        return ((connections & 3) != 0 ? 2 : 0) | ((connections & 12) != 0 ? 1 : 0);
    }

    private boolean prefersEastWest(BlockGetter world, BlockPos pos)
    {
        BlockPos bottom = pos;
        for (BlockPos next = pos.below(); world.getBlockState(next).is(this); next = next.below())
        {
            int connections = this.horizontalConnections(world, next, world.getBlockState(next));
            if (connections != 0)
            {
                return this.connectionAxes(connections) == 2;
            }
            bottom = next;
        }

        for (BlockPos next = pos.above(); world.getBlockState(next).is(this); next = next.above())
        {
            int connections = this.horizontalConnections(world, next, world.getBlockState(next));
            if (connections != 0)
            {
                return this.connectionAxes(connections) == 2;
            }
        }
        return this.isPreferenceEW(world.getBlockState(bottom), world, bottom);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
        Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random)
    {
        ticks.scheduleTick(pos, this, 1);
        return this.connectedState(state, level, pos);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston)
    {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(this) && level instanceof ServerLevel server)
        {
            server.scheduleTick(pos, this, 1);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
    {
        BlockPos bottom = pos;
        while (level.getBlockState(bottom.below()).is(this))
        {
            bottom = bottom.below();
        }

        // A change to the orientation of a column also affects the frame corners next to it.
        for (BlockPos row = bottom; level.getBlockState(row).is(this); row = row.above())
        {
            refreshConnection(level, row);
            for (Direction direction : Direction.Plane.HORIZONTAL)
            {
                refreshConnection(level, row.relative(direction));
            }
        }
    }

    private static void refreshConnection(ServerLevel level, BlockPos pos)
    {
        if (!level.hasChunkAt(pos))
        {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof BlockSpaceGlass glass)
        {
            BlockState connected = glass.connectedState(state, level, pos);
            if (connected != state)
            {
                level.setBlock(pos, connected, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    private BlockState connectedState(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        BlockState north = worldIn.getBlockState(pos.north());
        BlockState south = worldIn.getBlockState(pos.south());
        BlockState west = worldIn.getBlockState(pos.west());
        BlockState east = worldIn.getBlockState(pos.east());

        boolean connectN = this.canPaneConnectToBlock(north, state);
        boolean connectS = this.canPaneConnectToBlock(south, state);
        boolean connectW = this.canPaneConnectToBlock(west, state);
        boolean connectE = this.canPaneConnectToBlock(east, state);

        boolean plateD = buildSolidSideUD(pos, Direction.DOWN, worldIn, state);
        boolean plateU = buildSolidSideUD(pos, Direction.UP, worldIn, state);
        boolean plateN = this.buildSolidSide(north, state);
        boolean plateS = this.buildSolidSide(south, state);
        boolean plateW = this.buildSolidSide(west, state);
        boolean plateE = this.buildSolidSide(east, state);

        int connections = (connectN ? 1 : 0) + (connectS ? 1 : 0) + (connectW ? 1 : 0) + (connectE ? 1 : 0);
        GlassRotation rot = GlassRotation.N;
        int cornerPiece = 0;

        if (connections == 4)
            return getModel(state, 4, rot, plateD, false, false, plateU, 0);

        if (connections == 3)
        {
            if (!connectE)
                rot = GlassRotation.S;
            else if (!connectN)
                rot = GlassRotation.E;
            else if (!connectS)
                rot = GlassRotation.W;

            return getModel(state, 3, rot, plateD, false, false, plateU, 0);
        }

        if (connections == 0)
        {
            rot = this.prefersEastWest(worldIn, pos) ? GlassRotation.E : GlassRotation.N;
            return getModel(state, 1, rot, plateD, plateS, plateN, plateU, 0);
        }

        // Two glass connections in a flat plane - this also covers connected
        // flat on one side only
        if (connectW && connectE || connections == 1 && (connectW || connectE))
        {
            rot = GlassRotation.E;
            if (connectW && !plateU && buildSolidSideUD(pos.west(), Direction.UP, worldIn, west))
            {
                cornerPiece++;
            }
            if (connectW && !plateD && buildSolidSideUD(pos.west(), Direction.DOWN, worldIn, west))
            {
                cornerPiece += 5;
            }
            if (connectE && !plateU && buildSolidSideUD(pos.east(), Direction.UP, worldIn, east))
            {
                cornerPiece++;
                if (connectW)
                    rot = GlassRotation.W;
            }
            if (connectE && !plateD && buildSolidSideUD(pos.east(), Direction.DOWN, worldIn, east))
            {
                cornerPiece += 5;
                if (connectW)
                    rot = GlassRotation.W;
            }
            return getModel(state, 1, rot, plateD, plateW, plateE, plateU, cornerPiece);
        }

        if (connectN && connectS || connections == 1)
        {
            if (connectN && !plateU && buildSolidSideUD(pos.north(), Direction.UP, worldIn, north))
            {
                if (!connectS)
                {
                    cornerPiece |= 5;
                    if (!plateD)
                        rot = GlassRotation.S;
                } else
                {
                    cornerPiece |= 1;
                    rot = GlassRotation.S;
                }
            }
            if (connectN && !plateD && buildSolidSideUD(pos.north(), Direction.DOWN, worldIn, north))
            {
                cornerPiece++;
                if (connectS)
                    rot = GlassRotation.S;
            }
            if (connectS && !plateU && buildSolidSideUD(pos.south(), Direction.UP, worldIn, south))
            {
                if (cornerPiece == 0 && !plateD)
                {
                    cornerPiece = 5;
                    rot = GlassRotation.S;
                } else if ((cornerPiece & 3) < 2)
                {
                    cornerPiece++;
                }
            }
            if (connectS && !plateD && buildSolidSideUD(pos.south(), Direction.DOWN, worldIn, south))
            {
                if ((cornerPiece & 3) < 2)
                {
                    cornerPiece++;
                } else
                {
                    cornerPiece |= 5;
                    // rot = GlassRotation.S;
                }
            }
            return getModel(state, 1, rot, plateD, plateS, plateN, plateU, cornerPiece);
        }

        // It must be two glass connections on a corner

        if (connectW && connectS)
            rot = GlassRotation.S;
        else if (connectS && connectE)
            rot = GlassRotation.E;
        else if (connectN && connectW)
            rot = GlassRotation.W;

        return getModel(state, 2, rot, plateD, false, false, plateU, 0);
    }

    private BlockState getModel(BlockState state, int model, GlassRotation rot, boolean plateD, boolean plateL,
        boolean plateR, boolean plateU, int cornerPiece)
    {
        BlockState selected = this.selectModel(state, model, rot, plateD, plateL, plateR, plateU, cornerPiece);
        if (model != 1)
        {
            return selected;
        }

        boolean eastWest = rot == GlassRotation.E || rot == GlassRotation.W;
        Direction.Axis normal = eastWest ? Direction.Axis.Z : Direction.Axis.X;
        int required = frameBit(Direction.DOWN, plateD) | frameBit(Direction.UP, plateU)
            | frameBit(eastWest ? Direction.WEST : Direction.SOUTH, plateL)
            | frameBit(eastWest ? Direction.EAST : Direction.NORTH, plateR);
        GlassRotation preferred = selected.getValue(ROTATION);
        int frames = switch (selected.getValue(MODEL))
        {
            case STANDARD_S1, STANDARD_S1B, STANDARD_S1BB -> frameBit(Direction.DOWN, true);
            case STANDARD_S2, STANDARD_S2B -> frameBit(Direction.DOWN, true) | frameBit(Direction.NORTH, true);
            case STANDARD_S2A -> frameBit(Direction.DOWN, true) | frameBit(Direction.UP, true);
            case STANDARD_S3 -> frameBit(Direction.DOWN, true) | frameBit(Direction.UP, true) | frameBit(Direction.NORTH, true);
            case STANDARD_S4 -> frameBit(Direction.DOWN, true) | frameBit(Direction.UP, true)
                | frameBit(Direction.NORTH, true) | frameBit(Direction.SOUTH, true);
            default -> 0;
        };

        // The model files are authored in the YZ plane. Match the rotated frame edges to the world-space openings.
        if (preferred.matchesFrame(normal, frames, required))
        {
            return selected;
        }
        for (GlassRotation candidate : GlassRotation.values())
        {
            if (candidate.matchesFrame(normal, frames, required))
            {
                return selected.setValue(ROTATION, candidate);
            }
        }
        return selected;
    }

    private static int frameBit(Direction side, boolean present)
    {
        return present ? 1 << side.ordinal() : 0;
    }

    private BlockState selectModel(BlockState state, int model, GlassRotation rot, boolean plateD, boolean plateL, boolean plateR, boolean plateU, int cornerPiece)
    {
        int x = 0;
        int y = rot.ordinal();
        if (y % 2 == 1)
            y = y ^ 2;
        int solids = (plateD ? 1 : 0) + (plateU ? 1 : 0) + (plateR ? 1 : 0) + (plateL ? 1 : 0);
        switch (model)
        {
            case 1:
                if (solids == 4)
                    return state.setValue(MODEL, GlassModel.STANDARD_S4).setValue(ROTATION, rot.get(y, 0));

                if (solids == 3)
                {
                    if (!plateD)
                        x = (y % 2 == 1) ? 3 : 1;
                    else if (!plateR)
                    {
                        x = 2;
                        y = y ^ 2;
                    } else if (!plateU)
                        x = (y % 2 == 1) ? 1 : 3;
                    return state.setValue(MODEL, GlassModel.STANDARD_S3).setValue(ROTATION, rot.get(y, x));
                }

                if (plateD && plateU)
                    return state.setValue(MODEL, GlassModel.STANDARD_S2A).setValue(ROTATION, rot.get(y, 0));

                if (plateL && plateR)
                    return state.setValue(MODEL, GlassModel.STANDARD_S2A).setValue(ROTATION, rot.get(y, 1));

                if (plateD && (plateR || plateL))
                {
                    return state.setValue(MODEL, cornerPiece > 0 ? GlassModel.STANDARD_S2B : GlassModel.STANDARD_S2).setValue(ROTATION, rot.get(plateL ? (y ^ 2) : y, 0));
                }

                if (plateU && (plateR || plateL))
                {
                    return state.setValue(MODEL, cornerPiece > 0 ? GlassModel.STANDARD_S2B : GlassModel.STANDARD_S2).setValue(ROTATION, rot.get(plateL ? (y ^ 2) : y, 2));
                }

                if (plateU || plateD)
                    return state.setValue(MODEL, getCornerModel(cornerPiece)).setValue(ROTATION, rot.get(y, (plateU || cornerPiece > 4) ? 2 : 0));

                if (plateR || plateL)
                    return state.setValue(MODEL, getCornerModel(cornerPiece)).setValue(ROTATION, rot.get(plateL ? (y ^ 2) : y, 1 + (cornerPiece > 4 ? 2 : 0)));

                return state.setValue(MODEL, GlassModel.STANDARD_PANE).setValue(ROTATION, rot.get(y, 0));
            case 2:
                if (plateU && plateD)
                    return state.setValue(MODEL, GlassModel.CORNER_S2).setValue(ROTATION, rot.get(y, 0));
                if (plateD)
                    return state.setValue(MODEL, GlassModel.CORNER_S).setValue(ROTATION, rot.get(y, 0));
                if (plateU)
                    return state.setValue(MODEL, GlassModel.CORNER_S).setValue(ROTATION, rot.get((y + 3) % 4, 2));

                return state.setValue(MODEL, GlassModel.CORNER).setValue(ROTATION, rot.get(y, 0));
            case 3:
                if (plateD && plateU)
                    return state.setValue(MODEL, GlassModel.T_JUNCTION_S2).setValue(ROTATION, rot.get(y, 0));
                if (plateD)
                    return state.setValue(MODEL, GlassModel.T_JUNCTION_S).setValue(ROTATION, rot.get(y, 0));
                if (plateU)
                    return state.setValue(MODEL, GlassModel.T_JUNCTION_S).setValue(ROTATION, rot.get(y ^ 2, 2));

                return state.setValue(MODEL, GlassModel.T_JUNCTION).setValue(ROTATION, rot.get(y, x));
            case 4:
                if (plateD && plateU)
                    return state.setValue(MODEL, GlassModel.CROSSROADS_S2).setValue(ROTATION, rot.get(y, 0));
                if (plateD)
                    return state.setValue(MODEL, GlassModel.CROSSROADS_S).setValue(ROTATION, rot.get(y, 0));
                if (plateU)
                    return state.setValue(MODEL, GlassModel.CROSSROADS_S).setValue(ROTATION, rot.get(y ^ 2, 2));
            default:
                return state.setValue(MODEL, GlassModel.CROSSROADS).setValue(ROTATION, rot.get(y, x));
        }
    }

    private GlassModel getCornerModel(int cornerPiece)
    {
        if ((cornerPiece & 2) == 2)
            return GlassModel.STANDARD_S1BB;
        return cornerPiece > 0 ? GlassModel.STANDARD_S1B : GlassModel.STANDARD_S1;
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        return this.defaultBlockState();
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return 0;
    }

    @Override
    public int setColor(int newColor, Player p, LogicalSide side)
    {
        if (newColor >= 0 && this.color != newColor)
        {
            this.color = newColor;
            return 1;
        }
        return 0;
    }

    public void resetColor()
    {
        this.color = this.frame.defaultColor;
    }

    public static void updateGlassColors(int color1, int color2, int color3)
    {
        int changes = 0;
        changes += GCBlocks.spaceGlassVanilla.setColor(color1, null, LogicalSide.CLIENT);
        changes += GCBlocks.spaceGlassClear.setColor(color2, null, LogicalSide.CLIENT);
        changes += GCBlocks.spaceGlassStrong.setColor(color3, null, LogicalSide.CLIENT);

        if (changes > 0)
            BlockSpaceGlass.updateClientRender();
    }

    public static void updateClientRender()
    {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null)
        {
            minecraft.levelRenderer.invalidateCompiledGeometry(minecraft.level, minecraft.options,
                minecraft.gameRenderer.mainCamera(), minecraft.getBlockColors());
        }
    }

    @Override
    public String getShiftDescription(int meta)
    {
        switch (this.type)
        {
            case CLEAR:
                return GCCoreUtil.translate("tile.space_glass.clear.description");
            case VANILLA:
                return GCCoreUtil.translate("tile.space_glass.description");
            case STRONG:
            default:
                return GCCoreUtil.translate("tile.space_glass.strong.description");
        }

    }

    @Override
    public boolean showDescription(int meta)
    {
        return true;
    }

    public enum GlassModel implements StringRepresentable
    {

        STANDARD_PANE("standard"),
        CORNER("corner"),
        T_JUNCTION("joint"),
        CROSSROADS("joinx"),
        STANDARD_S1("standards1"),
        STANDARD_S1B("standards1b"),
        STANDARD_S1BB("standards1bb"),
        STANDARD_S2("standards2"),
        STANDARD_S2A("standards2a"),
        STANDARD_S2B("standards2b"),
        STANDARD_S3("standards3"),
        STANDARD_S4("standards4"),
        CORNER_S("corner_s"),
        CORNER_S2("corner_s2"),
        T_JUNCTION_S("joint_s"),
        T_JUNCTION_S2("joint_s2"),
        CROSSROADS_S("joinx_s"),
        CROSSROADS_S2("joinx_s2");

        private final String name;

        private GlassModel(String name)
        {
            this.name = name;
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

    public enum GlassRotation implements StringRepresentable
    {

        N("0"), E("y"), S("yy"), W("yyy"), UN("u"), UE("uyyy"), US("uyy"), UW("uy"), UUN("uuyy"), UUE("uuyyy"), UUS("uu"), UUW("uuy"), DN("d"), DE("dy"), DS("dyy"), DW("dyyy");

        private final String name;

        private final OctahedralGroup transformation;

        private GlassRotation(String name)
        {
            this.name = name;
            int prefix = name.startsWith("uu") ? 2 : name.startsWith("u") || name.startsWith("d") ? 1 : 0;
            Quadrant pitch = name.startsWith("d") ? Quadrant.R270 : Quadrant.values()[prefix];
            int yaw = name.equals("0") ? 0 : name.length() - prefix;
            this.transformation = Quadrant.fromXYZAngles(pitch, Quadrant.values()[yaw], Quadrant.R0);
        }

        private boolean matchesFrame(Direction.Axis normal, int frames, int required)
        {
            if (this.transformation.rotate(Direction.EAST).getAxis() != normal)
            {
                return false;
            }
            int rotated = 0;
            for (Direction side : Direction.values())
            {
                if ((frames & frameBit(side, true)) != 0)
                {
                    rotated |= frameBit(this.transformation.rotate(side), true);
                }
            }
            return rotated == required;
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

        private static GlassRotation get(int i)
        {
            return GlassRotation.values()[i];
        }

        private static GlassRotation get(int y, int x)
        {
            int i = y + x * 4;
            return GlassRotation.values()[i];
        }
    }

    public enum GlassFrame implements StringRepresentable
    {

        PLAIN("plain", 0xfafaf7), TIN_DECO("tin_deco", 0xFFFFFF);
        // TODO - more frame textures can be added in future - maybe only on
        // Asteroids?

        private final String name;
        private final int defaultColor;

        private GlassFrame(String name, int color)
        {
            this.name = name;
            this.defaultColor = color;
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

        public int getDefaultColor()
        {
            return this.defaultColor;
        }
    }

    public enum GlassType implements StringRepresentable
    {

        VANILLA("vanilla"), CLEAR("clear"), STRONG("strong");

        private final String name;

        private GlassType(String name)
        {
            this.name = name;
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
