package micdoodle8.mods.galacticraft.core.client.mixin;

import net.minecraftforge.client.model.pipeline.BakedQuadBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BakedQuadBuilder.class, remap = false)
abstract class BakedQuadBuilderMixin
{
    @Shadow
    int vertexIndex;

    // Forge 66.1.0 increments this field before writing each vertex.
    @Inject(method = "setup", at = @At("RETURN"))
    private void galacticraft$resetVertexIndex(CallbackInfo callback)
    {
        this.vertexIndex = -1;
    }

    @ModifyConstant(method = "addVertex", constant = @Constant(intValue = 4))
    private int galacticraft$lastVertexIndex(int capacity)
    {
        return capacity - 1;
    }
}
