/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.recipe;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.event.MutableEvent;

/**
 * These events are used internally to perform actions when Galacticraft is
 * installed, without needing to include unnecessary classes. There is no need
 * to subscribe to these events.
 */
public abstract class SchematicEvent extends MutableEvent
{

    public ISchematicPage page;

    public SchematicEvent(ISchematicPage page)
    {
        this.page = page;
    }

    public static final class Unlock extends SchematicEvent
    {
        public static final EventBus<Unlock> BUS = EventBus.create(Unlock.class);

        public ServerPlayer player;

        public Unlock(ServerPlayer player, ISchematicPage page)
        {
            super(page);
            this.player = player;
        }
    }

    public static final class FlipPage extends SchematicEvent
    {
        public static final EventBus<FlipPage> BUS = EventBus.create(FlipPage.class);

        public int index;
        public int direction;
        public Screen currentGui;

        public FlipPage(Screen cs, ISchematicPage page, int index, int direction)
        {
            super(page);
            this.currentGui = cs;
            this.index = index;
            this.direction = direction;
        }
    }
}
