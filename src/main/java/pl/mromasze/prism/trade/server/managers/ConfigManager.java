package pl.mromasze.prism.trade.server.managers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.FileConfiguration;
import pl.mromasze.prism.trade.server.AuthPlugin;

public class ConfigManager {

    private final AuthPlugin plugin;
    private FileConfiguration config;
    private final MiniMessage miniMessage;

    public ConfigManager(AuthPlugin plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
        this.miniMessage = MiniMessage.miniMessage();
        // Defaults are now largely handled by the config.yml file in resources
        // but we can keep loadDefaults() if we want to ensure new keys are added.
        loadDefaults(); 
    }
    
    public void reload() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    private void loadDefaults() {
        config.addDefault("settings.allow_nether", false);
        config.addDefault("settings.allow_end", false);
        config.addDefault("settings.tpa_timeout", 60);
        
        // Add defaults for messages (just in case)
        config.addDefault("messages.nether_disabled", "<red>The Nether is currently disabled.");
        config.addDefault("messages.end_disabled", "<red>The End is currently disabled.");
        
        config.options().copyDefaults(true);
        plugin.saveConfig();
    }

    public Component getMessage(String key) {
        String prefix = config.getString("messages.prefix", "");
        String message = config.getString("messages." + key, "Message not found: " + key);
        return miniMessage.deserialize(prefix + message);
    }
    
    public Component getMessage(String key, String... placeholders) {
        String prefix = config.getString("messages.prefix", "");
        String message = config.getString("messages." + key, "Message not found: " + key);
        
        for (int i = 0; i < placeholders.length; i += 2) {
            if (i + 1 < placeholders.length) {
                message = message.replace(placeholders[i], placeholders[i + 1]);
            }
        }
        
        return miniMessage.deserialize(prefix + message);
    }
    
    public boolean getBoolean(String path) {
        return config.getBoolean(path);
    }
    
    public int getInt(String path) {
        return config.getInt(path);
    }

    public void setSpawn(org.bukkit.Location location) {
        config.set("spawn.world", location.getWorld().getName());
        config.set("spawn.x", location.getX());
        config.set("spawn.y", location.getY());
        config.set("spawn.z", location.getZ());
        config.set("spawn.yaw", location.getYaw());
        config.set("spawn.pitch", location.getPitch());
        plugin.saveConfig();
    }

    public org.bukkit.Location getSpawn() {
        if (!config.contains("spawn.world")) return null;
        String worldName = config.getString("spawn.world");
        org.bukkit.World world = org.bukkit.Bukkit.getWorld(worldName);
        if (world == null) return null;
        return new org.bukkit.Location(world,
                config.getDouble("spawn.x"),
                config.getDouble("spawn.y"),
                config.getDouble("spawn.z"),
                (float) config.getDouble("spawn.yaw"),
                (float) config.getDouble("spawn.pitch"));
    }
}