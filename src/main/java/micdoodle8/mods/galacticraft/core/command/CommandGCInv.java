/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.inventory.InventoryExtended;

public class CommandGCInv extends GalacticraftCommand
{

    @Override
    public String getUsage(CommandSourceStack var1)
    {
        return "/" + this.getName() + " [save|restore|drop|clear] <playername>";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 2;
    }

    @Override
    public String getName()
    {
        return "gcinv";
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, CommandSourceStack sender, String[] args, BlockPos pos)
    {
        if (args.length == 1)
        {
            return getListOfStringsMatchingLastWord(args, "save", "restore", "drop", "clear");
        }
        if (args.length == 2)
        {
            return getListOfStringsMatchingLastWord(args, sender.getOnlinePlayerNames());
        }
        return null;
    }

    @Override
    public boolean isUsernameIndex(String[] par1ArrayOfStr, int par2)
    {
        return par2 == 1;
    }

    @Override
    public void execute(MinecraftServer server, CommandSourceStack sender, String[] args) throws CommandSyntaxException
    {
        if (args.length != 2)
        {
            throw commandError("Usage: " + this.getUsage(sender));
        }

        ServerPlayer player = server.getPlayerList().getPlayerByName(args[1]);
        String name = (player == null ? args[1] : player.getScoreboardName()).toLowerCase(Locale.ROOT);
        String action = args[0].toLowerCase(Locale.ROOT);
        if ("restore".equals(action))
        {
            GCInvSaveData data = requireSaveData(server);
            if (!data.allowRestore(name))
            {
                throw commandError("No Galacticraft inventory is saved for " + args[1]);
            }
            if (player != null)
            {
                doLoad(player);
            }
            return;
        }

        if (player == null || player.isRemoved())
        {
            throw commandError("Player is not online: " + args[1]);
        }

        InventoryExtended inventory = GCPlayerStats.get(player).getExtendedInventory();
        switch (action)
        {
            case "drop" -> inventory.dropExtendedItems(player);
            case "clear" -> inventory.clearContent();
            case "save" -> {
                GCInvSaveData data = requireSaveData(server);
                List<ItemStack> items = new ArrayList<>(inventory.getContainerSize());
                for (int slot = 0; slot < inventory.getContainerSize(); slot++)
                {
                    items.add(inventory.getItem(slot));
                }
                data.save(name, items);
                inventory.clearContent();
            }
            default -> throw commandError("Usage: " + this.getUsage(sender));
        }
    }

    private static GCInvSaveData requireSaveData(MinecraftServer server) throws CommandSyntaxException
    {
        GCInvSaveData data = GCInvSaveData.get(server);
        if (data == null)
        {
            throw commandError("Galacticraft inventory recovery data could not be loaded");
        }
        return data;
    }

    public static void doLoad(ServerPlayer player)
    {
        GCInvSaveData data = GCInvSaveData.get(player.level().getServer());
        if (data == null)
        {
            return;
        }

        String name = player.getScoreboardName().toLowerCase(Locale.ROOT);
        List<ItemStack> saved = data.inventoryToRestore(name);
        if (saved == null)
        {
            return;
        }

        InventoryExtended inventory = GCPlayerStats.get(player).getExtendedInventory();
        for (int slot = 0; slot < Math.min(saved.size(), inventory.getContainerSize()); slot++)
        {
            inventory.setItem(slot, saved.get(slot).copy());
        }
        data.restored(name);
    }
}
