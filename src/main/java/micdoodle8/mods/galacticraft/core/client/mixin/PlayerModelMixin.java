package micdoodle8.mods.galacticraft.core.client.mixin;

import micdoodle8.mods.galacticraft.core.items.ItemBuggy;
import micdoodle8.mods.galacticraft.core.items.ItemTier1Rocket;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemAstroMiner;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemTier3Rocket;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemTier2Rocket;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
abstract class PlayerModelMixin
{
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"), remap = false)
    private void galacticraft$carryVehicle(AvatarRenderState state, CallbackInfo callback)
    {
        boolean holdingVehicle = !state.rightHandItemState.isEmpty() && galacticraft$usesVehicleCarryPose(state.rightHandItemStack.getItem())
            || !state.leftHandItemState.isEmpty() && galacticraft$usesVehicleCarryPose(state.leftHandItemStack.getItem());
        if (!holdingVehicle || state.isUsingItem || state.isFallFlying || state.swimAmount > 0F)
        {
            return;
        }

        PlayerModel model = (PlayerModel) (Object) this;
        model.rightArm.setRotation(Mth.PI + 0.3F, 0F, -Mth.PI / 10F);
        model.leftArm.setRotation(Mth.PI + 0.3F, 0F, Mth.PI / 10F);
    }

    @Unique
    private static boolean galacticraft$usesVehicleCarryPose(Item item)
    {
        return item instanceof ItemTier1Rocket || item instanceof ItemTier2Rocket || item instanceof ItemTier3Rocket
            || item instanceof ItemBuggy || item instanceof ItemAstroMiner;
    }
}
