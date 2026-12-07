package pluginsfix.icetpslist.monitor;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import pluginsfix.icetpslist.config.PluginSettings;
import pluginsfix.icetpslist.domain.AlertTracker;
import pluginsfix.icetpslist.domain.TpsSnapshot;
import pluginsfix.icetpslist.text.Messages;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public final class TpsMonitorTask {

    private static final long TICKS_PER_SECOND = 20L;
    private static final String NOTIFY_PERMISSION = "icetpslist.notify";

    private final Plugin plugin;
    private final PluginSettings settings;
    private final Messages messages;
    private final AlertTracker alertTracker;
    private final AtomicReference<TpsSnapshot> latestSnapshot;

    private ScheduledTask scheduledTask;
    private int currentIntervalSeconds;

    public TpsMonitorTask(Plugin plugin, PluginSettings settings, Messages messages) {
        this.plugin = plugin;
        this.settings = settings;
        this.messages = messages;
        PluginSettings.SettingsSnapshot initial = settings.current();
        this.alertTracker = new AlertTracker(initial.alertCooldownMillis());
        this.latestSnapshot = new AtomicReference<>(TpsReader.capture());
        this.currentIntervalSeconds = initial.checkIntervalSeconds();
    }

    public void start() {
        schedule(currentIntervalSeconds);
    }

    public void reload() {
        PluginSettings.SettingsSnapshot current = settings.current();
        alertTracker.updateCooldownMillis(current.alertCooldownMillis());
        if (current.checkIntervalSeconds() != currentIntervalSeconds) {
            currentIntervalSeconds = current.checkIntervalSeconds();
            stop();
            schedule(currentIntervalSeconds);
        }
    }

    public void stop() {
        if (scheduledTask != null) {
            scheduledTask.cancel();
            scheduledTask = null;
        }
    }

    public TpsSnapshot latestSnapshot() {
        return latestSnapshot.get();
    }

    private void schedule(int intervalSeconds) {
        long periodTicks = intervalSeconds * TICKS_PER_SECOND;
        this.scheduledTask = Bukkit.getGlobalRegionScheduler().runAtFixedRate(
                plugin,
                task -> tick(),
                periodTicks,
                periodTicks
        );
    }

    private void tick() {
        TpsSnapshot snapshot = TpsReader.capture();
        latestSnapshot.set(snapshot);

        PluginSettings.SettingsSnapshot current = settings.current();
        String statusKey = current.evaluator().evaluateKey(snapshot.tps1m());
        Map<String, String> placeholders = TpsReader.buildPlaceholders(snapshot, current.evaluator(), messages);

        boolean sendAlert = alertTracker.shouldAlert(
                statusKey,
                current.alertStatuses(),
                System.currentTimeMillis()
        );

        if (sendAlert) {
            notifyAuthorizedPlayers(placeholders);
        }

        if (current.tabListEnabled()) {
            updateTabList(placeholders);
        }
    }

    private void notifyAuthorizedPlayers(Map<String, String> placeholders) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.hasPermission(NOTIFY_PERMISSION)) {
                continue;
            }
            player.getScheduler().run(plugin, task -> {
                if (player.isOnline()) {
                    messages.send(player, "alert.low-tps", placeholders);
                }
            }, null);
        }
    }

    private void updateTabList(Map<String, String> placeholders) {
        Component header = messages.component("tab.header", placeholders);
        Component footer = messages.component("tab.footer", placeholders);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.getScheduler().run(plugin, task -> {
                if (player.isOnline()) {
                    player.sendPlayerListHeaderAndFooter(header, footer);
                }
            }, null);
        }
    }
}
