/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.blocks;

import net.minecraft.util.RandomSource;
import micdoodle8.mods.galacticraft.api.block.IBlockFaceSupport;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySludgeling;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;

public class BlockSludge extends LiquidBlock
{
    public BlockSludge(FlowingFluid fluid, Properties properties)
    {
        super(fluid, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean intersecting)
    {
        super.entityInside(state, level, pos, entity, effects, intersecting);
        if (level instanceof ServerLevel server && intersecting && server.getDifficulty() != Difficulty.PEACEFUL
            && !(entity instanceof EntitySludgeling) && !(entity instanceof Player player && player.getAbilities().flying))
        {
            AABB area = new AABB(pos).inflate(5);
            if (server.getEntitiesOfClass(EntitySludgeling.class, area).size() < 3)
            {
                EntitySludgeling sludgeling = new EntitySludgeling(server);
                sludgeling.setPos(pos.getX() + server.getRandom().nextInt(5) - 2, pos.getY(), pos.getZ() + server.getRandom().nextInt(5) - 2);
                server.addFreshEntity(sludgeling);
            }
        }
    }

    @Override
    public void animateTick(BlockState stateIn, Level worldIn, BlockPos pos, RandomSource rand)
    {
        super.animateTick(stateIn, worldIn, pos, rand);

        if (rand.nextInt(1200) == 0)
        {
            worldIn.playLocalSound(pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, rand.nextFloat() * 0.25F + 0.75F,
                0.00001F + rand.nextFloat() * 0.5F, false);
        }
        if (rand.nextInt(10) == 0)
        {
            BlockPos below = pos.below();
            BlockState state = worldIn.getBlockState(below);
            if (IBlockFaceSupport.isSturdy(state, worldIn, below, Direction.UP) && !worldIn.getBlockState(pos.below(2)).isSolid())
            {
                GalacticraftPlanets.spawnParticle("bacterialDrip", new Vector3(pos.getX() + rand.nextFloat(), pos.getY() - 1.05D, pos.getZ() + rand.nextFloat()), new Vector3(0, 0, 0));
            }
        }
    }
}
