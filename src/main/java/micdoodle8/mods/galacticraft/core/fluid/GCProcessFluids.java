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
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Fluids used in machine tanks, with no corresponding world block or bucket. */
public final class GCProcessFluids
{
    private static final DeferredRegister<Fluid> CORE_FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, Constants.MOD_ID_CORE);
    private static final DeferredRegister<FluidType> CORE_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, Constants.MOD_ID_CORE);
    private static final DeferredRegister<Fluid> PLANET_FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<FluidType> PLANET_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, Constants.MOD_ID_PLANETS);

    public static final RegistryObject<Fluid> OXYGEN = registerFluid(CORE_FLUIDS, CORE_TYPES, Constants.MOD_ID_CORE, "oxygen", "oxygen_gas", -1, 13, 295);
    public static final RegistryObject<Fluid> HYDROGEN = registerFluid(CORE_FLUIDS, CORE_TYPES, Constants.MOD_ID_CORE, "hydrogen", "hydrogen_gas", -1, 1, 295);
    public static final RegistryObject<Fluid> METHANE = planetFluid("methane", -1, 11, 295);
    public static final RegistryObject<Fluid> ATMOSPHERIC_GASES = planetFluid("atmosphericgases", -1, 13, 295);
    public static final RegistryObject<Fluid> LIQUID_METHANE = planetFluid("liquidmethane", 450, 120, 109);
    public static final RegistryObject<Fluid> LIQUID_OXYGEN = planetFluid("liquidoxygen", 1141, 140, 90);
    public static final RegistryObject<Fluid> LIQUID_NITROGEN = planetFluid("liquidnitrogen", 808, 130, 90);
    public static final RegistryObject<Fluid> NITROGEN = planetFluid("nitrogen", -1, 12, 295);
    public static final RegistryObject<Fluid> CARBON_DIOXIDE = planetFluid("carbondioxide", -2, 20, 295);
    public static final RegistryObject<Fluid> ARGON = planetFluid("argon", -1, 4, 295);
    public static final RegistryObject<Fluid> LIQUID_ARGON = planetFluid("liquidargon", 900, 100, 87);
    public static final RegistryObject<Fluid> HELIUM = planetFluid("helium", -1, 1, 295);

    private GCProcessFluids()
    {
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        var bus = context.getModBusGroup();
        CORE_TYPES.register(bus);
        PLANET_TYPES.register(bus);
        CORE_FLUIDS.register(bus);
        PLANET_FLUIDS.register(bus);
    }

    private static RegistryObject<Fluid> planetFluid(String name, int density, int viscosity, int temperature)
    {
        return registerFluid(PLANET_FLUIDS, PLANET_TYPES, Constants.MOD_ID_PLANETS, name, name, density, viscosity, temperature);
    }

    private static RegistryObject<Fluid> registerFluid(DeferredRegister<Fluid> fluids, DeferredRegister<FluidType> types, String namespace,
        String name, String textureName, int density, int viscosity, int temperature)
    {
        Identifier texture = Identifier.fromNamespaceAndPath(namespace, "blocks/fluids/" + textureName);
        RegistryObject<FluidType> type = types.register(name, () -> new FluidType(FluidType.Properties.create()
            .descriptionId("fluid." + name).density(density).viscosity(viscosity).temperature(temperature))
        {
            @Override
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer)
            {
                consumer.accept(new IClientFluidTypeExtensions()
                {
                    @Override
                    public Identifier getStillTexture()
                    {
                        return texture;
                    }

                    @Override
                    public Identifier getFlowingTexture()
                    {
                        return texture;
                    }
                });
            }
        });
        return fluids.register(name, () -> new TankFluid(type));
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
