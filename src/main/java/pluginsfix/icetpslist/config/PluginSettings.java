package pluginsfix.icetpslist.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import pluginsfix.icetpslist.domain.TpsStatusEvaluator;
import pluginsfix.icetpslist.domain.TpsThreshold;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

public final class PluginSettings {

    private static final int MIN_INTERVAL_SECONDS = 1;
    private static final int DEFAULT_CHECK_INTERVAL_SECONDS = 5;
    private static final int DEFAULT_ALERT_COOLDOWN_SECONDS = 60;

    private final Plugin plugin;
    private final Path configPath;
    private final Logger logger;

    private volatile SettingsSnapshot snapshot;

    public PluginSettings(Plugin plugin) {
        this.plugin = plugin;
        this.configPath = plugin.getDataFolder().toPath().resolve("config.yml");
        this.logger = plugin.getLogger();
        reload();
    }

    public void reload() {
        if (!Files.exists(configPath)) {
            plugin.saveResource("config.yml", false);
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(configPath.toFile());

        int checkIntervalSeconds = Math.max(
                MIN_INTERVAL_SECONDS,
                yaml.getInt("monitor.check-interval-seconds", DEFAULT_CHECK_INTERVAL_SECONDS)
        );
        int alertCooldownSeconds = Math.max(
                0,
                yaml.getInt("monitor.alert-cooldown-seconds", DEFAULT_ALERT_COOLDOWN_SECONDS)
        );
        Set<String> alertStatuses = new HashSet<>(yaml.getStringList("monitor.alert-statuses"));
        boolean tabListEnabled = yaml.getBoolean("tab-list.enabled", false);

        List<TpsThreshold> thresholds = readThresholds(yaml);
        TpsStatusEvaluator evaluator = new TpsStatusEvaluator(thresholds);

        this.snapshot = new SettingsSnapshot(
                checkIntervalSeconds,
                alertCooldownSeconds * 1000L,
                Set.copyOf(alertStatuses),
                tabListEnabled,
                evaluator
        );
    }

    private List<TpsThreshold> readThresholds(YamlConfiguration yaml) {
        ConfigurationSection section = yaml.getConfigurationSection("thresholds");
        List<TpsThreshold> thresholds = new ArrayList<>();
        if (section != null) {
            for (String key : section.getKeys(false)) {
                double minTps = section.getDouble(key + ".min-tps", -1.0);
                if (minTps < 0.0 || !Double.isFinite(minTps)) {
                    logger.warning("Invalid min-tps for threshold '" + key + "', skipping");
                    continue;
                }
                thresholds.add(new TpsThreshold(key, minTps));
            }
        }
        if (thresholds.isEmpty()) {
            logger.warning("No valid thresholds found in config.yml, using emergency fallback");
            thresholds.add(new TpsThreshold("excellent", 18.0));
            thresholds.add(new TpsThreshold("normal", 16.5));
            thresholds.add(new TpsThreshold("low", 13.0));
            thresholds.add(new TpsThreshold("critical", 0.0));
        }
        return thresholds;
    }

    public SettingsSnapshot current() {
        return snapshot;
    }

    public record SettingsSnapshot(
            int checkIntervalSeconds,
            long alertCooldownMillis,
            Set<String> alertStatuses,
            boolean tabListEnabled,
            TpsStatusEvaluator evaluator
    ) {
    }
}
