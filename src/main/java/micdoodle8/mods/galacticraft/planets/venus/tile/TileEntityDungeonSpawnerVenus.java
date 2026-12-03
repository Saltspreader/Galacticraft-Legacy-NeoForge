/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSkeleton;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSpider;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedZombie;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDungeonSpawner;
import micdoodle8.mods.galacticraft.planets.venus.entities.EntitySpiderQueen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.sounds.SoundSource;

public class TileEntityDungeonSpawnerVenus extends TileEntityDungeonSpawner<EntitySpiderQueen>
{

    public TileEntityDungeonSpawnerVenus(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.DUNGEON_SPAWNER_VENUS.get(), pos, state, GCEntityTypes.SPIDER_QUEEN.get());
    }

    @Override
    public List<Class<? extends Mob>> getDisabledCreatures()
    {
        return List.of(EntityEvolvedSkeleton.class, EntityEvolvedZombie.class, EntityEvolvedSpider.class);
    }

    @Override
    public void playSpawnSound(Entity entity)
    {
        this.getLevel().playSound(null, entity.getX(), entity.getY(), entity.getZ(), GCSounds.scaryScape, SoundSource.AMBIENT, 9.0F, 1.4F);
    }
}
