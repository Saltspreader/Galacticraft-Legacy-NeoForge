/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.StateDefinition;
import java.util.HashMap;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;


import micdoodle8.mods.galacticraft.api.block.IOxygenReliantBlock;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;

public class BlockUnlitTorch extends BlockTorchBase implements IOxygenReliantBlock
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this.litVersion, 1, 0);
    }


    public boolean lit;
    public Block litVersion;
    public Block unlitVersion;
    public Block fallback;
    public static HashMap<Block, Block> registeredTorches = new HashMap<>();

    public BlockUnlitTorch(boolean lit, String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.NONE).strength(0.0F, 0.0F).sound(SoundType.WOOD).randomTicks().noCollision().lightLevel(state -> lit ? 14 : 3));
        this.lit = lit;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
    }

    public static void register(BlockUnlitTorch unlittorch, BlockUnlitTorch littorch, Block vanillatorch)
    {
        littorch.litVersion = littorch;
        littorch.unlitVersion = unlittorch;
        littorch.fallback = vanillatorch;
        unlittorch.litVersion = littorch;
        unlittorch.unlitVersion = unlittorch;
        unlittorch.fallback = vanillatorch;
        registeredTorches.put(littorch, vanillatorch);
        GCBlocks.itemChanges.put(unlittorch, littorch);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockGetter worldIn, BlockPos pos, CollisionContext context)
    {
        return Shapes.empty();
    }

    public static void registerPlayerUpdates()
    {
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player)
            {
                boolean lowOxygen = OxygenUtil.noAtmosphericCombustion(player.level());
                for (InteractionHand hand : InteractionHand.values())
                {
                    ItemStack held = player.getItemInHand(hand);
                    if (held.isEmpty())
                    {
                        continue;
                    }
                    for (var entry : registeredTorches.entrySet())
                    {
                        if (!(entry.getKey() instanceof BlockUnlitTorch torch) || torch.unlitVersion == null)
                        {
                            continue;
                        }
                        Item spaceTorch = torch.asItem();
                        Item ordinaryTorch = entry.getValue().asItem();
                        Item unlitTorch = torch.unlitVersion.asItem();
                        if (held.is(lowOxygen ? ordinaryTorch : spaceTorch) || held.is(unlitTorch))
                        {
                            player.setItemInHand(hand, held.transmuteCopy(lowOxygen ? spaceTorch : ordinaryTorch));
                            break;
                        }
                    }
                }
            }
        });
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
    {
        this.checkPlacementAndOxygen(level, pos, state);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel worldIn, BlockPos pos, RandomSource rand)
    {
        this.checkPlacementAndOxygen(worldIn, pos, state);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston)
    {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && !oldState.is(this))
        {
            this.checkPlacementAndOxygen(level, pos, state);
        }
    }

    private void checkPlacementAndOxygen(Level worldIn, BlockPos pos, BlockState state)
    {
        if (this.checkForDrop(worldIn, pos, state))
        {
            this.checkOxygen(worldIn, pos, state);
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, Orientation orientation, boolean movedByPiston)
    {
        if (!worldIn.isClientSide())
        {
            this.checkPlacementAndOxygen(worldIn, pos, state);
        }
    }

    private void checkOxygen(Level world, BlockPos pos, BlockState state)
    {
        if (this.fallback == null)
        {
            return;
        }
        Direction facing = state.getValue(FACING);
        if (OxygenUtil.noAtmosphericCombustion(world))
        {
            this.setLit(world, pos, state, OxygenUtil.checkTorchHasOxygen(world, pos));
        }
        else if (this.fallback == Blocks.TORCH)
        {
            BlockState replacement = facing == Direction.UP ? Blocks.TORCH.defaultBlockState()
                : Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, facing);
            world.setBlock(pos, replacement, Block.UPDATE_CLIENTS);
        }
        else
        {
            BlockState replacement = this.fallback.defaultBlockState();
            if (replacement.hasProperty(FACING))
            {
                replacement = replacement.setValue(FACING, facing);
            }
            world.setBlock(pos, replacement, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand)
    {
        Direction enumfacing = stateIn.getValue(FACING);
        double d0 = (double) pos.getX() + 0.5D;
        double d1 = (double) pos.getY() + 0.7D;
        double d2 = (double) pos.getZ() + 0.5D;
        double d3 = 0.22D;
        double d4 = 0.27D;

        if (enumfacing.getAxis().isHorizontal())
        {
            Direction enumfacing1 = enumfacing.getOpposite();
            worldIn.addParticle(ParticleTypes.SMOKE, d0 + d4 * (double) enumfacing1.getStepX(), d1 + d3, d2 + d4 * (double) enumfacing1.getStepZ(), 0.0D, 0.0D, 0.0D);
            if (this.lit)
            {
                worldIn.addParticle(ParticleTypes.FLAME, d0 + d4 * (double) enumfacing1.getStepX(), d1 + d3, d2 + d4 * (double) enumfacing1.getStepZ(), 0.0D, 0.0D, 0.0D);
            }
        } else
        {
            worldIn.addParticle(ParticleTypes.SMOKE, d0, d1, d2, 0.0D, 0.0D, 0.0D);
            if (this.lit)
            {
                worldIn.addParticle(ParticleTypes.FLAME, d0, d1, d2, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public void onOxygenRemoved(Level world, BlockPos pos, BlockState state)
    {
        this.setLit(world, pos, state, false);
    }

    @Override
    public void onOxygenAdded(Level world, BlockPos pos, BlockState state)
    {
        this.setLit(world, pos, state, true);
    }

    private void setLit(Level world, BlockPos pos, BlockState state, boolean lit)
    {
        Block replacement = lit ? this.litVersion : this.unlitVersion;
        if (!world.isClientSide() && replacement != null && !state.is(replacement))
        {
            world.setBlock(pos, replacement.defaultBlockState().setValue(FACING, state.getValue(FACING)), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING);
    }

}
