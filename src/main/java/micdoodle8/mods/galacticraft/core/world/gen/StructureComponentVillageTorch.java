/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.List;
import java.util.Random;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockGlowstoneTorch;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class StructureComponentVillageTorch extends StructureComponentVillage
{


    public StructureComponentVillageTorch()
    {
    }

    public StructureComponentVillageTorch(StructureComponentVillageStartPiece par1ComponentVillageStartPiece, int par2, Random par3Random, BoundingBox par4StructureBoundingBox, Direction par5)
    {
        super(par1ComponentVillageStartPiece, par2);
        this.setCoordBaseMode(par5);
        this.boundingBox = par4StructureBoundingBox;
    }

    @Override
    protected void writeStructureToNBT(CompoundTag nbt)
    {
        super.writeStructureToNBT(nbt);

        nbt.putInt("AvgGroundLevel", this.averageGroundLevel);
    }

    @Override
    protected void readStructureFromNBT(CompoundTag nbt, StructureTemplateManager manager)
    {
        super.readStructureFromNBT(nbt, manager);

        this.averageGroundLevel = nbt.getIntOr("AvgGroundLevel", 0);
    }

    public static BoundingBox func_74904_a(StructureComponentVillageStartPiece par0ComponentVillageStartPiece, List<StructureLayoutPiece> par1List, Random par2Random, int par3, int par4, int par5, Direction par6)
    {
        final BoundingBox var7 = BoundingBox.orientBox(par3, par4, par5, 0, 0, 0, 3, 4, 2, par6);
        return StructureLayoutPiece.findIntersecting(par1List, var7) != null ? null : var7;
    }

    /**
     * second Part of Structure generating, this for example places Spiderwebs,
     * Mob Spawners, it closes Mineshafts at the end, it adds Fences...
     */
    @Override
    public boolean addComponentParts(ServerLevelAccessor par1World, Random par2Random, BoundingBox par3StructureBoundingBox)
    {
        if (this.averageGroundLevel < 0)
        {
            this.averageGroundLevel = this.getAverageGroundLevel(par1World, par3StructureBoundingBox);

            if (this.averageGroundLevel < 0)
            {
                return true;
            }

            this.boundingBox.move(0, this.averageGroundLevel - this.boundingBox.maxY() + 4 - 1, 0);
        }

        this.fillWithBlocks(par1World, par3StructureBoundingBox, 0, 0, 0, 2, 3, 1, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
        this.setBlockState(par1World, Blocks.DARK_OAK_FENCE.defaultBlockState(), 1, 0, 0, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.DARK_OAK_FENCE.defaultBlockState(), 1, 1, 0, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.DARK_OAK_FENCE.defaultBlockState(), 1, 2, 0, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.WOOL.black().defaultBlockState(), 1, 3, 0, par3StructureBoundingBox);
        boolean flag = this.getCoordBaseMode() == Direction.EAST || this.getCoordBaseMode() == Direction.NORTH;
        this.setBlockState(par1World, GCBlocks.glowstoneTorch.defaultBlockState().setValue(BlockGlowstoneTorch.FACING, this.getCoordBaseMode().getClockWise()), flag ? 2 : 0, 3, 0,
            par3StructureBoundingBox);
        this.setBlockState(par1World, GCBlocks.glowstoneTorch.defaultBlockState().setValue(BlockGlowstoneTorch.FACING, this.getCoordBaseMode()), 1, 3, 1, par3StructureBoundingBox);
        this.setBlockState(par1World, GCBlocks.glowstoneTorch.defaultBlockState().setValue(BlockGlowstoneTorch.FACING, this.getCoordBaseMode().getCounterClockWise()), flag ? 0 : 2, 3, 0,
            par3StructureBoundingBox);
        this.setBlockState(par1World, GCBlocks.glowstoneTorch.defaultBlockState().setValue(BlockGlowstoneTorch.FACING, this.getCoordBaseMode().getOpposite()), 1, 3, -1, par3StructureBoundingBox);
        return true;
    }
}
