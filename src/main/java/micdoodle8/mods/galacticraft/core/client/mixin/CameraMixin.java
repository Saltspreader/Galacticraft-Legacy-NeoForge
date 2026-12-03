package micdoodle8.mods.galacticraft.core.client.mixin;

import micdoodle8.mods.galacticraft.core.TransformerHooks;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Camera.class)
abstract class CameraMixin
{
    @ModifyVariable(method = "getMaxZoom", at = @At("HEAD"), argsOnly = true, remap = false)
    private float galacticraft$vehicleZoom(float vanillaDistance)
    {
        return (float) TransformerHooks.getCameraZoom(vanillaDistance);
    }
}
