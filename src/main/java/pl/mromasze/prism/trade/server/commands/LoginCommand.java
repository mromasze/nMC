package pl.mromasze.prism.trade.server.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import pl.mromasze.prism.trade.server.AuthPlugin;

public class LoginCommand implements CommandExecutor {

    private final AuthPlugin plugin;

    public LoginCommand(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (plugin.getSessionManager().isLoggedIn(player.getUniqueId())) {
            player.sendMessage(plugin.getConfigManager().getMessage("already_logged_in"));
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(plugin.getConfigManager().getMessage("usage_login"));
            return true;
        }

        if (!plugin.getDatabaseManager().isRegistered(player.getUniqueId())) {
            player.sendMessage(plugin.getConfigManager().getMessage("not_registered"));
            return true;
        }

        String password = args[0];
        if (plugin.getDatabaseManager().checkPassword(player.getUniqueId(), password)) {
            plugin.getSessionManager().login(player.getUniqueId());
            player.sendMessage(plugin.getConfigManager().getMessage("login_success"));
        } else {
            player.sendMessage(plugin.getConfigManager().getMessage("wrong_password"));
        }

        return true;
    }
}
