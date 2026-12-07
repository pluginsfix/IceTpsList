package pluginsfix.icetpslist;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import pluginsfix.icetpslist.command.IceTpsCommand;
import pluginsfix.icetpslist.config.PluginSettings;
import pluginsfix.icetpslist.hook.PlaceholderApiHook;
import pluginsfix.icetpslist.monitor.TpsMonitorTask;
import pluginsfix.icetpslist.text.Messages;

public final class IceTpsList extends JavaPlugin {

    private PluginSettings settings;
    private Messages messages;
    private TpsMonitorTask monitorTask;
    private PlaceholderApiHook placeholderHook;

    @Override
    public void onEnable() {
        this.settings = new PluginSettings(this);
        this.messages = new Messages(this);
        this.monitorTask = new TpsMonitorTask(this, settings, messages);
        this.monitorTask.start();

        PluginCommand command = getCommand("icetps");
        if (command != null) {
            IceTpsCommand executor = new IceTpsCommand(settings, messages, this::reloadPlugin);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            this.placeholderHook = new PlaceholderApiHook(this, settings, messages, monitorTask);
            this.placeholderHook.register();
        }
    }

    @Override
    public void onDisable() {
        if (placeholderHook != null) {
            placeholderHook.unregister();
            placeholderHook = null;
        }
        if (monitorTask != null) {
            monitorTask.stop();
        }
    }

    private void reloadPlugin() {
        settings.reload();
        messages.reload();
        monitorTask.reload();
    }
}
