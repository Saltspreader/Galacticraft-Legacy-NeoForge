/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.tile;

import java.util.UUID;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockSlimelingEgg;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class TileEntitySlimelingEgg extends BlockEntity
{
    public int timeToHatch = -1;
    public String lastTouchedPlayerUUID = "";
    public String lastTouchedPlayerName = "";
    private String legacyOwner = "";

    public TileEntitySlimelingEgg(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.SLIMELING_EGG.get(), pos, state);
    }

    public void update()
    {
        if (!(this.getLevel() instanceof ServerLevel level) || this.timeToHatch < 0)
        {
            return;
        }
        if (this.timeToHatch > 0)
        {
            this.timeToHatch--;
            this.setChanged();
            return;
        }

        UUID owner;
        if (this.lastTouchedPlayerUUID.isEmpty())
        {
            owner = this.legacyOwner.isEmpty() ? null : OldUsersConverter.convertMobOwnerIfNecessary(level.getServer(), this.legacyOwner);
        }
        else
        {
            try
            {
                owner = UUID.fromString(this.lastTouchedPlayerUUID);
            }
            catch (IllegalArgumentException ignored)
            {
                owner = null;
            }
        }
        if (owner == null)
        {
            this.timeToHatch = -1;
            this.setChanged();
            return;
        }

        var color = this.getBlockState().getValue(BlockSlimelingEgg.EGG_COLOR);
        EntitySlimeling slimeling = new EntitySlimeling(level, color == BlockSlimelingEgg.EnumEggColor.BLUE ? 0F : 1F,
            color == BlockSlimelingEgg.EnumEggColor.YELLOW ? 1F : 0F, color == BlockSlimelingEgg.EnumEggColor.BLUE ? 1F : 0F);
        BlockPos pos = this.getBlockPos();
        slimeling.setPos(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
        slimeling.setOwnerReference(EntityReference.of(owner));
        slimeling.setOwnerUsername(this.lastTouchedPlayerName);
        slimeling.setTame(true, true);
        slimeling.setHealth(20.0F);
        if (level.addFreshEntity(slimeling))
        {
            level.removeBlock(pos, false);
        }
    }

    @Override
    public void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);
        this.timeToHatch = input.getIntOr("TimeToHatch", -1);
        this.lastTouchedPlayerUUID = input.getStringOr("OwnerUUID", "");
        this.legacyOwner = input.getStringOr("Owner", "");
        this.lastTouchedPlayerName = input.getStringOr("OwnerUsername", this.legacyOwner);
    }

    @Override
    public void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);
        output.putInt("TimeToHatch", this.timeToHatch);
        output.putString("OwnerUUID", this.lastTouchedPlayerUUID);
        output.putString("OwnerUsername", this.lastTouchedPlayerName);
        if (this.lastTouchedPlayerUUID.isEmpty() && !this.legacyOwner.isEmpty())
        {
            output.putString("Owner", this.legacyOwner);
        }
    }
}
