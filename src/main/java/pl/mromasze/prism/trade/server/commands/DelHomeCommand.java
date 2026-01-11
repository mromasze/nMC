package pl.mromasze.prism.trade.server.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pl.mromasze.prism.trade.server.AuthPlugin;

public class DelHomeCommand implements CommandExecutor {

    private final AuthPlugin plugin;

    public DelHomeCommand(AuthPlugin plugin) {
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
            player.sendMessage(Component.text("Usage: /delhome <name>", NamedTextColor.RED));
            return true;
        }

        String name = args[0];
        boolean deleted = plugin.getDatabaseManager().deleteHome(player.getUniqueId(), name);

        if (deleted) {
            player.sendMessage(Component.text("Home '" + name + "' deleted.", NamedTextColor.GREEN));
        } else {
            player.sendMessage(Component.text("Home '" + name + "' not found.", NamedTextColor.RED));
        }
        return true;
    }
}