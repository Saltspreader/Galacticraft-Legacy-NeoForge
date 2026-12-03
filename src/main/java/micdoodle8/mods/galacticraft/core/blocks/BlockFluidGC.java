/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import net.minecraft.world.item.ItemStack;
import micdoodle8.mods.galacticraft.api.block.IBlockFaceSupport;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public class BlockFluidGC extends LiquidBlock
{
    private final boolean fuel;

    public BlockFluidGC(FlowingFluid fluid, boolean fuel, Properties properties)
    {
        super(fluid, properties);
        this.fuel = fuel;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit)
    {
        if (!this.fuel && player instanceof LocalPlayer localPlayer && ClientProxyCore.playerClientHandler != null)
        {
            ClientProxyCore.playerClientHandler.onBuild(7, localPlayer);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face)
    {
        return 100;
    }

    @Override
    public boolean onCaughtFire(BlockState state, Level level, BlockPos pos, @Nullable Direction face, @Nullable LivingEntity igniter, ItemStack ignitionItem)
    {
        if (this.fuel && level instanceof ServerLevel server)
        {
            server.removeBlock(pos, false);
            server.explode(igniter, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6.0F, Level.ExplosionInteraction.BLOCK);
        }
        return true;
    }

    @Override
    public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand)
    {
        super.animateTick(stateIn, worldIn, pos, rand);

        if (!this.fuel && rand.nextInt(1200) == 0)
        {
            worldIn.playLocalSound(pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, rand.nextFloat() * 0.25F + 0.75F,
                0.00001F + rand.nextFloat() * 0.5F, false);
        }
        if (!this.fuel && rand.nextInt(10) == 0)
        {
            BlockPos below = pos.below();
            BlockState state = worldIn.getBlockState(below);
            if (IBlockFaceSupport.isSturdy(state, worldIn, below, Direction.UP) && !worldIn.getBlockState(pos.below(2)).isSolid())
            {
                GalacticraftCore.proxy.spawnParticle("oilDrip", new Vector3(pos.getX() + rand.nextFloat(), pos.getY() - 1.05D, pos.getZ() + rand.nextFloat()), new Vector3(0, 0, 0), new Object[]
                {});
            }
        }
    }

}
