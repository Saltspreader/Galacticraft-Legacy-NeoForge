package micdoodle8.mods.galacticraft.core.util;

import java.net.URI;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;

public final class GCChat
{
    private GCChat()
    {
    }

    public static Component wikiLink(String titleKey, String page, boolean showPage)
    {
        String host = "wiki." + Constants.PREFIX + "com";
        String path = "/wiki" + page;
        return Component.translatable(titleKey).withStyle(ChatFormatting.WHITE)
            .append(Component.literal(": ").withStyle(ChatFormatting.WHITE))
            .append(Component.literal(" " + host + (showPage ? path : "")).withStyle(style ->
                style.withColor(ChatFormatting.GREEN)
                    .withClickEvent(new ClickEvent.OpenUrl(URI.create("http://" + host + path)))
                    .withHoverEvent(new HoverEvent.ShowText(
                        Component.translatable("gui.message.clicklink").withStyle(ChatFormatting.YELLOW)))));
    }
}
