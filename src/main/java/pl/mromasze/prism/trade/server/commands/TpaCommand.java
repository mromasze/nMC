package pl.mromasze.prism.trade.server.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import pl.mromasze.prism.trade.server.AuthPlugin;

public class TpaCommand implements CommandExecutor {

    private final AuthPlugin plugin;

    public TpaCommand(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(plugin.getConfigManager().getMessage("tpa_usage"));
            return true;
        }
        
        // Block if not logged in
        if (!plugin.getSessionManager().isLoggedIn(player.getUniqueId())) {
             player.sendMessage(plugin.getConfigManager().getMessage("not_authenticated_action"));
             return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null || !target.isOnline()) {
            player.sendMessage(plugin.getConfigManager().getMessage("tpa_player_not_found"));
            return true;
        }

        if (target.equals(player)) {
            player.sendMessage(plugin.getConfigManager().getMessage("tpa_self"));
            return true;
        }

        plugin.getTpaManager().sendRequest(player, target);
        return true;
    }
}
