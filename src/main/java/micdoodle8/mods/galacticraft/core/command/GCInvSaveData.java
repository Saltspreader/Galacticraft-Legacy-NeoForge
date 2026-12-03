/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.command;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;

public final class GCInvSaveData extends SavedData
{
    static final Codec<GCInvSaveData> CODEC = Codec.unboundedMap(Codec.STRING, ItemStack.OPTIONAL_CODEC.listOf())
        .fieldOf("inventories").codec().xmap(GCInvSaveData::new, data -> data.inventories);
    private static final SavedDataType<GCInvSaveData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "inventory_recovery"), GCInvSaveData::new, CODEC, null);

    private final Map<String, List<ItemStack>> inventories;
    private final Set<String> heldForRestore = new HashSet<>();

    private GCInvSaveData()
    {
        this(Map.of());
    }

    private GCInvSaveData(Map<String, List<ItemStack>> inventories)
    {
        this.inventories = new HashMap<>(inventories);
    }

    static GCInvSaveData get(MinecraftServer server)
    {
        var storage = server.overworld().getDataStorage();
        GCInvSaveData data = storage.get(TYPE);
        if (data != null)
        {
            return data;
        }

        Path root = server.getWorldPath(LevelResource.ROOT);
        Path legacy = root.resolve("galacticraft/GCInv_savefile.dat");
        if (!Files.isRegularFile(legacy))
        {
            legacy = root.resolve("data/GCInv_savefile.dat");
        }
        if (!Files.isRegularFile(legacy))
        {
            return storage.computeIfAbsent(TYPE);
        }

        try
        {
            data = readLegacy(NbtIo.readCompressed(legacy, NbtAccounter.defaultQuota()), server.registryAccess());
            data.setDirty();
            storage.set(TYPE, data);
            return data;
        }
        catch (IOException | RuntimeException error)
        {
            LogUtils.getLogger().error("Could not read Galacticraft inventory recovery file {}", legacy, error);
            return null;
        }
    }

    static GCInvSaveData readLegacy(CompoundTag file, HolderLookup.Provider registries)
    {
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        int oldVersion = file.getIntOr("DataVersion", 1343);
        int newVersion = SharedConstants.getCurrentVersion().dataVersion().version();
        CompoundTag data = file.getCompoundOrEmpty("data");
        Map<String, List<ItemStack>> recovered = new HashMap<>();
        for (String player : data.keySet())
        {
            List<ItemStack> items = new ArrayList<>(Collections.nCopies(6, ItemStack.EMPTY));
            for (var tag : data.getListOrEmpty(player))
            {
                if (!(tag instanceof CompoundTag entry))
                {
                    continue;
                }
                int slot = (entry.getByteOr("Slot", (byte) 0) & 255) - 200;
                if (slot < 0 || slot >= items.size())
                {
                    continue;
                }

                ItemStack item;
                if (entry.contains("Count"))
                {
                    var fixed = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, entry), oldVersion, newVersion);
                    item = ItemStack.CODEC.parse(ops, fixed.getValue()).getOrThrow();
                }
                else
                {
                    item = entry.read(ItemStack.MAP_CODEC, ops).orElseThrow();
                }
                String id = entry.getStringOr("id", "");
                if (id.startsWith(Constants.MOD_ID_CORE + ":") || id.startsWith(Constants.MOD_ID_PLANETS + ":"))
                {
                    GCItemData.setLegacyMetadata(item, entry.getIntOr("Damage", 0));
                }
                items.set(slot, item);
            }
            recovered.put(player.toLowerCase(Locale.ROOT), items);
        }
        return new GCInvSaveData(recovered);
    }

    void save(String player, List<ItemStack> inventory)
    {
        this.inventories.put(player, inventory.stream().map(ItemStack::copy).toList());
        this.heldForRestore.add(player);
        this.setDirty();
    }

    boolean allowRestore(String player)
    {
        this.heldForRestore.remove(player);
        return this.inventories.containsKey(player);
    }

    List<ItemStack> inventoryToRestore(String player)
    {
        return this.heldForRestore.contains(player) ? null : this.inventories.get(player);
    }

    void restored(String player)
    {
        this.inventories.remove(player);
        this.setDirty();
    }
}
