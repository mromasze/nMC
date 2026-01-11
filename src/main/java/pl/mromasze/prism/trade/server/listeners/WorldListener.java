package pl.mromasze.prism.trade.server.listeners;

import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import pl.mromasze.prism.trade.server.AuthPlugin;

public class WorldListener implements Listener {

    private final AuthPlugin plugin;

    public WorldListener(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onWeatherChange(org.bukkit.event.weather.WeatherChangeEvent event) {
        if (event.toWeatherState()) { // It is going to rain
            // Delay slightly to ensure world state is consistent or just run immediately
            // Weather change happens before the rain starts visually usually.
            plugin.getVoteManager().startRainVote();
        }
    }

    @EventHandler
    public void onPortal(PlayerPortalEvent event) {
        World.Environment toEnvironment = event.getTo().getWorld().getEnvironment();
        
        if (toEnvironment == World.Environment.NETHER) {
            if (!plugin.getConfigManager().getBoolean("settings.allow_nether")) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(plugin.getConfigManager().getMessage("nether_disabled"));
            }
        } else if (toEnvironment == World.Environment.THE_END) {
             if (!plugin.getConfigManager().getBoolean("settings.allow_end")) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(plugin.getConfigManager().getMessage("end_disabled"));
            }
        }
    }
    
    // Also block teleportation if it's not a portal (e.g. /tp) if you want strict blocking,
    // but usually portal blocking is enough for survival. 
    // Let's add it for safety to strictly enforce the rule.
    @EventHandler
    public void onTeleport(PlayerTeleportEvent event) {
        if (event.getTo() == null || event.getTo().getWorld() == null) return;
        
        World.Environment toEnvironment = event.getTo().getWorld().getEnvironment();
        
        // Only check if changing worlds
        if (event.getFrom().getWorld().equals(event.getTo().getWorld())) return;

        if (toEnvironment == World.Environment.NETHER) {
            if (!plugin.getConfigManager().getBoolean("settings.allow_nether")) {
                if (!event.getPlayer().hasPermission("simpleauth.bypass.world")) {
                     event.setCancelled(true);
                     event.getPlayer().sendMessage(plugin.getConfigManager().getMessage("nether_disabled"));
                }
            }
        } else if (toEnvironment == World.Environment.THE_END) {
             if (!plugin.getConfigManager().getBoolean("settings.allow_end")) {
                 if (!event.getPlayer().hasPermission("simpleauth.bypass.world")) {
                     event.setCancelled(true);
                     event.getPlayer().sendMessage(plugin.getConfigManager().getMessage("end_disabled"));
                 }
            }
        }
    }
}
