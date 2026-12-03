package micdoodle8.mods.galacticraft.core.client.mixin;

import micdoodle8.mods.galacticraft.core.client.FootprintRenderer;
import micdoodle8.mods.galacticraft.planets.venus.client.TickHandlerClientVenus;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin
{
    @Inject(method = "submitFeatures", at = @At("TAIL"), remap = false)
    private void galacticraft$submitWorldEffects(LevelRenderState state, SubmitNodeCollector collector,
        boolean renderOutline, CallbackInfo callback)
    {
        if (state.cameraRenderState != null && state.cameraRenderState.pos != null)
        {
            FootprintRenderer.submit(collector, state.cameraRenderState.pos);
            TickHandlerClientVenus.submitLightning(collector, state.cameraRenderState.pos);
        }
    }
}
