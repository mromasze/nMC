package pl.mromasze.prism.trade.server.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pl.mromasze.prism.trade.server.AuthPlugin;

public class SetHomeCommand implements CommandExecutor {

    private final AuthPlugin plugin;

    public SetHomeCommand(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("Only players can use this command.", NamedTextColor.RED));
            return true;
        }

        Player player = (Player) sender;
        if (args.length != 1) {
            player.sendMessage(Component.text("Usage: /sethome <name>", NamedTextColor.RED));
            return true;
        }

        String name = args[0];
        int count = plugin.getDatabaseManager().getHomeCount(player.getUniqueId());

        if (count >= 5) {
            // Check if we are updating an existing home
            if (plugin.getDatabaseManager().getHome(player.getUniqueId(), name) == null) {
                player.sendMessage(Component.text("You can only have up to 5 homes.", NamedTextColor.RED));
                return true;
            }
        }

        plugin.getDatabaseManager().setHome(player.getUniqueId(), name, player.getLocation());
        player.sendMessage(Component.text("Home '" + name + "' set!", NamedTextColor.GREEN));
        return true;
    }
}