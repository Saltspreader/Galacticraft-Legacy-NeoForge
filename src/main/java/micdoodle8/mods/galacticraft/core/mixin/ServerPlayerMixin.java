package micdoodle8.mods.galacticraft.core.mixin;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.entities.player.GCCapabilities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin
{
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void galacticraft$importForgePlayerStats(ValueInput input, CallbackInfo callback)
    {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (!player.hasData(GCCapabilities.PLAYER_STATS))
        {
            input.child("ForgeCaps")
                    .flatMap(caps -> caps.read(Constants.ASSET_PREFIX + ":player_stats", CompoundTag.CODEC))
                    .ifPresent(data -> player.getData(GCCapabilities.PLAYER_STATS)
                            .loadNBTData(player.registryAccess(), data));
        }
    }
}
