/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import java.util.List;
import java.util.Random;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class StructureComponentVillageWell extends StructureComponentVillage
{


    public StructureComponentVillageWell()
    {
    }

    public StructureComponentVillageWell(StructureComponentVillageStartPiece par1ComponentVillageStartPiece, int par2, Random par3Random, int par4, int par5)
    {
        super(par1ComponentVillageStartPiece, par2);
        this.setCoordBaseMode(Direction.from3DDataValue(par3Random.nextInt(4)));

        switch (this.getCoordBaseMode().get2DDataValue())
        {
            case 0:
            case 2:
                this.boundingBox = new BoundingBox(par4, 64, par5, par4 + 6 - 1, 78, par5 + 6 - 1);
                break;
            default:
                this.boundingBox = new BoundingBox(par4, 64, par5, par4 + 6 - 1, 78, par5 + 6 - 1);
        }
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

    @Override
    public void buildComponent(StructureLayoutPiece par1StructureComponent, List<StructureLayoutPiece> par2List, Random par3Random)
    {
        StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.minX() - 1,
            this.boundingBox.maxY() - 4, this.boundingBox.minZ() + 1, Direction.from2DDataValue(1), this.getComponentType());
        StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.maxX() + 1,
            this.boundingBox.maxY() - 4, this.boundingBox.minZ() + 1, Direction.from2DDataValue(3), this.getComponentType());
        StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.minX() + 1,
            this.boundingBox.maxY() - 4, this.boundingBox.minZ() - 1, Direction.from2DDataValue(2), this.getComponentType());
        StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.minX() + 1,
            this.boundingBox.maxY() - 4, this.boundingBox.maxZ() + 1, Direction.from2DDataValue(0), this.getComponentType());
    }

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

            this.boundingBox.move(0, this.averageGroundLevel - this.boundingBox.maxY() + 3, 0);
        }

        this.fillWithBlocks(par1World, par3StructureBoundingBox, 1, 0, 1, 4, 12, 4, LegacyBlockMetadata.stateFor(GCBlocks.basicBlock, 4), Blocks.WATER.defaultBlockState(), false);
        this.setBlockState(par1World, Blocks.AIR.defaultBlockState(), 2, 12, 2, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.AIR.defaultBlockState(), 3, 12, 2, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.AIR.defaultBlockState(), 2, 12, 3, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.AIR.defaultBlockState(), 3, 12, 3, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.DARK_OAK_FENCE.defaultBlockState(), 1, 13, 1, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.DARK_OAK_FENCE.defaultBlockState(), 1, 14, 1, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.DARK_OAK_FENCE.defaultBlockState(), 4, 13, 1, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.DARK_OAK_FENCE.defaultBlockState(), 4, 14, 1, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.DARK_OAK_FENCE.defaultBlockState(), 1, 13, 4, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.DARK_OAK_FENCE.defaultBlockState(), 1, 14, 4, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.DARK_OAK_FENCE.defaultBlockState(), 4, 13, 4, par3StructureBoundingBox);
        this.setBlockState(par1World, Blocks.DARK_OAK_FENCE.defaultBlockState(), 4, 14, 4, par3StructureBoundingBox);
        this.fillWithBlocks(par1World, par3StructureBoundingBox, 1, 15, 1, 4, 15, 4, LegacyBlockMetadata.stateFor(GCBlocks.basicBlock, 4), LegacyBlockMetadata.stateFor(GCBlocks.basicBlock, 4), false);

        for (int var4 = 0; var4 <= 5; ++var4)
        {
            for (int var5 = 0; var5 <= 5; ++var5)
            {
                if (var5 == 0 || var5 == 5 || var4 == 0 || var4 == 5)
                {
                    this.setBlockState(par1World, Blocks.SPRUCE_PLANKS.defaultBlockState(), var5, 11, var4, par3StructureBoundingBox);
                    this.clearCurrentPositionBlocksUpwards(par1World, var5, 12, var4, par3StructureBoundingBox);
                }
            }
        }
        return true;
    }
}
