package pluginsfix.icetpslist.hook;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import pluginsfix.icetpslist.config.PluginSettings;
import pluginsfix.icetpslist.domain.TpsSnapshot;
import pluginsfix.icetpslist.domain.TpsStatusEvaluator;
import pluginsfix.icetpslist.monitor.TpsMonitorTask;
import pluginsfix.icetpslist.text.ColorTranslator;
import pluginsfix.icetpslist.text.Messages;

public final class PlaceholderApiHook extends PlaceholderExpansion {

    private final Plugin plugin;
    private final PluginSettings settings;
    private final Messages messages;
    private final TpsMonitorTask monitorTask;

    public PlaceholderApiHook(
            Plugin plugin,
            PluginSettings settings,
            Messages messages,
            TpsMonitorTask monitorTask
    ) {
        this.plugin = plugin;
        this.settings = settings;
        this.messages = messages;
        this.monitorTask = monitorTask;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "icetpslist";
    }

    @Override
    public @NotNull String getAuthor() {
        return "pluginsfix";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        TpsSnapshot snapshot = monitorTask.latestSnapshot();
        TpsStatusEvaluator evaluator = settings.current().evaluator();

        return switch (params) {
            case "tps_1m" -> evaluator.formatTps(snapshot.tps1m());
            case "tps_5m" -> evaluator.formatTps(snapshot.tps5m());
            case "tps_15m" -> evaluator.formatTps(snapshot.tps15m());
            case "mspt" -> evaluator.formatMspt(snapshot.mspt());
            case "status", "status_1m" -> formattedStatus(evaluator.evaluateKey(snapshot.tps1m()));
            case "status_5m" -> formattedStatus(evaluator.evaluateKey(snapshot.tps5m()));
            case "status_15m" -> formattedStatus(evaluator.evaluateKey(snapshot.tps15m()));
            case "status_raw_1m" -> evaluator.evaluateKey(snapshot.tps1m());
            case "status_raw_5m" -> evaluator.evaluateKey(snapshot.tps5m());
            case "status_raw_15m" -> evaluator.evaluateKey(snapshot.tps15m());
            default -> null;
        };
    }

    private String formattedStatus(String statusKey) {
        return ColorTranslator.toLegacySection(messages.rawString("statuses." + statusKey));
    }
}
