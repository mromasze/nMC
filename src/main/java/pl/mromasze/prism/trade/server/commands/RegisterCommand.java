package pl.mromasze.prism.trade.server.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import pl.mromasze.prism.trade.server.AuthPlugin;

public class RegisterCommand implements CommandExecutor {

    private final AuthPlugin plugin;

    public RegisterCommand(AuthPlugin plugin) {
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

        if (plugin.getDatabaseManager().isRegistered(player.getUniqueId())) {
            player.sendMessage(plugin.getConfigManager().getMessage("already_registered"));
            return true;
        }

        if (args.length != 2) {
            player.sendMessage(plugin.getConfigManager().getMessage("usage_register"));
            return true;
        }

        String password = args[0];
        String confirmPassword = args[1];

        if (!password.equals(confirmPassword)) {
            player.sendMessage(plugin.getConfigManager().getMessage("password_mismatch"));
            return true;
        }

        plugin.getDatabaseManager().registerUser(player.getUniqueId(), player.getName(), password, player.getAddress().getAddress().getHostAddress());
        plugin.getSessionManager().login(player.getUniqueId());
        player.sendMessage(plugin.getConfigManager().getMessage("register_success"));

        return true;
    }
}
