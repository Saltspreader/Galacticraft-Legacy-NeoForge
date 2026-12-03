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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import micdoodle8.mods.galacticraft.core.util.GCMath;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class StructureComponentVillageField2 extends StructureComponentVillage
{


    private Block cropTypeA;
    private Block cropTypeB;
    private Block cropTypeC;
    private Block cropTypeD;

    public StructureComponentVillageField2()
    {
    }

    public StructureComponentVillageField2(StructureComponentVillageStartPiece par1ComponentVillageStartPiece, int par2, Random par3Random, BoundingBox par4StructureBoundingBox, Direction par5)
    {
        super(par1ComponentVillageStartPiece, par2);
        this.setCoordBaseMode(par5);
        this.boundingBox = par4StructureBoundingBox;
        this.cropTypeA = this.getRandomCrop(par3Random);
        this.cropTypeB = this.getRandomCrop(par3Random);
        this.cropTypeC = this.getRandomCrop(par3Random);
        this.cropTypeD = this.getRandomCrop(par3Random);
    }

    @Override
    protected void writeStructureToNBT(CompoundTag nbt)
    {
        super.writeStructureToNBT(nbt);

        nbt.putInt("AvgGroundLevel", this.averageGroundLevel);
        nbt.putString("CropTypeA", BuiltInRegistries.BLOCK.getKey(this.cropTypeA).toString());
        nbt.putString("CropTypeB", BuiltInRegistries.BLOCK.getKey(this.cropTypeB).toString());
        nbt.putString("CropTypeC", BuiltInRegistries.BLOCK.getKey(this.cropTypeC).toString());
        nbt.putString("CropTypeD", BuiltInRegistries.BLOCK.getKey(this.cropTypeD).toString());
    }

    @Override
    protected void readStructureFromNBT(CompoundTag nbt, StructureTemplateManager manager)
    {
        super.readStructureFromNBT(nbt, manager);

        this.averageGroundLevel = nbt.getIntOr("AvgGroundLevel", 0);
        this.cropTypeA = readCrop(nbt, "CropTypeA");
        this.cropTypeB = readCrop(nbt, "CropTypeB");
        this.cropTypeC = readCrop(nbt, "CropTypeC");
        this.cropTypeD = readCrop(nbt, "CropTypeD");
    }

    private static Block readCrop(CompoundTag tag, String key)
    {
        return tag.getString(key)
            .map(Identifier::tryParse)
            .flatMap(BuiltInRegistries.BLOCK::getOptional)
            .filter(CropBlock.class::isInstance)
            .orElseGet(() -> switch (tag.getIntOr(key, 59))
            {
                case 141 -> Blocks.CARROTS;
                case 142 -> Blocks.POTATOES;
                default -> Blocks.WHEAT;
            });
    }

    private Block getRandomCrop(Random par1Random)
    {
        switch (par1Random.nextInt(5))
        {
            case 0:
                return Blocks.CARROTS;
            case 1:
                return Blocks.POTATOES;
            default:
                return Blocks.WHEAT;
        }
    }

    public static StructureComponentVillageField2 func_74900_a(StructureComponentVillageStartPiece par0ComponentVillageStartPiece, List<StructureLayoutPiece> par1List, Random par2Random, int par3, int par4, int par5, Direction par6, int par7)
    {
        final BoundingBox structureboundingbox = BoundingBox.orientBox(par3, par4, par5, 0, 0, 0, 13, 4, 9, par6);
        return StructureComponentVillage.canVillageGoDeeper(structureboundingbox) && StructureLayoutPiece.findIntersecting(par1List, structureboundingbox) == null
            ? new StructureComponentVillageField2(par0ComponentVillageStartPiece, par7, par2Random, structureboundingbox, par6) : null;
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

        this.fillWithBlocks(par1World, par3StructureBoundingBox, 0, 1, 0, 12, 4, 8, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), false);
        this.fillWithBlocks(par1World, par3StructureBoundingBox, 1, 0, 1, 2, 0, 7, Blocks.FARMLAND.defaultBlockState(), Blocks.FARMLAND.defaultBlockState(), false);
        this.fillWithBlocks(par1World, par3StructureBoundingBox, 4, 0, 1, 5, 0, 7, Blocks.FARMLAND.defaultBlockState(), Blocks.FARMLAND.defaultBlockState(), false);
        this.fillWithBlocks(par1World, par3StructureBoundingBox, 7, 0, 1, 8, 0, 7, Blocks.FARMLAND.defaultBlockState(), Blocks.FARMLAND.defaultBlockState(), false);
        this.fillWithBlocks(par1World, par3StructureBoundingBox, 10, 0, 1, 11, 0, 7, Blocks.FARMLAND.defaultBlockState(), Blocks.FARMLAND.defaultBlockState(), false);
        this.fillWithBlocks(par1World, par3StructureBoundingBox, 0, 0, 0, 0, 0, 8, Blocks.OAK_LOG.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState(), false);
        this.fillWithBlocks(par1World, par3StructureBoundingBox, 6, 0, 0, 6, 0, 8, Blocks.OAK_LOG.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState(), false);
        this.fillWithBlocks(par1World, par3StructureBoundingBox, 12, 0, 0, 12, 0, 8, Blocks.OAK_LOG.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState(), false);
        this.fillWithBlocks(par1World, par3StructureBoundingBox, 1, 0, 0, 11, 0, 0, Blocks.OAK_LOG.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState(), false);
        this.fillWithBlocks(par1World, par3StructureBoundingBox, 1, 0, 8, 11, 0, 8, Blocks.OAK_LOG.defaultBlockState(), Blocks.OAK_LOG.defaultBlockState(), false);
        this.fillWithBlocks(par1World, par3StructureBoundingBox, 3, 0, 1, 3, 0, 7, Blocks.WATER.defaultBlockState(), Blocks.WATER.defaultBlockState(), false);
        this.fillWithBlocks(par1World, par3StructureBoundingBox, 9, 0, 1, 9, 0, 7, Blocks.WATER.defaultBlockState(), Blocks.WATER.defaultBlockState(), false);
        int i;

        for (i = 1; i <= 7; ++i)
        {
            this.setBlockState(par1World, LegacyBlockMetadata.stateFor(this.cropTypeA, GCMath.randomInclusive(par2Random, 2, 7)), 1, 1, i, par3StructureBoundingBox);
            this.setBlockState(par1World, LegacyBlockMetadata.stateFor(this.cropTypeA, GCMath.randomInclusive(par2Random, 2, 7)), 2, 1, i, par3StructureBoundingBox);
            this.setBlockState(par1World, LegacyBlockMetadata.stateFor(this.cropTypeB, GCMath.randomInclusive(par2Random, 2, 7)), 4, 1, i, par3StructureBoundingBox);
            this.setBlockState(par1World, LegacyBlockMetadata.stateFor(this.cropTypeB, GCMath.randomInclusive(par2Random, 2, 7)), 5, 1, i, par3StructureBoundingBox);
            this.setBlockState(par1World, LegacyBlockMetadata.stateFor(this.cropTypeC, GCMath.randomInclusive(par2Random, 2, 7)), 7, 1, i, par3StructureBoundingBox);
            this.setBlockState(par1World, LegacyBlockMetadata.stateFor(this.cropTypeC, GCMath.randomInclusive(par2Random, 2, 7)), 8, 1, i, par3StructureBoundingBox);
            this.setBlockState(par1World, LegacyBlockMetadata.stateFor(this.cropTypeD, GCMath.randomInclusive(par2Random, 2, 7)), 10, 1, i, par3StructureBoundingBox);
            this.setBlockState(par1World, LegacyBlockMetadata.stateFor(this.cropTypeD, GCMath.randomInclusive(par2Random, 2, 7)), 11, 1, i, par3StructureBoundingBox);
        }

        for (i = 0; i < 9; ++i)
        {
            for (int j = 0; j < 13; ++j)
            {
                this.clearCurrentPositionBlocksUpwards(par1World, j, 4, i, par3StructureBoundingBox);
                this.replaceAirAndLiquidDownwards(par1World, Blocks.DIRT.defaultBlockState(), j, -1, i, par3StructureBoundingBox);
            }
        }

        return true;
    }
}
