/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen.dungeon;

import java.util.Random;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDungeonSpawner;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockTorchWeb;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class RoomBossVenus extends SizedPieceVenus
{

    private Direction exitDirection;
    private BlockPos chestPos;

    public RoomBossVenus()
    {
    }

    public RoomBossVenus(DungeonConfigurationVenus configuration, Random rand, int blockPosX, int blockPosZ, Direction entranceDir)
    {
        this(configuration, rand, blockPosX, blockPosZ, rand.nextInt(6) + 20, rand.nextInt(2) + 10, rand.nextInt(6) + 20, entranceDir);
    }

    public RoomBossVenus(DungeonConfigurationVenus configuration, Random rand, int blockPosX, int blockPosZ, int sizeX, int sizeY, int sizeZ, Direction entranceDir)
    {
        super(configuration, sizeX, sizeY, sizeZ, entranceDir.getOpposite());
        this.setCoordBaseMode(Direction.SOUTH);
        this.sizeX = sizeX;
        this.sizeZ = sizeZ;
        this.sizeY = sizeY;
        int yPos = configuration.getYPosition();

        this.boundingBox = new BoundingBox(blockPosX, yPos - 2, blockPosZ, blockPosX + this.sizeX, yPos + this.sizeY, blockPosZ + this.sizeZ);
    }

    @Override
    protected void writeStructureToNBT(CompoundTag tagCompound)
    {
        super.writeStructureToNBT(tagCompound);

        if (this.exitDirection != null)
        {
            tagCompound.putInt("direction_exit", this.exitDirection.ordinal());
        }

        tagCompound.putBoolean("chestPosNull", this.chestPos == null);
        if (this.chestPos != null)
        {
            tagCompound.putInt("chestX", this.chestPos.getX());
            tagCompound.putInt("chestY", this.chestPos.getY());
            tagCompound.putInt("chestZ", this.chestPos.getZ());
        }
    }

    @Override
    protected void readStructureFromNBT(CompoundTag tagCompound, StructureTemplateManager manager)
    {
        super.readStructureFromNBT(tagCompound, manager);

        if (tagCompound.contains("direction_exit"))
        {
            this.exitDirection = Direction.from3DDataValue(tagCompound.getIntOr("direction_exit", 0));
        } else
        {
            this.exitDirection = null;
        }

        if (tagCompound.contains("chestPosNull") && !tagCompound.getBooleanOr("chestPosNull", false))
        {
            this.chestPos = new BlockPos(tagCompound.getIntOr("chestX", 0), tagCompound.getIntOr("chestY", 0), tagCompound.getIntOr("chestZ", 0));
        }
    }

    @Override
    public boolean addComponentParts(ServerLevelAccessor worldIn, Random random, BoundingBox chunkBox)
    {
        BoundingBox box = null;

        for (int i = 0; i <= this.sizeX; i++)
        {
            for (int j = 0; j <= this.sizeY; j++)
            {
                for (int k = 0; k <= this.sizeZ; k++)
                {
                    double dX = (i - this.sizeX / 2);
                    double dZ = (k - this.sizeZ / 2);
                    double dXZ = Math.sqrt(dX * dX + dZ * dZ);

                    double f = -Math.pow((dXZ * 1.5) / (this.sizeX / 2 - 1), 6) + this.sizeY - 1;

                    if (j == 0)
                    {
                        this.setBlockState(worldIn, this.configuration.getBrickBlockFloor(), i, j, k, chunkBox);
                    } else if (j < f)
                    {
                        this.setBlockState(worldIn, Blocks.AIR.defaultBlockState(), i, j, k, chunkBox);

                        if (j + 1 >= f && (dXZ > 5) && random.nextInt(12) == 0)
                        {
                            int distFromFloor = random.nextInt(5) + 2;
                            for (int j0 = j; j0 >= distFromFloor + 1; --j0)
                            {
                                BlockTorchWeb.EnumWebType webType;
                                if (j0 == distFromFloor + 1)
                                {
                                    webType = BlockTorchWeb.EnumWebType.WEB_1;
                                } else
                                {
                                    webType = BlockTorchWeb.EnumWebType.WEB_0;
                                }
                                this.setBlockState(worldIn, VenusBlocks.torchWeb.defaultBlockState().setValue(BlockTorchWeb.WEB_TYPE, webType), i, j0, k, chunkBox);
                            }
                        }

                        BlockPos roomPoint = new BlockPos(i, j, k);
                        box = box == null ? new BoundingBox(roomPoint) : box.encapsulate(roomPoint);
                    } else
                    {
                        boolean placeBlock = true;

                        int start = (this.boundingBox.maxX() - this.boundingBox.minX()) / 2 - 1;
                        int end = (this.boundingBox.maxX() - this.boundingBox.minX()) / 2 + 1;
                        if (i > start && i <= end && j < 5 && j > 2)
                        {
                            if ((getDirection() == Direction.SOUTH || (this.exitDirection != null && this.exitDirection == Direction.SOUTH)) && k < 7)
                            {
                                placeBlock = false;
                            }
                            if ((getDirection() == Direction.NORTH || (this.exitDirection != null && this.exitDirection == Direction.NORTH)) && k > this.sizeZ - 7)
                            {
                                placeBlock = false;
                            }
                        }

                        start = (this.boundingBox.maxZ() - this.boundingBox.minZ()) / 2 - 1;
                        end = (this.boundingBox.maxZ() - this.boundingBox.minZ()) / 2 + 1;
                        if (k > start && k <= end && j < 5 && j > 2)
                        {
                            if ((getDirection() == Direction.EAST || (this.exitDirection != null && this.exitDirection == Direction.EAST)) && i < 7)
                            {
                                placeBlock = false;
                            }
                            if ((getDirection() == Direction.WEST || (this.exitDirection != null && this.exitDirection == Direction.WEST)) && i > this.sizeX - 7)
                            {
                                placeBlock = false;
                            }
                        }

                        if (placeBlock)
                        {
                            this.setBlockState(worldIn, this.configuration.getBrickBlock(), i, j, k, chunkBox);
                        } else
                        {
                            this.setBlockState(worldIn, Blocks.AIR.defaultBlockState(), i, j, k, chunkBox);
                        }
                    }
                }
            }
        }

        int spawnerX = this.sizeX / 2;
        int spawnerY = 1;
        int spawnerZ = this.sizeZ / 2;
        BlockPos blockpos = new BlockPos(this.getXWithOffset(spawnerX, spawnerZ), this.getYWithOffset(spawnerY), this.getZWithOffset(spawnerX, spawnerZ));
        // Is this position inside the chunk currently being generated?
        if (chunkBox.isInside(blockpos))
        {
            worldIn.setBlock(blockpos, VenusBlocks.bossSpawner.defaultBlockState(), 2);
            if (worldIn.getBlockEntity(blockpos) instanceof TileEntityDungeonSpawner<?> spawner)
            {
                if (box == null || box.getXSpan() > 10000 || box.getYSpan() > 10000 || box.getZSpan() > 10000)
                {
                    GalacticraftPlanets.logger.error("Failed to set correct boss room size. This is a bug!");
                } else
                {
                    spawner.setRoom(new Vector3(box.minX() + this.boundingBox.minX(), box.minY() + this.boundingBox.minY(), box.minZ() + this.boundingBox.minZ()),
                        new Vector3(box.maxX() - box.minX() + 1, box.maxY() - box.minY() + 1, box.maxZ() - box.minZ() + 1));
                    spawner.setChestPos(this.chestPos);
                }
            }
        }

        return true;
    }

    public BlockPos getChestPos()
    {
        return chestPos;
    }

    public void setChestPos(BlockPos chestPos)
    {
        this.chestPos = chestPos;
    }

    @Override
    public PieceVenus getNextPiece(DungeonStartVenus startPiece, Random rand)
    {
        DirectionalPieceVenus corridor = (DirectionalPieceVenus) getCorridor(rand, startPiece, 10, true);
        this.exitDirection = corridor == null ? null : corridor.getDirection().getOpposite();
        return corridor;
    }
}
