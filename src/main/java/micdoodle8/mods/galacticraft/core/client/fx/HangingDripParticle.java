/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.fx;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public abstract class HangingDripParticle extends SingleQuadParticle
{
    private static final Identifier HANGING = Identifier.withDefaultNamespace("drip_hang");
    private static final Identifier FALLING = Identifier.withDefaultNamespace("drip_fall");
    private static final int HANG_TICKS = 40;

    private final boolean removeOnLanding;

    protected HangingDripParticle(ClientLevel level, double x, double y, double z,
        float red, float green, float blue, boolean removeOnLanding)
    {
        super(level, x, y, z, AnimatedParticle.sprite(HANGING));
        this.setParticleSpeed(0, 0, 0);
        this.setSize(0.01F, 0.01F);
        this.setColor(red, green, blue);
        this.gravity = 0.06F;
        this.lifetime = (int) (64.0D / (this.random.nextDouble() * 0.8D + 0.2D));
        this.removeOnLanding = removeOnLanding;
        this.hasPhysics = true;
    }

    @Override
    protected Layer getLayer()
    {
        return Layer.TRANSLUCENT;
    }

    @Override
    public void tick()
    {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime)
        {
            this.remove();
            return;
        }

        this.yd -= this.gravity;
        if (this.age <= HANG_TICKS)
        {
            this.yd *= 0.02D;
        }
        else if (this.age == HANG_TICKS + 1)
        {
            this.setSprite(AnimatedParticle.sprite(FALLING));
        }

        this.move(this.xd, this.yd, this.zd);
        this.xd *= 0.98D;
        this.yd *= 0.98D;
        this.zd *= 0.98D;

        if (this.onGround)
        {
            if (this.removeOnLanding)
            {
                this.remove();
                return;
            }
            this.xd *= 0.7D;
            this.zd *= 0.7D;
        }

        BlockPos pos = BlockPos.containing(this.x, this.y, this.z);
        if (!this.level.hasChunkAt(pos))
        {
            return;
        }
        var state = this.level.getBlockState(pos);
        var fluid = state.getFluidState();
        if ((!fluid.isEmpty() && this.y < pos.getY() + fluid.getHeight(this.level, pos))
            || state.getCollisionShape(this.level, pos).toAabbs().stream()
                .anyMatch(box -> box.move(pos).contains(this.x, this.y, this.z)))
        {
            this.remove();
        }
    }
}
