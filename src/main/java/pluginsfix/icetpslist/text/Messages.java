package pluginsfix.icetpslist.text;

import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;

public final class Messages {

    private static final String PREFIX_MESSAGE = "[message] ";
    private static final String PREFIX_ACTIONBAR = "[actionbar] ";
    private static final String PREFIX_SOUND = "[sound] ";

    private final Plugin plugin;
    private final Path messagesPath;
    private final Logger logger;

    private volatile Map<String, List<String>> listEntries = Map.of();
    private volatile Map<String, String> stringEntries = Map.of();

    public Messages(Plugin plugin) {
        this.plugin = plugin;
        this.messagesPath = plugin.getDataFolder().toPath().resolve("messages.yml");
        this.logger = plugin.getLogger();
        reload();
    }

    public void reload() {
        if (!Files.exists(messagesPath)) {
            plugin.saveResource("messages.yml", false);
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(messagesPath.toFile());
        Map<String, List<String>> loadedLists = new HashMap<>();
        Map<String, String> loadedStrings = new HashMap<>();
        collectEntries("", yaml, loadedLists, loadedStrings);
        this.listEntries = Map.copyOf(loadedLists);
        this.stringEntries = Map.copyOf(loadedStrings);
    }

    private void collectEntries(
            String prefix,
            ConfigurationSection section,
            Map<String, List<String>> lists,
            Map<String, String> strings
    ) {
        for (String key : section.getKeys(false)) {
            String fullKey = prefix.isEmpty() ? key : prefix + "." + key;
            if (section.isConfigurationSection(key)) {
                ConfigurationSection child = section.getConfigurationSection(key);
                if (child != null) {
                    collectEntries(fullKey, child, lists, strings);
                }
            } else if (section.isList(key)) {
                lists.put(fullKey, List.copyOf(section.getStringList(key)));
            } else if (section.isString(key)) {
                String value = section.getString(key);
                if (value != null) {
                    strings.put(fullKey, value);
                }
            }
        }
    }

    public String rawString(String key) {
        String value = stringEntries.get(key);
        if (value == null) {
            logger.warning("Missing string key in messages.yml: " + key);
            return "";
        }
        return value;
    }

    public Component component(String key, Map<String, String> placeholders) {
        return ColorTranslator.toComponent(applyPlaceholders(rawString(key), placeholders));
    }

    public void send(CommandSender sender, String key) {
        send(sender, key, Map.of());
    }

    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        List<String> lines = listEntries.get(key);
        if (lines == null) {
            logger.warning("Missing message list key in messages.yml: " + key);
            return;
        }
        for (String line : lines) {
            dispatchLine(sender, applyPlaceholders(line, placeholders));
        }
    }

    private void dispatchLine(CommandSender sender, String line) {
        if (line.startsWith(PREFIX_MESSAGE)) {
            String body = line.substring(PREFIX_MESSAGE.length());
            sender.sendMessage(ColorTranslator.toComponent(body));
            return;
        }
        if (line.startsWith(PREFIX_ACTIONBAR)) {
            if (sender instanceof Player player) {
                String body = line.substring(PREFIX_ACTIONBAR.length());
                player.sendActionBar(ColorTranslator.toComponent(body));
            }
            return;
        }
        if (line.startsWith(PREFIX_SOUND)) {
            if (sender instanceof Player player) {
                String soundName = line.substring(PREFIX_SOUND.length()).trim();
                playSound(player, soundName);
            }
            return;
        }
        sender.sendMessage(ColorTranslator.toComponent(line));
    }

    private void playSound(Player player, String soundName) {
        if (soundName.isEmpty()) {
            return;
        }
        Sound sound = resolveSound(soundName);
        if (sound == null) {
            logger.warning("Unknown sound in messages.yml: " + soundName);
            return;
        }
        player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
    }

    private Sound resolveSound(String soundName) {
        String normalized = soundName.toLowerCase(Locale.ROOT).replace('_', '.');
        NamespacedKey key = NamespacedKey.fromString(normalized);
        if (key == null) {
            return null;
        }
        return Registry.SOUNDS.get(key);
    }

    private String applyPlaceholders(String template, Map<String, String> placeholders) {
        if (placeholders.isEmpty() || template.isEmpty()) {
            return template;
        }
        String result = template;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return result;
    }
}
