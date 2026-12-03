package micdoodle8.mods.galacticraft.core.fluid;

import java.util.function.Consumer;
import java.util.function.Supplier;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Fluids used in machine tanks, with no corresponding world block or bucket. */
public final class GCProcessFluids
{
    private static final DeferredRegister<Fluid> CORE_FLUIDS = DeferredRegister.create(Registries.FLUID, Constants.MOD_ID_CORE);
    private static final DeferredRegister<FluidType> CORE_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Constants.MOD_ID_CORE);
    private static final DeferredRegister<Fluid> PLANET_FLUIDS = DeferredRegister.create(Registries.FLUID, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<FluidType> PLANET_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Constants.MOD_ID_PLANETS);

    private record FluidModelRegistration(DeferredHolder<FluidType, FluidType> type, DeferredHolder<Fluid, Fluid> fluid, Identifier texture) {}
    private static final java.util.List<FluidModelRegistration> MODELS = new java.util.ArrayList<>();

    public static final DeferredHolder<Fluid, Fluid> OXYGEN = registerFluid(CORE_FLUIDS, CORE_TYPES, Constants.MOD_ID_CORE, "oxygen", "oxygen_gas", -1, 13, 295);
    public static final DeferredHolder<Fluid, Fluid> HYDROGEN = registerFluid(CORE_FLUIDS, CORE_TYPES, Constants.MOD_ID_CORE, "hydrogen", "hydrogen_gas", -1, 1, 295);
    public static final DeferredHolder<Fluid, Fluid> METHANE = planetFluid("methane", -1, 11, 295);
    public static final DeferredHolder<Fluid, Fluid> ATMOSPHERIC_GASES = planetFluid("atmosphericgases", -1, 13, 295);
    public static final DeferredHolder<Fluid, Fluid> LIQUID_METHANE = planetFluid("liquidmethane", 450, 120, 109);
    public static final DeferredHolder<Fluid, Fluid> LIQUID_OXYGEN = planetFluid("liquidoxygen", 1141, 140, 90);
    public static final DeferredHolder<Fluid, Fluid> LIQUID_NITROGEN = planetFluid("liquidnitrogen", 808, 130, 90);
    public static final DeferredHolder<Fluid, Fluid> NITROGEN = planetFluid("nitrogen", -1, 12, 295);
    public static final DeferredHolder<Fluid, Fluid> CARBON_DIOXIDE = planetFluid("carbondioxide", -2, 20, 295);
    public static final DeferredHolder<Fluid, Fluid> ARGON = planetFluid("argon", -1, 4, 295);
    public static final DeferredHolder<Fluid, Fluid> LIQUID_ARGON = planetFluid("liquidargon", 900, 100, 87);
    public static final DeferredHolder<Fluid, Fluid> HELIUM = planetFluid("helium", -1, 1, 295);

    private GCProcessFluids()
    {
    }

    public static void register(IEventBus modBus)
    {
        var bus = modBus;
        CORE_TYPES.register(bus);
        PLANET_TYPES.register(bus);
        CORE_FLUIDS.register(bus);
        PLANET_FLUIDS.register(bus);
        if (net.neoforged.fml.loading.FMLEnvironment.getDist().isClient()) {
            ClientModels.register(bus);
        }
    }

    private static DeferredHolder<Fluid, Fluid> planetFluid(String name, int density, int viscosity, int temperature)
    {
        return registerFluid(PLANET_FLUIDS, PLANET_TYPES, Constants.MOD_ID_PLANETS, name, name, density, viscosity, temperature);
    }

    private static DeferredHolder<Fluid, Fluid> registerFluid(DeferredRegister<Fluid> fluids, DeferredRegister<FluidType> types, String namespace,
        String name, String textureName, int density, int viscosity, int temperature)
    {
        Identifier texture = Identifier.fromNamespaceAndPath(namespace, "blocks/fluids/" + textureName);
        DeferredHolder<FluidType, FluidType> type = types.register(name, () -> new FluidType(FluidType.Properties.create()
            .descriptionId("fluid." + name).density(density).viscosity(viscosity).temperature(temperature)));
        DeferredHolder<Fluid, Fluid> fluid = fluids.register(name, () -> new TankFluid(type));
        MODELS.add(new FluidModelRegistration(type, fluid, texture));
        return fluid;
    }

    private static final class ClientModels
    {
        private static void register(IEventBus bus)
        {
            bus.addListener(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent.class, event -> {
                for (var entry : MODELS) {
                    var material = new net.minecraft.client.resources.model.sprite.Material(entry.texture(), false);
                    event.register(new net.minecraft.client.renderer.block.FluidModel.Unbaked(material, material,
                            null, (net.neoforged.neoforge.client.fluid.FluidTintSource) null), entry.fluid());
                }
            });
        }
    }

    private static final class TankFluid extends Fluid
    {
        private final Supplier<FluidType> type;

        private TankFluid(Supplier<FluidType> type)
        {
            this.type = type;
        }

        @Override
        public FluidType getFluidType()
        {
            return this.type.get();
        }

        @Override
        public Item getBucket()
        {
            return Items.AIR;
        }

        @Override
        protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluid, Direction direction)
        {
            return false;
        }

        @Override
        protected Vec3 getFlow(BlockGetter level, BlockPos pos, FluidState state)
        {
            return Vec3.ZERO;
        }

        @Override
        public int getTickDelay(LevelReader level)
        {
            return 0;
        }

        @Override
        protected float getExplosionResistance()
        {
            return 0;
        }

        @Override
        public float getHeight(FluidState state, BlockGetter level, BlockPos pos)
        {
            return 0;
        }

        @Override
        public float getOwnHeight(FluidState state)
        {
            return 0;
        }

        @Override
        protected BlockState createLegacyBlock(FluidState state)
        {
            return Blocks.AIR.defaultBlockState();
        }

        @Override
        public boolean isSource(FluidState state)
        {
            return true;
        }

        @Override
        public int getAmount(FluidState state)
        {
            return 8;
        }

        @Override
        public VoxelShape getShape(FluidState state, BlockGetter level, BlockPos pos)
        {
            return Shapes.empty();
        }
    }
}
