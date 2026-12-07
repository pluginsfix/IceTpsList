package pluginsfix.icetpslist.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import pluginsfix.icetpslist.config.PluginSettings;
import pluginsfix.icetpslist.domain.TpsSnapshot;
import pluginsfix.icetpslist.monitor.TpsReader;
import pluginsfix.icetpslist.text.Messages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class IceTpsCommand implements CommandExecutor, TabCompleter {

    private static final String PERMISSION_USE = "icetpslist.use";
    private static final String PERMISSION_ADMIN = "icetpslist.admin";

    private final PluginSettings settings;
    private final Messages messages;
    private final Runnable reloadAction;

    public IceTpsCommand(PluginSettings settings, Messages messages, Runnable reloadAction) {
        this.settings = settings;
        this.messages = messages;
        this.reloadAction = reloadAction;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (!sender.hasPermission(PERMISSION_USE)) {
            messages.send(sender, "command.no-permission");
            return true;
        }

        if (args.length == 0) {
            TpsSnapshot snapshot = TpsReader.capture();
            Map<String, String> placeholders = TpsReader.buildPlaceholders(
                    snapshot,
                    settings.current().evaluator(),
                    messages
            );
            messages.send(sender, "tps-list", placeholders);
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("help")) {
            messages.send(sender, "command.help");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission(PERMISSION_ADMIN)) {
                messages.send(sender, "command.no-permission");
                return true;
            }
            reloadAction.run();
            messages.send(sender, "command.reloaded");
            return true;
        }

        messages.send(sender, "command.usage");
        return true;
    }

    @Override
    public List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (args.length != 1) {
            return Collections.emptyList();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> suggestions = new ArrayList<>();
        if (sender.hasPermission(PERMISSION_USE) && "help".startsWith(prefix)) {
            suggestions.add("help");
        }
        if (sender.hasPermission(PERMISSION_ADMIN) && "reload".startsWith(prefix)) {
            suggestions.add("reload");
        }
        return suggestions;
    }
}
