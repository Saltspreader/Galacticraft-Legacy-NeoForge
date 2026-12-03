/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen.dungeon;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Supplier;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.world.gen.StructureLayoutPiece;
import micdoodle8.mods.galacticraft.planets.venus.world.gen.ChunkProviderVenus;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockBasicVenus;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockBasicVenus.EnumBlockBasicVenus;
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

public final class MapGenDungeonVenus extends Structure
{
    private static final MapCodec<MapGenDungeonVenus> CODEC = simpleCodec(MapGenDungeonVenus::new);
    private static final DeferredRegister<StructureType<?>> STRUCTURES =
        DeferredRegister.create(Registries.STRUCTURE_TYPE, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<StructurePieceType> PIECES =
        DeferredRegister.create(Registries.STRUCTURE_PIECE, Constants.MOD_ID_PLANETS);
    private static final Supplier<StructureType<MapGenDungeonVenus>> TYPE =
        STRUCTURES.register("venus_dungeon", () -> () -> CODEC);
    private static final Supplier<StructurePieceType> PIECE =
        PIECES.register("venus_dungeon", () -> (context, tag) -> new DungeonPiece(pieceType(), tag));

    private static StructurePieceType pieceType()
    {
        return PIECE.get();
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        STRUCTURES.register(context.getModBusGroup());
        PIECES.register(context.getModBusGroup());
    }

    private MapGenDungeonVenus(StructureSettings settings)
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
        if (!(context.chunkGenerator() instanceof ChunkProviderVenus))
        {
            return Optional.empty();
        }
        ChunkPos chunk = context.chunkPos();
        int x = chunk.getMinBlockX() + 2;
        int z = chunk.getMinBlockZ() + 2;
        int depth = 30;
        return Optional.of(new GenerationStub(new BlockPos(x, depth, z), builder -> {
            var brick = VenusBlocks.venusBlock.defaultBlockState();
            var config = new DungeonConfigurationVenus(
                brick.setValue(BlockBasicVenus.BASIC_TYPE_VENUS, EnumBlockBasicVenus.DUNGEON_BRICK_1),
                brick.setValue(BlockBasicVenus.BASIC_TYPE_VENUS, EnumBlockBasicVenus.DUNGEON_BRICK_2),
                depth, 8, 16, 7, 7, RoomBossVenus.class, RoomTreasureVenus.class);
            Random random = new Random(context.random().nextLong());
            DungeonStartVenus entrance = new DungeonStartVenus(null, config, random, x, z);
            entrance.setSurfaceHeight(ChunkProviderVenus.highestSurface(context.seed(), entrance.getBoundingBox()));
            for (StructureLayoutPiece component : layout(entrance, random))
            {
                PieceVenus piece = (PieceVenus) component;
                builder.addPiece(new DungeonPiece(pieceType(), PieceKind.of(piece), piece));
            }
        }));
    }

    static List<StructureLayoutPiece> layout(DungeonStartVenus entrance, Random random)
    {
        List<StructureLayoutPiece> components = new ArrayList<>();
        entrance.buildComponent(entrance, components, random);
        List<StructureLayoutPiece> pending = entrance.attachedComponents;
        while (!pending.isEmpty())
        {
            pending.remove(random.nextInt(pending.size())).buildComponent(entrance, components, random);
        }
        return components;
    }

    private enum PieceKind
    {
        ENTRANCE_CRATER(DungeonStartVenus.class, DungeonStartVenus::new),
        ENTRANCE_ROOM(RoomEntranceVenus.class, RoomEntranceVenus::new),
        CORRIDOR(CorridorVenus.class, CorridorVenus::new),
        EMPTY_ROOM(RoomEmptyVenus.class, RoomEmptyVenus::new),
        SPAWNER_ROOM(RoomSpawnerVenus.class, RoomSpawnerVenus::new),
        CHEST_ROOM(RoomChestVenus.class, RoomChestVenus::new),
        BOSS_ROOM(RoomBossVenus.class, RoomBossVenus::new),
        TREASURE_ROOM(RoomTreasureVenus.class, RoomTreasureVenus::new);

        private final Class<? extends PieceVenus> component;
        private final Supplier<? extends PieceVenus> factory;

        PieceKind(Class<? extends PieceVenus> component, Supplier<? extends PieceVenus> factory)
        {
            this.component = component;
            this.factory = factory;
        }

        static PieceKind of(PieceVenus component)
        {
            for (PieceKind kind : values())
            {
                if (kind.component == component.getClass())
                {
                    return kind;
                }
            }
            throw new IllegalArgumentException("Unknown Venus dungeon piece " + component.getClass().getName());
        }
    }

    private static final class DungeonPiece extends StructurePiece
    {
        private final PieceKind kind;
        private final CompoundTag data;

        DungeonPiece(StructurePieceType type, PieceKind kind, PieceVenus component)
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
            PieceVenus component = this.kind.factory.get();
            component.setCoordBaseMode(this.getOrientation());
            component.setPlacementBounds(this.getBoundingBox().moved(0, 0, 0));
            StructureTemplateManager templates = world.getLevel().getStructureTemplateManager();
            component.readStructureFromNBT(this.data.copy(), templates);
            long pieceSeed = world.getSeed() ^ this.getBoundingBox().getCenter().asLong() ^ this.kind.ordinal();
            component.addComponentParts(world, new Random(pieceSeed), bounds);
        }
    }
}
