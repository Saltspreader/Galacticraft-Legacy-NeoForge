/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
  * Repackaged and adapted for Galacticraft on 2026-12-03.
 * Source: https://github.com/neoforged/NeoForge/tree/22e6541d5709e8dd26d283f16a000624847b68df
 */

package micdoodle8.mods.galacticraft.core.compat.transfer.items.wrapper;

import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;

/**
 * @deprecated Use {@link PlayerInventoryWrapper} instead, in particular {@link PlayerInventoryWrapper#getHandSlot} for the offhand only.
 */
@Deprecated(since = "1.21.9", forRemoval = true)
public class PlayerOffhandInvWrapper extends RangedWrapper {
    public PlayerOffhandInvWrapper(Inventory inv) {
        super(new InvWrapper(inv), Inventory.SLOT_OFFHAND, Inventory.SLOT_OFFHAND + 1);
    }
}
