package micdoodle8.mods.galacticraft.core.fluid;

import micdoodle8.mods.galacticraft.core.mixin.LivingEntityFluidInvoker;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;

public final class WaterLikeFluidType extends FluidType
{
    public WaterLikeFluidType(FluidType.Properties properties)
    {
        super(properties);
    }

    @Override
    public boolean move(LivingEntity entity, Vec3 input, double gravity)
    {
        ((LivingEntityFluidInvoker) entity).galacticraft$travelInWater(input, gravity,
            entity.getDeltaMovement().y <= 0D, entity.getY());
        return true;
    }
}
