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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import micdoodle8.mods.galacticraft.core.util.GCMath;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class StructureComponentVillagePathGen extends StructureComponentVillageRoadPiece
{

    private int roadLength;

    public StructureComponentVillagePathGen()
    {
    }

    public StructureComponentVillagePathGen(StructureComponentVillageStartPiece par1ComponentVillageStartPiece, int par2, Random par3Random, BoundingBox par4StructureBoundingBox, Direction par5)
    {
        super(par1ComponentVillageStartPiece, par2);
        this.setCoordBaseMode(par5);
        this.boundingBox = par4StructureBoundingBox;
        this.roadLength = Math.max(par4StructureBoundingBox.getXSpan(), par4StructureBoundingBox.getZSpan());
    }

    @Override
    protected void writeStructureToNBT(CompoundTag nbt)
    {
        super.writeStructureToNBT(nbt);

        nbt.putInt("AvgGroundLevel", this.roadLength);
    }

    @Override
    protected void readStructureFromNBT(CompoundTag nbt, StructureTemplateManager manager)
    {
        super.readStructureFromNBT(nbt, manager);

        this.roadLength = nbt.getIntOr("AvgGroundLevel", 0);
    }

    @Override
    public void buildComponent(StructureLayoutPiece par1StructureComponent, List<StructureLayoutPiece> par2List, Random par3Random)
    {
        boolean var4 = false;
        int var5;
        StructureLayoutPiece var6;

        for (var5 = par3Random.nextInt(5); var5 < this.roadLength - 8; var5 += 2 + par3Random.nextInt(5))
        {
            var6 = this.getNextComponentNN((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, 0, var5);

            if (var6 != null)
            {
                var5 += Math.max(var6.getBoundingBox().getXSpan(), var6.getBoundingBox().getZSpan());
                var4 = true;
            }
        }

        for (var5 = par3Random.nextInt(5); var5 < this.roadLength - 8; var5 += 2 + par3Random.nextInt(5))
        {
            var6 = this.getNextComponentPP((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, 0, var5);

            if (var6 != null)
            {
                var5 += Math.max(var6.getBoundingBox().getXSpan(), var6.getBoundingBox().getZSpan());
                var4 = true;
            }
        }

        if (var4 && par3Random.nextInt(3) > 0)
        {
            switch (this.getCoordBaseMode().get2DDataValue())
            {
                case 0:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.minX() - 1,
                        this.boundingBox.minY(), this.boundingBox.maxZ() - 2, Direction.from2DDataValue(1), this.getComponentType());
                    break;
                case 1:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.minX(),
                        this.boundingBox.minY(), this.boundingBox.minZ() - 1, Direction.from2DDataValue(2), this.getComponentType());
                    break;
                case 2:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.minX() - 1,
                        this.boundingBox.minY(), this.boundingBox.minZ(), Direction.from2DDataValue(1), this.getComponentType());
                    break;
                case 3:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.maxX() - 2,
                        this.boundingBox.minY(), this.boundingBox.minZ() - 1, Direction.from2DDataValue(2), this.getComponentType());
            }
        }

        if (var4 && par3Random.nextInt(3) > 0)
        {
            switch (this.getCoordBaseMode().get2DDataValue())
            {
                case 0:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.maxX() + 1,
                        this.boundingBox.minY(), this.boundingBox.maxZ() - 2, Direction.from2DDataValue(3), this.getComponentType());
                    break;
                case 1:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.minX(),
                        this.boundingBox.minY(), this.boundingBox.maxZ() + 1, Direction.from2DDataValue(0), this.getComponentType());
                    break;
                case 2:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.maxX() + 1,
                        this.boundingBox.minY(), this.boundingBox.minZ(), Direction.from2DDataValue(3), this.getComponentType());
                    break;
                case 3:
                    StructureVillagePiecesMoon.getNextStructureComponentVillagePath((StructureComponentVillageStartPiece) par1StructureComponent, par2List, par3Random, this.boundingBox.maxX() - 2,
                        this.boundingBox.minY(), this.boundingBox.maxZ() + 1, Direction.from2DDataValue(0), this.getComponentType());
            }
        }
    }

    public static BoundingBox func_74933_a(StructureComponentVillageStartPiece par0ComponentVillageStartPiece, List<StructureLayoutPiece> par1List, Random par2Random, int par3, int par4, int par5, Direction par6)
    {
        for (int var7 = 7 * GCMath.randomInclusive(par2Random, 3, 5); var7 >= 7; var7 -= 7)
        {
            final BoundingBox var8 = BoundingBox.orientBox(par3, par4, par5, 0, 0, 0, 3, 3, var7, par6);

            if (StructureLayoutPiece.findIntersecting(par1List, var8) == null)
            {
                return var8;
            }
        }

        return null;
    }

    /**
     * second Part of Structure generating, this for example places Spiderwebs,
     * Mob Spawners, it closes Mineshafts at the end, it adds Fences...
     */
    @Override
    public boolean addComponentParts(ServerLevelAccessor par1World, Random par2Random, BoundingBox par3StructureBoundingBox)
    {
        for (int x = Math.max(this.boundingBox.minX(), par3StructureBoundingBox.minX());
             x <= Math.min(this.boundingBox.maxX(), par3StructureBoundingBox.maxX()); x++)
        {
            for (int z = Math.max(this.boundingBox.minZ(), par3StructureBoundingBox.minZ());
                 z <= Math.min(this.boundingBox.maxZ(), par3StructureBoundingBox.maxZ()); z++)
            {
                BlockPos pos = par1World.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).below();
                BlockState state = par1World.getBlockState(pos);
                if (state == MoonTerrain.BLOCK_TOP || state.isAir())
                {
                    par1World.setBlock(pos, LegacyBlockMetadata.stateFor(Blocks.OAK_PLANKS, 1), Block.UPDATE_CLIENTS);
                }
            }
        }

        return true;
    }
}
