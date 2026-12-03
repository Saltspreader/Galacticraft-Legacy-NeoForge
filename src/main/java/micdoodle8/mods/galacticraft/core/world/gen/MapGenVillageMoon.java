/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.function.Supplier;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

public final class MapGenVillageMoon extends Structure
{
    private static final MapCodec<MapGenVillageMoon> CODEC = simpleCodec(MapGenVillageMoon::new);
    private static final DeferredRegister<StructureType<?>> STRUCTURES =
        DeferredRegister.create(Registries.STRUCTURE_TYPE, Constants.MOD_ID_CORE);
    private static final DeferredRegister<StructurePieceType> PIECES =
        DeferredRegister.create(Registries.STRUCTURE_PIECE, Constants.MOD_ID_CORE);
    private static final Supplier<StructureType<MapGenVillageMoon>> TYPE =
        STRUCTURES.register("moon_village", () -> () -> CODEC);
    private static final Supplier<StructurePieceType> PIECE = PIECES.register("moon_village", () -> VillagePiece::new);

    public static void register(FMLJavaModLoadingContext context)
    {
        STRUCTURES.register(context.getModBusGroup());
        PIECES.register(context.getModBusGroup());
    }

    private MapGenVillageMoon(StructureSettings settings)
    {
        super(settings);
    }

    @Override
    public StructureType<?> type()
    {
        return TYPE.get();
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context)
    {
        if (ConfigManagerCore.disableMoonVillageGen || !(context.chunkGenerator() instanceof MoonChunkGenerator))
        {
            return Optional.empty();
        }

        return onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG, builder -> {
            Map<Long, MoonTerrain> terrain = new HashMap<>();
            for (StructureLayoutPiece component : layout(context.chunkPos(), new Random(context.random().nextLong())))
            {
                StructureComponentVillage village = (StructureComponentVillage) component;
                PieceKind kind = PieceKind.of(village);
                if (kind != PieceKind.ROAD)
                {
                    BoundingBox box = village.getBoundingBox();
                    int total = 0;
                    for (int z = box.minZ(); z <= box.maxZ(); z++)
                    {
                        for (int x = box.minX(); x <= box.maxX(); x++)
                        {
                            MoonTerrain chunk = terrain.computeIfAbsent(ChunkPos.pack(x >> 4, z >> 4),
                                key -> new MoonTerrain(context.seed(), ChunkPos.getX(key), ChunkPos.getZ(key)));
                            total += chunk.surfaceHeight(x & 15, z & 15);
                        }
                    }
                    village.averageGroundLevel = total / (box.getXSpan() * box.getZSpan());
                    box.move(0, village.averageGroundLevel - box.maxY() + kind.groundOffset, 0);
                }
                builder.addPiece(new VillagePiece(kind, village));
            }
        });
    }

    static List<StructureLayoutPiece> layout(ChunkPos chunk, Random random)
    {
        int terrainType = 0;
        var weights = StructureVillagePiecesMoon.getStructureVillageWeightedPieceList(random, terrainType);
        var well = new StructureComponentVillageStartPiece(random, chunk.getMinBlockX() + 2, chunk.getMinBlockZ() + 2, weights, terrainType);
        List<StructureLayoutPiece> pieces = new ArrayList<>();
        pieces.add(well);
        well.buildComponent(well, pieces, random);
        while (!well.pendingRoads.isEmpty() || !well.pendingHouses.isEmpty())
        {
            List<StructureLayoutPiece> pending = well.pendingRoads.isEmpty() ? well.pendingHouses : well.pendingRoads;
            pending.remove(random.nextInt(pending.size())).buildComponent(well, pieces, random);
        }
        return pieces;
    }

    private enum PieceKind
    {
        FIELD(StructureComponentVillageField.class, StructureComponentVillageField::new, 6),
        SMALL_FIELD(StructureComponentVillageField2.class, StructureComponentVillageField2::new, 3),
        HOUSE(StructureComponentVillageHouse.class, StructureComponentVillageHouse::new, 8),
        ROAD(StructureComponentVillagePathGen.class, StructureComponentVillagePathGen::new, 0),
        TORCH(StructureComponentVillageTorch.class, StructureComponentVillageTorch::new, 3),
        WELL(StructureComponentVillageStartPiece.class, StructureComponentVillageStartPiece::new, 3),
        HUT(StructureComponentVillageWoodHut.class, StructureComponentVillageWoodHut::new, 8);

        private final Class<? extends StructureComponentVillage> component;
        private final Supplier<? extends StructureComponentVillage> factory;
        private final int groundOffset;

        PieceKind(Class<? extends StructureComponentVillage> component, Supplier<? extends StructureComponentVillage> factory, int groundOffset)
        {
            this.component = component;
            this.factory = factory;
            this.groundOffset = groundOffset;
        }

        static PieceKind of(StructureComponentVillage component)
        {
            for (PieceKind kind : values())
            {
                if (kind.component == component.getClass())
                {
                    return kind;
                }
            }
            throw new IllegalArgumentException("Unknown Moon village piece " + component.getClass().getName());
        }
    }

    private static final class VillagePiece extends StructurePiece
    {
        private final PieceKind kind;
        private final CompoundTag data;

        VillagePiece(PieceKind kind, StructureComponentVillage component)
        {
            super(PIECE.get(), component.getComponentType(), component.getBoundingBox());
            this.setOrientation(component.getCoordBaseMode());
            this.kind = kind;
            this.data = new CompoundTag();
            component.writeStructureToNBT(this.data);
        }

        VillagePiece(StructurePieceSerializationContext context, CompoundTag tag)
        {
            super(PIECE.get(), tag);
            this.kind = PieceKind.valueOf(tag.getStringOr("Kind", ""));
            this.data = tag.getCompoundOrEmpty("Data");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag)
        {
            tag.putString("Kind", this.kind.name());
            tag.put("Data", this.data.copy());
        }

        @Override
        public void postProcess(WorldGenLevel world, StructureManager manager, ChunkGenerator generator, RandomSource random,
            BoundingBox bounds, ChunkPos chunk, BlockPos origin)
        {
            StructureComponentVillage component = this.kind.factory.get();
            component.setCoordBaseMode(this.getOrientation());
            component.boundingBox = this.getBoundingBox().moved(0, 0, 0);
            StructureTemplateManager templates = world.getLevel().getStructureTemplateManager();
            component.readStructureFromNBT(this.data.copy(), templates);
            component.addComponentParts(world, new Random(random.nextLong()), bounds);
        }
    }
}
