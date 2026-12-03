package micdoodle8.mods.galacticraft.core.mixin;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import net.minecraft.server.ReloadableServerResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReloadableServerResources.class)
abstract class ReloadableServerResourcesMixin
{
    @Inject(method = "updateComponentsAndStaticRegistryTags", at = @At("RETURN"), remap = false)
    private void galacticraft$initializeItemData(CallbackInfo callback)
    {
        // Legacy ingredient variants require the bound components before recipe finalization.
        GalacticraftCore.initializeItemData();
    }
}
