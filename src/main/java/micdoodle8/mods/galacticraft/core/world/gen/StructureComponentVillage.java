/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.List;
import java.util.Random;
import micdoodle8.mods.galacticraft.core.entities.EntityAlienVillager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public abstract class StructureComponentVillage extends StructureLayoutPiece
{

    protected int averageGroundLevel = -1;
    private int villagersSpawned;
    protected StructureComponentVillageStartPiece startPiece;

    public StructureComponentVillage()
    {
    }

    protected StructureComponentVillage(StructureComponentVillageStartPiece par1ComponentVillageStartPiece, int par2)
    {
        super(par2);
        this.startPiece = par1ComponentVillageStartPiece;
    }

    @Override
    protected void writeStructureToNBT(CompoundTag nbttagcompound)
    {
        nbttagcompound.putInt("VCount", this.villagersSpawned);
    }

    @Override
    protected void readStructureFromNBT(CompoundTag nbt, StructureTemplateManager manager)
    {
        this.villagersSpawned = nbt.getIntOr("VCount", 0);
    }

    protected StructureLayoutPiece getNextComponentNN(StructureComponentVillageStartPiece par1ComponentVillageStartPiece, List<StructureLayoutPiece> par2List, Random par3Random, int par4, int par5)
    {
        switch (this.getCoordBaseMode().get2DDataValue())
        {
            case 0:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.minX() - 1, this.boundingBox.minY() + par4,
                    this.boundingBox.minZ() + par5, Direction.from2DDataValue(1), this.getComponentType());
            case 1:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.minX() + par5, this.boundingBox.minY() + par4,
                    this.boundingBox.minZ() - 1, Direction.from2DDataValue(2), this.getComponentType());
            case 2:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.minX() - 1, this.boundingBox.minY() + par4,
                    this.boundingBox.minZ() + par5, Direction.from2DDataValue(1), this.getComponentType());
            case 3:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.minX() + par5, this.boundingBox.minY() + par4,
                    this.boundingBox.minZ() - 1, Direction.from2DDataValue(2), this.getComponentType());
            default:
                return null;
        }
    }

    protected StructureLayoutPiece getNextComponentPP(StructureComponentVillageStartPiece par1ComponentVillageStartPiece, List<StructureLayoutPiece> par2List, Random par3Random, int par4, int par5)
    {
        switch (this.getCoordBaseMode().get2DDataValue())
        {
            case 0:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.maxX() + 1, this.boundingBox.minY() + par4,
                    this.boundingBox.minZ() + par5, Direction.from2DDataValue(3), this.getComponentType());
            case 1:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.minX() + par5, this.boundingBox.minY() + par4,
                    this.boundingBox.maxZ() + 1, Direction.from2DDataValue(0), this.getComponentType());
            case 2:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.maxX() + 1, this.boundingBox.minY() + par4,
                    this.boundingBox.minZ() + par5, Direction.from2DDataValue(3), this.getComponentType());
            case 3:
                return StructureVillagePiecesMoon.getNextStructureComponent(par1ComponentVillageStartPiece, par2List, par3Random, this.boundingBox.minX() + par5, this.boundingBox.minY() + par4,
                    this.boundingBox.maxZ() + 1, Direction.from2DDataValue(0), this.getComponentType());
            default:
                return null;
        }
    }

    protected int getAverageGroundLevel(ServerLevelAccessor world, BoundingBox boundingBox)
    {
        int i = 0;
        int j = 0;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int k = this.boundingBox.minZ(); k <= this.boundingBox.maxZ(); ++k)
        {
            for (int l = this.boundingBox.minX(); l <= this.boundingBox.maxX(); ++l)
            {
                mutableBlockPos.set(l, 64, k);

                if (boundingBox.isInside(mutableBlockPos))
                {
                    i += world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, mutableBlockPos).getY();
                    ++j;
                }
            }
        }

        if (j == 0)
        {
            return -1;
        } else
        {
            return i / j;
        }
    }

    protected static boolean canVillageGoDeeper(BoundingBox par0StructureBoundingBox)
    {
        return par0StructureBoundingBox != null && par0StructureBoundingBox.minY() > 10;
    }

    protected void spawnVillagers(ServerLevelAccessor par1World, BoundingBox par2StructureBoundingBox, int par3, int par4, int par5, int par6)
    {
        Random random = new Random(par1World.getLevel().getSeed() ^ this.boundingBox.getCenter().asLong());
        if (this.villagersSpawned < par6)
        {
            for (int var7 = this.villagersSpawned; var7 < par6; ++var7)
            {
                int var8 = this.getXWithOffset(par3 + var7, par5);
                final int var9 = this.getYWithOffset(par4);
                int var10 = this.getZWithOffset(par3 + var7, par5);

                var8 += random.nextInt(3) - 1;
                var10 += random.nextInt(3) - 1;

                if (!par2StructureBoundingBox.isInside(new BlockPos(var8, var9, var10)))
                {
                    continue;
                }

                ++this.villagersSpawned;
                final EntityAlienVillager var11 = new EntityAlienVillager(par1World.getLevel());
                var11.snapTo(var8 + 0.5D, var9, var10 + 0.5D, 0.0F, 0.0F);
                par1World.addFreshEntity(var11);
            }
        }
    }
}
