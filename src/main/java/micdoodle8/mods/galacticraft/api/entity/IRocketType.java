/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.entity;

import net.minecraft.locale.Language;

public interface IRocketType
{

    enum EnumRocketType
    {

        DEFAULT(0, "", false, 2),
        INVENTORY27(1, "gui.rocket_type.0", false, 20),
        INVENTORY36(2, "gui.rocket_type.1", false, 38),
        INVENTORY54(3, "gui.rocket_type.2", false, 56),
        PREFUELED(4, "gui.rocket_type.3", true, 2);

        private int index;
        private final String tooltipKey;
        private boolean preFueled;
        private int inventorySpace;

        private EnumRocketType(int index, String tooltipKey, boolean preFueled, int inventorySpace)
        {
            this.index = index;
            this.tooltipKey = tooltipKey;
            this.preFueled = preFueled;
            this.inventorySpace = inventorySpace;
        }

        public String getTooltip()
        {
            return this.tooltipKey.isEmpty() ? "" : Language.getInstance().getOrDefault(this.tooltipKey);
        }

        public int getIndex()
        {
            return this.index;
        }

        public int getInventorySpace()
        {
            return this.inventorySpace;
        }

        public boolean getPreFueled()
        {
            return this.preFueled;
        }
    }

    EnumRocketType getRocketType();

    int getRocketTier();
}
