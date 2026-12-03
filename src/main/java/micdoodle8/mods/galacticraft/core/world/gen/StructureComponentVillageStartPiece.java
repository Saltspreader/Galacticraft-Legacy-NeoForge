/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.ArrayList;
import java.util.Random;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class StructureComponentVillageStartPiece extends StructureComponentVillageWell
{

    public int terrainType;
    public StructureVillagePieceWeightMoon structVillagePieceWeight;
    public ArrayList<StructureVillagePieceWeightMoon> structureVillageWeightedPieceList;
    public ArrayList<StructureLayoutPiece> pendingHouses = new ArrayList<StructureLayoutPiece>();
    public ArrayList<StructureLayoutPiece> pendingRoads = new ArrayList<StructureLayoutPiece>();

    public StructureComponentVillageStartPiece()
    {
    }

    public StructureComponentVillageStartPiece(Random par3Random, int par4, int par5, ArrayList<StructureVillagePieceWeightMoon> par6ArrayList, int par7)
    {
        super(null, 0, par3Random, par4, par5);
        this.structureVillageWeightedPieceList = par6ArrayList;
        this.terrainType = par7;
        this.startPiece = this;
    }

    @Override
    protected void writeStructureToNBT(CompoundTag nbt)
    {
        super.writeStructureToNBT(nbt);

        nbt.putInt("TerrainType", this.terrainType);
    }

    @Override
    protected void readStructureFromNBT(CompoundTag nbt, StructureTemplateManager manager)
    {
        super.readStructureFromNBT(nbt, manager);

        this.terrainType = nbt.getIntOr("TerrainType", 0);
    }

}
