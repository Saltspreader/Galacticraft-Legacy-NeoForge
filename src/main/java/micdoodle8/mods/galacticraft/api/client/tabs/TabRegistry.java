/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.client.tabs;

import net.neoforged.neoforge.common.NeoForge;
import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.neoforged.neoforge.client.event.ScreenEvent;

public final class TabRegistry
{
    private static final ArrayList<AbstractTab> TABS = new ArrayList<>();

    private TabRegistry() {}

    public static void registerTab(AbstractTab tab)
    {
        TABS.add(tab);
    }

    public static ArrayList<AbstractTab> getTabList()
    {
        return TABS;
    }

    public static void registerScreenListener()
    {
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Init.Post.class, event -> {
            if (event.getScreen() instanceof InventoryScreen screen)
            {
                addTabs(screen, InventoryTabVanilla.class, event::addListener);
            }
        });
    }

    public static void addTabs(AbstractContainerScreen<?> screen, Class<? extends AbstractTab> selected, Consumer<AbstractTab> add)
    {
        int offset = 0;
        for (AbstractTab tab : TABS)
        {
            if (tab.shouldAddToList())
            {
                tab.attach(screen, offset);
                tab.active = !selected.equals(tab.getClass());
                add.accept(tab);
                offset += 28;
            }
        }
    }

    public static void openInventoryGui()
    {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null)
        {
            minecraft.player.closeContainer();
            minecraft.gui.setScreen(new InventoryScreen(minecraft.player));
        }
    }
}
