package micdoodle8.mods.galacticraft.core.mixin;

import micdoodle8.mods.galacticraft.core.datafix.CoreTileEntityFixer;
import micdoodle8.mods.galacticraft.planets.datafix.PlanetsTileEntityFixer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SerializableChunkData.class)
abstract class SerializableChunkDataMixin
{
    @Unique
    private static final CoreTileEntityFixer galacticraft$coreTiles = new CoreTileEntityFixer();
    @Unique
    private static final PlanetsTileEntityFixer galacticraft$planetTiles = new PlanetsTileEntityFixer();

    @Inject(method = "read", at = @At("HEAD"), remap = false)
    private void galacticraft$fixLegacyBlockEntityIds(ServerLevel level, PoiManager pointsOfInterest, RegionStorageInfo storage,
        ChunkPos pos, CallbackInfoReturnable<ProtoChunk> callback)
    {
        SerializableChunkData chunk = (SerializableChunkData) (Object) this;
        for (var tag : chunk.blockEntities())
        {
            galacticraft$coreTiles.fixTagCompound(tag);
            galacticraft$planetTiles.fixTagCompound(tag);
        }
    }
}
