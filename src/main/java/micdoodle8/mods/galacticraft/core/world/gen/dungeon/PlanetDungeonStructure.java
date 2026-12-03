/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen.dungeon;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Supplier;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasicMoon;
import micdoodle8.mods.galacticraft.core.world.gen.MoonChunkGenerator;
import micdoodle8.mods.galacticraft.core.world.gen.StructureLayoutPiece;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockBasicMars;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import micdoodle8.mods.galacticraft.planets.mars.world.gen.MarsChunkGenerator;
import micdoodle8.mods.galacticraft.planets.mars.world.gen.RoomBossMars;
import micdoodle8.mods.galacticraft.planets.mars.world.gen.RoomTreasureMars;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

public final class PlanetDungeonStructure extends Structure
{
    private static final MapCodec<PlanetDungeonStructure> MOON_CODEC = simpleCodec(settings -> new PlanetDungeonStructure(settings, false));
    private static final MapCodec<PlanetDungeonStructure> MARS_CODEC = simpleCodec(settings -> new PlanetDungeonStructure(settings, true));
    private static final DeferredRegister<StructureType<?>> PLANET_STRUCTURES =
        DeferredRegister.create(Registries.STRUCTURE_TYPE, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<StructureType<?>> STRUCTURES =
        DeferredRegister.create(Registries.STRUCTURE_TYPE, Constants.MOD_ID_CORE);
    private static final DeferredRegister<StructurePieceType> PIECES =
        DeferredRegister.create(Registries.STRUCTURE_PIECE, Constants.MOD_ID_CORE);
    private static final Supplier<StructureType<PlanetDungeonStructure>> MOON_TYPE =
        STRUCTURES.register("moon_dungeon", () -> () -> MOON_CODEC);
    private static final Supplier<StructureType<PlanetDungeonStructure>> MARS_TYPE =
        PLANET_STRUCTURES.register("mars_dungeon", () -> () -> MARS_CODEC);
    private static final Supplier<StructurePieceType> PIECE = PIECES.register("moon_dungeon", () -> (context, tag) -> new DungeonPiece(moonPieceType(), tag));

    private static final DeferredRegister<StructurePieceType> PLANET_PIECES =
        DeferredRegister.create(Registries.STRUCTURE_PIECE, Constants.MOD_ID_PLANETS);
    private static final Supplier<StructurePieceType> MARS_PIECE =
        PLANET_PIECES.register("mars_dungeon", () -> (context, tag) -> new DungeonPiece(marsPieceType(), tag));

    private static StructurePieceType moonPieceType()
    {
        return PIECE.get();
    }

    private static StructurePieceType marsPieceType()
    {
        return MARS_PIECE.get();
    }

    private final boolean mars;

    public static void registerMars(FMLJavaModLoadingContext context)
    {
        PLANET_STRUCTURES.register(context.getModBusGroup());
        PLANET_PIECES.register(context.getModBusGroup());
    }

    public static void registerMoon(FMLJavaModLoadingContext context)
    {
        STRUCTURES.register(context.getModBusGroup());
        PIECES.register(context.getModBusGroup());
    }

    private PlanetDungeonStructure(StructureSettings settings, boolean mars)
    {
        super(settings);
        this.mars = mars;
    }

    @Override
    public StructureType<?> type()
    {
        return this.mars ? MARS_TYPE.get() : MOON_TYPE.get();
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context)
    {
        if (this.mars ? !(context.chunkGenerator() instanceof MarsChunkGenerator)
            : !(context.chunkGenerator() instanceof MoonChunkGenerator))
        {
            return Optional.empty();
        }

        ChunkPos chunk = context.chunkPos();
        int x = chunk.getMinBlockX() + 2;
        int z = chunk.getMinBlockZ() + 2;
        int depth = this.mars ? 30 : 25;
        return Optional.of(new GenerationStub(new BlockPos(x, depth, z), builder -> {
            DungeonConfiguration configuration = this.mars
                ? new DungeonConfiguration(MarsBlocks.marsBlock.defaultBlockState().setValue(BlockBasicMars.BASIC_TYPE,
                    BlockBasicMars.EnumBlockBasic.DUNGEON_BRICK),
                    depth, 8, 16, 7, 7, RoomBossMars.class, RoomTreasureMars.class)
                : new DungeonConfiguration(
                GCBlocks.blockMoon.defaultBlockState().setValue(BlockBasicMoon.BASIC_TYPE_MOON,
                    BlockBasicMoon.EnumBlockBasicMoon.MOON_DUNGEON_BRICK),
                depth, 8, 16, 5, 6, RoomBoss.class, RoomTreasure.class);
            Random random = new Random(context.random().nextLong());
            DungeonStart entrance = new DungeonStart(null, configuration, random, x, z);
            entrance.setSurfaceHeight(this.mars
                ? MarsChunkGenerator.highestSurface(context.seed(), entrance.getBoundingBox())
                : MoonChunkGenerator.highestSurface(context.seed(), entrance.getBoundingBox()));
            List<StructureLayoutPiece> components = new ArrayList<>();
            entrance.buildComponent(entrance, components, random);
            List<StructureLayoutPiece> pending = entrance.attachedComponents;
            while (!pending.isEmpty())
            {
                pending.remove(random.nextInt(pending.size())).buildComponent(entrance, components, random);
            }
            for (StructureLayoutPiece component : components)
            {
                Piece piece = (Piece) component;
                builder.addPiece(new DungeonPiece(this.mars ? MARS_PIECE.get() : PIECE.get(), PieceKind.of(piece), piece));
            }
        }));
    }

    private enum PieceKind
    {
        ENTRANCE_CRATER(DungeonStart.class, DungeonStart::new),
        ENTRANCE_ROOM(RoomEntrance.class, RoomEntrance::new),
        CORRIDOR(Corridor.class, Corridor::new),
        EMPTY_ROOM(RoomEmpty.class, RoomEmpty::new),
        SPAWNER_ROOM(RoomSpawner.class, RoomSpawner::new),
        CHEST_ROOM(RoomChest.class, RoomChest::new),
        BOSS_ROOM(RoomBoss.class, RoomBoss::new),
        TREASURE_ROOM(RoomTreasure.class, RoomTreasure::new),
        MARS_BOSS_ROOM(RoomBossMars.class, RoomBossMars::new),
        MARS_TREASURE_ROOM(RoomTreasureMars.class, RoomTreasureMars::new);

        private final Class<? extends Piece> component;
        private final Supplier<? extends Piece> factory;

        PieceKind(Class<? extends Piece> component, Supplier<? extends Piece> factory)
        {
            this.component = component;
            this.factory = factory;
        }

        static PieceKind of(Piece component)
        {
            for (PieceKind kind : values())
            {
                if (kind.component == component.getClass())
                {
                    return kind;
                }
            }
            throw new IllegalArgumentException("Unknown planetary dungeon piece " + component.getClass().getName());
        }
    }

    private static final class DungeonPiece extends StructurePiece
    {
        private final PieceKind kind;
        private final CompoundTag data;

        DungeonPiece(StructurePieceType type, PieceKind kind, Piece component)
        {
            super(type, component.getComponentType(), component.getBoundingBox());
            this.setOrientation(component.getCoordBaseMode());
            this.kind = kind;
            this.data = new CompoundTag();
            component.writeStructureToNBT(this.data);
        }

        DungeonPiece(StructurePieceType type, CompoundTag tag)
        {
            super(type, tag);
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
            Piece component = this.kind.factory.get();
            component.setCoordBaseMode(this.getOrientation());
            component.setPlacementBounds(this.getBoundingBox().moved(0, 0, 0));
            StructureTemplateManager templates = world.getLevel().getStructureTemplateManager();
            component.readStructureFromNBT(this.data.copy(), templates);
            long pieceSeed = world.getSeed() ^ this.getBoundingBox().getCenter().asLong() ^ this.kind.ordinal();
            component.addComponentParts(world, new Random(pieceSeed), bounds);
        }
    }
}
