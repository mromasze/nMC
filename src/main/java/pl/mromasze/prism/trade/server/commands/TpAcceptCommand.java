package pl.mromasze.prism.trade.server.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import pl.mromasze.prism.trade.server.AuthPlugin;

public class TpAcceptCommand implements CommandExecutor {

    private final AuthPlugin plugin;

    public TpAcceptCommand(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (!plugin.getSessionManager().isLoggedIn(player.getUniqueId())) {
             player.sendMessage(plugin.getConfigManager().getMessage("not_authenticated_action"));
             return true;
        }

        plugin.getTpaManager().acceptRequest(player);
        return true;
    }
}
