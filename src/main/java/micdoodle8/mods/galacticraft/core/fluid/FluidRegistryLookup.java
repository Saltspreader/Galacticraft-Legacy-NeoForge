package micdoodle8.mods.galacticraft.core.fluid;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/** Resolves the fluid names used by Galacticraft's machines and configuration. */
public final class FluidRegistryLookup
{
    private FluidRegistryLookup()
    {
    }

    public static Fluid find(String name)
    {
        Identifier id = name == null ? null : Identifier.tryParse(name);
        if (id == null || name.isEmpty())
        {
            return null;
        }
        if (name.indexOf(':') >= 0)
        {
            Fluid fluid = BuiltInRegistries.FLUID.getOptional(id).orElse(null);
            return fluid != null || !id.getNamespace().equals(Constants.MOD_ID_CORE) ? fluid : petroleumAlias(id.getPath());
        }

        for (String namespace : new String[] {Constants.MOD_ID_CORE, Constants.MOD_ID_PLANETS, "minecraft"})
        {
            Fluid fluid = BuiltInRegistries.FLUID.getOptional(Identifier.fromNamespaceAndPath(namespace, name)).orElse(null);
            if (fluid != null)
            {
                return fluid;
            }
        }
        return BuiltInRegistries.FLUID.keySet().stream()
            .filter(key -> key.getPath().equals(name))
            .sorted()
            .findFirst()
            .map(BuiltInRegistries.FLUID::getValue)
            .orElseGet(() -> petroleumAlias(name));
    }

    private static Fluid petroleumAlias(String path)
    {
        String currentName = switch (path)
        {
            case "oilgc" -> "oil";
            case "fuelgc" -> "fuel";
            default -> null;
        };
        return currentName == null ? null :
            BuiltInRegistries.FLUID.getOptional(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, currentName)).orElse(null);
    }

    public static FluidStack stack(String name, int amount)
    {
        Fluid fluid = find(name);
        return fluid == null || amount <= 0 ? FluidStack.EMPTY : new FluidStack(fluid, amount);
    }

    public static String name(Fluid fluid)
    {
        Identifier id = fluid == null ? null : BuiltInRegistries.FLUID.getKey(fluid);
        return id == null ? null : id.getPath();
    }

    public static String name(FluidStack stack)
    {
        return stack == null || stack.isEmpty() ? null : name(stack.getFluid());
    }

    public static boolean contains(String name)
    {
        return find(name) != null;
    }
}
