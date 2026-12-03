/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.world.gen.base;

import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Supplier;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.world.gen.StructureLayoutPiece;
import micdoodle8.mods.galacticraft.core.util.GCMath;
import micdoodle8.mods.galacticraft.planets.asteroids.world.gen.ChunkProviderAsteroids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

public final class MapGenAbandonedBase extends Structure
{
    private static final MapCodec<MapGenAbandonedBase> CODEC = simpleCodec(MapGenAbandonedBase::new);
    private static final DeferredRegister<StructureType<?>> STRUCTURES =
        DeferredRegister.create(Registries.STRUCTURE_TYPE, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<StructurePieceType> PIECES =
        DeferredRegister.create(Registries.STRUCTURE_PIECE, Constants.MOD_ID_PLANETS);
    private static final Supplier<StructureType<MapGenAbandonedBase>> TYPE =
        STRUCTURES.register("abandoned_base", () -> () -> CODEC);
    private static final Supplier<StructurePieceType> PIECE =
        PIECES.register("abandoned_base", () -> (context, tag) -> new BasePiece(pieceType(), tag));

    private static StructurePieceType pieceType()
    {
        return PIECE.get();
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        STRUCTURES.register(context.getModBusGroup());
        PIECES.register(context.getModBusGroup());
    }

    private MapGenAbandonedBase(StructureSettings settings)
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
        if (!(context.chunkGenerator() instanceof ChunkProviderAsteroids))
        {
            return Optional.empty();
        }

        ChunkPos chunk = context.chunkPos();
        var asteroid = ChunkProviderAsteroids.nearestAsteroid(context.seed(), chunk);
        BlockPos anchor = asteroid == null
            ? new BlockPos(chunk.getMiddleBlockX(), 148, chunk.getMiddleBlockZ())
            : asteroid.center().below(10);
        int size = asteroid == null ? 15 : asteroid.radius() - 5;
        return Optional.of(new GenerationStub(anchor, builder -> {
            Random random = new Random(context.random().nextLong());
            for (StructureLayoutPiece component : layout(anchor, size, random))
            {
                Piece piece = (Piece) component;
                builder.addPiece(new BasePiece(pieceType(), PieceKind.of(piece), piece));
            }
        }));
    }

    static List<StructureLayoutPiece> layout(BlockPos anchor, int size, Random random)
    {
        BaseConfiguration configuration = new BaseConfiguration(anchor.getY(), random);
        size = Math.max(size, 1);
        int offset = size * (int) GCMath.sqrt(size) / 4;
        if (configuration.isHangarDeck())
        {
            offset -= 6;
        }
        Direction direction = Direction.from2DDataValue(random.nextInt(4) + 2);
        BaseStart start = new BaseStart(configuration, random, anchor.getX() + direction.getStepX() * offset,
            anchor.getZ() + direction.getStepZ() * offset, direction);
        List<StructureLayoutPiece> components = new ArrayList<>();
        start.buildComponent(start, components, random);
        while (!start.attachedComponents.isEmpty())
        {
            start.attachedComponents.remove(random.nextInt(start.attachedComponents.size()))
                .buildComponent(start, components, random);
        }
        return components;
    }

    private enum PieceKind
    {
        START(BaseStart.class, BaseStart::new),
        ROOM(BaseRoom.class, BaseRoom::new),
        DECK(BaseDeck.class, BaseDeck::new),
        PLATE(BasePlate.class, BasePlate::new),
        HANGAR(BaseHangar.class, BaseHangar::new),
        LINK(BaseLinking.class, BaseLinking::new);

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
            throw new IllegalArgumentException("Unknown abandoned base piece " + component.getClass().getName());
        }
    }

    private static final class BasePiece extends StructurePiece
    {
        private final PieceKind kind;
        private final CompoundTag data;

        BasePiece(StructurePieceType type, PieceKind kind, Piece component)
        {
            super(type, component.getComponentType(), component.getBoundingBox());
            this.setOrientation(component.getCoordBaseMode());
            this.kind = kind;
            this.data = new CompoundTag();
            component.writeStructureToNBT(this.data);
        }

        BasePiece(StructurePieceType type, CompoundTag tag)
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
