/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities.player;

import java.lang.ref.WeakReference;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class GCCapabilities
{
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Constants.ASSET_PREFIX);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<GCPlayerStats>> PLAYER_STATS =
            ATTACHMENTS.register("player_stats", () -> AttachmentType.builder(GCCapabilities::createStats)
                    .serialize(new IAttachmentSerializer<GCPlayerStats>()
                    {
                        @Override
                        public GCPlayerStats read(IAttachmentHolder holder, ValueInput input)
                        {
                            ServerPlayer player = (ServerPlayer) holder;
                            GCPlayerStats stats = createStats(player);
                            input.read("data", CompoundTag.CODEC)
                                    .ifPresent(data -> stats.loadNBTData(player.registryAccess(), data));
                            return stats;
                        }

                        @Override
                        public boolean write(GCPlayerStats stats, ValueOutput output)
                        {
                            ServerPlayer player = stats.getPlayer().get();
                            if (player == null)
                            {
                                return false;
                            }
                            CompoundTag data = new CompoundTag();
                            stats.saveNBTData(player.registryAccess(), data);
                            output.store("data", CompoundTag.CODEC, data);
                            return true;
                        }
                    }).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<GCPlayerStatsClient>> CLIENT_PLAYER_STATS =
            ATTACHMENTS.register("player_stats_client", () -> AttachmentType.<GCPlayerStatsClient>builder(StatsClientCapability::new).build());

    private GCCapabilities()
    {
    }

    public static void register(IEventBus modBus)
    {
        ATTACHMENTS.register(modBus);
    }

    private static GCPlayerStats createStats(IAttachmentHolder holder)
    {
        GCPlayerStats stats = new StatsCapability();
        stats.setPlayer(new WeakReference<>((ServerPlayer) holder));
        return stats;
    }
}
