/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.screen;

import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementCheckboxPreLaunch;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementTurnPageButton;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.client.Minecraft;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class GuiPreLaunchChecklist extends Screen implements GuiElementCheckboxPreLaunch.ICheckBoxCallback
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/checklist_book.png");
    private static final int BOOK_SIZE = 192;
    private static final int FIRST_ROW = 25;
    private static final int LAST_ROW = 152;

    private final List<ChecklistRow> rows = new ArrayList<>();
    private final List<GuiElementCheckboxPreLaunch> visibleCheckboxes = new ArrayList<>();
    private final CompoundTag tagCompound;
    private int currentPage;

    public GuiPreLaunchChecklist(List<List<String>> checklistKeys, CompoundTag tagCompound)
    {
        super(Component.translatable("gui.message.prelaunch"));
        this.tagCompound = tagCompound == null ? new CompoundTag() : tagCompound.copy();
        for (List<String> group : checklistKeys)
        {
            if (group.isEmpty())
            {
                continue;
            }
            String section = group.getFirst();
            this.rows.add(new ChecklistRow(section, section, section, true));
            for (String key : group.subList(1, group.size()))
            {
                this.rows.add(new ChecklistRow(section + "." + key + ".key", "checklist." + key + ".key", section, false));
            }
        }
    }

    public static void open(ItemStack checklist)
    {
        CompoundTag saved = GCItemData.read(checklist).getCompound("checklistData").orElse(null);
        Minecraft.getInstance().gui.setScreen(new GuiPreLaunchChecklist(WorldUtil.getAllChecklistKeys(), saved));
    }

    @Override
    protected void init()
    {
        this.visibleCheckboxes.clear();
        int left = (this.width - BOOK_SIZE) / 2;
        int page = 0;
        int y = FIRST_ROW;
        for (int id = 0; id < this.rows.size(); id++)
        {
            ChecklistRow row = this.rows.get(id);
            String label = GCCoreUtil.translate(row.label());
            int rowHeight = Math.max(9, this.font.split(Component.literal(label), 100).size() * this.font.lineHeight);
            if (y > FIRST_ROW && y + rowHeight > LAST_ROW)
            {
                page++;
                y = FIRST_ROW;
            }
            if (page == this.currentPage)
            {
                var checkbox = new GuiElementCheckboxPreLaunch(id, this, left + (row.heading() ? 34 : 39), y, label, 0);
                this.visibleCheckboxes.add(this.addRenderableWidget(checkbox));
            }
            y += rowHeight + this.font.lineHeight / 2;
        }

        if (this.currentPage > page)
        {
            this.currentPage = page;
            this.rebuildWidgets();
            return;
        }
        if (this.currentPage > 0)
        {
            this.addRenderableWidget(new GuiElementTurnPageButton(0, left + 38, 156, false, () -> this.changePage(-1)));
        }
        if (this.currentPage < page)
        {
            this.addRenderableWidget(new GuiElementTurnPageButton(1, left + 120, 156, true, () -> this.changePage(1)));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, (this.width - BOOK_SIZE) / 2, 2,
            0F, 0F, BOOK_SIZE, BOOK_SIZE, 256, 256);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onSelectionChanged(GuiElementCheckboxPreLaunch checkbox, boolean selected)
    {
        ChecklistRow changed = this.rows.get(checkbox.id);
        this.tagCompound.putBoolean(changed.key(), selected);
        if (changed.heading())
        {
            for (ChecklistRow row : this.rows)
            {
                if (row.section().equals(changed.section()))
                {
                    this.tagCompound.putBoolean(row.key(), selected);
                }
            }
            for (GuiElementCheckboxPreLaunch visible : this.visibleCheckboxes)
            {
                visible.isSelected = this.getInitiallySelected(visible);
            }
        }

        Player player = this.minecraft.player;
        ItemStack stack = this.getChecklist(player);
        if (stack != null && !stack.isEmpty())
        {
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(PacketSimple.EnumSimplePacket.S_UPDATE_CHECKLIST,
                GCCoreUtil.getDimensionID(player.level()), new Object[]{this.tagCompound.copy()}));
            GCItemData.update(stack, data -> data.put("checklistData", this.tagCompound.copy()));
        }
    }

    private ItemStack getChecklist(Player player)
    {
        return player == null ? ItemStack.EMPTY : GCCoreUtil.getMatchingItemEitherHand(player, GCItems.prelaunchChecklist);
    }

    @Override
    public boolean canPlayerEdit(GuiElementCheckboxPreLaunch checkbox, Player player)
    {
        ItemStack stack = this.getChecklist(player);
        return stack != null && !stack.isEmpty();
    }

    @Override
    public boolean getInitiallySelected(GuiElementCheckboxPreLaunch checkbox)
    {
        return this.tagCompound.getBooleanOr(this.rows.get(checkbox.id).key(), false);
    }

    @Override
    public void onIntruderInteraction()
    {
    }

    private record ChecklistRow(String key, String label, String section, boolean heading)
    {
    }

    private void changePage(int step)
    {
        this.currentPage += step;
        this.rebuildWidgets();
    }
}
