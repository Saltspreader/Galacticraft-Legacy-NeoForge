package micdoodle8.mods.galacticraft.core.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public abstract class GalacticraftCommand
{
    public final void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        dispatcher.register(Commands.literal(this.getName())
            .requires(source -> this.checkPermission(source.getServer(), source))
            .executes(context -> this.run(context.getSource(), new String[0]))
            .then(Commands.argument("arguments", StringArgumentType.greedyString())
                .suggests((context, builder) -> this.suggest(context.getSource(), builder))
                .executes(context -> this.run(context.getSource(), StringArgumentType.getString(context, "arguments").trim().split("\\s+")))));
    }

    private int run(CommandSourceStack source, String[] arguments) throws CommandSyntaxException
    {
        for (int i = 0; i < arguments.length; i++)
        {
            if (this.isUsernameIndex(arguments, i) && arguments[i].startsWith("@"))
            {
                StringReader reader = new StringReader(arguments[i]);
                var selector = EntityArgument.players().parse(reader, source);
                if (reader.canRead())
                {
                    throw commandError("Invalid player selector: " + arguments[i]);
                }

                List<ServerPlayer> players = selector.findPlayers(source);
                for (ServerPlayer player : players)
                {
                    String[] expanded = arguments.clone();
                    expanded[i] = player.getScoreboardName();
                    this.execute(source.getServer(), source, expanded);
                }
                return players.size();
            }
        }
        this.execute(source.getServer(), source, arguments);
        return 1;
    }

    private CompletableFuture<Suggestions> suggest(CommandSourceStack source, SuggestionsBuilder builder)
    {
        String remaining = builder.getRemaining();
        String[] parts = remaining.split("\\s+", -1);
        List<String> suggestions = this.getTabCompletions(source.getServer(), source, parts, BlockPos.containing(source.getPosition()));
        if (suggestions == null || suggestions.isEmpty())
        {
            return builder.buildFuture();
        }
        SuggestionsBuilder lastWord = builder.createOffset(builder.getInput().length() - parts[parts.length - 1].length());
        suggestions.forEach(lastWord::suggest);
        return lastWord.buildFuture();
    }

    public boolean checkPermission(MinecraftServer server, CommandSourceStack source)
    {
        var check = switch (this.getRequiredPermissionLevel())
        {
            case 0 -> Commands.LEVEL_ALL;
            case 1 -> Commands.LEVEL_MODERATORS;
            case 2 -> Commands.LEVEL_GAMEMASTERS;
            case 3 -> Commands.LEVEL_ADMINS;
            default -> Commands.LEVEL_OWNERS;
        };
        return check.check(source.permissions());
    }

    public List<String> getTabCompletions(MinecraftServer server, CommandSourceStack source, String[] args, BlockPos pos)
    {
        return List.of();
    }

    public boolean isUsernameIndex(String[] args, int index)
    {
        return false;
    }

    protected static List<String> getListOfStringsMatchingLastWord(String[] args, String... options)
    {
        return getListOfStringsMatchingLastWord(args, Arrays.asList(options));
    }

    protected static List<String> getListOfStringsMatchingLastWord(String[] args, Collection<String> options)
    {
        String prefix = args[args.length - 1].toLowerCase(Locale.ROOT);
        return options.stream().filter(option -> option.toLowerCase(Locale.ROOT).startsWith(prefix)).toList();
    }

    protected static CommandSyntaxException commandError(String message)
    {
        return new SimpleCommandExceptionType(Component.literal(message == null ? "Galacticraft command failed" : message)).create();
    }

    protected static void notifyCommandListener(CommandSourceStack source, String message, Object... arguments)
    {
        source.sendSuccess(() -> Component.translatable(message, arguments), true);
    }

    public abstract String getName();

    public abstract String getUsage(CommandSourceStack source);

    public abstract int getRequiredPermissionLevel();

    public abstract void execute(MinecraftServer server, CommandSourceStack source, String[] args) throws CommandSyntaxException;
}
